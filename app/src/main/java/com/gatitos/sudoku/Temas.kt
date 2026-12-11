package com.gatitos.sudoku

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.time.LocalDate

/** Lo que llevan puesto los gatitos en cada fiesta. Se dibuja en Canvas sobre la cara (ver CatFace.kt). */
enum class Accesorio { GORRO_NAVIDENO, SOMBRERO_DE_BRUJA, ANTIFAZ, OREJAS_DE_CONEJO, CORONA }

/** Dibujos del fondo de pantalla, detrás del contenido (ver FondoDecorado.kt). */
enum class Decoracion { NIEVE, MURCIELAGOS, CONFETI, HUEVOS_DE_PASCUA, BOLA_DE_DISCO }

/**
 * Colores y adornos de un tema. Los nombres "sobreX" son el color del texto que va encima de X.
 * Las pruebas de TemasTest comprueban el contraste de cada combinación que se usa en pantalla.
 */
data class TemaVisual(
    val nombre: String,
    val oscuro: Boolean,
    val fondo: Color,
    val sobreFondo: Color,
    val titulo: Color,
    val superficie: Color,
    val sobreSuperficie: Color,
    val textoSecundario: Color,
    val bordeBoton: Color,
    val primario: Color,
    val sobrePrimario: Color,
    val acento: Color,
    val lineaGruesa: Color,
    val lineaFina: Color,
    val celdaSeleccionada: Color,
    val celdaRelacionada: Color,
    val celdaMismoGatito: Color,
    val celdaError: Color,
    val numeroColocado: Color,
    val accesorio: Accesorio? = null,
    val decoracion: Decoracion? = null,
    val gatitosDelTitulo: List<Int> = listOf(3, 1, 5),
) {
    val celdasDelTablero get() = listOf(superficie, celdaSeleccionada, celdaRelacionada, celdaMismoGatito, celdaError)

    fun esquemaDeColores(): ColorScheme = lightColorScheme(
        primary = primario,
        onPrimary = sobrePrimario,
        secondary = acento,
        background = fondo,
        onBackground = sobreFondo,
        surface = superficie,
        onSurface = sobreSuperficie,
        surfaceContainerHigh = superficie,
        outline = bordeBoton,
    )
}

val LocalTema = staticCompositionLocalOf { Temas.clasico }

/** Lo que se elige en el ajuste "Tema" del menú. */
enum class OpcionDeTema(val etiqueta: String, val fiesta: Fiesta?) {
    AUTOMATICO("Automático", null),
    CLASICO("Clásico", null),
    NAVIDAD("Navidad y Año Nuevo", Fiesta.NAVIDAD),
    HALLOWEEN("Halloween", Fiesta.HALLOWEEN),
    CARNAVAL("Carnaval", Fiesta.CARNAVAL),
    TURISMO("Turismo y Pascuas", Fiesta.TURISMO),
    DIA_DEL_GATO("Día del Gato", Fiesta.DIA_DEL_GATO),
    NOSTALGIA("Noche de la Nostalgia", Fiesta.NOSTALGIA),
}

object Temas {

    /** El tema de siempre (antes estaba fijo en MainActivity). */
    val clasico = TemaVisual(
        nombre = "Clásico",
        oscuro = false,
        fondo = Color(0xFFFFF6EE),
        sobreFondo = Color(0xFF5A4A42),
        titulo = Color(0xFFC2185B),
        superficie = Color.White,
        sobreSuperficie = Color(0xFF5A4A42),
        textoSecundario = Color(0xFF8D6E63),
        bordeBoton = Color(0xFF79747E),
        primario = Color(0xFFC2185B),
        sobrePrimario = Color.White,
        acento = Color(0xFFF48FB1),
        lineaGruesa = Color(0xFF8D6E63),
        lineaFina = Color(0xFFD7CCC8),
        celdaSeleccionada = Color(0xFFF8BBD0),
        celdaRelacionada = Color(0xFFFFF0F5),
        celdaMismoGatito = Color(0xFFFCE4EC),
        celdaError = Color(0xFFECE7E4),
        // Antes C2185B: sobre la celda seleccionada daba 3.6 de contraste (mínimo 4.5)
        numeroColocado = Color(0xFF9C1048),
    )

