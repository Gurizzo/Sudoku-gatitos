package com.gatitos.sudoku

import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/** Versión nueva publicada en GitHub: su etiqueta (por ejemplo "v1.3.0") y la página del Release. */
data class AvisoDeVersion(val etiqueta: String, val pagina: String)

/**
 * Aviso de actualización: la app solo consulta el último Release público de GitHub para saber
 * si hay una versión más nueva. No manda datos del usuario ni usa librerías de terceros.
 */
object Actualizaciones {
    const val URL_ULTIMA_VERSION = "https://api.github.com/repos/Gurizzo/Sudoku-gatitos/releases/latest"
    const val PAGINA_DE_RELEASES = "https://github.com/Gurizzo/Sudoku-gatitos/releases/latest"
    /** Solo se abren páginas de Releases de este repo; cualquier otro enlace se cambia por [PAGINA_DE_RELEASES]. */
    const val PREFIJO_PERMITIDO = "https://github.com/Gurizzo/Sudoku-gatitos/releases/"
    /** La respuesta real pesa unos pocos KB: algo más grande se descarta sin leerlo entero. */
    const val TAMANIO_MAXIMO_BYTES = 64 * 1024
    /** Largo máximo de la etiqueta que se muestra en el aviso. */
    const val LARGO_MAXIMO_ETIQUETA = 32
    private const val ESPERA_MAXIMA_MS = 5_000

    /**
     * Compara dos versiones de forma semántica ("1.10.0" > "1.9.0"). Acepta una "v" adelante e ignora
     * sufijos como "-beta". Devuelve un número negativo, cero o positivo, como `compareTo`.
     */
    fun compararVersiones(a: String, b: String): Int {
        val partesA = partes(a)
        val partesB = partes(b)
        for (k in 0 until maxOf(partesA.size, partesB.size)) {
            val diferencia = partesA.getOrElse(k) { 0 }.compareTo(partesB.getOrElse(k) { 0 })
            if (diferencia != 0) return diferencia
        }
        return 0
    }

    private fun partes(version: String): List<Int> =
        version.trim().removePrefix("v").removePrefix("V").substringBefore('-').substringBefore('+')
            .split('.').map { it.toIntOrNull() ?: 0 }

    /** Como mucho una consulta por día (según la fecha de Montevideo). */
    fun tocaConsultar(hoy: LocalDate, ultimaConsulta: LocalDate?): Boolean = ultimaConsulta != hoy

    /** Se avisa si la versión publicada es más nueva y el usuario no tocó "Ahora no" para esa misma versión. */
    fun hayQueAvisar(publicada: String, instalada: String, descartada: String?): Boolean =
        compararVersiones(publicada, instalada) > 0 &&
            (descartada == null || compararVersiones(publicada, descartada) != 0)

    /**
     * Saca `tag_name` y `html_url` de la respuesta de la API de GitHub. Null si no hay etiqueta.
     * La etiqueta se acota a [LARGO_MAXIMO_ETIQUETA] caracteres y la página tiene que ser un Release de este repo.
     */
    fun leerRespuesta(json: String): AvisoDeVersion? {
        val etiqueta = campo(json, "tag_name")?.trim()?.take(LARGO_MAXIMO_ETIQUETA)?.takeIf { it.isNotEmpty() }
            ?: return null
        val pagina = campo(json, "html_url")?.takeIf { esPaginaPermitida(it) } ?: PAGINA_DE_RELEASES
        return AvisoDeVersion(etiqueta, pagina)
    }

    fun esPaginaPermitida(direccion: String): Boolean =
        direccion.startsWith(PREFIJO_PERMITIDO) && direccion.none { it.isWhitespace() }

    /**
     * Lee el texto como mucho hasta [maximoBytes]. Si la respuesta es más grande devuelve null
     * sin guardarla entera en memoria.
     */
    fun leerAcotado(entrada: InputStream, maximoBytes: Int = TAMANIO_MAXIMO_BYTES): String? {
        val bufer = ByteArray(maximoBytes + 1)
        var leidos = 0
        while (leidos <= maximoBytes) {
            val n = entrada.read(bufer, leidos, bufer.size - leidos)
            if (n < 0) break
            leidos += n
        }
        return if (leidos > maximoBytes) null else String(bufer, 0, leidos, Charsets.UTF_8)
    }

    private fun campo(json: String, nombre: String): String? =
        Regex("\"$nombre\"\\s*:\\s*\"([^\"]+)\"").find(json)?.groupValues?.get(1)

    /**
     * Consulta la última versión publicada. Bloquea: llamarla fuera del hilo principal.
     * Ante cualquier problema (sin internet, tiempo agotado, respuesta rara) devuelve null y no pasa nada.
     */
    fun consultarUltimaVersion(direccion: String = URL_ULTIMA_VERSION): AvisoDeVersion? = try {
        val conexion = URL(direccion).openConnection() as HttpURLConnection
        try {
            conexion.connectTimeout = ESPERA_MAXIMA_MS
            conexion.readTimeout = ESPERA_MAXIMA_MS
            conexion.setRequestProperty("Accept", "application/vnd.github+json")
            conexion.setRequestProperty("User-Agent", "SudokuGatitos")
            if (conexion.responseCode == HttpURLConnection.HTTP_OK) {
                conexion.inputStream.use { leerAcotado(it) }?.let { leerRespuesta(it) }
            } else null
        } finally {
            conexion.disconnect()
        }
    } catch (e: Throwable) {
        // Incluye OutOfMemoryError y cualquier rareza de la red: el aviso es opcional, nunca rompe la app
        null
    }
}
