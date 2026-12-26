package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

object FrontPageExporter {
    private const val HIGH_RES_WIDTH_PX = 2160
    private const val MAX_OUTPUT_HEIGHT_PX = 4800
    private const val PDF_PAGE_WIDTH_PT = 595 // A4 width in PostScript points (72 dpi)
    private const val PDF_MARGIN_PT = 16f

    private fun buildSafeSlug(raw: String): String =
        raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "titelseite" }
            .take(28)

    /**
     * Scales the captured front-page bitmap up cleanly to crisp high-resolution print width
     * while capping maximum height so memory stays safe on mid-range Android devices.
     */
    fun upscaleHighResolution(source: Bitmap): Bitmap {
        if (source.width <= 0 || source.height <= 0) return source
        val rawScale = HIGH_RES_WIDTH_PX.toFloat() / source.width.toFloat()
        val cappedScale = minOf(
            maxOf(rawScale, 1.0f),
            MAX_OUTPUT_HEIGHT_PX.toFloat() / source.height.toFloat()
        )
        if (cappedScale <= 1.02f) return source

        val targetW = (source.width * cappedScale).roundToInt().coerceAtLeast(1)
        val targetH = (source.height * cappedScale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }

    private fun renderFrontPagePdf(bitmap: Bitmap, fileOrStream: java.io.OutputStream) {
        val highRes = upscaleHighResolution(bitmap)
        val drawableWidthPt = PDF_PAGE_WIDTH_PT - (PDF_MARGIN_PT * 2f)
        val aspect = highRes.height.toFloat() / highRes.width.toFloat().coerceAtLeast(1f)
        val drawnHeightPt = drawableWidthPt * aspect
        val pageHeightPt = (drawnHeightPt + PDF_MARGIN_PT * 2f).roundToInt().coerceAtLeast(842)

        val pdf = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(
                PDF_PAGE_WIDTH_PT,
                pageHeightPt,
                1
            ).create()
            val page = pdf.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            canvas.drawColor(Color.WHITE)

            val scale = drawableWidthPt / highRes.width.toFloat()
            val matrix = Matrix().apply {
                postScale(scale, scale)
                postTranslate(PDF_MARGIN_PT, PDF_MARGIN_PT)
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(highRes, matrix, paint)

            // Crisp hairline border around front page frame
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(28, 0, 0, 0)
                style = Paint.Style.STROKE
                strokeWidth = 0.75f
            }
            canvas.drawRect(
                PDF_MARGIN_PT,
                PDF_MARGIN_PT,
                PDF_MARGIN_PT + drawableWidthPt,
                PDF_MARGIN_PT + drawnHeightPt,
                borderPaint
            )

            pdf.finishPage(page)
            pdf.writeTo(fileOrStream)
        } finally {
            pdf.close()
            if (highRes !== bitmap) {
                highRes.recycle()
            }
        }
    }

    suspend fun saveHighResPngToGallery(
        context: Context,
        bitmap: Bitmap,
        titleSlug: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val highRes = upscaleHighResolution(bitmap)
            try {
                val fileName = "${buildSafeSlug(titleSlug)}_hd_${System.currentTimeMillis()}.png"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Titelseite")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Galerie-Eintrag konnte nicht erstellt werden")

                resolver.openOutputStream(uri)?.use { stream ->
                    highRes.compress(Bitmap.CompressFormat.PNG, 100, stream)
                } ?: error("PNG konnte nicht geschrieben werden")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                uri
            } finally {
                if (highRes !== bitmap) {
                    highRes.recycle()
                }
            }
        }
    }

    suspend fun savePdfToDownloads(
        context: Context,
        bitmap: Bitmap,
        titleSlug: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "${buildSafeSlug(titleSlug)}_${System.currentTimeMillis()}.pdf"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Titelseite")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Downloads-Eintrag konnte nicht erstellt werden")

                resolver.openOutputStream(uri)?.use { stream ->
                    renderFrontPagePdf(bitmap, stream)
                } ?: error("PDF konnte nicht geschrieben werden")

                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                val outDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Titelseite")
                    .apply { if (!exists()) mkdirs() }
                val outFile = File(outDir, fileName)
                FileOutputStream(outFile).use { stream ->
                    renderFrontPagePdf(bitmap, stream)
                }
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            }
        }
    }

    suspend fun createHighResPngShareUri(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String = "titelseite"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = cleanupExportDir(context)
            val highRes = upscaleHighResolution(bitmap)
            try {
                val file = File(exportDir, "${buildSafeSlug(fileNamePrefix)}_hd_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { stream ->
                    highRes.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } finally {
                if (highRes !== bitmap) {
                    highRes.recycle()
                }
            }
        }
    }

    suspend fun createPdfShareUri(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String = "titelseite"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = cleanupExportDir(context)
            val file = File(exportDir, "${buildSafeSlug(fileNamePrefix)}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { stream ->
                renderFrontPagePdf(bitmap, stream)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    private fun cleanupExportDir(context: Context): File {
        return File(context.cacheDir, "exports").apply {
            if (!exists()) mkdirs()
            listFiles()?.forEach { file ->
                if (System.currentTimeMillis() - file.lastModified() > 24 * 60 * 60 * 1000L) {
                    file.delete()
                }
            }
        }
    }

    fun launchShareIntent(context: Context, uri: Uri, mimeType: String, subject: String) {
        val chooserTitle = if (mimeType == "application/pdf") {
            "Titelseite als PDF teilen"
        } else {
            "Titelseite als HD-Bild teilen"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
