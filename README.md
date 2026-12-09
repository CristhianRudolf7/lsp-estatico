# LSP estático — Señas

Traductor del alfabeto dactilológico estático de la lengua de señas peruana, disponible como aplicación web y aplicación Android. El reconocimiento se ejecuta siempre en el dispositivo, sin servidor de inferencia. La web no usa cuentas; Android 2.0.0 pide una cuenta local, guardada solo en el teléfono, para separar el historial y el progreso.

**Web:** [senas.crehlabs.com](https://senas.crehlabs.com)  
**Android:** [Descargar APK 1.1.0 desde Releases](https://github.com/CristhianRudolf7/lsp-estatico/releases/latest) (sin cuentas); la versión 2.0.0 se [compila desde el código](#android--lsp-móvil-v200)  
**Servidor, hosting y datos:** [Cómo se usa el servidor](docs/uso-servidor.md)

## Investigación y artículo científico

**Toda la investigación está detallada en el [artículo completo de CREH Labs (PDF)](docs/investigacion/articulo-creh-labs.pdf).** Allí se explican la adquisición de datos, las características geométricas de la mano, el entrenamiento y comparación de seis algoritmos de ML, el protocolo experimental, los resultados y sus limitaciones.

El [fuente LaTeX y los recursos de compilación](docs/investigacion/) están incluidos en este repositorio. Consulta también las [instrucciones de compilación y la cita bibliográfica/BibTeX](docs/investigacion/README.md#cómo-citar).

> Egoavil, C. (2026). *Algoritmos de ML para reconocer el alfabeto estático de la lengua de señas peruana*. CREH Labs. [Artículo](docs/investigacion/articulo-creh-labs.pdf).

La comparación experimental y las aplicaciones publicadas tienen alcances distintos: las métricas del artículo corresponden al conjunto evaluado; no constituyen una medición del reconocimiento con usuarios de la web o Android. Las aplicaciones conservan el modelo original descrito abajo.

## Contenido

| Ruta | Contenido |
|---|---|
| `research/` | Experimento reproducible: CSV verificado, entrenamiento de seis algoritmos, modelos, resultados y comprobaciones. |
| `docs/investigacion/` | Artículo CREH Labs en PDF, fuente LaTeX, plantilla, gráficos y cita bibliográfica. |
| `docs/uso-servidor.md` | Qué se hace en el servidor, dónde se aloja la web y dónde quedan los datos. |
| `web/` | React, TypeScript, Vite y Tailwind CSS. Versión publicada en Vercel. |
| `app/` | Android con Kotlin, Jetpack Compose, CameraX y lectura por voz. |
| `tools/` | Modelo original `.pkl`, exportación del clasificador y preparación de láminas. |
| `gradle/`, `gradlew` | Herramientas de compilación de Android. |

## Reproducir la investigación

La [guía del experimento](research/README.md) permite entrenar los seis algoritmos en CPU y comprobar sus métricas desde una copia nueva del repositorio. Incluye el CSV con SHA-256, las dependencias fijadas, los modelos evaluados, las particiones y predicciones originales, la exportación binaria y la prueba del lector web. No requiere credenciales de Kaggle ni alquilar una GPU.

Las nuevas ejecuciones se guardan separadas de los resultados publicados y no sustituyen los modelos de las aplicaciones. El artículo CREH Labs sigue siendo la referencia completa de metodología, interpretación y limitaciones; los archivos de `research/` permiten auditar y reproducir su experimento.

## Algoritmo

MediaPipe identifica 21 puntos de una mano. Se calculan 15 ángulos de articulaciones y un ángulo de orientación; esas 16 características entran en un clasificador Extra Trees de 100 árboles. Reconoce 24 letras estáticas y espacio. J, Ñ y Z requieren movimiento y están disponibles como referencia.

El modelo proviene de [TraductorEstatico](https://github.com/CristhianRudolf7/TraductorEstatico), archivo `app/extra_trees_final.pkl`. Android y la web leen una exportación binaria del mismo modelo; no se reentrenó para estas aplicaciones.

El porcentaje mostrado es la confianza del clasificador, no una medición de precisión de una persona en tiempo real. La aplicación reconoce letras del alfabeto; no interpreta la gramática ni frases completas de lengua de señas.

## Web

```bash
cd web
npm ci
npm run dev
npm test
npm run build
```

La cámara requiere HTTPS o localhost. `npm run build` genera `web/dist/` y prepara el trabajador de MediaPipe y sus archivos WASM. Los modelos se sirven desde el propio sitio; los cuadros de cámara se procesan localmente. No requiere un servidor de inferencia ni GPU alquilada.

La web tiene tres pestañas: **Traductor**, **Alfabeto** y **Texto a señas**; Android incluye las mismas funciones junto con las de la versión 2.0.0. En **Texto a señas** puedes escribir hasta 280 caracteres, consultar la secuencia completa y reproducirla con pausa, avance manual y velocidad configurable. Conserva los espacios y la Ñ, convierte vocales con tilde a su letra base e indica las letras con movimiento y los caracteres sin ilustración. Esta función representa el deletreo dactilológico de la frase, no una traducción de la gramática de la LSP. Funciona localmente y no requiere cámara.

La web incluye cambio de cámara, letra/confianza y alternativas, estabilización, voz, edición y copia de mensajes, y 27 ilustraciones del alfabeto. Retira la mano entre dos letras iguales para repetirlas.

Los detalles están en [web/README.md](web/README.md). La publicación actual se registra en `web/deployment.json`.

## Android — LSP Móvil (v2.0.0)

Evolución móvil integral construida sobre el traductor offline original (MediaPipe + Extra Trees intacto) con arquitectura MVVM/Repositorios en Kotlin, Jetpack Compose, Room, DataStore y WorkManager:

1. **Onboarding + Login con DNI y Perfil**: Bienvenida en 3 pasos, registro e inicio de sesión local con DNI peruano (8 dígitos exactos) y contraseña hasheada (`PBKDF2WithHmacSHA256` + salt único, bloqueo temporal tras 5 intentos fallidos), perfil con nivel/XP y racha diaria.
2. **Modo Práctica y Retos (tipo Duolingo)**: 5 lecciones progresivas cubriendo las 24 letras estáticas + Reto Contrarreloj de 60 segundos usando cámara en vivo, pista visual, combo y guardado en Room.
3. **Historial y Frases Favoritas**: Constructor de frases en cámara, guardado en Room, buscador en tiempo real, frases frecuentes pre-cargadas con reproducción en voz (TTS) o en señas (`Texto a señas`) en un toque y botón de compartir (`Intent.ACTION_SEND`).
4. **Dashboard de Progreso**: KPIs de letras dominadas, precisión promedio y racha diaria, gráfico Donut de dominio, actividad de los últimos 7 días, cuadrícula interactiva de las 24 letras e historial reciente de sesiones.
5. **Ajustes y funciones nativas**: Modo Claro/Oscuro/Sistema preservando la paleta de marca, velocidad y tono de voz TTS, vibración háptica al detectar una letra y recordatorios diarios con notificaciones (`WorkManager`).

La cuenta es local: no se conecta a un servidor ni interviene en el reconocimiento. Consulta [dónde se guardan los datos](docs/uso-servidor.md#dónde-se-ejecuta-la-inferencia-y-dónde-quedan-los-datos).

Requisitos: JDK 17 o posterior, Android SDK con plataforma 36 y las dependencias de Gradle. Crea `local.properties` con `sdk.dir` apuntando a tu SDK local, o configura `ANDROID_HOME`.

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

Los APKs quedan en `app/build/outputs/apk/debug/app-debug.apk` y `app/build/outputs/apk/release/app-release.apk`. La configuración actual firma con una clave de depuración para instalación directa; una publicación en tienda requiere una clave de release propia.

Las láminas de Android son máscaras blancas con transparencia que la interfaz colorea; la web usa las ilustraciones originales completas.

## Verificación

- Web y Android: equivalencia de características, probabilidades y etiquetas con 400 vectores sintéticos del modelo Python.
- Web: interfaz de escritorio/móvil, controles del mensaje, alfabeto y cámara simulada con carga real de MediaPipe CPU.
- Dominio público: HTTPS, carga del motor y manejo de permiso de cámara denegado verificados.

Los 400 vectores comprueban equivalencia entre implementaciones; no representan una evaluación de precisión con 400 personas o fotografías reales. La experiencia con señas reales depende de la iluminación, la orientación y la calidad de la cámara.
