package com.gatitos.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ActualizacionesTest {

    private fun mayor(a: String, b: String) = Actualizaciones.compararVersiones(a, b) > 0

    @Test
    fun comparaVersionesDeFormaSemantica() {
        assertTrue(mayor("1.10.0", "1.9.0"))
        assertTrue(mayor("v1.2.0", "1.1.0"))
        assertTrue(mayor("2.0.0", "1.99.99"))
        assertTrue(mayor("1.2.1", "1.2"))
        assertTrue(mayor("1.0.10", "1.0.9"))
        assertFalse(mayor("1.9.0", "1.10.0"))
        assertEquals(0, Actualizaciones.compararVersiones("v1.2.0", "1.2.0"))
        assertEquals(0, Actualizaciones.compararVersiones("1.2", "1.2.0"))
        assertEquals(0, Actualizaciones.compararVersiones("1.2.0-beta", "1.2.0"))
    }

    @Test
    fun consultaComoMuchoUnaVezPorDia() {
        val hoy = LocalDate.of(2026, 12, 11)
        assertTrue(Actualizaciones.tocaConsultar(hoy, null))
        assertFalse(Actualizaciones.tocaConsultar(hoy, hoy))
        assertTrue(Actualizaciones.tocaConsultar(hoy, hoy.minusDays(1)))
        assertTrue(Actualizaciones.tocaConsultar(LocalDate.of(2027, 1, 1), LocalDate.of(2026, 12, 31)))
        // Si alguien atrasó la fecha del teléfono, también se puede volver a consultar
        assertTrue(Actualizaciones.tocaConsultar(hoy, hoy.plusDays(3)))
    }

    @Test
    fun avisaSoloDeVersionesMasNuevasQueNoSeDescartaron() {
        assertTrue(Actualizaciones.hayQueAvisar("v1.3.0", "1.2.0", null))
        assertFalse(Actualizaciones.hayQueAvisar("v1.2.0", "1.2.0", null))
        assertFalse(Actualizaciones.hayQueAvisar("v1.1.0", "1.2.0", null))
        // "Ahora no" para la 1.3.0: no se vuelve a avisar de esa versión…
        assertFalse(Actualizaciones.hayQueAvisar("v1.3.0", "1.2.0", "v1.3.0"))
        // …pero sí de la siguiente
        assertTrue(Actualizaciones.hayQueAvisar("v1.4.0", "1.2.0", "v1.3.0"))
    }

    @Test
    fun leeLaRespuestaDeGitHub() {
        val json = """{"url":"https://api.github.com/x","html_url":"https://github.com/Gurizzo/Sudoku-gatitos/releases/tag/v1.3.0",
            "id":1,"tag_name": "v1.3.0","name":"Sudoku Gatitos 1.3.0"}"""
        val aviso = Actualizaciones.leerRespuesta(json)!!
        assertEquals("v1.3.0", aviso.etiqueta)
        assertEquals("https://github.com/Gurizzo/Sudoku-gatitos/releases/tag/v1.3.0", aviso.pagina)
        assertNull(Actualizaciones.leerRespuesta("""{"message":"Not Found"}"""))
        assertNull(Actualizaciones.leerRespuesta("no es json"))
        // Un enlace que no es de GitHub no se abre: se usa la página de Releases
        assertEquals(Actualizaciones.PAGINA_DE_RELEASES,
            Actualizaciones.leerRespuesta("""{"tag_name":"v2.0.0","html_url":"https://otro.sitio/x"}""")!!.pagina)
    }

    @Test
    fun unaUrlAjenaNoSeAbre() {
        fun pagina(url: String) =
            Actualizaciones.leerRespuesta("""{"tag_name":"v2.0.0","html_url":"$url"}""")!!.pagina
        val propia = "https://github.com/Gurizzo/Sudoku-gatitos/releases/tag/v2.0.0"
        assertEquals(propia, pagina(propia))
        // Otro repo de GitHub, otro sitio, http o un dominio parecido: siempre la página de Releases propia
        listOf(
            "https://github.com/OtroUsuario/Sudoku-gatitos/releases/tag/v2.0.0",
            "https://github.com/Gurizzo/OtroRepo/releases/tag/v2.0.0",
            "https://github.com.malicioso.com/Gurizzo/Sudoku-gatitos/releases/",
            "http://github.com/Gurizzo/Sudoku-gatitos/releases/tag/v2.0.0",
            "https://otro.sitio/x",
            "javascript:alert(1)",
        ).forEach { assertEquals(it, Actualizaciones.PAGINA_DE_RELEASES, pagina(it)) }
    }

    @Test
    fun unaRespuestaEnormeSeDescarta() {
        val limite = Actualizaciones.TAMANIO_MAXIMO_BYTES
        val normal = """{"tag_name":"v1.3.0"}"""
        assertEquals(normal, Actualizaciones.leerAcotado(normal.byteInputStream()))
        // Justo en el límite se lee; un byte más, se descarta
        assertEquals(limite, Actualizaciones.leerAcotado(ByteArray(limite) { 'a'.code.toByte() }.inputStream())!!.length)
        assertNull(Actualizaciones.leerAcotado(ByteArray(limite + 1) { 'a'.code.toByte() }.inputStream()))
        // Una respuesta "infinita" no se lee entera: corta apenas pasa el límite
        var entregados = 0L
        val infinita = object : java.io.InputStream() {
            override fun read(): Int { entregados++; return 'a'.code }
        }
        assertNull(Actualizaciones.leerAcotado(infinita))
        assertTrue(entregados <= limite + 1)
        // Una etiqueta larguísima se acota antes de mostrarla
        val larga = "v1." + "9".repeat(10_000)
        val aviso = Actualizaciones.leerRespuesta("""{"tag_name":"$larga"}""")!!
        assertEquals(Actualizaciones.LARGO_MAXIMO_ETIQUETA, aviso.etiqueta.length)
        assertNull(Actualizaciones.leerRespuesta("""{"tag_name":"   "}"""))
    }

    @Test
    fun sinConexionDevuelveNullSinColgarse() {
        val inicio = System.currentTimeMillis()
        assertNull(Actualizaciones.consultarUltimaVersion("http://127.0.0.1:1/"))
        assertNull(Actualizaciones.consultarUltimaVersion("no es una url"))
        assertTrue(System.currentTimeMillis() - inicio < 12_000)
    }
}
