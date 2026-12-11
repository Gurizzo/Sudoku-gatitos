# Sudoku Gatitos

App Android de sudoku sin anuncios: en vez de números se juega con 9 gatitos. Repo público
`Gurizzo/Sudoku-gatitos`, se distribuye como APK firmada en los Releases.

## Stack
Licencia MIT (`LICENSE`, Copyright (c) 2026 Gurizzo). Los sonidos CC0 siguen con su propia licencia.
Kotlin 2.1, Jetpack Compose (BOM 2024.12.01), AGP 8.7.3, Gradle 8.11.1. compileSdk/targetSdk 35, minSdk 26.
JDK 17 o superior. Sin dependencias pagas ni recursos de terceros salvo los sonidos CC0 citados en el README.

## Compilar y probar
En PowerShell, Gradle va con `cmd /c ".\gradlew.bat <tareas> 2>&1"`.

```
.\gradlew.bat testDebugUnitTest                      # pruebas unitarias (generador, fiestas, contraste)
.\gradlew.bat installDebug installDebugAndroidTest   # instala "Gatitos DEBUG" y sus pruebas en el celular
adb shell am instrument -w -r com.gatitos.sudoku.debug.test/androidx.test.runner.AndroidJUnitRunner
.\gradlew.bat assembleRelease                        # APK firmada: app/build/outputs/apk/release/
```

- La app debug usa `com.gatitos.sudoku.debug`, así convive con la de release en el celular.
- El celular de pruebas (Xiaomi) bloquea `adb shell input tap`: las pruebas en el dispositivo se hacen con
  pruebas instrumentadas de Compose (`GameFlowTest`). La primera instalación por USB pide aceptar un aviso
  en el teléfono ("Instalar vía USB").
- Las pruebas guardan capturas en `/sdcard/Android/data/com.gatitos.sudoku.debug/files/capturas/`:
  hay que mirarlas, no solo ver que pasen.
- `DemoRecording` solo corre con `-e demo true`: juega sola con el tema navideño para grabar `docs/demo.gif`
  (`adb shell screenrecord --size 720x1600`, después recortar con ffmpeg, sacar las barras del sistema
  y revisar cada cuadro: sin pantalla de inicio, notificaciones ni datos personales).
- Horizontal: el Xiaomi ignora `settings put system user_rotation`; las pruebas giran la pantalla solas si se
  pasa `-e orientacion horizontal` al `am instrument`. Letra grande: `adb shell settings put system font_scale 2.0`.
  Al terminar, dejar siempre `font_scale 1.0`, `user_rotation 0` y `accelerometer_rotation 0`.
- `partidaSinCortesNiSuperposiciones` loguea (tag `GatitosTest`) el tamaño de la celda y de la paleta en dp.

## Firma
`keystore.properties` en la raíz (gitignored) apunta a la clave `.jks`, que está fuera del repo.
Nunca commitear ni imprimir sus contraseñas. Sin ese archivo, el release se firma con la clave debug.

## Estructura (`app/src/main/java/com/gatitos/sudoku/`)
| Archivo | Qué hace |
|---|---|
| `SudokuGenerator.kt` | Genera tableros aleatorios con solución única (Fácil y Medio sin adivinar) |
| `GameViewModel.kt` | Estado de la partida, récords, ajustes (sonido, vibración, números, temas por fiestas, aviso de actualización) en SharedPreferences |
| `Actualizaciones.kt` | Consulta la última versión en la API de GitHub (HttpURLConnection) y compara versiones |
| `MainActivity.kt` | Pantallas de menú y partida en Compose; toma los colores de `LocalTema` |
| `CatFace.kt` | Dibuja los 9 gatitos con Canvas |
| `CatSounds.kt` | Ronroneo, gruñido y maullido (`res/raw/*.ogg`, CC0) |
| `CalendarioDeFiestas.kt` | Qué fiesta es hoy en America/Montevideo; Pascua y martes de Carnaval |
| `Temas.kt` | `TemaVisual` de cada fiesta, `OpcionDeTema` del ajuste y `Temas.resolver` |
| `Accesorios.kt` | Gorro, sombrero de bruja, antifaz, orejas de conejo y corona sobre `CatFace` |
| `FondoDecorado.kt` | Nieve, murciélagos, confeti, huevos y bola de disco de fondo |

## Decisiones
- **Temas por fiestas**: con "Automático" el tema sale de la fecha en Montevideo y se recalcula al volver
  a la app. Rangos inclusivos; Carnaval = las 2 semanas anteriores al martes de Carnaval (Pascua − 47),
  incluido el martes; Turismo = del lunes al domingo de Pascua.
- En Halloween solo los gatitos del título son negros: si los 9 del tablero lo fueran, no se distinguirían.
  Todos llevan sombrero de bruja.
- Las decoraciones son **estáticas** (semilla fija): las animaciones infinitas cuelgan las pruebas de Compose.
  Van en los costados o en huecos libres para no tapar textos.
- Todos los temas deben pasar `TemasTest`: contraste ≥ 4.5 para textos y números sobre cada celda.
  Por eso el número colocado del tema Clásico pasó de `C2185B` a `9C1048`.
- **Tema**: solo el interruptor "Temas por fiestas" (encendido = Automático, apagado = Clásico). Una fiesta fija
  guardada en versiones viejas se migra a Automático (`Temas.opcionGuardada`). Pruebas y demo fuerzan un tema
  con `vm.temaForzado`.
- **Tablero primero**: en vertical ocupa todo el ancho (2 dp de margen) y lo limita el ancho de la pantalla;
  en horizontal toma todo el alto y los controles van a la derecha. La orientación es libre.
  La letra de la partida crece como mucho ×1.3 (`letraAcotada`) y los números del tablero y la paleta van
  atados al tamaño de la celda, para que la letra del sistema al máximo no rompa el tablero.
- **Aviso de actualización**: una consulta por día como mucho, en segundo plano, timeout de 5 s y silencio ante
  cualquier error. "Ahora no" descarta solo esa versión. Sin analítica: solo se lee `tag_name` y `html_url`.
- Nombres nuevos en español; el código existente en inglés (`GameViewModel`, `CatFace`…) no se renombra.

## Publicar una versión
1. Subir `versionCode` y `versionName` en `app/build.gradle.kts`.
2. Probar en el celular por USB (suite completa + capturas) y abrir PR desde una rama. El merge lo hace Gurizzo.
3. `assembleRelease` y crear el Release con la APK `SudokuGatitos-X.Y.Z-release.apk`.

## Pendientes
- No se probó en emulador (sin aceleración en esta PC): todo se prueba en el celular por USB.
