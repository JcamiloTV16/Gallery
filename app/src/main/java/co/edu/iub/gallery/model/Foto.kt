package co.edu.iub.gallery.model

import android.net.Uri
import androidx.annotation.DrawableRes
import co.edu.iub.gallery.R

data class Foto(
    val id: String,
    @param:DrawableRes val imagenRes: Int? = null,
    val contentUri: Uri? = null,
    val esVideo: Boolean = false,
    val duracionMs: Long = 0L,
    val timestampMs: Long = 0L,
    val titulo: String,
    val fechaCorta: String,
    val fechaCompleta: String,
    val ubicacion: String,
    val nombreArchivo: String,
    val mimeType: String = "image/jpeg",
    val dimensiones: String,
    val tamano: String,
    val camara: String,
    val especificacionesExif: String,
    val descripcion: String
) {
    val duracionFormateada: String
        get() {
            val totalSegundos = (duracionMs / 1000L).coerceAtLeast(0L)
            val horas = totalSegundos / 3600L
            val minutos = (totalSegundos % 3600L) / 60L
            val segundos = totalSegundos % 60L
            return if (horas > 0L) {
                String.format("%d:%02d:%02d", horas, minutos, segundos)
            } else {
                String.format("%d:%02d", minutos, segundos)
            }
        }
}

