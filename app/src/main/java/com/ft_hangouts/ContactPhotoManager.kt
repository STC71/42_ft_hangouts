package com.ft_hangouts

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

class ContactPhotoManager(context: Context) {

    private val appContext = context.applicationContext

    private fun getPhotoDirectory(): File {
        return File(appContext.filesDir, "contact_photos")
    }

    fun copyPhoto(uri: Uri): String {
        val directory = getPhotoDirectory()

        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Could not create photo directory")
        }

        val mimeType = appContext.contentResolver.getType(uri)

        if (mimeType?.startsWith("image/") != true) {
            throw IOException("Selected file is not an image")
        }

        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType)
            ?.takeIf { it.matches(Regex("[A-Za-z0-9]+")) }
            ?: "img"

        val destination = File(
            directory,
            "${UUID.randomUUID()}.$extension"
        )

        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw IOException("Could not open selected image")

            input.use { source ->
                FileOutputStream(destination).use { output ->
                    source.copyTo(output)
                }
            }

            return destination.absolutePath
        } catch (exception: Exception) {
            destination.delete()
            throw exception
        }
    }

    fun loadPhoto(path: String, targetSizePx: Int): Bitmap? {
        if (path.isBlank()) return null

        val file = File(path)
        if (!file.isFile) return null

        val targetSize = targetSizePx.coerceAtLeast(1)

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(path, options)

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return null
        }

        var sampleSize = 1

        while (
            options.outWidth / sampleSize > targetSize ||
            options.outHeight / sampleSize > targetSize
        ) {
            sampleSize *= 2
        }

        return BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
        )
    }

    fun loadPhoto(uri: Uri, targetSizePx: Int): Bitmap? {
        val resolver = appContext.contentResolver
        val targetSize = targetSizePx.coerceAtLeast(1)

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        val boundsStream = resolver.openInputStream(uri) ?: return null

        boundsStream.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }

        var sampleSize = 1

        while (
            bounds.outWidth / sampleSize > targetSize ||
            bounds.outHeight / sampleSize > targetSize
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }

        val imageStream = resolver.openInputStream(uri) ?: return null

        return imageStream.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
    }

    fun deletePhoto(path: String) {
        if (path.isBlank()) return

        val file = File(path).canonicalFile
        val directory = getPhotoDirectory().canonicalFile

        if (file.parentFile == directory && file.isFile) {
            file.delete()
        }
    }
}
