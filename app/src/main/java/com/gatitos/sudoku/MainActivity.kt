package com.gatitos.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

private fun vibrate(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }
    vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 60, 50, 90), -1))
}

// Los colores que antes estaban fijos acá ahora son el tema clásico (Temas.kt).

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: GameViewModel = viewModel()

            // Al volver a la app se revisa la fecha, por si empezó o terminó una fiesta
            val ciclo by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
            LaunchedEffect(ciclo) {
                if (ciclo == Lifecycle.State.RESUMED) {
                    vm.actualizarFecha()
                    vm.buscarActualizacion()
                }
            }

            val tema = vm.temaActivo
            LaunchedEffect(tema.oscuro) {
                val transparente = android.graphics.Color.TRANSPARENT
                val estilo = if (tema.oscuro) SystemBarStyle.dark(transparente)
                else SystemBarStyle.light(transparente, transparente)
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }

            CompositionLocalProvider(LocalTema provides tema) {
                MaterialTheme(colorScheme = tema.esquemaDeColores()) {
                    Surface(Modifier.fillMaxSize(), color = tema.fondo) {
                        FondoDecorado(tema.decoracion, Modifier.fillMaxSize(), enPartida = vm.screen == Screen.GAME)
                        Box(Modifier.safeDrawingPadding()) {
                            when (vm.screen) {
                                Screen.MENU -> MenuScreen(vm)
                                Screen.GAME -> GameScreen(vm)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Menú

@Composable
fun MenuScreen(vm: GameViewModel) {
    val tema = LocalTema.current
    // Centrado si entra, con desplazamiento vertical si la pantalla es baja
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth().heightIn(min = maxHeight).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            vm.avisoDeVersion?.let { aviso ->
                AvisoDeActualizacion(aviso, onDescartar = vm::descartarAviso)
                Spacer(Modifier.height(16.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                tema.gatitosDelTitulo.forEach { CatFace(it, Modifier.size(84.dp)) }
            }
            Spacer(Modifier.height(12.dp))
            Text("Sudoku Gatitos", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = tema.titulo)
            Text("Sin anuncios, solo michis 🐾", color = tema.sobreFondo)
            if (tema.nombre != Temas.clasico.nombre) {
                Text(
                    "Tema: ${tema.nombre}", color = tema.sobreFondo, fontSize = 13.sp,
                    modifier = Modifier.testTag("nombre_tema"),
                )
            }
            Spacer(Modifier.height(28.dp))

            if (vm.hasGame && vm.status == Status.PLAYING) {
                Button(
                    onClick = vm::continueGame,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = RoundedCornerShape(18.dp),
                ) { Text("Continuar (${vm.difficulty.label})", fontSize = 18.sp) }
                Spacer(Modifier.height(18.dp))
            }

            Text("Elige la dificultad", fontWeight = FontWeight.SemiBold, color = tema.sobreFondo)
            Spacer(Modifier.height(8.dp))
            Difficulty.entries.forEach { d ->
                val best = vm.bestTime(d)
                OutlinedButton(
                    onClick = { vm.newGame(d) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).heightIn(min = 56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = tema.superficie),
                    border = BorderStroke(1.dp, tema.bordeBoton),
                ) {
                    Text("${d.emoji}  ${d.label}", fontSize = 18.sp, color = tema.sobreSuperficie, modifier = Modifier.weight(1f))
                    if (best >= 0) Text("🏆 ${formatTime(best)}", color = tema.textoSecundario, fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(20.dp))
            Option("🔢  Mostrar números en los gatitos", vm.showNumbers, "opcion_numeros", vm::toggleNumbers)
            Option("🔊  Sonidos (ronroneo, gruñido, maullido)", vm.soundOn, "opcion_sonido", vm::toggleSound)
            Option("📳  Vibrar al equivocarse", vm.vibrationOn, "opcion_vibracion", vm::toggleVibration)
            Option("🎨  Temas por fiestas", vm.temasPorFiestas, "opcion_temas_por_fiestas", vm::alternarTemasPorFiestas)
            Option("🔔  Avisar si hay actualización", vm.avisarActualizaciones, "opcion_actualizacion", vm::alternarAvisoDeActualizacion)
        }
    }
}

@Composable
private fun Option(label: String, checked: Boolean, tag: String, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = LocalTema.current.sobreFondo, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onToggle() }, modifier = Modifier.testTag(tag))
    }
}

/** Aviso discreto de versión nueva, arriba del menú. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AvisoDeActualizacion(aviso: AvisoDeVersion, onDescartar: () -> Unit) {
    val tema = LocalTema.current
    val contexto = LocalContext.current
    Column(
        Modifier.fillMaxWidth().testTag("aviso_actualizacion")
            .clip(RoundedCornerShape(16.dp))
            .background(tema.superficie)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text("✨ Hay una versión nueva: ${aviso.etiqueta}", color = tema.sobreSuperficie, fontWeight = FontWeight.SemiBold)
        // FlowRow: si la letra es muy grande, los botones bajan de línea en vez de cortarse
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TextButton(onClick = onDescartar, modifier = Modifier.testTag("boton_ahora_no")) {
                Text("Ahora no", color = tema.sobreSuperficie)
            }
            Button(
                onClick = {
                    runCatching {
                        contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(aviso.pagina)))
                    }
                },
                modifier = Modifier.testTag("boton_descargar"),
            ) { Text("Descargar") }
        }
    }
}

/**
 * Tamaño de letra que respeta la letra del sistema hasta [escalaMaxima]. Se usa en la partida,
 * donde el espacio es fijo: con la letra al máximo el texto crece, pero sin cortarse ni superponerse.
 */
@Composable
private fun letraAcotada(base: Float, escalaMaxima: Float = 1.3f): TextUnit {
    val escala = LocalDensity.current.fontScale
    return (base * minOf(escala, escalaMaxima) / escala).sp
}

// ---------------------------------------------------------------- Juego

@Composable
fun GameScreen(vm: GameViewModel) {
    BackHandler { vm.goMenu() }
    val tema = LocalTema.current

    // Cronómetro: solo corre con la app en primer plano
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val running = lifecycle.isAtLeast(Lifecycle.State.RESUMED) && vm.status == Status.PLAYING && !vm.loading
    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            vm.tick()
        }
    }

    // Al equivocarse: vibra el teléfono y se sacude la celda
    val context = LocalContext.current
    val shake = remember { Animatable(0f) }
    var handledErrors by remember { mutableIntStateOf(vm.errorTick) }
    LaunchedEffect(vm.errorTick) {
        if (vm.errorTick == handledErrors) return@LaunchedEffect
        handledErrors = vm.errorTick
        if (vm.vibrationOn) vibrate(context)
        for (x in listOf(22f, -22f, 16f, -16f, 8f, -8f, 0f)) shake.animateTo(x, tween(35))
    }

    // Prioridad: el tablero lo más grande posible, casi de borde a borde (2 dp de margen)
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 2.dp, vertical = 2.dp)) {
        val horizontal = maxWidth > maxHeight * 1.1f
        if (horizontal) {
            // Horizontal o tablet acostada: el tablero ocupa todo el alto y los controles van al costado
            val lado = minOf(maxHeight, maxWidth * 0.6f)
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                ZonaDelTablero(vm, Modifier.size(lado), shake.value)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    BarraSuperior(vm)
                    if (!vm.loading) {
                        Spacer(Modifier.weight(0.2f))
                        Actions(vm)
                        Spacer(Modifier.height(8.dp))
                        Palette(vm, Modifier.weight(1f).fillMaxWidth())
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                BarraSuperior(vm)
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    // Lo mínimo que necesitan abajo los botones y una fila de gatitos
                    val reservaAbajo = 84.dp + maxWidth / 9 + 36.dp
                    val lado = minOf(maxWidth, maxHeight - reservaAbajo).coerceAtLeast(maxWidth * 0.6f).coerceAtMost(maxHeight)
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        ZonaDelTablero(vm, Modifier.size(lado), shake.value)
                        if (!vm.loading) {
                            Spacer(Modifier.height(8.dp))
                            Actions(vm)
                            Spacer(Modifier.height(6.dp))
                            Palette(vm, Modifier.weight(1f).fillMaxWidth())
                        }
                    }
                }
            }
        }
    }

    when (vm.status) {
        Status.WON -> AlertDialog(
            onDismissRequest = {},
            icon = { CatFace(1, Modifier.size(64.dp)) },
            title = { Text("¡Miau! ¡Lo lograste!", textAlign = TextAlign.Center) },
            text = {
                Text(
                    "Tiempo: ${formatTime(vm.seconds)}" + if (vm.newRecord) "\n🏆 ¡Nuevo récord!" else "",
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = { Button(onClick = { vm.newGame(vm.difficulty) }) { Text("Otra partida") } },
            dismissButton = { TextButton(onClick = vm::goMenu) { Text("Menú") } },
        )
        Status.LOST -> AlertDialog(
            onDismissRequest = {},
            icon = { CatFace(3, Modifier.size(64.dp)) },
            title = { Text("Ups… se acabaron las vidas") },
            text = { Text("Los gatitos se enredaron. ¿Qué quieres hacer?") },
            confirmButton = { Button(onClick = vm::oneMoreLife) { Text("Una vida más") } },
            dismissButton = {
                Row {
                    TextButton(onClick = vm::restart) { Text("Reiniciar") }
                    TextButton(onClick = { vm.newGame(vm.difficulty) }) { Text("Nueva") }
                }
            },
        )
        Status.PLAYING -> Unit
    }
}

/** Barra de arriba en una sola fila (Menú, dificultad, vidas y tiempo), para dejarle más alto al tablero. */
@Composable
private fun BarraSuperior(vm: GameViewModel) {
    val tema = LocalTema.current
    val letra = letraAcotada(16f, 1.3f)
    Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(
            onClick = vm::goMenu,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        ) { Text("← Menú", color = tema.sobreFondo, fontSize = letra, maxLines = 1) }
        Text(vm.difficulty.label, fontWeight = FontWeight.Bold, color = tema.titulo, fontSize = letra, maxLines = 1,
            textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text(
            (0 until MAX_MISTAKES).joinToString("") { i -> if (i < MAX_MISTAKES - vm.mistakes) "❤️" else "🤍" },
            fontSize = letraAcotada(13f, 1.3f), maxLines = 1,
            modifier = Modifier.testTag("vidas").semantics { contentDescription = "Vidas: ${MAX_MISTAKES - vm.mistakes}" },
        )
        Spacer(Modifier.width(10.dp))
        Text("⏱ ${formatTime(vm.seconds)}", color = tema.sobreFondo, fontSize = letra, maxLines = 1,
            modifier = Modifier.padding(end = 6.dp))
    }
}

/** El tablero, o la espera mientras se genera. */
@Composable
private fun ZonaDelTablero(vm: GameViewModel, modifier: Modifier, sacudida: Float) {
    if (vm.loading) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Reuniendo a los gatitos…", color = LocalTema.current.sobreFondo)
            }
        }
    } else {
        Board(vm, modifier, shakeX = { sacudida })
    }
}

