package co.edu.iub.gallery

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import co.edu.iub.gallery.data.EstadoPermisoGaleria
import co.edu.iub.gallery.data.MediaPermissions
import co.edu.iub.gallery.data.MediaStoreRepository
import co.edu.iub.gallery.model.Foto
import co.edu.iub.gallery.model.GaleriaMuestra
import co.edu.iub.gallery.ui.detalle.FotoDetalleScreen
import co.edu.iub.gallery.ui.galeria.GaleriaScreen
import co.edu.iub.gallery.ui.theme.GalleryTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GalleryTheme {
                RevelaGalleryApp()
            }
        }
    }
}

private val RevelaEnterEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val RevelaExitEasing = CubicBezierEasing(0.3f, 0f, 1f, 1f)

@Composable
fun RevelaGalleryApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var estadoPermiso by remember {
        mutableStateOf(MediaPermissions.verificarEstadoPermiso(context))
    }
    var yaSolicitoPermisoInicial by remember { mutableStateOf(false) }
    var permisoRechazadoPorUsuario by remember { mutableStateOf(false) }
    var forzarGaleriaMuestra by remember { mutableStateOf(false) }

    var fotos by remember { mutableStateOf(GaleriaMuestra.fotosIniciales) }
    var fotoSeleccionadaId by remember { mutableStateOf<String?>(null) }
    var fotoPendienteEliminar by remember { mutableStateOf<Foto?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    fun recargarSegunPermisos() {
        val estadoActual = MediaPermissions.verificarEstadoPermiso(context)
        estadoPermiso = estadoActual
        if (estadoActual != EstadoPermisoGaleria.DENEGADO && !forzarGaleriaMuestra) {
            scope.launch {
                val fotosDispositivo = MediaStoreRepository.cargarFotosDelDispositivo(context)
                fotos = fotosDispositivo
            }
        } else if (estadoActual == EstadoPermisoGaleria.DENEGADO) {
            forzarGaleriaMuestra = false
            if (fotos.any { it.contentUri != null }) {
                fotos = GaleriaMuestra.fotosIniciales
            }
        }
    }

    val solicitudPermisosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val nuevoEstado = MediaPermissions.verificarEstadoPermiso(context)
        estadoPermiso = nuevoEstado
        forzarGaleriaMuestra = false
        permisoRechazadoPorUsuario = nuevoEstado == EstadoPermisoGaleria.DENEGADO
        recargarSegunPermisos()
    }

    val solicitudEliminarSistemaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { resultado ->
        val eliminada = fotoPendienteEliminar
        fotoPendienteEliminar = null
        if (resultado.resultCode == Activity.RESULT_OK && eliminada != null) {
            fotos = fotos.filterNot { it.id == eliminada.id }
            fotoSeleccionadaId = null
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar("Fotografía eliminada del dispositivo")
            }
        }
    }

    // Solicita los permisos de Android 14+ una sola vez al iniciar si aún no han sido concedidos
    LaunchedEffect(Unit) {
        if (!yaSolicitoPermisoInicial) {
            yaSolicitoPermisoInicial = true
            if (estadoPermiso == EstadoPermisoGaleria.DENEGADO) {
                solicitudPermisosLauncher.launch(MediaPermissions.obtenerPermisosSolicitables())
            } else {
                recargarSegunPermisos()
            }
        }
    }

    // Reevalúa el acceso cada vez que la app vuelve a primer plano (ej. desde Ajustes del sistema)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val estadoActual = MediaPermissions.verificarEstadoPermiso(context)
                if (estadoActual != estadoPermiso) {
                    forzarGaleriaMuestra = false
                }
                recargarSegunPermisos()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val fotoSeleccionada: Foto? = remember(fotos, fotoSeleccionadaId) {
        fotos.find { it.id == fotoSeleccionadaId }
    }

    // Contraste dinámico de íconos en barra de estado y navegación
    val isSystemDark = isSystemInDarkTheme()
    val useLightSystemBars = fotoSeleccionada == null && !isSystemDark
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = useLightSystemBars
            insetsController.isAppearanceLightNavigationBars = useLightSystemBars
        }
    }

    val usandoMuestra = estadoPermiso == EstadoPermisoGaleria.DENEGADO || forzarGaleriaMuestra

    AnimatedContent(
        targetState = fotoSeleccionada,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(animationSpec = tween(240, easing = RevelaEnterEasing)) +
                    scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(240, easing = RevelaEnterEasing)
                    )) togetherWith
                    fadeOut(animationSpec = tween(160, easing = RevelaExitEasing))
            } else {
                fadeIn(animationSpec = tween(220, easing = RevelaEnterEasing)) togetherWith
                    fadeOut(animationSpec = tween(160, easing = RevelaExitEasing))
            }
        },
        label = "transicion_galeria_detalle"
    ) { fotoActiva ->
        if (fotoActiva == null) {
            GaleriaScreen(
                fotos = fotos,
                estadoPermiso = estadoPermiso,
                usandoMuestra = usandoMuestra,
                mostrarAccesoAjustes = permisoRechazadoPorUsuario,
                onSeleccionarFoto = { foto ->
                    fotoSeleccionadaId = foto.id
                },
                onSolicitarPermisos = {
                    forzarGaleriaMuestra = false
                    solicitudPermisosLauncher.launch(MediaPermissions.obtenerPermisosSolicitables())
                },
                onAbrirAjustes = {
                    MediaPermissions.abrirAjustesDeAplicacion(context)
                },
                onRestaurarMuestra = {
                    forzarGaleriaMuestra = true
                    fotos = GaleriaMuestra.fotosIniciales
                },
                snackbarHostState = snackbarHostState
            )
        } else {
            FotoDetalleScreen(
                foto = fotoActiva,
                onVolver = {
                    fotoSeleccionadaId = null
                },
                onEliminarConfirmado = { fotoEliminada ->
                    val uriReal = fotoEliminada.contentUri
                    if (uriReal != null) {
                        val intentSender = MediaStoreRepository.crearSolicitudEliminacion(context, uriReal)
                        if (intentSender != null) {
                            fotoPendienteEliminar = fotoEliminada
                            solicitudEliminarSistemaLauncher.launch(
                                IntentSenderRequest.Builder(intentSender).build()
                            )
                        } else {
                            scope.launch {
                                val borrada = MediaStoreRepository.eliminarFotoLegacy(context, uriReal)
                                if (borrada) {
                                    fotos = fotos.filterNot { it.id == fotoEliminada.id }
                                    fotoSeleccionadaId = null
                                    snackbarHostState.showSnackbar("Fotografía eliminada del dispositivo")
                                } else {
                                    snackbarHostState.showSnackbar("No fue posible eliminar la fotografía")
                                }
                            }
                        }
                    } else {
                        val indiceAnterior = fotos.indexOfFirst { it.id == fotoEliminada.id }
                        fotos = fotos.filterNot { it.id == fotoEliminada.id }
                        fotoSeleccionadaId = null

                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val resultado = snackbarHostState.showSnackbar(
                                message = "Fotografía eliminada",
                                actionLabel = "Deshacer",
                                duration = SnackbarDuration.Short
                            )
                            if (resultado == SnackbarResult.ActionPerformed && indiceAnterior >= 0) {
                                val restauradas = fotos.toMutableList()
                                val posicionSegura = indiceAnterior.coerceIn(0, restauradas.size)
                                restauradas.add(posicionSegura, fotoEliminada)
                                fotos = restauradas
                            }
                        }
                    }
                }
            )
        }
    }
}