    private val navidad = TemaVisual(
        nombre = "Navidad y Año Nuevo",
        oscuro = true,
        fondo = Color(0xFF14532D),
        sobreFondo = Color.White,
        titulo = Color(0xFFFFE08A),
        superficie = Color.White,
        sobreSuperficie = Color(0xFF1B3A2A),
        textoSecundario = Color(0xFF2E6B47),
        bordeBoton = Color(0xFFC8E6C9),
        primario = Color(0xFFC62828),
        sobrePrimario = Color.White,
        acento = Color(0xFFE53935),
        lineaGruesa = Color(0xFF14532D),
        lineaFina = Color(0xFFC8E6C9),
        celdaSeleccionada = Color(0xFFFFCDD2),
        celdaRelacionada = Color(0xFFF1F8E9),
        celdaMismoGatito = Color(0xFFFFEBEE),
        celdaError = Color(0xFFE8E8E8),
        numeroColocado = Color(0xFFA51C1C),
        accesorio = Accesorio.GORRO_NAVIDENO,
        decoracion = Decoracion.NIEVE,
        gatitosDelTitulo = listOf(1, 4, 8),
    )

    private val halloween = TemaVisual(
        nombre = "Halloween",
        oscuro = false,
        fondo = Color(0xFFFFE8CC),
        sobreFondo = Color(0xFF3B1A5A),
        titulo = Color(0xFF5B2A86),
        superficie = Color(0xFFFFFBF5),
        sobreSuperficie = Color(0xFF2E1446),
        textoSecundario = Color(0xFF6A3D9A),
        bordeBoton = Color(0xFF8E5CC0),
        primario = Color(0xFF5B2A86),
        sobrePrimario = Color.White,
        acento = Color(0xFFFF8F00),
        lineaGruesa = Color(0xFF5B2A86),
        lineaFina = Color(0xFFE6D6F2),
        celdaSeleccionada = Color(0xFFFFD8A8),
        celdaRelacionada = Color(0xFFF8F0FF),
        celdaMismoGatito = Color(0xFFFFE9CF),
        celdaError = Color(0xFFE9E4EE),
        numeroColocado = Color(0xFF8A3A00),
        accesorio = Accesorio.SOMBRERO_DE_BRUJA,
        decoracion = Decoracion.MURCIELAGOS,
        gatitosDelTitulo = listOf(3, 3, 3),
    )

    private val carnaval = TemaVisual(
        nombre = "Carnaval",
        oscuro = false,
        fondo = Color(0xFFFFF4FA),
        sobreFondo = Color(0xFF3D2459),
        titulo = Color(0xFF7B1FA2),
        superficie = Color.White,
        sobreSuperficie = Color(0xFF3D2459),
        textoSecundario = Color(0xFF6A1B9A),
        bordeBoton = Color(0xFFBA68C8),
        primario = Color(0xFF6A1B9A),
        sobrePrimario = Color.White,
        acento = Color(0xFFFFB300),
        lineaGruesa = Color(0xFF6A1B9A),
        lineaFina = Color(0xFFE6D8EE),
        celdaSeleccionada = Color(0xFFE6C7EE),
        celdaRelacionada = Color(0xFFFAF3FF),
        celdaMismoGatito = Color(0xFFF3E5F5),
        celdaError = Color(0xFFECE7EC),
        numeroColocado = Color(0xFF6A1B9A),
        accesorio = Accesorio.ANTIFAZ,
        decoracion = Decoracion.CONFETI,
    )

    private val turismo = TemaVisual(
        nombre = "Turismo y Pascuas",
        oscuro = false,
        fondo = Color(0xFFF4FBEF),
        sobreFondo = Color(0xFF3E4A2E),
        titulo = Color(0xFF6D4C9F),
        superficie = Color.White,
        sobreSuperficie = Color(0xFF3E4A2E),
        textoSecundario = Color(0xFF5B6E3E),
        bordeBoton = Color(0xFFA5B88A),
        primario = Color(0xFF6D4C9F),
        sobrePrimario = Color.White,
        acento = Color(0xFFF9C74F),
        lineaGruesa = Color(0xFF7C9A5B),
        lineaFina = Color(0xFFDDE8D0),
        celdaSeleccionada = Color(0xFFE3D7F5),
        celdaRelacionada = Color(0xFFF7F2FC),
        celdaMismoGatito = Color(0xFFEEE6F8),
        celdaError = Color(0xFFEAEAEA),
        numeroColocado = Color(0xFF5B3A8C),
        accesorio = Accesorio.OREJAS_DE_CONEJO,
        decoracion = Decoracion.HUEVOS_DE_PASCUA,
        gatitosDelTitulo = listOf(4, 8, 6),
    )