@Composable
fun Board(vm: GameViewModel, modifier: Modifier, shakeX: () -> Float = { 0f }) {
    val tema = LocalTema.current
    val sel = vm.selected
    val selValue = if (sel >= 0) vm.board[sel] else 0
    BoxWithConstraints(modifier.clip(RoundedCornerShape(4.dp)).background(tema.superficie)) {
        val celda = maxWidth / 9
        // Tamaños atados a la celda (no a la letra del sistema), para que siempre entren
        val densidad = LocalDensity.current
        val letraDelNumero = with(densidad) { (celda * 0.46f).toSp() }
        val letraDeLaCruz = with(densidad) { (celda * 0.26f).toSp() }
        val contorno = with(densidad) { (celda * 0.07f).toPx() }
        Column(Modifier.fillMaxSize()) {
            for (r in 0 until 9) {
                Row(Modifier.weight(1f)) {
                    for (c in 0 until 9) {
                        val i = r * 9 + c
                        val v = vm.board[i]
                        val related = sel >= 0 && (sel / 9 == r || sel % 9 == c ||
                            (sel / 27 == r / 3 && sel % 9 / 3 == c / 3))
                        val bg = when {
                            i == sel -> tema.celdaSeleccionada
                            vm.isWrong(i) -> tema.celdaError
                            v != 0 && v == selValue -> tema.celdaMismoGatito
                            related -> tema.celdaRelacionada
                            else -> tema.superficie
                        }
                        Box(
                            Modifier.weight(1f).fillMaxHeight().testTag("cell_$i").background(bg).clickable { vm.select(i) }
                                .graphicsLayer { translationX = if (i == sel) shakeX() else 0f },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (v != 0) {
                                CatFace(v, Modifier.fillMaxSize().padding(0.5.dp), gray = vm.isWrong(i))
                                if (vm.isWrong(i)) Text("✕", color = Color(0xFFD32F2F), fontSize = letraDeLaCruz,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 2.dp))
                                if (vm.showNumbers) NumeroConContorno(
                                    "$v", letraDelNumero, contorno, fondo = bg,
                                    color = if (vm.fixed[i]) tema.sobreSuperficie else tema.numeroColocado,
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 1.dp),
                                )
                                if (!vm.fixed[i] && !vm.isWrong(i)) Box(
                                    Modifier.align(Alignment.BottomStart).padding(2.dp).size(4.dp)
                                        .clip(RoundedCornerShape(2.dp)).background(tema.acento)
                                )
                            } else if (vm.notes[i].isNotEmpty()) {
                                Notes(vm.notes[i])
                            }
                        }
                    }
                }
            }
        }
        // Líneas de la cuadrícula
        Canvas(Modifier.fillMaxSize()) {
            val step = size.width / 9
            for (k in 0..9) {
                val thick = k % 3 == 0
                val w = if (thick) 2.dp.toPx() else 0.6.dp.toPx()
                val col = if (thick) tema.lineaGruesa else tema.lineaFina
                drawLine(col, Offset(k * step, 0f), Offset(k * step, size.height), w)
                drawLine(col, Offset(0f, k * step), Offset(size.width, k * step), w)
            }
        }
    }
}

