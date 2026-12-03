package co.edu.iub.gallery.ui.detalle

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import co.edu.iub.gallery.model.Foto
import co.edu.iub.gallery.model.GaleriaMuestra
import co.edu.iub.gallery.ui.components.FotoImagen
import co.edu.iub.gallery.ui.components.RevelaIcons
import co.edu.iub.gallery.ui.theme.DarkroomCanvas
import co.edu.iub.gallery.ui.theme.DarkroomDeleteAccent
import co.edu.iub.gallery.ui.theme.DarkroomIconButtonBg
import co.edu.iub.gallery.ui.theme.DarkroomPillBorder
import co.edu.iub.gallery.ui.theme.DarkroomPillSurface
import co.edu.iub.gallery.ui.theme.DarkroomTextPrimary
import co.edu.iub.gallery.ui.theme.DarkroomTextSecondary
import co.edu.iub.gallery.ui.theme.GalleryTheme
import co.edu.iub.gallery.ui.theme.MonoSmTextStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun FotoDetalleScreen(
    foto: Foto,
    onVolver: () -> Unit,
    onEliminarConfirmado: (Foto) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var mostrarInfo by remember { mutableStateOf(false) }
    var mostrarConfirmarEliminar by remember { mutableStateOf(false) }
    var zoomActivo by remember(foto.id) { mutableStateOf(false) }

    val escalaAnimada by animateFloatAsState(
        targetValue = if (zoomActivo) 1.85f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "zoom_foto"
    )

    BackHandler(onBack = onVolver)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkroomCanvas)
    ) {
        val videoUri = foto.contentUri
        if (foto.esVideo && videoUri != null) {
            ReproductorVideoDetalle(
                videoUri = videoUri,
                duracionTexto = foto.duracionFormateada,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 84.dp, bottom = 112.dp)
            )
        } else {
            // Large centered photo canvas with double-tap zoom
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(foto.id) {
                        detectTapGestures(
                            onDoubleTap = { zoomActivo = !zoomActivo }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                FotoImagen(
                    foto = foto,
                    contentScale = ContentScale.Fit,
                    esMiniatura = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer(
                            scaleX = escalaAnimada,
                            scaleY = escalaAnimada
                        )
                )
            }
        }

        // Top bar: Back button + Date / Location
        FotoDetalleTopBar(
            fechaCorta = foto.fechaCorta,
            ubicacion = foto.ubicacion,
            onVolver = onVolver,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Feedback snackbar positioned cleanly above bottom action pill
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 104.dp, start = 16.dp, end = 16.dp)
        )

        // Bottom floating pill menu: Información | Compartir | Eliminar
        FotoDetalleBottomMenu(
            onInfoClick = { mostrarInfo = true },
            onCompartirClick = {
                compartirElemento(
                    context = context,
                    foto = foto,
                    snackbarHostState = snackbarHostState,
                    scope = scope
                )
            },
            onEliminarClick = { mostrarConfirmarEliminar = true },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (mostrarInfo) {
        InfoFotoBottomSheet(
            foto = foto,
            onDismiss = { mostrarInfo = false }
        )
    }

    if (mostrarConfirmarEliminar) {
        ConfirmarEliminarDialog(
            foto = foto,
            onDismiss = { mostrarConfirmarEliminar = false },
            onConfirmarEliminar = {
                mostrarConfirmarEliminar = false
                onEliminarConfirmado(foto)
            }
        )
    }
}

private fun compartirElemento(
    context: Context,
    foto: Foto,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope
) {
    val uri = foto.contentUri
    val shareIntent = if (uri != null) {
        Intent(Intent.ACTION_SEND).apply {
            type = foto.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, foto.nombreArchivo, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    } else {
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, foto.titulo)
            putExtra(Intent.EXTRA_TEXT, "${foto.titulo} — ${foto.ubicacion} (${foto.fechaCorta})")
        }
    }

    val tituloSelector = if (foto.esVideo) "Compartir video" else "Compartir foto"
    try {
        context.startActivity(Intent.createChooser(shareIntent, tituloSelector))
    } catch (_: ActivityNotFoundException) {
        scope.launch {
            snackbarHostState.showSnackbar("No hay aplicaciones disponibles para compartir")
        }
    }
}

