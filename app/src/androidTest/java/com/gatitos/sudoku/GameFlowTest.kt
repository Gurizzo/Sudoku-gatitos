package com.gatitos.sudoku

import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import android.content.pm.ActivityInfo
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp

/** Pruebas que se ejecutan en el celular, tocando la app de verdad. */
@RunWith(AndroidJUnit4::class)
class GameFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val vm: GameViewModel
        get() = ViewModelProvider(rule.activity)[GameViewModel::class.java]

    /** Con `-e orientacion horizontal` las pruebas corren con la pantalla acostada. */
    @Before
    fun elegirOrientacion() {
        if (InstrumentationRegistry.getArguments().getString("orientacion") != "horizontal") return
        rule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        rule.waitUntil(5_000) {
            rule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }
        rule.waitForIdle()
    }

    // ------------------------------------------------------------ ayudas

    private fun capture(name: String) {
        rule.waitForIdle()
        SystemClock.sleep(400)
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        val dir = File(rule.activity.getExternalFilesDir(null), "capturas").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun startGame(d: Difficulty) {
        rule.onNodeWithText("${d.emoji}  ${d.label}").performScrollTo().performClick()
        rule.waitUntil(20_000) { !vm.loading && vm.hasGame }
        rule.waitForIdle()
    }

    private fun tapCell(i: Int) = rule.onNodeWithTag("cell_$i").performClick()
    private fun tapCat(v: Int) = rule.onNodeWithTag("cat_$v").performClick()

    private fun firstEmpty(): Int = (0 until 81).first { vm.board[it] == 0 }

    /** Un gatito equivocado para la celda i que todavía se pueda elegir en la paleta. */
    private fun wrongCats(i: Int) = (1..9).filter { it != vm.solutionAt(i) && vm.placedCount(it) < 9 }

    // ------------------------------------------------------------ pruebas

    @Test
    fun menuMuestraLasCuatroDificultades() {
        capture("01_menu")
        Difficulty.entries.forEach { rule.onNodeWithText("${it.emoji}  ${it.label}").performScrollTo().assertIsDisplayed() }
        rule.onNodeWithText("Mostrar números en los gatitos", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Sonidos", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Vibrar al equivocarse", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("opcion_temas_por_fiestas").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("opcion_actualizacion").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun cadaDificultadGeneraUnTableroValidoYResoluble() {
        for (d in Difficulty.entries) {
            startGame(d)
            val puzzle = IntArray(81) { vm.board[it] }
            for (i in 0 until 81) {
                if (puzzle[i] != 0) {
                    assertTrue(vm.fixed[i])
                    assertEquals(vm.solutionAt(i), puzzle[i])
                }
            }
            assertEquals("${d.label}: solución única", 1, SudokuGenerator.countSolutions(puzzle.copyOf(), 2))
            if (d.logicOnly) assertTrue("${d.label}: sin adivinar", SudokuGenerator.solvableByLogic(puzzle))
            Log.i("GatitosTest", "${d.label}: ${puzzle.count { it == 0 }} casillas vacías")
            capture("02_tablero_${d.name.lowercase()}")
            rule.onNodeWithText("← Menú").performClick()
            rule.waitForIdle()
        }
    }

    @Test
    fun generarEsRapidoEnElCelular() {
        for (d in Difficulty.entries) {
            repeat(5) {
                val t0 = SystemClock.elapsedRealtime()
                SudokuGenerator.generate(d)
                val ms = SystemClock.elapsedRealtime() - t0
                Log.i("GatitosTest", "${d.label}: generado en $ms ms")
                assertTrue("${d.label} tardó $ms ms", ms < 3000)
            }
        }
    }

    @Test
    fun cadaPartidaEsDistinta() {
        val vistos = HashSet<String>()
        repeat(5) {
            startGame(Difficulty.MEDIO)
            vistos += (0 until 81).joinToString("") { vm.board[it].toString() }
            rule.onNodeWithText("← Menú").performClick()
            rule.waitForIdle()
        }
        assertEquals(5, vistos.size)
    }

    @Test
    fun gatitoCorrectoSeColocaSinCastigo() {
        startGame(Difficulty.FACIL)
        val i = firstEmpty()
        tapCell(i)
        tapCat(vm.solutionAt(i))
        rule.waitForIdle()
        assertEquals(vm.solutionAt(i), vm.board[i])
        assertFalse(vm.isWrong(i))
        assertEquals(0, vm.mistakes)
        assertEquals(0, vm.errorTick)
    }

    @Test
    fun gatitoEquivocadoVibraQuedaGrisYQuitaVida() {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            rule.activity.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION") rule.activity.getSystemService(Vibrator::class.java)
        }
        assertTrue("el celular debe tener vibrador", vibrator.hasVibrator())

        startGame(Difficulty.FACIL)
        val i = firstEmpty()
        val wrong = wrongCats(i).first()
        tapCell(i)
        tapCat(wrong)
        rule.waitForIdle()

        assertEquals("el gatito se queda en la casilla", wrong, vm.board[i])
        assertTrue("marcado como error (se dibuja gris)", vm.isWrong(i))
        assertEquals(1, vm.mistakes)
        assertEquals("dispara vibración + sacudida", 1, vm.errorTick)
        assertEquals("ronronea al perder una vida", CatSound.RONRONEO, vm.lastSound)
        capture("03_gatito_equivocado_gris")

        // Se puede corregir encima
        tapCat(vm.solutionAt(i))
        rule.waitForIdle()
        assertFalse(vm.isWrong(i))
        assertEquals(1, vm.mistakes)
    }

    @Test
    fun sonidoYVibracionSePuedenDesactivar() {
        assertTrue(vm.soundOn && vm.vibrationOn)
        rule.onNodeWithTag("opcion_sonido").performScrollTo().performClick()
        rule.onNodeWithTag("opcion_vibracion").performScrollTo().performClick()
        rule.waitForIdle()
        try {
            assertFalse(vm.soundOn)
            assertFalse(vm.vibrationOn)
            capture("07_opciones_desactivadas")
            startGame(Difficulty.FACIL)
            val i = firstEmpty()
            tapCell(i)
            tapCat(wrongCats(i).first())
            rule.waitForIdle()
            assertEquals(1, vm.mistakes)
            assertEquals("no suena nada", null, vm.lastSound)
        } finally {
            if (!vm.soundOn) vm.toggleSound()
            if (!vm.vibrationOn) vm.toggleVibration()
        }
    }

    @Test
    fun tresErroresMuestranDerrotaYSePuedeSeguir() {
        startGame(Difficulty.FACIL)
        val i = firstEmpty()
        tapCell(i)
        wrongCats(i).take(3).forEach { tapCat(it) }
        rule.waitForIdle()
        assertEquals(Status.LOST, vm.status)
        assertEquals("gruñe al perder", CatSound.GRUNIDO, vm.lastSound)
        rule.onNodeWithText("Ups… se acabaron las vidas").assertIsDisplayed()
        capture("04_sin_vidas")

        rule.onNodeWithText("Una vida más").performClick()
        rule.waitForIdle()
        assertEquals(Status.PLAYING, vm.status)
        assertEquals(MAX_MISTAKES - 1, vm.mistakes)
    }

    @Test
    fun notasDeshacerBorrarYPista() {
        startGame(Difficulty.MEDIO)
        val i = firstEmpty()
        tapCell(i)

        rule.onNodeWithText("Notas: no").performClick()
        tapCat(1); tapCat(2)
        rule.waitForIdle()
        assertEquals(setOf(1, 2), vm.notes[i])
        capture("05_notas")
        rule.onNodeWithText("Deshacer").performClick()
        rule.waitForIdle()
        assertEquals(setOf(1), vm.notes[i])
        rule.onNodeWithText("Notas: sí").performClick()

        val wrong = wrongCats(i).first()
        tapCat(wrong)
        rule.onNodeWithText("Borrar").performClick()
        rule.waitForIdle()
        assertEquals(0, vm.board[i])

        rule.onNodeWithText("Pista (3)").performClick()
        rule.waitForIdle()
        assertEquals(vm.solutionAt(i), vm.board[i])
        assertTrue(vm.fixed[i])
        assertEquals(2, vm.hintsLeft)
    }

    @Test
    fun completarElTableroMuestraVictoria() {
        startGame(Difficulty.FACIL)
        for (i in 0 until 81) {
            if (vm.board[i] != 0) continue
            tapCell(i)
            tapCat(vm.solutionAt(i))
        }
        rule.waitForIdle()
        assertEquals(Status.WON, vm.status)
        assertEquals("maúlla al ganar", CatSound.MAULLIDO, vm.lastSound)
        rule.onNodeWithText("¡Miau! ¡Lo lograste!").assertIsDisplayed()
        capture("06_victoria")

        rule.onNodeWithText("Otra partida").performClick()
        rule.waitUntil(20_000) { !vm.loading && vm.status == Status.PLAYING }
    }

    /** Nombre corto de la configuración de pantalla, para las capturas: "vertical_letra1.0". */
    private fun configuracion(): String {
        val c = rule.activity.resources.configuration
        val orientacion = if (c.orientation == Configuration.ORIENTATION_LANDSCAPE) "horizontal" else "vertical"
        return "${orientacion}_letra${c.fontScale}"
    }

    @Test
    fun recorrerLosSieteTemas() {
        // Los temas de fiesta ya no se eligen en la interfaz: se fuerzan por código
        val opciones = listOf(OpcionDeTema.CLASICO) + OpcionDeTema.entries.filter { it.fiesta != null }
        val numerosAntes = vm.showNumbers
        if (!numerosAntes) rule.onNodeWithTag("opcion_numeros").performScrollTo().performClick()
        try {
            for (opcion in opciones) {
                rule.runOnUiThread { vm.temaForzado = opcion }
                rule.waitForIdle()

                val esperado = Temas.resolver(opcion, vm.fechaDeHoy)
                assertEquals(esperado.nombre, vm.temaActivo.nombre)
                esperado.decoracion?.let { rule.onNodeWithTag("decoracion_${it.name}").assertExists() }
                Log.i("GatitosTest", "Tema ${opcion.etiqueta}: ${vm.temaActivo.nombre}, accesorio ${esperado.accesorio}")

                rule.onNodeWithText("Sudoku Gatitos").performScrollTo()
                capture("10_${opcion.ordinal}_${opcion.name.lowercase()}_menu")

                // Tablero con un gatito bien puesto, uno mal puesto y una celda seleccionada
                startGame(Difficulty.FACIL)
                val bien = firstEmpty()
                tapCell(bien); tapCat(vm.solutionAt(bien))
                val mal = firstEmpty()
                tapCell(mal); tapCat(wrongCats(mal).first())
                tapCell(firstEmpty())
                rule.waitForIdle()
                capture("11_${opcion.ordinal}_${opcion.name.lowercase()}_tablero")
                rule.onNodeWithText("← Menú").performClick()
                rule.waitForIdle()
            }
        } finally {
            rule.runOnUiThread { vm.temaForzado = null }
            if (vm.showNumbers != numerosAntes) vm.toggleNumbers()
        }
    }

    @Test
    fun interruptorDeTemasPorFiestas() {
        val antes = vm.temasPorFiestas
        try {
            if (!vm.temasPorFiestas) rule.onNodeWithTag("opcion_temas_por_fiestas").performScrollTo().performClick()
            rule.waitForIdle()
            val hoy = CalendarioDeFiestas.hoyEnMontevideo()
            assertEquals(Temas.resolver(OpcionDeTema.AUTOMATICO, hoy).nombre, vm.temaActivo.nombre)
            Log.i("GatitosTest", "Temas por fiestas encendido el $hoy: ${vm.temaActivo.nombre}")

            // Apagado = Clásico, y queda guardado
            rule.onNodeWithTag("opcion_temas_por_fiestas").performScrollTo().performClick()
            rule.waitForIdle()
            assertEquals(OpcionDeTema.CLASICO, vm.opcionDeTema)
            assertEquals(Temas.clasico.nombre, vm.temaActivo.nombre)
            rule.activityRule.scenario.recreate()
            rule.waitForIdle()
            assertEquals(OpcionDeTema.CLASICO, vm.opcionDeTema)
            assertEquals(OpcionDeTema.CLASICO, GameViewModel(rule.activity.application).opcionDeTema)
        } finally {
            if (vm.temasPorFiestas != antes) rule.runOnUiThread { vm.alternarTemasPorFiestas() }
        }
    }

    @Test
    fun unaFiestaFijaGuardadaPasaAAutomatico() {
        val prefs = rule.activity.getSharedPreferences("gatitos", Context.MODE_PRIVATE)
        val antes = prefs.getString("tema", null)
        try {
            // Así lo dejaba la 1.1.0 si se había elegido Halloween en el ajuste
            prefs.edit().putString("tema", "HALLOWEEN").commit()
            val nuevo = GameViewModel(rule.activity.application)
            assertEquals(OpcionDeTema.AUTOMATICO, nuevo.opcionDeTema)
            assertEquals("AUTOMATICO", prefs.getString("tema", null))
        } finally {
            prefs.edit().putString("tema", antes ?: "AUTOMATICO").commit()
        }
    }

    @Test
    fun avisoDeActualizacionConVersionInstaladaMasVieja() {
        val instrumentacion = InstrumentationRegistry.getInstrumentation()
        val versionReal = vm.versionInstalada
        // Intercepta el navegador: se comprueba que "Descargar" lo abre, sin abrirlo de verdad
        val navegador = instrumentacion.addMonitor(
            IntentFilter(Intent.ACTION_VIEW).apply { addCategory(Intent.CATEGORY_BROWSABLE); addDataScheme("https") }, null, true)
        val navegadorSinCategoria = instrumentacion.addMonitor(
            IntentFilter(Intent.ACTION_VIEW).apply { addDataScheme("https") }, null, true)
        try {
            rule.runOnUiThread {
                vm.reiniciarAvisoParaPruebas()
                vm.versionInstalada = "1.0.0"
                vm.buscarActualizacion(forzar = true)
            }
            // Consulta real a la API de GitHub: el último Release es más nuevo que 1.0.0
            rule.waitUntil(15_000) { vm.avisoDeVersion != null }
            val aviso = vm.avisoDeVersion!!
            Log.i("GatitosTest", "Aviso: ${aviso.etiqueta} -> ${aviso.pagina}")
            rule.onNodeWithText("Hay una versión nueva: ${aviso.etiqueta}", substring = true).assertIsDisplayed()
            capture("30_aviso_${configuracion()}")

            rule.onNodeWithTag("boton_descargar").performClick()
            rule.waitForIdle()
            assertEquals(1, navegador.hits + navegadorSinCategoria.hits)

            // "Ahora no": desaparece y no vuelve a avisar de esa misma versión
            rule.onNodeWithTag("boton_ahora_no").performClick()
            rule.waitForIdle()
            rule.onNodeWithTag("aviso_actualizacion").assertDoesNotExist()
            rule.runOnUiThread { vm.buscarActualizacion(forzar = true) }
            SystemClock.sleep(6_000)
            rule.waitForIdle()
            assertEquals(null, vm.avisoDeVersion)

            // Una vez por día: sin forzar, hoy ya no consulta
            rule.runOnUiThread { vm.reiniciarAvisoParaPruebas(); vm.buscarActualizacion(forzar = true) }
            rule.waitUntil(15_000) { vm.avisoDeVersion != null }
            rule.runOnUiThread { vm.reiniciarAvisoParaPruebas(borrarFecha = false); vm.buscarActualizacion() }
            SystemClock.sleep(6_000)
            assertEquals(null, vm.avisoDeVersion)
        } finally {
            instrumentacion.removeMonitor(navegador)
            instrumentacion.removeMonitor(navegadorSinCategoria)
            rule.runOnUiThread {
                vm.reiniciarAvisoParaPruebas()
                vm.versionInstalada = versionReal
            }
        }
    }

    @Test
    fun sinRedNoPasaNada() {
        val versionReal = vm.versionInstalada
        try {
            rule.runOnUiThread {
                vm.reiniciarAvisoParaPruebas()
                vm.versionInstalada = "0.0.1"
                vm.direccionDeConsulta = "https://127.0.0.1:1/releases/latest"
                vm.buscarActualizacion(forzar = true)
            }
            SystemClock.sleep(3_000)
            rule.waitForIdle()
            assertEquals(null, vm.avisoDeVersion)
            rule.onNodeWithTag("aviso_actualizacion").assertDoesNotExist()
            // La app sigue respondiendo
            startGame(Difficulty.FACIL)
            assertTrue(vm.hasGame)
        } finally {
            rule.runOnUiThread {
                vm.direccionDeConsulta = Actualizaciones.URL_ULTIMA_VERSION
                vm.versionInstalada = versionReal
                vm.reiniciarAvisoParaPruebas()
            }
        }
    }

    /**
     * Comprueba que en la partida nada se corte ni se superponga, en la orientación y el tamaño de letra
     * que tenga el dispositivo (se corre en vertical y horizontal, con letra normal y al máximo).
     */
    @Test
    fun partidaSinCortesNiSuperposiciones() {
        val numerosAntes = vm.showNumbers
        if (!numerosAntes) rule.onNodeWithTag("opcion_numeros").performScrollTo().performClick()
        try {
            capture("20_menu_${configuracion()}")
            startGame(Difficulty.MEDIO)
            val bien = firstEmpty()
            tapCell(bien); tapCat(vm.solutionAt(bien))
            val mal = firstEmpty()
            tapCell(mal); tapCat(wrongCats(mal).first())
            rule.waitForIdle()
            capture("21_partida_${configuracion()}")

            val pantalla = rule.onRoot().getBoundsInRoot()
            val barra = rule.onNodeWithText("← Menú").getBoundsInRoot()
            val primeraCelda = rule.onNodeWithTag("cell_0").getBoundsInRoot()
            val ultimaCelda = rule.onNodeWithTag("cell_80").getBoundsInRoot()
            val acciones = listOf("Deshacer", "Borrar", "Notas: no", "Pista (3)").map { rule.onNodeWithText(it).getBoundsInRoot() }
            val gatitos = (1..9).map { rule.onNodeWithTag("cat_$it").getBoundsInRoot() }
            val horizontal = rule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            Log.i("GatitosTest", "${configuracion()}: celda ${(primeraCelda.right - primeraCelda.left)}, gatito de la paleta ${(gatitos[0].right - gatitos[0].left)}")

            val todo = listOf(barra, primeraCelda, ultimaCelda) + acciones + gatitos
            todo.forEach {
                assertTrue("Se sale de la pantalla: $it", it.left >= pantalla.left && it.right <= pantalla.right &&
                    it.top >= pantalla.top && it.bottom <= pantalla.bottom)
            }
            if (horizontal) {
                assertTrue("Acciones sobre el tablero", acciones.all { it.left >= ultimaCelda.right })
            } else {
                assertTrue("Barra sobre el tablero", barra.bottom <= primeraCelda.top + 1.dp)
                assertTrue("Acciones sobre el tablero", acciones.all { it.top >= ultimaCelda.bottom })
            }
            assertTrue("Paleta sobre las acciones", gatitos.all { g -> acciones.all { a -> g.top >= a.bottom } })
            // Los botones de acción no se pisan entre sí
            acciones.zipWithNext().forEach { (a, b) -> assertTrue("Acciones superpuestas", a.right <= b.left) }
            // Vertical: el tablero va casi de borde a borde (en la 1.1.0 tenía 12 dp de margen a cada lado).
            // Horizontal: el tablero toma casi todo el alto.
            val anchoDelTablero = ultimaCelda.right - primeraCelda.left
            if (horizontal) assertTrue(anchoDelTablero >= (pantalla.bottom - pantalla.top) * 0.85f)
            else assertTrue(anchoDelTablero >= pantalla.right - pantalla.left - 6.dp)
        } finally {
            if (vm.showNumbers != numerosAntes) vm.toggleNumbers()
            rule.onNodeWithText("← Menú").performClick()
        }
    }
}
