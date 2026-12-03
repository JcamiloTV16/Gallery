package co.edu.iub.gallery.data

import android.content.ContentUris
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import co.edu.iub.gallery.model.Foto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Consulta fotografías y videos visibles para la app mediante MediaStore.
 * En Android 14+ con acceso parcial (READ_MEDIA_VISUAL_USER_SELECTED),
 * MediaStore filtra automáticamente y devuelve solo los elementos seleccionados por el usuario.
 */
object MediaStoreRepository {

    private val localeEs = Locale.Builder().setLanguage("es").build()

    suspend fun cargarFotosDelDispositivo(context: Context): List<Foto> = withContext(Dispatchers.IO) {
        val imagenes = consultarImagenes(context)
        val videos = consultarVideos(context)
        (imagenes + videos).sortedByDescending { it.timestampMs }
    }

    private fun consultarImagenes(context: Context): List<Foto> {
        val resultado = mutableListOf<Foto>()

        val coleccion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val proyeccion = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.MIME_TYPE
        )

        val orden = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                coleccion,
                proyeccion,
                null,
                null,
                orden
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val dateTakenCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val nombreArchivo = cursor.getString(nameCol) ?: "IMG_$id.jpg"
                    val dateTakenMs = cursor.getLong(dateTakenCol)
                    val dateAddedSec = cursor.getLong(dateAddedCol)
                    val timestampMs = when {
                        dateTakenMs > 0L -> dateTakenMs
                        dateAddedSec > 0L -> dateAddedSec * 1000L
                        else -> System.currentTimeMillis()
                    }

                    val sizeBytes = cursor.getLong(sizeCol)
                    val width = cursor.getInt(widthCol)
                    val height = cursor.getInt(heightCol)
                    val album = cursor.getString(bucketCol)?.takeIf { it.isNotBlank() } ?: "Dispositivo"
                    val mimeType = cursor.getString(mimeCol)?.takeIf { it.isNotBlank() } ?: "image/*"
                    val mimeEtiqueta = mimeType.substringAfter("/").uppercase(localeEs).ifBlank { "IMG" }

                    val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                    val titulo = nombreArchivo.substringBeforeLast('.').ifBlank { "Fotografía" }
                    val dimensiones = if (width > 0 && height > 0) "$width × $height px" else "Resolución original"
                    val megapixeles = if (width > 0 && height > 0) {
                        val mp = (width.toDouble() * height.toDouble()) / 1_000_000.0
                        if (mp >= 1.0) "${mp.roundToInt()} MP" else String.format(localeEs, "%.1f MP", mp)
                    } else {
                        mimeEtiqueta
                    }
                    val tamanoFormateado = formatearTamano(sizeBytes)