/**
 * Número dibujado dos veces: primero un contorno grueso del color de la celda y encima el número.
 * Así se lee sobre cualquier gatito, con el mismo contraste que contra la celda (TemasTest).
 */
@Composable
private fun NumeroConContorno(texto: String, letra: TextUnit, contorno: Float, fondo: Color, color: Color, modifier: Modifier) {
    val estilo = TextStyle(fontSize = letra, fontWeight = FontWeight.ExtraBold, lineHeight = letra)
    Box(modifier) {
        Text(texto, style = estilo.copy(color = fondo, drawStyle = Stroke(width = contorno, join = StrokeJoin.Round)))
        Text(texto, style = estilo.copy(color = color))
    }
}

@Composable
private fun Notes(notes: Set<Int>) {
    Column(Modifier.fillMaxSize().padding(1.dp)) {
        for (r in 0 until 3) Row(Modifier.weight(1f)) {
            for (c in 0 until 3) {
                val v = r * 3 + c + 1
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    // En las notas los gatitos son muy chicos: sin accesorio para que se distingan
                    if (v in notes) CatFace(v, Modifier.fillMaxSize(), accesorio = null)
                }
            }
        }
    }
}

@Composable
private fun Actions(vm: GameViewModel) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        ActionButton("↩️", "Deshacer", onClick = vm::undo)
        ActionButton("🧽", "Borrar", onClick = vm::erase)
        ActionButton("✏️", if (vm.notesMode) "Notas: sí" else "Notas: no", active = vm.notesMode) {
            vm.notesMode = !vm.notesMode
        }
        ActionButton("💡", "Pista (${vm.hintsLeft})", enabled = vm.hintsLeft > 0, onClick = vm::hint)
    }
}

