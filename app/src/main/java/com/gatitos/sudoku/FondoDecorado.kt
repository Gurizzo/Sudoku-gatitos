package com.gatitos.sudoku

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Dibujos de fiesta detrás de todo el contenido. Son estáticos a propósito: una animación infinita
 * no deja que las pruebas de Compose esperen a que la pantalla "quede quieta".
 * Las posiciones salen de una semilla fija, así la pantalla se ve igual cada vez.
 *
 * Para no pasar por detrás de textos (que no tienen fondo propio), los dibujos chicos van solo en las
 * franjas de los costados, y la luna y la bola de disco se corren durante la partida al hueco libre
 * entre el tablero y los botones ([enPartida]).
 */
@Composable
fun FondoDecorado(decoracion: Decoracion?, modifier: Modifier = Modifier, enPartida: Boolean = false) {
    if (decoracion == null) return
    val puntos = remember(decoracion) {
        val azar = Random(decoracion.ordinal + 11)
        List(70) { Triple(azar.nextFloat(), azar.nextFloat(), azar.nextFloat()) }
    }
    Canvas(modifier.testTag("decoracion_${decoracion.name}")) {
        when (decoracion) {
            Decoracion.NIEVE -> dibujarNieve(puntos)
            Decoracion.CONFETI -> dibujarConfeti(puntos)
            Decoracion.MURCIELAGOS -> dibujarMurcielagos(puntos, enPartida)
            Decoracion.HUEVOS_DE_PASCUA -> dibujarHuevos()
            Decoracion.BOLA_DE_DISCO -> dibujarBolaDeDisco(puntos, enPartida)
        }
    }
}

/** Lleva una x entre 0 y 1 a las franjas de los costados: de 0 a 0.06 y de 0.90 a 1. */
private fun enLosCostados(x: Float) = if (x < 0.5f) x * 0.12f else 0.90f + (x - 0.5f) * 0.20f

/** Dónde va lo grande (luna, bola de disco): arriba a la derecha en el menú, en el hueco libre en la partida. */
private fun DrawScope.lugarDestacado(enPartida: Boolean) =
    if (enPartida) Offset(size.width * 0.80f, size.height * 0.70f) else Offset(size.width * 0.88f, 64 * density)

private fun DrawScope.dibujarNieve(puntos: List<Triple<Float, Float, Float>>) {
    for ((x, y, t) in puntos) {
        val radio = (2f + t * 4f) * density
        drawCircle(Color.White, radio, Offset(enLosCostados(x) * size.width, y * size.height), alpha = 0.55f + t * 0.4f)
    }
}

private val coloresConfeti = listOf(
    Color(0xFFE53935), Color(0xFFFFB300), Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFFFF4081),
)

private fun DrawScope.dibujarConfeti(puntos: List<Triple<Float, Float, Float>>) {
    puntos.forEachIndexed { i, (x, y, t) ->
        val centro = Offset(enLosCostados(x) * size.width, y * size.height)
        rotate(t * 360f, centro) {
            drawRect(
                coloresConfeti[i % coloresConfeti.size],
                Offset(centro.x - 4 * density, centro.y - 2 * density),
                Size(8 * density, 4 * density),
                alpha = 0.8f,
            )
        }
    }
}

private fun DrawScope.dibujarMurcielagos(puntos: List<Triple<Float, Float, Float>>, enPartida: Boolean) {
    // Luna y algunos murciélagos
    drawCircle(Color(0xFFFFE0A3), 34 * density, lugarDestacado(enPartida), alpha = 0.9f)
    for ((x, y, t) in puntos.take(9)) {
        val c = Offset(enLosCostados(x) * size.width, y * size.height)
        val e = (7f + t * 5f) * density
        val murcielago = Path().apply {
            moveTo(c.x, c.y)
            quadraticTo(c.x - e * 0.5f, c.y - e * 0.6f, c.x - e * 1.6f, c.y - e * 0.3f)
            quadraticTo(c.x - e * 1.1f, c.y + e * 0.05f, c.x - e * 1.0f, c.y + e * 0.35f)
            quadraticTo(c.x - e * 0.5f, c.y + e * 0.05f, c.x, c.y + e * 0.4f)
            quadraticTo(c.x + e * 0.5f, c.y + e * 0.05f, c.x + e * 1.0f, c.y + e * 0.35f)
            quadraticTo(c.x + e * 1.1f, c.y + e * 0.05f, c.x + e * 1.6f, c.y - e * 0.3f)
            quadraticTo(c.x + e * 0.5f, c.y - e * 0.6f, c.x, c.y)
            close()
        }
        drawPath(murcielago, Color(0xFF5B2A86), alpha = 0.55f)
    }
}

