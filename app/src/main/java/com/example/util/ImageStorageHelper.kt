package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageStorageHelper {
    private const val IMAGE_DIR = "story_images"
    private const val MAX_DIMENSION = 1600

    fun resolveModel(imageSource: String): Any {
        if (imageSource.startsWith("file:")) {
            val file = File(imageSource.removePrefix("file:"))
            if (file.exists()) return file
        }
        return presetDrawableRes(imageSource.removePrefix("preset:"))
    }

    fun presetDrawableRes(key: String): Int = when (key) {
        "stadium" -> R.drawable.img_news_stadium_1798220783569
        "breaking" -> R.drawable.img_news_breaking_1798220785009
        "alpine" -> R.drawable.img_news_alpine_train_1798220783929
        else -> R.drawable.img_news_zurich_1798220784166
    }

    suspend fun persistPickedImage(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, IMAGE_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "img_${UUID.randomUUID()}.jpg")

            // Decode bounds first to prevent OOM on high-resolution phone photos
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }

            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > MAX_DIMENSION || boundsOpts.outHeight / sampleSize > MAX_DIMENSION) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }
            bitmap.recycle()
            "file:${outFile.absolutePath}"
        } catch (_: Exception) {
            null
        }
    }
}
