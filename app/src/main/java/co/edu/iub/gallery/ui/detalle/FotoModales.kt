package co.edu.iub.gallery.ui.detalle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.edu.iub.gallery.model.Foto
import co.edu.iub.gallery.model.GaleriaMuestra
import co.edu.iub.gallery.ui.components.FotoImagen
import co.edu.iub.gallery.ui.components.RevelaIcons
import co.edu.iub.gallery.ui.theme.DarkErrorContainer
import co.edu.iub.gallery.ui.theme.DarkOnErrorContainer
import co.edu.iub.gallery.ui.theme.DarkOnSurface
import co.edu.iub.gallery.ui.theme.DarkOutlineVariant
import co.edu.iub.gallery.ui.theme.DarkSurfaceContainer
import co.edu.iub.gallery.ui.theme.DarkSurfaceContainerHigh
import co.edu.iub.gallery.ui.theme.DarkSurfaceContainerLow
import co.edu.iub.gallery.ui.theme.DarkTertiary
import co.edu.iub.gallery.ui.theme.DarkroomPillBorder
import co.edu.iub.gallery.ui.theme.DarkroomTextPrimary
import co.edu.iub.gallery.ui.theme.DarkroomTextSecondary
import co.edu.iub.gallery.ui.theme.GalleryTheme
import co.edu.iub.gallery.ui.theme.LightError
import co.edu.iub.gallery.ui.theme.MonoSmTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoFotoBottomSheet(
    foto: Foto,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = DarkSurfaceContainerLow,
        contentColor = DarkroomTextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(DarkOutlineVariant)
            )
        }
    ) {
        InfoFotoSheetContent(foto = foto, onDismiss = onDismiss)
    }
}

@Composable
internal fun InfoFotoSheetContent(
    foto: Foto,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = foto.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    color = DarkroomTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (foto.esVideo) "Información del video" else "Información de la fotografía",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkroomTextSecondary
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = RevelaIcons.Close,
                    contentDescription = "Cerrar",
                    tint = DarkroomTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tabular EXIF summary badge
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = DarkSurfaceContainerHigh,
            border = BorderStroke(1.dp, DarkroomPillBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(DarkTertiary)
                )
                Text(
                    text = foto.especificacionesExif,
                    style = MonoSmTextStyle,
                    color = DarkroomTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Metadata card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceContainer,
            border = BorderStroke(1.dp, DarkroomPillBorder)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                DetalleMetadatoFila(
                    icono = RevelaIcons.Calendar,
                    etiqueta = "Fecha y hora",
                    valorPrincipal = foto.fechaCompleta,
                    valorSecundario = null
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.75.dp,
                    color = DarkroomPillBorder
                )
                DetalleMetadatoFila(
                    icono = RevelaIcons.LocationPin,
                    etiqueta = "Ubicación",
                    valorPrincipal = foto.ubicacion,
                    valorSecundario = null
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.75.dp,
                    color = DarkroomPillBorder
                )
                DetalleMetadatoFila(
                    icono = RevelaIcons.PhotoFile,
                    etiqueta = "Archivo",
                    valorPrincipal = foto.nombreArchivo,
                    valorSecundario = "${foto.dimensiones} · ${foto.tamano} · ${foto.mimeType}",
                    usarMonoespaciada = true
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.75.dp,
                    color = DarkroomPillBorder
                )
                DetalleMetadatoFila(
                    icono = RevelaIcons.Camera,
                    etiqueta = "Dispositivo",
                    valorPrincipal = foto.camara,
                    valorSecundario = foto.especificacionesExif
                )
            }
        }
    }
}

@Composable
private fun DetalleMetadatoFila(
    icono: ImageVector,
    etiqueta: String,
    valorPrincipal: String,
    valorSecundario: String?,
    usarMonoespaciada: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = DarkSurfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = DarkroomTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = DarkroomTextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valorPrincipal,
                style = if (usarMonoespaciada) MonoSmTextStyle else MaterialTheme.typography.bodyMedium,
                color = DarkroomTextPrimary
            )
            if (valorSecundario != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = valorSecundario,
                    style = MonoSmTextStyle,
                    color = DarkroomTextSecondary
                )
            }
        }
    }
}

@Composable
fun ConfirmarEliminarDialog(
    foto: Foto,
    onDismiss: () -> Unit,
    onConfirmarEliminar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = DarkSurfaceContainer,
        titleContentColor = DarkOnSurface,
        textContentColor = DarkroomTextSecondary,
        tonalElevation = 0.dp,
        icon = {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = DarkErrorContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = RevelaIcons.DeleteOutlined,
                        contentDescription = null,
                        tint = DarkOnErrorContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = if (foto.esVideo) "¿Eliminar este video?" else "¿Eliminar esta fotografía?",
                style = MaterialTheme.typography.headlineSmall,
                color = DarkroomTextPrimary,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (foto.esVideo) {
                        "Se quitará de tu galería. Confirma si deseas borrar este video."
                    } else {
                        "Se quitará de tu galería. Confirma si deseas borrarla."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkroomTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Preview chip of the exact photo being deleted
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceContainerHigh,
                    border = BorderStroke(1.dp, DarkroomPillBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FotoImagen(
                            foto = foto,
                            contentScale = ContentScale.Crop,
                            esMiniatura = true,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = foto.titulo,
                                style = MaterialTheme.typography.labelLarge,
                                color = DarkroomTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${foto.fechaCorta} · ${foto.ubicacion}",
                                style = MonoSmTextStyle,
                                color = DarkroomTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Cancelar",
                    style = MaterialTheme.typography.labelLarge,
                    color = DarkroomTextPrimary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmarEliminar,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LightError,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Eliminar",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    )
}

@Preview(name = "Modal Información", showBackground = true, backgroundColor = 0xFF1C1C19)
@Composable
private fun InfoSheetPreview() {
    GalleryTheme(darkTheme = true) {
        InfoFotoSheetContent(
            foto = GaleriaMuestra.fotosIniciales[7],
            onDismiss = {}
        )
    }
}

@Preview(name = "Confirmación Eliminar", showBackground = true, backgroundColor = 0xFF131411)
@Composable
private fun ConfirmarEliminarPreview() {
    GalleryTheme(darkTheme = true) {
        ConfirmarEliminarDialog(
            foto = GaleriaMuestra.fotosIniciales[7],
            onDismiss = {},
            onConfirmarEliminar = {}
        )
    }
}
