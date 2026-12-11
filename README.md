# Sudoku Gatitos 🐱

Sudoku para Android **sin anuncios** donde, en vez de números, se juega con 9 gatitos distintos.

## Demo

**▶️ [Descargar e instalar la última versión (APK)](https://github.com/Gurizzo/Sudoku-gatitos/releases/latest)**: Android 8.0 o superior.

<p align="center">
  <img src="docs/demo.gif" alt="Partida de Sudoku Gatitos con el tema navideño: elegir dificultad, colocar gatitos, un error en gris, notas, pista y victoria" width="320">
</p>

En el GIF (con el tema navideño): elegir la dificultad, colocar gatitos, un error (el teléfono vibra, la casilla se sacude y el gatito
queda en gris), notas, una pista y ganar la partida.

El GIF se graba en un celular con una prueba que juega sola (`DemoRecording`):
```
adb shell am instrument -w -e demo true -e class com.gatitos.sudoku.DemoRecording com.gatitos.sudoku.debug.test/androidx.test.runner.AndroidJUnitRunner
```

## Características
- 4 dificultades: Fácil, Medio, Difícil y Experto, con récord de tiempo por nivel.
- Cada partida es un tablero **aleatorio y siempre resoluble**:
  - todos los tableros tienen una única solución;
  - Fácil y Medio se pueden terminar solo con lógica, sin tener que adivinar.
- Si te equivocas, el teléfono vibra, la casilla se sacude y el gatito queda en gris. Tienes 3 vidas.
- Notas, deshacer, borrar y 3 pistas por partida.
- Opción para mostrar el número en cada gatito.
- Temas automáticos según las fiestas de Uruguay (ver abajo).
- Tablero grande, de borde a borde, con el número de cada gatito más grande y con contorno.
  Funciona en vertical y en horizontal (ahí el tablero ocupa todo el alto) y con la letra del sistema al máximo.
- Aviso cuando hay una versión nueva (ver abajo).

<p align="center">
  <img src="docs/tablero-antes-despues.png" alt="Tablero de la versión 1.1.0, con casillas de 42.3 dp, al lado del de la 1.2.0, con casillas de 45 dp, números más grandes y la paleta en dos filas" width="540">
</p>

## Temas por fiestas
Con el interruptor **Temas por fiestas** encendido (viene así por defecto), la app cambia sola de colores
y decoración según la fecha en Montevideo. Apagado, queda siempre el tema Clásico.

<p align="center">
  <img src="docs/temas.png" alt="Menú de la app con los 7 temas: Clásico, Navidad, Halloween, Carnaval, Turismo, Día del Gato y Noche de la Nostalgia" width="100%">
</p>

| Tema | Fechas (inclusive) | Qué cambia |
|---|---|---|
| Navidad y Año Nuevo | 01/12 al 06/01 | Gorro de Papá Noel, nieve, rojo y verde |
| Halloween | 24/10 al 01/11 | Sombrero de bruja, murciélagos y luna, naranja y violeta; gatitos negros en el título |
| Carnaval | Las 2 semanas antes del martes de Carnaval, incluido el martes | Antifaz y confeti |
| Turismo y Pascuas | Del lunes al domingo de Pascua | Orejas de conejo y huevos de Pascua |
| Día del Gato | 07/08 al 09/08 | Corona y confeti dorado |
| Noche de la Nostalgia | 23/08 al 25/08 | Paleta disco y bola de espejos |
| Clásico | El resto del año | Los colores de siempre |

El martes de Carnaval es 47 días antes del domingo de Pascua, que se calcula con el algoritmo de
Meeus/Jones/Butcher (`CalendarioDeFiestas.kt`), sin librerías. Los accesorios y decoraciones están
dibujados con código (Canvas), sin imágenes de terceros. Todos los temas cumplen un contraste mínimo
de 4.5:1 para textos y números (comprobado en `TemasTest`).

## Aviso de actualización
Al abrir la app, como mucho una vez por día, se consulta la última versión publicada en
`https://api.github.com/repos/Gurizzo/Sudoku-gatitos/releases/latest`. Si es más nueva que la instalada,
aparece el aviso con **Descargar** (abre la página del Release) y **Ahora no** (no vuelve a avisar de esa versión).

La app **solo consulta GitHub para saber cuál es la última versión**: no manda datos, no tiene analítica ni
anuncios. Por eso pide el permiso de Internet. Sin conexión no pasa nada, y el aviso se puede apagar
desde el menú con **Avisar si hay actualización**.

## Sonidos
Grabaciones reales con licencia **CC0 (dominio público)** de Freesound, recortadas y normalizadas a OGG
(`app/src/main/res/raw/`):

| Archivo | Cuándo suena | Fuente |
|---|---|---|
| `ronroneo.ogg` | al perder una vida | [Cat purring — cubilon](https://freesound.org/people/cubilon/sounds/130968/) (tramo 17.5–19.5 s) |
| `grunido.ogg` | al perder la partida | [angry cat.wav — patchytherat](https://freesound.org/people/patchytherat/sounds/532226/) (tramo 8.6–10.6 s) |
| `maullido.ogg` | al ganar | [Cat Meow — Mafon2](https://freesound.org/people/Mafon2/sounds/436541/) |

Se recortaron con:
```
ffmpeg -ss INICIO -t DURACION -i original.mp3 -af "aformat=channel_layouts=mono,loudnorm=I=-16:TP=-1.5:LRA=11,afade=t=in:d=0.08,afade=t=out:st=FIN-0.3:d=0.3" -c:a libvorbis -q:a 4 salida.ogg
```
Sonidos y vibración se pueden desactivar desde el menú.

## Compilar
Requiere el Android SDK (API 35) y JDK 17 o superior.

```
./gradlew assembleDebug        # app de pruebas "Gatitos DEBUG" (com.gatitos.sudoku.debug)
./gradlew assembleRelease      # APK firmado en app/build/outputs/apk/release/
```

### Firma del release
`assembleRelease` usa `keystore.properties` en la raíz (no se sube a git):

```
storeFile=C:/ruta/a/sudoku-gatitos-release.jks
storePassword=...
keyAlias=gatitos
keyPassword=...
```

Si no existe, el release se firma con la clave debug.

## Pruebas
```
./gradlew testDebugUnitTest                        # tableros resolubles, fechas de las fiestas, contraste de los temas y versiones
./gradlew installDebug installDebugAndroidTest     # instala la app de pruebas en el celular
adb shell am instrument -w com.gatitos.sudoku.debug.test/androidx.test.runner.AndroidJUnitRunner
```

Las pruebas en el celular recorren el menú, las 4 dificultades, colocar gatitos bien y mal
(vibración + gris), quedarse sin vidas, notas/deshacer/borrar/pista, ganar una partida y
recorrer los 7 temas (menú y tablero de cada uno), el interruptor de temas, el aviso de actualización
(con la API real y sin red) y que en la partida nada se corte ni se superponga.
Para probar en horizontal se agrega `-e orientacion horizontal`; la letra grande se prueba con
`adb shell settings put system font_scale 2.0` (y después volver a `1.0`).
Guardan capturas en `/sdcard/Android/data/com.gatitos.sudoku.debug/files/capturas/`.

## Licencia
El código es [MIT](LICENSE).

Los sonidos de `app/src/main/res/raw/` no están bajo MIT: son grabaciones de Freesound con su propia
licencia, CC0 (dominio público). Ver la sección [Sonidos](#sonidos).