private fun DrawScope.dibujarHuevos() {
    // En los costados, a distintas alturas
    val huevos = listOf(
        Triple(0.03f, 0.22f, Color(0xFFF8BBD0)), Triple(0.97f, 0.34f, Color(0xFFB3E5FC)),
        Triple(0.03f, 0.50f, Color(0xFFFFF59D)), Triple(0.97f, 0.62f, Color(0xFFC5E1A5)),
        Triple(0.03f, 0.78f, Color(0xFFD1C4E9)), Triple(0.97f, 0.90f, Color(0xFFFFCCBC)),
    )
    for ((x, y, color) in huevos) {
        val ancho = 22 * density
        val alto = 29 * density
        val arriba = Offset(x * size.width - ancho / 2, y * size.height - alto)
        drawOval(color, arriba, Size(ancho, alto))
        // Rayita en zigzag
        val zigzag = Path().apply {
            val yz = arriba.y + alto * 0.5f
            moveTo(arriba.x + ancho * 0.06f, yz)
            for (k in 1..6) lineTo(arriba.x + ancho * (0.06f + k * 0.147f), yz + (if (k % 2 == 1) -3 else 3) * density)
        }
        drawPath(zigzag, Color.White, style = Stroke(2f * density, cap = StrokeCap.Round))
    }
}

private fun DrawScope.dibujarBolaDeDisco(puntos: List<Triple<Float, Float, Float>>, enPartida: Boolean) {
    val centro = lugarDestacado(enPartida)
    val radio = 30 * density
    // Rayos de luz y destellos
    val colores = listOf(Color(0xFFFF4FD8), Color(0xFF00E5FF), Color(0xFFFFEB3B), Color(0xFF7C4DFF))
    for (k in 0 until 12) {
        val ang = Math.toRadians(k * 30.0 + 10)
        val fin = Offset(centro.x + cos(ang).toFloat() * size.width, centro.y + sin(ang).toFloat() * size.width)
        drawLine(colores[k % colores.size], centro, fin, 3 * density, alpha = 0.14f)
    }
    for ((x, y, t) in puntos.take(24)) {
        val p = Offset(enLosCostados(x) * size.width, y * size.height)
        val r = (3f + t * 4f) * density
        val color = colores[(t * 4).toInt().coerceAtMost(3)]
        drawLine(color, Offset(p.x - r, p.y), Offset(p.x + r, p.y), 1.5f * density, alpha = 0.8f)
        drawLine(color, Offset(p.x, p.y - r), Offset(p.x, p.y + r), 1.5f * density, alpha = 0.8f)
    }
    // Hilo y bola con espejitos (en la partida cuelga desde arriba de la bola, sin cruzar el tablero)
    val inicioDelHilo = if (enPartida) centro.y - radio * 1.8f else 0f
    drawLine(Color(0xFFBDBDBD), Offset(centro.x, inicioDelHilo), Offset(centro.x, centro.y - radio), 2 * density)
    drawCircle(Color(0xFF9E9E9E), radio, centro)
    val lado = radio / 4
    var fy = centro.y - radio
    var fila = 0
    while (fy < centro.y + radio) {
        var fx = centro.x - radio
        var col = 0
        while (fx < centro.x + radio) {
            val medio = Offset(fx + lado / 2, fy + lado / 2)
            if ((medio - centro).getDistance() < radio - lado * 0.3f) {
                val claro = (fila + col) % 3 == 0
                drawRect(
                    if (claro) Color(0xFFF5F5F5) else Color(0xFFCFD8DC),
                    Offset(fx + 1, fy + 1), Size(lado - 2, lado - 2),
                )
            }
            fx += lado
            col++
        }
        fy += lado
        fila++
    }
    drawCircle(Color.White, radio * 0.18f, Offset(centro.x - radio * 0.4f, centro.y - radio * 0.4f), alpha = 0.9f)
}