@Composable
private fun ActionButton(icon: String, label: String, active: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val tema = LocalTema.current
    Column(
        Modifier.clip(RoundedCornerShape(14.dp))
            .background(if (active) tema.primario else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.4f)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(icon, fontSize = letraAcotada(28f, 1f))
        Text(label, fontSize = letraAcotada(14f), maxLines = 1, color = if (active) tema.sobrePrimario else tema.sobreFondo)
    }
}

/**
 * Paleta de gatitos que usa el espacio libre: 3, 5 o 9 por fila, la opción que deje los gatitos
 * más grandes sin pasarse del alto disponible. Cada gatito mide como mucho 96 dp.
 */
@Composable
private fun Palette(vm: GameViewModel, modifier: Modifier) {
    val tema = LocalTema.current
    val separacion = 4.dp
    val densidad = LocalDensity.current
    // El contador va atado al tamaño del gatito (como los números del tablero), así el alto se calcula exacto
    fun letraDelContador(lado: Dp) = minOf(lado * 0.24f, 20.dp)
    BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        // Para 3, 5 o 9 por fila: el gatito más grande que entra a lo ancho y a lo alto (máximo 96 dp).
        // Alto de cada fila = lado + texto (lado × 0.24 × 1.35) + 10 dp de relleno.
        fun ladoDelGatito(columnas: Int): Dp {
            val filas = (9 + columnas - 1) / columnas
            val porAncho = (maxWidth - separacion * (columnas - 1)) / columnas
            val porAlto = ((maxHeight - separacion * (filas - 1)) / filas - 10.dp) / 1.324f
            return minOf(porAncho, porAlto, 96.dp)
        }
        val columnas = listOf(9, 5, 3).maxBy { ladoDelGatito(it) }
        val lado = ladoDelGatito(columnas).coerceAtLeast(24.dp)
        val letra = with(densidad) { letraDelContador(lado).toSp() }
        Column(verticalArrangement = Arrangement.spacedBy(separacion), horizontalAlignment = Alignment.CenterHorizontally) {
            (1..9).chunked(columnas).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(separacion)) {
                    for (v in fila) {
                        val left = 9 - vm.placedCount(v)
                        val done = left <= 0
                        Column(
                            Modifier.width(lado)
                                .testTag("cat_$v")
                                .clip(RoundedCornerShape(12.dp))
                                .background(tema.superficie)
                                .clickable(enabled = !done) { vm.input(v) }
                                .alpha(if (done) 0.25f else 1f)
                                .padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CatFace(v, Modifier.fillMaxWidth().aspectRatio(1f).padding(horizontal = 2.dp))
                            Text(
                                if (vm.showNumbers) "$v·$left" else "$left",
                                fontSize = letra, lineHeight = letra * 1.2f, maxLines = 1, color = tema.textoSecundario,
                            )
                        }
                    }
                }
            }
        }
    }
}
