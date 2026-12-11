package com.gatitos.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CalendarioDeFiestasTest {

    private fun fiesta(anio: Int, mes: Int, dia: Int) = CalendarioDeFiestas.fiestaDelDia(LocalDate.of(anio, mes, dia))

    /** Comprueba el día anterior, el primero, el último y el siguiente de un rango. */
    private fun bordes(fiesta: Fiesta, desde: LocalDate, hasta: LocalDate) {
        assertEquals("$fiesta empieza $desde", fiesta, CalendarioDeFiestas.fiestaDelDia(desde))
        assertEquals("$fiesta termina $hasta", fiesta, CalendarioDeFiestas.fiestaDelDia(hasta))
        assertNull("día antes de $fiesta", CalendarioDeFiestas.fiestaDelDia(desde.minusDays(1)))
        assertNull("día después de $fiesta", CalendarioDeFiestas.fiestaDelDia(hasta.plusDays(1)))
    }

    @Test
    fun pascuaDeAniosConocidos() {
        val conocidas = mapOf(
            2000 to LocalDate.of(2000, 4, 23),
            2008 to LocalDate.of(2008, 3, 23),
            2011 to LocalDate.of(2011, 4, 24),
            2019 to LocalDate.of(2019, 4, 21),
            2024 to LocalDate.of(2024, 3, 31),
            2025 to LocalDate.of(2025, 4, 20),
            2026 to LocalDate.of(2026, 4, 5),
            2027 to LocalDate.of(2027, 3, 28),
            2028 to LocalDate.of(2028, 4, 16),
            2038 to LocalDate.of(2038, 4, 25),
        )
        conocidas.forEach { (anio, pascua) -> assertEquals("Pascua $anio", pascua, CalendarioDeFiestas.domingoDePascua(anio)) }
    }

    @Test
    fun martesDeCarnavalDeAniosConocidos() {
        assertEquals(LocalDate.of(2024, 2, 13), CalendarioDeFiestas.martesDeCarnaval(2024))
        assertEquals(LocalDate.of(2025, 3, 4), CalendarioDeFiestas.martesDeCarnaval(2025))
        assertEquals(LocalDate.of(2026, 2, 17), CalendarioDeFiestas.martesDeCarnaval(2026))
        assertEquals(LocalDate.of(2027, 2, 9), CalendarioDeFiestas.martesDeCarnaval(2027))
    }

    @Test
    fun navidadCruzaElCambioDeAnio() {
        assertNull(fiesta(2026, 11, 30))
        assertEquals(Fiesta.NAVIDAD, fiesta(2026, 12, 1))
        assertEquals(Fiesta.NAVIDAD, fiesta(2026, 12, 24))
        assertEquals(Fiesta.NAVIDAD, fiesta(2026, 12, 31))
        assertEquals(Fiesta.NAVIDAD, fiesta(2027, 1, 1))
        assertEquals(Fiesta.NAVIDAD, fiesta(2027, 1, 6))
        assertNull(fiesta(2027, 1, 7))
    }

    @Test
    fun halloween() = bordes(Fiesta.HALLOWEEN, LocalDate.of(2026, 10, 24), LocalDate.of(2026, 11, 1))

    @Test
    fun diaDelGato() = bordes(Fiesta.DIA_DEL_GATO, LocalDate.of(2026, 8, 7), LocalDate.of(2026, 8, 9))

    @Test
    fun nocheDeLaNostalgia() = bordes(Fiesta.NOSTALGIA, LocalDate.of(2026, 8, 23), LocalDate.of(2026, 8, 25))

    @Test
    fun carnavalLasDosSemanasAntesDelMartesIncluido() {
        // 2026: martes de Carnaval 17/2 → del 3/2 al 17/2
        bordes(Fiesta.CARNAVAL, LocalDate.of(2026, 2, 3), LocalDate.of(2026, 2, 17))
        // 2025: martes de Carnaval 4/3 → del 18/2 al 4/3
        bordes(Fiesta.CARNAVAL, LocalDate.of(2025, 2, 18), LocalDate.of(2025, 3, 4))
        // 2024 (bisiesto): martes 13/2 → del 30/1 al 13/2
        bordes(Fiesta.CARNAVAL, LocalDate.of(2024, 1, 30), LocalDate.of(2024, 2, 13))
    }

    @Test
    fun semanaDeTurismoDelLunesAlDomingoDePascua() {
        bordes(Fiesta.TURISMO, LocalDate.of(2026, 3, 30), LocalDate.of(2026, 4, 5))
        bordes(Fiesta.TURISMO, LocalDate.of(2025, 4, 14), LocalDate.of(2025, 4, 20))
        bordes(Fiesta.TURISMO, LocalDate.of(2024, 3, 25), LocalDate.of(2024, 3, 31))
        bordes(Fiesta.TURISMO, LocalDate.of(2027, 3, 22), LocalDate.of(2027, 3, 28))
    }

    @Test
    fun fueraDeFiestasNoHayTema() {
        listOf(
            LocalDate.of(2026, 1, 15), LocalDate.of(2026, 5, 1), LocalDate.of(2026, 7, 18),
            LocalDate.of(2026, 8, 15), LocalDate.of(2026, 9, 10), LocalDate.of(2026, 11, 15),
        ).forEach { assertNull("$it", CalendarioDeFiestas.fiestaDelDia(it)) }
    }

    @Test
    fun cadaDiaDeVariosAniosTieneComoMuchoUnaFiestaYLosRangosNoSeSolapan() {
        // Recorre 2020–2040 y cuenta los días de cada fiesta: si dos rangos se pisaran, alguna cuenta no cerraría.
        for (anio in 2020..2040) {
            var fecha = LocalDate.of(anio, 1, 1)
            val dias = mutableMapOf<Fiesta, Int>()
            while (fecha.year == anio) {
                CalendarioDeFiestas.fiestaDelDia(fecha)?.let { dias[it] = (dias[it] ?: 0) + 1 }
                fecha = fecha.plusDays(1)
            }
            assertEquals("Navidad $anio", 31 + 6, dias[Fiesta.NAVIDAD])
            assertEquals("Halloween $anio", 9, dias[Fiesta.HALLOWEEN])
            assertEquals("Carnaval $anio", 15, dias[Fiesta.CARNAVAL])
            assertEquals("Turismo $anio", 7, dias[Fiesta.TURISMO])
            assertEquals("Día del Gato $anio", 3, dias[Fiesta.DIA_DEL_GATO])
            assertEquals("Nostalgia $anio", 3, dias[Fiesta.NOSTALGIA])
        }
    }
}