@Composable
private fun ReproductorVideoDetalle(
    videoUri: Uri,
    duracionTexto: String,
    modifier: Modifier = Modifier
) {
    var estaReproduciendo by remember(videoUri) { mutableStateOf(true) }
    var videoViewRef by remember(videoUri) { mutableStateOf<VideoView?>(null) }

    DisposableEffect(videoUri) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    Box(
        modifier = modifier.clickable(
            role = Role.Button,
            onClickLabel = if (estaReproduciendo) "Pausar video" else "Reproducir video"
        ) {
            val vv = videoViewRef ?: return@clickable
            if (vv.isPlaying) {
                vv.pause()
                estaReproduciendo = false
            } else {
                vv.start()
                estaReproduciendo = true
            }
        },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(videoUri)
                    setOnPreparedListener { mediaPlayer ->
                        mediaPlayer.isLooping = true
                        start()
                        estaReproduciendo = true
                    }
                    setOnCompletionListener {
                        estaReproduciendo = false
                    }
                    videoViewRef = this
                }
            },
            update = { vv ->
                videoViewRef = vv
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Play/Pause indicator overlay when paused
        AnimatedVisibility(
            visible = !estaReproduciendo,
            enter = fadeIn(tween(140)),
            exit = fadeOut(tween(140))
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = DarkroomPillSurface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, DarkroomPillBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = RevelaIcons.Play,
                        contentDescription = "Reproducir",
                        tint = DarkroomTextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        // Subtle duration badge
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(999.dp),
            color = DarkroomPillSurface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, DarkroomPillBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (estaReproduciendo) RevelaIcons.Pause else RevelaIcons.Play,
                    contentDescription = null,
                    tint = DarkroomTextPrimary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = duracionTexto,
                    style = MonoSmTextStyle,
                    color = DarkroomTextPrimary
                )
            }
        }
    }
}

@Composable
private fun FotoDetalleTopBar(
    fechaCorta: String,
    ubicacion: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Volver a la galería",
                    onClick = onVolver
                ),
            shape = CircleShape,
            color = DarkroomIconButtonBg,
            border = BorderStroke(1.dp, DarkroomPillBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = RevelaIcons.ArrowBack,
                    contentDescription = "Volver",
                    tint = DarkroomTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = fechaCorta,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = DarkroomTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = ubicacion,
                style = MonoSmTextStyle,
                color = DarkroomTextSecondary
            )
        }
    }
}

@Composable
private fun FotoDetalleBottomMenu(
    onInfoClick: () -> Unit,
    onCompartirClick: () -> Unit,
    onEliminarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        shape = RoundedCornerShape(24.dp),
        color = DarkroomPillSurface,
        border = BorderStroke(1.dp, DarkroomPillBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AccionMenuInferiorItem(
                icono = RevelaIcons.InfoOutlined,
                etiqueta = "Información",
                colorContenido = DarkroomTextPrimary,
                onClick = onInfoClick,
                modifier = Modifier.weight(1f)
            )
            AccionMenuInferiorItem(
                icono = RevelaIcons.ShareOutlined,
                etiqueta = "Compartir",
                colorContenido = DarkroomTextPrimary,
                onClick = onCompartirClick,
                modifier = Modifier.weight(1f)
            )
            AccionMenuInferiorItem(
                icono = RevelaIcons.DeleteOutlined,
                etiqueta = "Eliminar",
                colorContenido = DarkroomDeleteAccent,
                onClick = onEliminarClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AccionMenuInferiorItem(
    icono: ImageVector,
    etiqueta: String,
    colorContenido: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = etiqueta,
            tint = colorContenido,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = colorContenido
        )
    }
}

@Preview(name = "Vista de fotografía", showSystemUi = true)
@Composable
private fun FotoDetalleScreenPreview() {
    GalleryTheme(darkTheme = true) {
        FotoDetalleScreen(
            foto = GaleriaMuestra.fotosIniciales[7],
            onVolver = {},
            onEliminarConfirmado = {}
        )
    }
}
