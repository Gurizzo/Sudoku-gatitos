package com.gatitos.sudoku

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

// Accesorios de fiesta dibujados sobre la cara del gatito. Todas las medidas son fracciones del
// lado [s] del dibujo, igual que en CatFace.kt (la cabeza ocupa de y = 0.24 a y = 0.94).

/** Lo que va detrás de la cabeza: orejas de conejo. */
fun DrawScope.dibujarAccesorioDetras(accesorio: Accesorio?, s: Float, a: Float) {
    if (accesorio != Accesorio.OREJAS_DE_CONEJO) return
    for ((x, angulo) in listOf(0.40f to -14f, 0.60f to 14f)) {
        rotate(angulo, pivot = Offset(s * x, s * 0.30f)) {
            val arriba = Offset(s * (x - 0.075f), s * 0.0f)
            drawOval(Color(0xFFFAFAFA), arriba, Size(s * 0.15f, s * 0.36f), alpha = a)
            drawOval(Color(0xFF9E9E9E), arriba, Size(s * 0.15f, s * 0.36f), alpha = a, style = Stroke(s * 0.02f))
            drawOval(Color(0xFFF8BBD0), Offset(s * (x - 0.035f), s * 0.05f), Size(s * 0.07f, s * 0.24f), alpha = a)
        }
    }
}

/** Lo que va sobre la cara pero debajo de los ojos: antifaz de Carnaval. */
fun DrawScope.dibujarAccesorioEnLaCara(accesorio: Accesorio?, s: Float, a: Float) {
    if (accesorio != Accesorio.ANTIFAZ) return
    val antifaz = Path().apply {
        moveTo(s * 0.13f, s * 0.50f)
        cubicTo(s * 0.30f, s * 0.40f, s * 0.70f, s * 0.40f, s * 0.87f, s * 0.50f)
        lineTo(s * 0.83f, s * 0.63f)
        cubicTo(s * 0.68f, s * 0.69f, s * 0.58f, s * 0.63f, s * 0.50f, s * 0.61f)
        cubicTo(s * 0.42f, s * 0.63f, s * 0.32f, s * 0.69f, s * 0.17f, s * 0.63f)
        close()
    }
    drawPath(antifaz, Color(0xFF7B1FA2), alpha = a)
    drawPath(antifaz, Color(0xFFFFC107), alpha = a, style = Stroke(s * 0.025f))
    // Plumita al costado
    drawOval(Color(0xFF26C6DA), Offset(s * 0.80f, s * 0.30f), Size(s * 0.08f, s * 0.22f), alpha = a)
}

/** Lo que va encima de todo: gorro navideño, sombrero de bruja o corona. */
fun DrawScope.dibujarAccesorioEncima(accesorio: Accesorio?, s: Float, a: Float) {
    when (accesorio) {
        Accesorio.GORRO_NAVIDENO -> {
            val gorro = Path().apply {
                moveTo(s * 0.20f, s * 0.32f)
                quadraticTo(s * 0.40f, s * 0.00f, s * 0.82f, s * 0.07f)
                quadraticTo(s * 0.70f, s * 0.18f, s * 0.80f, s * 0.32f)
                close()
            }
            drawPath(gorro, Color(0xFFD32F2F), alpha = a)
            drawRoundRect(
                Color(0xFFFAFAFA), Offset(s * 0.14f, s * 0.25f), Size(s * 0.72f, s * 0.11f),
                CornerRadius(s * 0.055f), alpha = a,
            )
            drawCircle(Color(0xFFFAFAFA), s * 0.075f, Offset(s * 0.83f, s * 0.08f), alpha = a)
        }
        Accesorio.SOMBRERO_DE_BRUJA -> {
            val cono = Path().apply {
                moveTo(s * 0.30f, s * 0.29f)
                lineTo(s * 0.70f, s * 0.29f)
                lineTo(s * 0.56f, s * 0.00f)
                close()
            }
            drawOval(Color(0xFF3B1F5C), Offset(s * 0.06f, s * 0.23f), Size(s * 0.88f, s * 0.11f), alpha = a)
            drawPath(cono, Color(0xFF3B1F5C), alpha = a)
            val cinta = Path().apply {
                moveTo(s * 0.318f, s * 0.27f)
                lineTo(s * 0.690f, s * 0.27f)
                lineTo(s * 0.666f, s * 0.21f)
                lineTo(s * 0.346f, s * 0.21f)
                close()
            }
            drawPath(cinta, Color(0xFFFF8F00), alpha = a)
        }
        Accesorio.CORONA -> {
            val corona = Path().apply {
                moveTo(s * 0.28f, s * 0.31f)
                lineTo(s * 0.28f, s * 0.14f)
                lineTo(s * 0.39f, s * 0.23f)
                lineTo(s * 0.50f, s * 0.07f)
                lineTo(s * 0.61f, s * 0.23f)
                lineTo(s * 0.72f, s * 0.14f)
                lineTo(s * 0.72f, s * 0.31f)
                close()
            }
            drawPath(corona, Color(0xFFFFC107), alpha = a)
            drawPath(corona, Color(0xFFB28704), alpha = a, style = Stroke(s * 0.02f))
            drawCircle(Color(0xFFE53935), s * 0.032f, Offset(s * 0.50f, s * 0.255f), alpha = a)
            drawCircle(Color(0xFF1E88E5), s * 0.022f, Offset(s * 0.37f, s * 0.27f), alpha = a)
            drawCircle(Color(0xFF43A047), s * 0.022f, Offset(s * 0.63f, s * 0.27f), alpha = a)
        }
        else -> Unit
    }
}
