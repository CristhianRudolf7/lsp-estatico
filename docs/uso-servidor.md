# Cómo se usa el servidor en LSP

**En corto:** el servidor de trabajo sirve para programar, compilar y probar. No atiende a los usuarios. La web pública está alojada en Vercel como archivos estáticos y el reconocimiento de señas se ejecuta siempre en el dispositivo de cada persona. El proyecto no tiene backend propio, base de datos en la nube ni servidor de inferencia.

Última revisión: 9 de diciembre de 2026.

## Tres cosas distintas

| | Qué es | Qué hace en este proyecto |
|---|---|---|
| **Desarrollo** | Un servidor Linux privado | Edición del código, compilación de la web y de los APK, pruebas automáticas. |
| **Hosting** | Vercel | Entrega HTML, JavaScript, WebAssembly, modelos e ilustraciones en [senas.crehlabs.com](https://senas.crehlabs.com). |
| **Backend** | No existe | Ni la web ni Android envían cuadros de cámara, cuentas o mensajes a un servicio del proyecto. |

Si el servidor de desarrollo se apaga, la web pública y las aplicaciones ya instaladas siguen funcionando.

```mermaid
flowchart LR
  D[Servidor de desarrollo<br/>compila y prueba] -->|código| G[GitHub]
  G -->|publicación manual| V[Vercel<br/>archivos estáticos]
  V -->|descarga de la página y los modelos| N[Navegador<br/>cámara e inferencia]
  D -->|APK| A[Teléfono Android<br/>cámara, inferencia y datos]
```

## Qué se hace en el servidor

- **Web:** instalar dependencias, comprobar el clasificador, compilar `web/dist/` y probar la interfaz en un navegador sin pantalla con cámara simulada.
- **Android:** ejecutar las pruebas en la JVM (con Robolectric para las pantallas) y generar los APK de depuración y de entrega. Estas pruebas no usan un teléfono ni un emulador.

El entrenamiento publicado en `research/` se ejecutó en CPU; su entorno está registrado en [`metadata.json`](../research/results/metadata.json). Es un trabajo puntual de investigación, no un servicio en marcha.

## Dónde se ejecuta la inferencia y dónde quedan los datos

| | Web | Android 2.0.0 |
|---|---|---|
| Detección de la mano | MediaPipe en CPU, dentro de un Web Worker del navegador | MediaPipe en CPU, dentro de la aplicación |
| Clasificación de la letra | Extra Trees en JavaScript | Extra Trees en Kotlin |
| Modelos | Se descargan del propio sitio | Incluidos en el APK |
| Cuadros de cámara | Se procesan en memoria; no se guardan ni se envían | Se procesan en memoria; no se guardan ni se envían |
| Cuenta | No hay | Local, obligatoria para entrar |
| Mensajes e historial | Solo en memoria; se pierden al cerrar o recargar | Base de datos Room `lsp_movil.db`, en el almacenamiento privado de la aplicación |
| Ajustes y sesión | No se conservan | DataStore `lsp_movil_prefs`, en el almacenamiento privado de la aplicación |

### El inicio de sesión de Android no interviene en el reconocimiento

La versión 2.0.0 pide crear una cuenta con DNI, nombre y contraseña para separar el historial y el progreso de cada persona **en ese mismo teléfono**. La cuenta no se consulta en ningún servidor, no verifica la identidad ante RENIEC y no se sincroniza entre dispositivos. La cámara, MediaPipe y Extra Trees funcionan igual sin conexión.

- Room guarda cinco tablas: usuarios, historial, sesiones de práctica, dominio por letra y días de actividad.
- La contraseña no se guarda: se almacena su derivación PBKDF2-HMAC-SHA256 (100 000 iteraciones) con una sal aleatoria. El DNI y el nombre sí quedan como texto en esa base local, sin cifrado adicional de la aplicación.
- Cinco intentos fallidos bloquean el acceso durante 30 segundos.
- La copia de seguridad de Android está desactivada (`allowBackup="false"`). Desinstalar la aplicación o borrar sus datos elimina las cuentas y el historial; no hay recuperación de contraseña por Internet.
- La base usa migración destructiva: un cambio futuro de su versión sin una migración escrita borraría los datos locales.

### Límites de esta descripción

- El código de la aplicación Android no hace peticiones de red. Aun así, el APK declara el permiso de Internet porque lo añade una dependencia de MediaPipe. No se ha analizado el tráfico de un teléfono real.
- La voz depende del navegador o del motor de voz del teléfono; algunas voces de terceros pueden usar Internet.
- Al compartir una frase desde Android, el texto pasa a la aplicación que elija la persona.
- Vercel recibe las peticiones normales de una página web, como cualquier hosting.

## Publicación de la web

- El proyecto de Vercel se llama `senas-web`. Sirve archivos estáticos con las cabeceras de [`web/vercel.json`](../web/vercel.json); no usa funciones de servidor.
- A la fecha de revisión, **no está conectado a este repositorio**: subir cambios a GitHub, incluida la rama `main`, no publica la web. Tampoco hay flujos de GitHub Actions.
- Cada publicación es una acción manual y aparte. La vigente corresponde al commit registrado en [`web/deployment.json`](../web/deployment.json).
- Si más adelante se conecta el repositorio a Vercel, este comportamiento cambia y hay que actualizar este documento.

El APK tampoco se publica solo. [Releases](https://github.com/CristhianRudolf7/lsp-estatico/releases) ofrece la versión 1.1.0, sin cuentas; la 2.0.0 se obtiene por ahora compilando el código.

## Reproducir el trabajo del servidor

Sirve cualquier equipo Linux; no hacen falta credenciales ni GPU. Revisado con Node.js 22, JDK 21 y Android SDK 36 (el código se compila para Java 17).

### Web

```bash
cd web
npm ci
npm test            # 400 casos equivalentes al modelo Python
npm run test:text   # tildes, Ñ, espacios y repeticiones
npm run build       # genera web/dist/
npx vite preview --host 127.0.0.1 --port 5173
```

Con la vista previa abierta, desde otra terminal en `web/`:

```bash
node scripts/browser-check.mjs
node scripts/permission-check.mjs
node scripts/text-signs-browser.mjs
```

Estos tres guiones esperan Chromium en `/usr/bin/chromium`; si tu navegador está en otra ruta, ajusta `executablePath`. `TEST_URL` permite probar otra dirección.

`npm run dev` y `npm run preview` escuchan en todas las interfaces de red. En un servidor accesible desde Internet usa `npx vite preview --host 127.0.0.1`, como arriba. Son herramientas de desarrollo, no la forma de publicar la web.

### Android

Define `ANDROID_HOME` o crea `local.properties` con `sdk.dir`; ese archivo no se sube a Git.

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

Los APK quedan en `app/build/outputs/apk/` y las capturas de las pruebas de pantalla en `app/build/verificacion-ui/`. Ambos APK se firman con la clave de depuración del equipo que compila; Android no permite actualizar una instalación firmada con otra clave.

## Comprobar que la descripción sigue vigente

```bash
# La web pública la entrega Vercel
curl -sI https://senas.crehlabs.com | grep -i '^server'

# La web solo pide sus propios archivos y no usa almacenamiento del navegador
grep -rnE 'fetch\(|localStorage|sessionStorage|indexedDB' web/src

# Android no contiene clientes de red propios
grep -rnE 'HttpURLConnection|okhttp|retrofit|Socket\(' app/src/main/java

# Sin automatizaciones de GitHub Actions
ls .github/workflows
```

Resultado esperado: `server: Vercel`; un único `fetch` al modelo del propio sitio; ninguna coincidencia en Android; y que la carpeta de flujos no exista. La conexión entre Vercel y GitHub solo puede verla quien administra el proyecto, en **Settings → Git**.

## Qué no se sube al repositorio

Credenciales, claves de firma, `local.properties`, direcciones internas, datos de usuarios, APK, carpetas de compilación ni documentos privados.
