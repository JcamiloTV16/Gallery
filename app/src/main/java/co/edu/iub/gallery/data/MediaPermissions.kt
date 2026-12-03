package co.edu.iub.gallery.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Estados de acceso a fotografías según las directrices oficiales de Android 14 (API 34+):
 * https://developer.android.com/about/versions/14/changes/partial-photo-video-access?hl=es-419
 */
enum class EstadoPermisoGaleria {
    /** El usuario concedió acceso a todas las fotografías del dispositivo. */
    COMPLETO,

    /** Android 14+: el usuario seleccionó acceso parcial solo a ciertas fotos/videos. */
    PARCIAL,

    /** Aún no se ha concedido acceso a la biblioteca multimedia. */
    DENEGADO
}

object MediaPermissions {

    /**
     * Devuelve el conjunto de permisos que deben solicitarse en tiempo de ejecución
     * de acuerdo con la versión de Android del dispositivo.
     */
    fun obtenerPermisosSolicitables(): Array<String> = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        )

        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO
        )

        else -> arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
    }

    /**
     * Evalúa el estado actual de los permisos sin cachearlo, tal como recomienda Android 14,
     * ya que el usuario puede cambiar el acceso desde los ajustes del sistema en cualquier momento.
     */
    fun verificarEstadoPermiso(context: Context): EstadoPermisoGaleria {
        val tieneImagenes = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED

        val tieneVideos = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_VIDEO
            ) == PackageManager.PERMISSION_GRANTED

        val tieneSeleccionParcial = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            ) == PackageManager.PERMISSION_GRANTED

        val tieneAlmacenamientoLegacy = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED

        return when {
            tieneImagenes || tieneVideos || tieneAlmacenamientoLegacy -> EstadoPermisoGaleria.COMPLETO
            tieneSeleccionParcial -> EstadoPermisoGaleria.PARCIAL
            else -> EstadoPermisoGaleria.DENEGADO
        }
    }

    fun abrirAjustesDeAplicacion(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