                    resultado += Foto(
                        id = "img_$id",
                        imagenRes = null,
                        contentUri = uri,
                        esVideo = false,
                        duracionMs = 0L,
                        timestampMs = timestampMs,
                        titulo = titulo,
                        fechaCorta = formatearFechaCorta(timestampMs),
                        fechaCompleta = formatearFechaCompleta(timestampMs),
                        ubicacion = album,
                        nombreArchivo = nombreArchivo,
                        mimeType = mimeType,
                        dimensiones = dimensiones,
                        tamano = tamanoFormateado,
                        camara = "Biblioteca del dispositivo",
                        especificacionesExif = "$megapixeles · $mimeEtiqueta · $tamanoFormateado",
                        descripcion = "Fotografía $titulo en $album"
                    )
                }
            }
        }

        return resultado
    }

    private fun consultarVideos(context: Context): List<Foto> {
        val resultado = mutableListOf<Foto>()

        val coleccion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val proyeccion = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATE_TAKEN,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.MIME_TYPE
        )

        val orden = "${MediaStore.Video.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                coleccion,
                proyeccion,
                null,
                null,
                orden
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val dateTakenCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_TAKEN)
                val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val nombreArchivo = cursor.getString(nameCol) ?: "VID_$id.mp4"
                    val dateTakenMs = cursor.getLong(dateTakenCol)
                    val dateAddedSec = cursor.getLong(dateAddedCol)
                    val timestampMs = when {
                        dateTakenMs > 0L -> dateTakenMs
                        dateAddedSec > 0L -> dateAddedSec * 1000L
                        else -> System.currentTimeMillis()
                    }

                    val sizeBytes = cursor.getLong(sizeCol)
                    val width = cursor.getInt(widthCol)
                    val height = cursor.getInt(heightCol)
                    val durationMs = cursor.getLong(durationCol).coerceAtLeast(0L)
                    val album = cursor.getString(bucketCol)?.takeIf { it.isNotBlank() } ?: "Videos"
                    val mimeType = cursor.getString(mimeCol)?.takeIf { it.isNotBlank() } ?: "video/*"
                    val mimeEtiqueta = mimeType.substringAfter("/").uppercase(localeEs).ifBlank { "VIDEO" }

                    val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                    val titulo = nombreArchivo.substringBeforeLast('.').ifBlank { "Video" }
                    val dimensiones = if (width > 0 && height > 0) "$width × $height px" else "Resolución original"
                    val tamanoFormateado = formatearTamano(sizeBytes)
                    val duracionTexto = formatearDuracion(durationMs)

                    resultado += Foto(
                        id = "vid_$id",
                        imagenRes = null,
                        contentUri = uri,
                        esVideo = true,
                        duracionMs = durationMs,
                        timestampMs = timestampMs,
                        titulo = titulo,
                        fechaCorta = formatearFechaCorta(timestampMs),
                        fechaCompleta = formatearFechaCompleta(timestampMs),
                        ubicacion = album,
                        nombreArchivo = nombreArchivo,
                        mimeType = mimeType,
                        dimensiones = dimensiones,
                        tamano = tamanoFormateado,
                        camara = "Video del dispositivo",
                        especificacionesExif = "VIDEO · $duracionTexto · $mimeEtiqueta · $tamanoFormateado",
                        descripcion = "Video $titulo en $album"
                    )
                }
            }
        }

        return resultado
    }

    /**
     * En Android 11+ (API 30+), crea la solicitud oficial del sistema para borrar una foto o video en MediaStore.
     */
    fun crearSolicitudEliminacion(context: Context, uri: Uri): IntentSender? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                MediaStore.createDeleteRequest(context.contentResolver, listOf(uri)).intentSender
            }.getOrNull()
        } else {
            null
        }
    }

    suspend fun eliminarFotoLegacy(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.delete(uri, null, null) > 0
        }.getOrDefault(false)
    }

    private fun formatearDuracion(duracionMs: Long): String {
        val totalSegundos = (duracionMs / 1000L).coerceAtLeast(0L)
        val horas = totalSegundos / 3600L
        val minutos = (totalSegundos % 3600L) / 60L
        val segundos = totalSegundos % 60L
        return if (horas > 0L) {
            String.format(localeEs, "%d:%02d:%02d", horas, minutos, segundos)
        } else {
            String.format(localeEs, "%d:%02d", minutos, segundos)
        }
    }

    private fun formatearTamano(bytes: Long): String {
        if (bytes <= 0L) return "—"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(localeEs, "%.1f MB", mb)
            else -> "${kb.roundToInt().coerceAtLeast(1)} KB"
        }
    }

    private fun formatearFechaCorta(timestampMs: Long): String {
        val fecha = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val hoy = Calendar.getInstance()
        val ayer = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val hora = SimpleDateFormat("HH:mm", localeEs).format(Date(timestampMs))

        return when {
            esMismoDia(fecha, hoy) -> "Hoy · $hora"
            esMismoDia(fecha, ayer) -> "Ayer · $hora"
            else -> {
                val diaMes = SimpleDateFormat("d MMM", localeEs).format(Date(timestampMs)).trimEnd('.')
                "$diaMes · $hora"
            }
        }
    }

    private fun formatearFechaCompleta(timestampMs: Long): String {
        return SimpleDateFormat("d 'de' MMMM 'de' yyyy, HH:mm", localeEs).format(Date(timestampMs))
    }

    private fun esMismoDia(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }
}
