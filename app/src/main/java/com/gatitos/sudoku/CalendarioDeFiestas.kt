package com.gatitos.sudoku

import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneId

/** Fiestas que cambian el aspecto de la app. Fuera de ellas se usa el tema clásico. */
enum class Fiesta(val nombre: String) {
    NAVIDAD("Navidad y Año Nuevo"),
    HALLOWEEN("Halloween"),
    CARNAVAL("Carnaval"),
    TURISMO("Turismo y Pascuas"),
    DIA_DEL_GATO("Día del Gato"),
    NOSTALGIA("Noche de la Nostalgia"),
}

/**
 * Decide qué fiesta corresponde a cada día. Todos los rangos incluyen los dos extremos.
 *
 * - Navidad y Año Nuevo: 1/12 al 6/1 (cruza el cambio de año).
 * - Halloween: 24/10 al 1/11.
 * - Carnaval: las dos semanas anteriores al martes de Carnaval y ese martes
 *   (del martes − 14 días al martes). El martes de Carnaval cae 47 días antes del domingo de Pascua.
 * - Turismo y Pascuas: la Semana de Turismo, del lunes al domingo de Pascua.
 * - Día del Gato: 7/8 al 9/8.
 * - Noche de la Nostalgia: 23/8 al 25/8.
 */
object CalendarioDeFiestas {

    val zonaMontevideo: ZoneId = ZoneId.of("America/Montevideo")

    fun hoyEnMontevideo(): LocalDate = LocalDate.now(zonaMontevideo)

    fun fiestaDelDia(fecha: LocalDate): Fiesta? {
        val diaDelAnio = MonthDay.from(fecha)
        if (diaDelAnio >= MonthDay.of(12, 1) || diaDelAnio <= MonthDay.of(1, 6)) return Fiesta.NAVIDAD
        if (entre(diaDelAnio, MonthDay.of(10, 24), MonthDay.of(11, 1))) return Fiesta.HALLOWEEN
        if (entre(diaDelAnio, MonthDay.of(8, 7), MonthDay.of(8, 9))) return Fiesta.DIA_DEL_GATO
        if (entre(diaDelAnio, MonthDay.of(8, 23), MonthDay.of(8, 25))) return Fiesta.NOSTALGIA

        val pascua = domingoDePascua(fecha.year)
        val martesDeCarnaval = martesDeCarnaval(fecha.year)
        if (!fecha.isBefore(martesDeCarnaval.minusDays(14)) && !fecha.isAfter(martesDeCarnaval)) return Fiesta.CARNAVAL
        if (!fecha.isBefore(pascua.minusDays(6)) && !fecha.isAfter(pascua)) return Fiesta.TURISMO
        return null
    }

    fun martesDeCarnaval(anio: Int): LocalDate = domingoDePascua(anio).minusDays(47)

    /** Domingo de Pascua (calendario gregoriano), con el algoritmo anónimo de Meeus/Jones/Butcher. */
    fun domingoDePascua(anio: Int): LocalDate {
        val a = anio % 19
        val b = anio / 100
        val c = anio % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val mes = (h + l - 7 * m + 114) / 31
        val dia = (h + l - 7 * m + 114) % 31 + 1
        return LocalDate.of(anio, mes, dia)
    }

    private fun entre(dia: MonthDay, desde: MonthDay, hasta: MonthDay) = dia >= desde && dia <= hasta
}
