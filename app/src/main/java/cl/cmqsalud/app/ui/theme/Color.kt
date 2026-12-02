package cl.cmqsalud.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Paleta de CMQ Salud: verdes azulados del logo (salud, confianza) + un acento ámbar para alertas.
val Teal900 = Color(0xFF0E3B43) // fondo del logo
val Teal600 = Color(0xFF1A7F8E) // color principal
val Mint200 = Color(0xFFB7E4DA) // detalle del logo
val Amber700 = Color(0xFF9A6700)

/** Degradado de marca: encabezados del login y del menú. */
val BrandGradient = Brush.linearGradient(listOf(Teal900, Teal600))

// Colores semánticos de estado (fondo / texto), claro y oscuro.
val ExitoFondo = Color(0xFFD8F3DC); val ExitoTexto = Color(0xFF1B5E20)
val AvisoFondo = Color(0xFFFFEFC2); val AvisoTexto = Color(0xFF7A5200)
val ErrorFondo = Color(0xFFFFDAD6); val ErrorTexto = Color(0xFF93000A)
val ExitoFondoOscuro = Color(0xFF1F4D2B); val ExitoTextoOscuro = Color(0xFFA8E6B5)
val AvisoFondoOscuro = Color(0xFF4D3B00); val AvisoTextoOscuro = Color(0xFFFFDF8E)
val ErrorFondoOscuro = Color(0xFF5C1A15); val ErrorTextoOscuro = Color(0xFFFFB4AB)
