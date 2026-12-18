package com.example.util

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.remote.NetworkModule
import com.example.model.Wallpaper
import com.example.model.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

object WallpaperActionsHelper {

  suspend fun downloadWallpaper(context: Context, wallpaper: Wallpaper): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val bytes = loadImageBytes(context, wallpaper)
        val fileName = "KuroWall_${wallpaper.id}_${System.currentTimeMillis()}.jpg"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val resolver = context.contentResolver
          val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/KuroWall")
            put(MediaStore.Images.Media.IS_PENDING, 1)
          }
          val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Failed to create MediaStore entry")

          resolver.openOutputStream(uri)?.use { out ->
            out.write(bytes)
          } ?: error("Failed to open output stream")

          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
          "Saved to Pictures/KuroWall"
        } else {
          val picturesDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            "KuroWall",
          )
          if (!picturesDir.exists()) picturesDir.mkdirs()
          val outFile = File(picturesDir, fileName)
          FileOutputStream(outFile).use { it.write(bytes) }
          "Saved to ${outFile.absolutePath}"
        }
      }
    }

  suspend fun setAsWallpaper(
    context: Context,
    wallpaper: Wallpaper,
    target: WallpaperTarget,
  ): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val bytes = loadImageBytes(context, wallpaper)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
          ?: error("Could not decode wallpaper image")
        val manager = WallpaperManager.getInstance(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          val flags = when (target) {
            WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
            WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
            WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
          }
          manager.setBitmap(bitmap, null, true, flags)
        } else {
          manager.setBitmap(bitmap)
        }
        "Applied to ${target.label}"
      }
    }

  suspend fun prepareShareIntent(context: Context, wallpaper: Wallpaper): Result<Intent> =
    withContext(Dispatchers.IO) {
      runCatching {
        val bytes = loadImageBytes(context, wallpaper)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
          ?: error("Could not decode image for sharing")
        val shareDir = File(context.cacheDir, "shared_wallpapers").apply {
          if (!exists()) mkdirs()
        }
        val shareFile = File(shareDir, "kurowall_${wallpaper.id}.jpg")
        FileOutputStream(shareFile).use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        val uri = FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          shareFile,
        )
        Intent(Intent.ACTION_SEND).apply {
          type = "image/jpeg"
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(
            Intent.EXTRA_TEXT,
            "Check out this ${wallpaper.qualityBadge} anime wallpaper from KuroWall (${wallpaper.resolution})",
          )
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      }
    }

  private fun loadImageBytes(context: Context, wallpaper: Wallpaper): ByteArray {
    if (wallpaper.localDrawableRes != null) {
      return context.resources.openRawResource(wallpaper.localDrawableRes).use { it.readBytes() }
    }
    val request = Request.Builder()
      .url(wallpaper.fullUrl)
      .build()
    NetworkModule.okHttpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        error("Download failed (HTTP ${response.code})")
      }
      return response.body?.bytes() ?: error("Empty image response")
    }
  }
}
