package co.edu.iub.gallery.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import co.edu.iub.gallery.model.Foto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object FotoBitmapCache {
    private val cache = object : LruCache<String, ImageBitmap>(48) {}

    fun get(key: String): ImageBitmap? = cache.get(key)
    fun put(key: String, bitmap: ImageBitmap) {
        cache.put(key, bitmap)
    }
}

/**
 * Renderiza una fotografía o miniatura de video tanto desde un recurso local (@DrawableRes)
 * como desde una Uri real de MediaStore con carga asíncrona y caché en memoria.
 */
@Composable
fun FotoImagen(
    foto: Foto,
    contentScale: ContentScale,
    modifier: Modifier = Modifier,
    esMiniatura: Boolean = false
) {
    val resId = foto.imagenRes
    val uri = foto.contentUri

    if (resId != null) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = foto.descripcion,
            contentScale = contentScale,
            modifier = modifier
        )
        return
    }

    if (uri == null) {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
        return
    }

    val context = LocalContext.current
    val cacheKey = "${uri}_${if (foto.esVideo) "vid" else "img"}_${if (esMiniatura) "thumb" else "full"}"
    val bitmapCargado = produceState<ImageBitmap?>(
        initialValue = FotoBitmapCache.get(cacheKey),
        key1 = cacheKey
    ) {
        if (value == null) {
            val decodificado = if (foto.esVideo) {
                decodificarMiniaturaVideo(context, uri, esMiniatura)
            } else {
                decodificarUriImagen(context, uri, esMiniatura)
            }
            if (decodificado != null) {
                FotoBitmapCache.put(cacheKey, decodificado)
                value = decodificado
            }
        }
    }.value

    if (bitmapCargado != null) {
        Image(
            bitmap = bitmapCargado,
            contentDescription = foto.descripcion,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
    }
}

private suspend fun decodificarMiniaturaVideo(
    context: Context,
    uri: Uri,
    esMiniatura: Boolean
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val tamano = if (esMiniatura) Size(420, 420) else Size(1280, 1280)
            val thumb = runCatching {
                context.contentResolver.loadThumbnail(uri, tamano, null)
            }.getOrNull()
            if (thumb != null) return@withContext thumb.asImageBitmap()
        }

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val frame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && esMiniatura) {
                retriever.getScaledFrameAtTime(
                    -1L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    420,
                    420
                )
            } else {
                retriever.getFrameAtTime(-1L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            }
            frame?.asImageBitmap()
        } finally {
            runCatching { retriever.release() }
        }
    }.getOrNull()
}

private suspend fun decodificarUriImagen(
    context: Context,
    uri: Uri,
    esMiniatura: Boolean
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = if (esMiniatura && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.contentResolver.loadThumbnail(uri, Size(420, 420), null)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxDim = if (esMiniatura) 420 else 1920
                val width = info.size.width
                val height = info.size.height
                if (width > maxDim || height > maxDim) {
                    val scale = maxDim.toFloat() / maxOf(width, height).toFloat()
                    decoder.setTargetSize(
                        (width * scale).toInt().coerceAtLeast(1),
                        (height * scale).toInt().coerceAtLeast(1)
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            val maxDim = if (esMiniatura) 420 else 1920
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > maxDim || (bounds.outHeight / sampleSize) > maxDim) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }
        bitmap?.asImageBitmap()
    }.getOrNull()
}