    private val diaDelGato = TemaVisual(
        nombre = "Día del Gato",
        oscuro = false,
        fondo = Color(0xFFFFF8E1),
        sobreFondo = Color(0xFF4E342E),
        titulo = Color(0xFF9A5B00),
        superficie = Color.White,
        sobreSuperficie = Color(0xFF4E342E),
        textoSecundario = Color(0xFF7A4A00),
        bordeBoton = Color(0xFFD7A64A),
        primario = Color(0xFF8D5A00),
        sobrePrimario = Color.White,
        acento = Color(0xFFFFC107),
        lineaGruesa = Color(0xFFB26A00),
        lineaFina = Color(0xFFF0E2BD),
        celdaSeleccionada = Color(0xFFFFE0A3),
        celdaRelacionada = Color(0xFFFFF6DD),
        celdaMismoGatito = Color(0xFFFFEFC4),
        celdaError = Color(0xFFECE7DF),
        numeroColocado = Color(0xFF7A4A00),
        accesorio = Accesorio.CORONA,
        decoracion = Decoracion.CONFETI,
    )

    private val nostalgia = TemaVisual(
        nombre = "Noche de la Nostalgia",
        oscuro = true,
        fondo = Color(0xFF1A1033),
        sobreFondo = Color.White,
        titulo = Color(0xFFFF6FE0),
        superficie = Color.White,
        sobreSuperficie = Color(0xFF1A1033),
        textoSecundario = Color(0xFF5E35B1),
        bordeBoton = Color(0xFF00E5FF),
        primario = Color(0xFF00E5FF),
        sobrePrimario = Color(0xFF1A1033),
        acento = Color(0xFFFF4FD8),
        lineaGruesa = Color(0xFF7C4DFF),
        lineaFina = Color(0xFFE0D7FF),
        celdaSeleccionada = Color(0xFFFFC6F2),
        celdaRelacionada = Color(0xFFF5F0FF),
        celdaMismoGatito = Color(0xFFFFE3FA),
        celdaError = Color(0xFFECE8F0),
        numeroColocado = Color(0xFF8E0072),
        decoracion = Decoracion.BOLA_DE_DISCO,
        gatitosDelTitulo = listOf(8, 1, 4),
    )

    fun deFiesta(fiesta: Fiesta): TemaVisual = when (fiesta) {
        Fiesta.NAVIDAD -> navidad
        Fiesta.HALLOWEEN -> halloween
        Fiesta.CARNAVAL -> carnaval
        Fiesta.TURISMO -> turismo
        Fiesta.DIA_DEL_GATO -> diaDelGato
        Fiesta.NOSTALGIA -> nostalgia
    }

    val todos: List<TemaVisual> get() = listOf(clasico) + Fiesta.entries.map(::deFiesta)

    /** El tema que corresponde a lo elegido en el ajuste, el día [fecha] (en Montevideo). */
    /**
     * El ajuste guardado se reduce a "Temas por fiestas" encendido (Automático) o apagado (Clásico).
     * Si alguien tenía guardada una fiesta fija de la versión 1.1.0, pasa a Automático.
     */
    fun opcionGuardada(valor: String?): OpcionDeTema =
        if (valor == OpcionDeTema.CLASICO.name) OpcionDeTema.CLASICO else OpcionDeTema.AUTOMATICO

    fun resolver(opcion: OpcionDeTema, fecha: LocalDate): TemaVisual = when (opcion) {
        OpcionDeTema.AUTOMATICO -> CalendarioDeFiestas.fiestaDelDia(fecha)?.let(::deFiesta) ?: clasico
        OpcionDeTema.CLASICO -> clasico
        else -> deFiesta(opcion.fiesta!!)
    }

    /** Relación de contraste WCAG 2.1 entre dos colores opacos (1 a 21). */
    fun contraste(a: Color, b: Color): Double {
        val la = a.luminance() + 0.05
        val lb = b.luminance() + 0.05
        return (maxOf(la, lb) / minOf(la, lb)).toDouble()
    }
}
