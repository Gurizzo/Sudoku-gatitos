package com.gatitos.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TemasTest {

    private fun exigir(tema: TemaVisual, que: String, valor: Double, minimo: Double) =
        assertTrue("${tema.nombre}: $que tiene contraste %.2f (mínimo %.1f)".format(valor, minimo), valor >= minimo)

    @Test
    fun todosLosTextosSeLeenBienEnTodosLosTemas() {
        for (t in Temas.todos) {
            exigir(t, "texto sobre el fondo", Temas.contraste(t.sobreFondo, t.fondo), 4.5)
            exigir(t, "título sobre el fondo", Temas.contraste(t.titulo, t.fondo), 3.0)
            exigir(t, "texto de botones y tarjetas", Temas.contraste(t.sobreSuperficie, t.superficie), 4.5)
            exigir(t, "texto secundario (récords, contadores)", Temas.contraste(t.textoSecundario, t.superficie), 4.5)
            exigir(t, "texto del botón principal", Temas.contraste(t.sobrePrimario, t.primario), 4.5)
            exigir(t, "borde de los botones sobre el fondo", Temas.contraste(t.bordeBoton, t.fondo), 1.5)
        }
    }

    @Test
    fun losNumerosDelTableroSeLeenEnCadaColorDeCelda() {
        for (t in Temas.todos) {
            t.celdasDelTablero.forEachIndexed { i, celda ->
                exigir(t, "número fijo en celda $i", Temas.contraste(t.sobreSuperficie, celda), 4.5)
                exigir(t, "número colocado en celda $i", Temas.contraste(t.numeroColocado, celda), 4.5)
            }
        }
    }

    @Test
    fun automaticoSigueElCalendarioYLasOtrasOpcionesLoFuerzan() {
        val navidad = LocalDate.of(2026, 12, 11)
        val diaComun = LocalDate.of(2026, 5, 20)
        assertEquals("Navidad y Año Nuevo", Temas.resolver(OpcionDeTema.AUTOMATICO, navidad).nombre)
        assertEquals("Clásico", Temas.resolver(OpcionDeTema.AUTOMATICO, diaComun).nombre)
        assertEquals("Clásico", Temas.resolver(OpcionDeTema.CLASICO, navidad).nombre)
        assertEquals("Halloween", Temas.resolver(OpcionDeTema.HALLOWEEN, diaComun).nombre)
        OpcionDeTema.entries.filter { it.fiesta != null }.forEach {
            assertEquals(it.fiesta!!.nombre, Temas.resolver(it, diaComun).nombre)
        }
    }

    @Test
    fun hayUnTemaPorCadaFiestaMasElClasico() {
        assertEquals(7, Temas.todos.map { it.nombre }.toSet().size)
        assertEquals(8, OpcionDeTema.entries.size)
    }

    @Test
    fun elAjusteGuardadoSeMigraAAutomaticoOClasico() {
        assertEquals(OpcionDeTema.AUTOMATICO, Temas.opcionGuardada(null))
        assertEquals(OpcionDeTema.AUTOMATICO, Temas.opcionGuardada("AUTOMATICO"))
        assertEquals(OpcionDeTema.CLASICO, Temas.opcionGuardada("CLASICO"))
        // Fiestas fijas guardadas en la 1.1.0 pasan a Automático
        OpcionDeTema.entries.filter { it.fiesta != null }.forEach {
            assertEquals(OpcionDeTema.AUTOMATICO, Temas.opcionGuardada(it.name))
        }
        assertEquals(OpcionDeTema.AUTOMATICO, Temas.opcionGuardada("algo raro"))
    }
}
