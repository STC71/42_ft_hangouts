package com.ft_hangouts

/*
 * ARCHIVO Y CARGA DE FOTOS DE CONTACTO
 *
 * Las fotos seleccionadas por el usuario se copian a almacenamiento privado,
 * donde reciben un nombre aleatorio y pueden usarse sin depender de la URI
 * temporal proporcionada por la aplicación del sistema.
 *
 * Las cargas aplican muestreo antes de descodificar: es el equivalente digital
 * a crear una versión pequeña de una fotografía grande antes de ponerla en un
 * marco pequeño, evitando consumir memoria innecesariamente.
 */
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

        // El selector devuelve una URI de contenido, no necesariamente una ruta
        // de archivo. Se comprueba el tipo y se copia el flujo a almacenamiento
        // privado de la aplicación.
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
            // Si falla la apertura o la copia, no se conserva un archivo parcial.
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
            // Primero se leen las dimensiones sin reservar memoria para el bitmap.
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(path, options)

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return null
        }

        var sampleSize = 1

        // BitmapFactory reduce la imagen en potencias de dos para aproximarla al
        // tamaño objetivo sin cargar primero la imagen a resolución completa.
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

        // El flujo se consume al decodificar: se abre una vez para medir y otra
        // para obtener el bitmap con el muestreo calculado.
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

        // La ruta canónica restringe el borrado a esta carpeta y evita que una
        // ruta inesperada o antigua de la base de datos alcance otros archivos.
        val file = File(path).canonicalFile
        val directory = getPhotoDirectory().canonicalFile

        if (file.parentFile == directory && file.isFile) {
            file.delete()
        }
    }
}