object GaleriaMuestra {
    val fotosIniciales: List<Foto> = listOf(
        Foto(
            id = "foto_01",
            imagenRes = R.drawable.foto_01,
            titulo = "Patio con buganvillas",
            fechaCorta = "Hoy · 19:15",
            fechaCompleta = "2 de diciembre de 2026, 19:15",
            ubicacion = "Cartagena, CO",
            nombreArchivo = "IMG_20261202_1915.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "4.1 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/1.8 · 24 mm · ISO 100",
            descripcion = "Patio colonial de arcos de piedra decorado con buganvillas magenta y macetas de barro"
        ),
        Foto(
            id = "foto_02",
            imagenRes = R.drawable.foto_02,
            titulo = "Taller de cerámica",
            fechaCorta = "Hoy · 17:04",
            fechaCompleta = "2 de diciembre de 2026, 17:04",
            ubicacion = "San Miguel, MX",
            nombreArchivo = "IMG_20261202_1704.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "3.4 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/1.7 · 24 mm · ISO 160",
            descripcion = "Mesa de madera en un taller artesanal llena de vasijas y cuencos de cerámica"
        ),
        Foto(
            id = "foto_03",
            imagenRes = R.drawable.foto_03,
            titulo = "Brisa en la ventana",
            fechaCorta = "Hoy · 16:28",
            fechaCompleta = "2 de diciembre de 2026, 16:28",
            ubicacion = "Positano, IT",
            nombreArchivo = "IMG_20261202_1628.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "3.6 MB",
            camara = "Fujifilm X100VI",
            especificacionesExif = "40 MP · f/2.0 · 35 mm · ISO 125",
            descripcion = "Ventana abierta hacia la costa con cortina de lino movida por la brisa"
        ),
        Foto(
            id = "foto_04",
            imagenRes = R.drawable.foto_04,
            titulo = "Escultura en travertino",
            fechaCorta = "Ayer · 15:40",
            fechaCompleta = "1 de diciembre de 2026, 15:40",
            ubicacion = "Ciudad de México, MX",
            nombreArchivo = "IMG_20261201_1540.jpg",
            dimensiones = "3024 × 4032 px",
            tamano = "2.9 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/2.2 · 50 mm · ISO 80",
            descripcion = "Escultura orgánica minimalista iluminada por luz lateral sobre pedestal de piedra"
        ),
        Foto(
            id = "foto_05",
            imagenRes = R.drawable.foto_05,
            titulo = "Café de la mañana",
            fechaCorta = "Ayer · 09:12",
            fechaCompleta = "1 de diciembre de 2026, 09:12",
            ubicacion = "Bogotá, CO",
            nombreArchivo = "IMG_20261201_0912.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "3.2 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/1.8 · 24 mm · ISO 200",
            descripcion = "Taza de espresso y medialuna sobre mesa de piedra con luz matutina"
        ),
        Foto(
            id = "foto_06",
            imagenRes = R.drawable.foto_06,
            titulo = "Escalera en espiral",
            fechaCorta = "Ayer · 11:50",
            fechaCompleta = "1 de diciembre de 2026, 11:50",
            ubicacion = "Lisboa, PT",
            nombreArchivo = "IMG_20261201_1150.jpg",
            dimensiones = "3024 × 4032 px",
            tamano = "3.1 MB",
            camara = "Fujifilm X100VI",
            especificacionesExif = "40 MP · f/2.8 · 23 mm · ISO 160",
            descripcion = "Vista cenital de una escalera arquitectónica blanca en espiral"
        ),
        Foto(
            id = "foto_07",
            imagenRes = R.drawable.foto_07,
            titulo = "Olivo en barro",
            fechaCorta = "14 nov · 17:20",
            fechaCompleta = "14 de noviembre de 2026, 17:20",
            ubicacion = "Málaga, ES",
            nombreArchivo = "IMG_20261114_1720.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "3.5 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/1.8 · 24 mm · ISO 64",
            descripcion = "Ramas de olivo en vasija de barro apoyada sobre muro de piedra frente al pueblo"
        ),
        Foto(
            id = "foto_08",
            imagenRes = R.drawable.foto_08,
            titulo = "Terraza al atardecer",
            fechaCorta = "Hoy · 18:42",
            fechaCompleta = "2 de diciembre de 2026, 18:42",
            ubicacion = "Oaxaca, MX",
            nombreArchivo = "IMG_20261202_1842.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "3.8 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/1.8 · 24 mm · ISO 100",
            descripcion = "Terraza de barro con macetas de cactáceas y vistas a las montañas de Oaxaca al atardecer"
        ),
        Foto(
            id = "foto_09",
            imagenRes = R.drawable.foto_09,
            titulo = "Dunas doradas",
            fechaCorta = "12 nov · 18:05",
            fechaCompleta = "12 de noviembre de 2026, 18:05",
            ubicacion = "La Guajira, CO",
            nombreArchivo = "IMG_20261112_1805.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "2.7 MB",
            camara = "Fujifilm X100VI",
            especificacionesExif = "40 MP · f/4.0 · 35 mm · ISO 125",
            descripcion = "Dunas de arena dorada moldeadas por el viento bajo luz cálida del atardecer"
        ),
        Foto(
            id = "foto_10",
            imagenRes = R.drawable.foto_10,
            titulo = "Hojas de monstera",
            fechaCorta = "10 nov · 13:18",
            fechaCompleta = "10 de noviembre de 2026, 13:18",
            ubicacion = "Medellín, CO",
            nombreArchivo = "IMG_20261110_1318.jpg",
            dimensiones = "3024 × 4032 px",
            tamano = "3.9 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/1.8 · 24 mm · ISO 100",
            descripcion = "Follaje verde de monstera y helechos contra una pared texturizada de tono ocre"
        ),
        Foto(
            id = "foto_11",
            imagenRes = R.drawable.foto_11,
            titulo = "Acantilados del Atlántico",
            fechaCorta = "8 nov · 18:30",
            fechaCompleta = "8 de noviembre de 2026, 18:30",
            ubicacion = "Algarve, PT",
            nombreArchivo = "IMG_20261108_1830.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "4.3 MB",
            camara = "Fujifilm X100VI",
            especificacionesExif = "40 MP · f/5.6 · 23 mm · ISO 200",
            descripcion = "Olas rompiendo contra acantilados dorados durante la puesta de sol"
        ),
        Foto(
            id = "foto_12",
            imagenRes = R.drawable.foto_12,
            titulo = "Lectura junto a la ventana",
            fechaCorta = "5 nov · 16:10",
            fechaCompleta = "5 de noviembre de 2026, 16:10",
            ubicacion = "Barichara, CO",
            nombreArchivo = "IMG_20261105_1610.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "3.3 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/1.8 · 24 mm · ISO 125",
            descripcion = "Libro abierto y gafas sobre repisa de madera iluminados por luz filtrada de jardín"
        ),
        Foto(
            id = "foto_13",
            imagenRes = R.drawable.foto_13,
            titulo = "Mercado de flores",
            fechaCorta = "2 nov · 10:22",
            fechaCompleta = "2 de noviembre de 2026, 10:22",
            ubicacion = "Provenza, FR",
            nombreArchivo = "IMG_20261102_1022.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "4.6 MB",
            camara = "Fujifilm X100VI",
            especificacionesExif = "40 MP · f/2.8 · 35 mm · ISO 125",
            descripcion = "Puesto callejero repleto de canastas de flores frescas y frutas de temporada"
        ),
        Foto(
            id = "foto_14",
            imagenRes = R.drawable.foto_14,
            titulo = "Lluvia en el café",
            fechaCorta = "29 oct · 19:45",
            fechaCompleta = "29 de octubre de 2026, 19:45",
            ubicacion = "París, FR",
            nombreArchivo = "IMG_20261029_1945.jpg",
            dimensiones = "3024 × 4032 px",
            tamano = "3.7 MB",
            camara = "Fujifilm X100VI",
            especificacionesExif = "40 MP · f/2.0 · 35 mm · ISO 800",
            descripcion = "Calle lluviosa vista a través del ventanal empañado de un café cálidamente iluminado"
        ),
        Foto(
            id = "foto_15",
            imagenRes = R.drawable.foto_15,
            titulo = "Sendero entre pinos",
            fechaCorta = "24 oct · 07:35",
            fechaCompleta = "24 de octubre de 2026, 07:35",
            ubicacion = "Boyacá, CO",
            nombreArchivo = "IMG_20261024_0735.jpg",
            dimensiones = "4032 × 3024 px",
            tamano = "4.0 MB",
            camara = "Pixel 9 Pro",
            especificacionesExif = "12 MP · f/2.0 · 24 mm · ISO 64",
            descripcion = "Rayos de sol atravesando la niebla matutina en un sendero de bosque de pinos"
        )
    )
}
