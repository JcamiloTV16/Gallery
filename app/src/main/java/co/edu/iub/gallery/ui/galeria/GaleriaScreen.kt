package co.edu.iub.gallery.ui.galeria

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.edu.iub.gallery.data.EstadoPermisoGaleria
import co.edu.iub.gallery.model.Foto
import co.edu.iub.gallery.model.GaleriaMuestra
import co.edu.iub.gallery.ui.components.FotoImagen
import co.edu.iub.gallery.ui.components.RevelaIcons
import co.edu.iub.gallery.ui.theme.DarkroomCanvas
import co.edu.iub.gallery.ui.theme.DarkroomTextPrimary
import co.edu.iub.gallery.ui.theme.GalleryTheme
import co.edu.iub.gallery.ui.theme.MonoSmTextStyle

@Composable
fun GaleriaScreen(
    fotos: List<Foto>,
    estadoPermiso: EstadoPermisoGaleria = EstadoPermisoGaleria.COMPLETO,
    usandoMuestra: Boolean = true,
    mostrarAccesoAjustes: Boolean = false,
    onSeleccionarFoto: (Foto) -> Unit,
    onSolicitarPermisos: () -> Unit = {},
    onAbrirAjustes: () -> Unit = {},
    onRestaurarMuestra: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            GaleriaHeader(fotos = fotos)

            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )

            // Banner de estado de permisos (Android 14+ acceso parcial o permiso denegado)
            when (estadoPermiso) {
                EstadoPermisoGaleria.PARCIAL -> {
                    BannerAccesoParcial(
                        onAdministrarClick = onSolicitarPermisos,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                EstadoPermisoGaleria.DENEGADO -> {
                    BannerSolicitarPermiso(
                        mostrarAccesoAjustes = mostrarAccesoAjustes,
                        onSolicitarPermisos = onSolicitarPermisos,
                        onAbrirAjustes = onAbrirAjustes,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                EstadoPermisoGaleria.COMPLETO -> Unit
            }

            if (fotos.isEmpty()) {
                GaleriaVaciaState(
                    estadoPermiso = estadoPermiso,
                    usandoMuestra = usandoMuestra,
                    onSolicitarPermisos = onSolicitarPermisos,
                    onRestaurarMuestra = onRestaurarMuestra,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = if (estadoPermiso == EstadoPermisoGaleria.COMPLETO) 12.dp else 4.dp,
                        bottom = 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(
                        items = fotos,
                        key = { it.id }
                    ) { foto ->
                        FotoCuadriculaTile(
                            foto = foto,
                            onClick = { onSeleccionarFoto(foto) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerAccesoParcial(
    onAdministrarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary)
                    )
                    Text(
                        text = "Acceso parcial activo",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Solo ves las fotos que seleccionaste.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onAdministrarClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Administrar",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun BannerSolicitarPermiso(
    mostrarAccesoAjustes: Boolean,
    onSolicitarPermisos: () -> Unit,
    onAbrirAjustes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ver fotos del dispositivo",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Concede acceso total o elige fotos específicas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = if (mostrarAccesoAjustes) onAbrirAjustes else onSolicitarPermisos,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (mostrarAccesoAjustes) "Ajustes" else "Permitir",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun GaleriaHeader(
    fotos: List<Foto>,
    modifier: Modifier = Modifier
) {
    val total = fotos.size
    val totalVideos = fotos.count { it.esVideo }
    val contadorTexto = when {
        total == 0 -> "0 fotos"
        totalVideos == 0 -> if (total == 1) "1 foto" else "$total fotos"
        totalVideos == total -> if (total == 1) "1 video" else "$total videos"
        else -> "$total elementos"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Galería",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = contadorTexto,
            style = MonoSmTextStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FotoCuadriculaTile(
    foto: Foto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(
                role = Role.Button,
                onClickLabel = if (foto.esVideo) "Abrir video ${foto.titulo}" else "Abrir fotografía ${foto.titulo}",
                onClick = onClick
            )
    ) {
        FotoImagen(
            foto = foto,
            contentScale = ContentScale.Crop,
            esMiniatura = true,
            modifier = Modifier.fillMaxSize()
        )

        if (foto.esVideo) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp),
                shape = RoundedCornerShape(999.dp),
                color = DarkroomCanvas.copy(alpha = 0.78f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = RevelaIcons.Play,
                        contentDescription = "Video",
                        tint = DarkroomTextPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = foto.duracionFormateada,
                        style = MonoSmTextStyle,
                        color = DarkroomTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun GaleriaVaciaState(
    estadoPermiso: EstadoPermisoGaleria,
    usandoMuestra: Boolean,
    onSolicitarPermisos: () -> Unit,
    onRestaurarMuestra: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titulo = when {
        estadoPermiso == EstadoPermisoGaleria.PARCIAL -> "No hay fotos seleccionadas"
        !usandoMuestra -> "Sin fotografías en el dispositivo"
        else -> "Tu galería está vacía"
    }

    val mensaje = when {
        estadoPermiso == EstadoPermisoGaleria.PARCIAL ->
            "Toca «Seleccionar fotos» para elegir qué imágenes quieres mostrar en Revela."

        !usandoMuestra ->
            "No se encontraron imágenes en tu dispositivo. Puedes cargar la colección de muestra para explorar la interfaz."

        else ->
            "Eliminaste todas las fotografías de esta vista. Puedes restaurar la colección de muestra para volver a explorarlas."
    }

    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = RevelaIcons.PhotoFile,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (estadoPermiso == EstadoPermisoGaleria.PARCIAL) {
            Button(
                onClick = onSolicitarPermisos,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Seleccionar fotos",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRestaurarMuestra,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Ver fotos de muestra",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            Button(
                onClick = onRestaurarMuestra,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = RevelaIcons.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (usandoMuestra) "Restaurar fotografías" else "Cargar fotos de muestra",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Preview(name = "Inicio - Galería (Claro)", showSystemUi = true)
@Composable
private fun GaleriaScreenLightPreview() {
    GalleryTheme(darkTheme = false) {
        GaleriaScreen(
            fotos = GaleriaMuestra.fotosIniciales,
            estadoPermiso = EstadoPermisoGaleria.COMPLETO,
            onSeleccionarFoto = {}
        )
    }
}

@Preview(name = "Inicio - Acceso parcial Android 14", showSystemUi = true)
@Composable
private fun GaleriaScreenPartialAccessPreview() {
    GalleryTheme(darkTheme = false) {
        GaleriaScreen(
            fotos = GaleriaMuestra.fotosIniciales.take(6),
            estadoPermiso = EstadoPermisoGaleria.PARCIAL,
            onSeleccionarFoto = {}
        )
    }
}

@Preview(name = "Inicio - Galería (Oscuro)", showSystemUi = true)
@Composable
private fun GaleriaScreenDarkPreview() {
    GalleryTheme(darkTheme = true) {
        GaleriaScreen(
            fotos = GaleriaMuestra.fotosIniciales,
            estadoPermiso = EstadoPermisoGaleria.COMPLETO,
            onSeleccionarFoto = {}
        )
    }
}
