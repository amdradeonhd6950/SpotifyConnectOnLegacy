<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/cassette_launcher.png" alt="Icono de Spotify Connect on Legacy" width="112">
</p>

# Spotify Connect on Legacy

[한국어](README.md) · [English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · **Español**

Aplicación experimental y no oficial que convierte dispositivos Android con procesador ARM en receptores de Spotify Connect. Ejecuta Spotify Soloist y envía la salida PCM de PulseAudio a `AudioTrack` en Android.

> **0.29 Beta.** Legacy32 y Universal requieren como mínimo Android 2.2 (API 8) en dispositivos ARMv7. Se confirmó la reproducción en el Motorola RAZR XT910 (Android 2.3, Linux 2.6.35). La reproducción en equipos con Android 2.2 sigue pendiente de verificación. Introduce la clave API manualmente en Android 2.2.

## Descarga

Descarga un APK firmado desde [GitHub Releases](https://github.com/amdradeonhd6950/SpotifyConnectOnLegacy/releases). Ambas variantes requieren descargar Spotify Soloist por separado e importarlo desde **Ajustes del dispositivo**.

| APK | ABI compatibles |
| --- | --- |
| `app-universal-release.apk` | ARM32, ARM64 |
| `app-legacy32-release.apk` | ARM32 |

## Primeros pasos

1. Instala el APK y abre **Ajustes del dispositivo → Importar Soloist para este dispositivo**. Elige el archivo Linux `.tar.gz` o `.tar.gz.tar` de la [página oficial](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates) sin cambiarle el nombre. También puedes seleccionar el ejecutable `soloist` extraído.
2. Para Legacy32, usa `soloist_release_arm32.tar.gz`. En Universal, consulta la ABI activa en **Ajustes del dispositivo** y elige el archivo para ARM32 o ARM64.
3. Define el nombre visible en Spotify Connect. Obtén tu clave en la [página de claves de Spotify Soloist](https://developer.spotify.com/dashboard/soloist) e introdúcela a mano o usa **Escanear QR de la clave de API**. El código debe contener la clave en una sola línea.
4. Pulsa **Iniciar receptor Soloist** para guardar la clave. Abre el selector de dispositivos de Spotify en la misma red Wi-Fi y elige el nombre de tu receptor.

Se necesita Spotify Premium para solicitar una clave de Soloist. Es distinta de las credenciales de cliente de Spotify Web API. Evita publicar la clave o su QR en capturas y registros. El escaneo se hace en el dispositivo y las imágenes de la cámara no se guardan. Desde Android 6.0, la clave se cifra con Android Keystore. En versiones anteriores se guarda en el almacenamiento privado de la aplicación.

## Idioma de la aplicación

La aplicación sigue el **Idioma del dispositivo** de forma predeterminada. En **⋮ → Idioma** puedes elegir español, coreano, inglés, japonés, chino simplificado o chino tradicional. Selecciona **Idioma del dispositivo** para volver a seguir el ajuste de Android. Si ninguno de los idiomas del dispositivo está disponible, se muestra en inglés.

## Funciones

- Información de la pista, carátula, posición de reproducción, cola y controles en la aplicación y en las notificaciones de Android.
- Modo acoplado vertical u horizontal, visualización a pantalla completa y transparencia ajustable para el fondo y el panel de reproducción.
- Afterimage, efectos de WMP 8, Alchemy y Rhythm and Waves de WMP 9, Energy Bliss de WMP 10 y siete temas de Sony Visualizer más Random.
- Prueba de OpenGL ES 2.0 de unos 10 segundos, límite de FPS configurable, contador en tiempo real y ecualizador de nueve bandas entre 60 Hz y 12 kHz.
- Reconexión al recuperarse la red y restauración del volumen de Spotify Connect. Inicio directo de Soloist y PulseAudio en ARM64 con Android 8–9.

## Modo acoplado y temporizador de apagado

Desde **⋮** se puede abrir **Pantalla completa**, **Solo visualizador** o **Prueba de rendimiento gráfico**. Mantén pulsada la carátula o el visualizador para ver las opciones de pantalla completa. Pulsa Atrás dos veces para salir. Algunos efectos WMP proceden de una [adaptación pública](https://github.com/ryancircelli/wmp-legacy-visualizers). El renderizador original de Sony funciona en ARM32. En equipos ARM64 compatibles con aplicaciones de 32 bits, instala también Legacy32 firmado con la misma clave y elige **Fondo del modo acoplado → Sony Visualizer**. No hace falta iniciar otro receptor.

Tras iniciar el receptor, abre **⋮ → Temporizador de apagado** para elegir una hora o una demora en minutos. Si la hora de hoy ya pasó, se programa para mañana. Al vencer, se pausa la música y se detiene el receptor.

## Compilar desde el código fuente

Instala Git LFS, clona el repositorio y ejecuta `git lfs pull` en la raíz. Abre el proyecto en Android Studio para configurar el SDK y ejecuta el wrapper de Gradle desde la raíz. El APK predeterminado se genera sin el ejecutable de Soloist. El proyecto usa `minSdk 8`, `targetSdk 36` y `compileSdk 37`. x86 queda fuera de las ABI admitidas. Las variantes Legacy32 y Universal pueden coexistir en el mismo dispositivo.

```powershell
.\gradlew.bat :app:assembleUniversalDebug
.\gradlew.bat :app:assembleLegacy32Debug
.\gradlew.bat :app:assembleUniversalRelease :app:assembleLegacy32Release
```

Los APK de depuración se generan en `app/build/outputs/apk/<variant>/debug/`.

### Compilación personal con Soloist incluido

Extrae el ejecutable del [archivo Linux de Spotify](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates) y guárdalo en `local-soloist/` en la raíz del proyecto bajo el nombre `soloist-arm32` o `soloist-arm64`. Para utilizar Universal con ambas ABI, incluye los dos ejecutables. Conserva la documentación de licencia junto al archivo original. No redistribuyas los APK personales ni el contenido de `local-soloist/`.

```powershell
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleLegacy32Debug
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleUniversalDebug
```

## Audio y limitaciones

`Spotify Soloist → PulseAudio pipe sink → PCM FIFO → Android AudioTrack`. La salida intenta usar PCM estéreo de 16 bits a 44,1 kHz y recurre a 48 kHz si hace falta. El mezclador de Android no garantiza una salida bit a bit. Si hay un problema, abre **Ver registro** y comprueba que no contenga credenciales ni datos de cuenta antes de compartirlo.

## Historial de cambios

- 0.29 Beta – Desde Android 4.3, WMP 8 conserva los efectos originales incluidos aunque se retrasen los fotogramas. Los píxeles repetidos se agrupan sin pérdida de color. En Android 4.2 y versiones anteriores o si falla el motor se usa Java.

<details>
<summary>Ver cambios de versiones anteriores</summary>

- 0.28 Beta – En Android 4.4 y anteriores, WMP 8 usa Java para iniciar más rápido. En Android 5.0–7.1 cambia a Java si se retrasan varios fotogramas seguidos. Algunos efectos pueden verse distintos.

- 0.27 Beta – Las seis familias de visualizadores de WMP 8 ocupan toda la pantalla en modo acoplado y en el modo de solo visualización. Android 4.3 y versiones posteriores usan QuickJS para ejecutar los efectos originales incluidos en la aplicación. En dispositivos anteriores o cuando el motor no está disponible, la versión Java puede mostrar algunas diferencias.

- 0.26 Beta – Rhythm and Waves agrupa la portada, los datos de la pista y los controles en un panel azul en la parte inferior del modo acoplado. Bars and Waves recupera su diseño original.
- Se corrigió un fallo que impedía iniciar Bars and Waves en versiones antiguas de WebView, como la de Android 4.3.

- 0.25 Beta – El modo acoplado de Bars and Waves sitúa la portada, la información de la pista y los controles en la parte inferior para dejar más espacio al visualizador. En pantallas horizontales anchas, los controles quedan al lado de la pista. En pantallas estrechas, aparecen debajo.
- Usa **Mostrar dirección del volumen remoto** en las opciones del modo acoplado para mostrar u ocultar la dirección de la esquina superior derecha.

- 0.24 Beta – Si un proceso anterior de Soloist sigue usando la carpeta de datos después de una actualización o un reinicio de la aplicación, el receptor lo detiene y vuelve a iniciarse con la sesión de Spotify guardada.

- 0.23 Beta – Abre `http://IP:puerto` desde otro teléfono de la misma red. La primera vez, pulsa **Connect** y aprueba la solicitud en el receptor si los códigos coinciden. El navegador aprobado puede volver a conectarse mientras el volumen remoto siga activo.

- 0.22 Beta – Inicia el receptor y elige **⋮ → Volumen remoto → Activar**. Desde otro teléfono de la misma red local, escanea el código QR o abre el enlace HTTP completo en el navegador para ajustar el volumen multimedia durante la reproducción. Requiere Android 2.3 (API 9) o posterior. La dirección aparece debajo de la sección de reproducción y en la esquina superior derecha a pantalla completa. En **Volumen remoto → Cambiar puerto**, usa `0` para la asignación automática.
- Selecciona **⋮ → Fuente de la aplicación → Elegir archivo TTF** para usar una fuente personalizada en toda la aplicación. Selecciona **Usar fuente del sistema** para restaurar la predeterminada.

- 0.21 Beta – Conexiones HTTPS para las portadas según la versión de Android, caché y reintentos.
- 0.20 Beta – Compatibilidad con las consultas de metadatos de archivos para ejecutar Soloist directamente en ARM32 con Linux 2.6.
- 0.19 Beta – PulseAudio recurre a mutex normales en dispositivos ARM32 con Linux 2.6 si la herencia de prioridades no está disponible.
- 0.18 Beta – Compatibilidad con Android antiguo en los temas, los menús, las preferencias y las notificaciones de reproducción.
- 0.17 Beta – Se optimizaron la mezcla de píxeles, el análisis de audio, el renderizado del agua y la programación de fotogramas del visualizador.
- 0.16 Beta – Detección del idioma del dispositivo y selector de seis idiomas. Documentación disponible en los mismos seis idiomas.
- 0.15 Beta – Decodificador gzip incluido e importación directa de `.tar.gz.tar`. Una descarga incompleta conserva el ejecutable anterior.
- 0.14 Beta – Importación de Soloist desde la aplicación, verificación de ABI, mejoras de enlaces en Android 4.x, arranque con PRoot en Android 10 y posteriores, e iconos compatibles con dispositivos antiguos.
- 0.13 Beta – Correcciones de Energy Bliss y los ajustes del modo acoplado en Android 4.0.3. El ejecutable de Soloist se separó del APK predeterminado.
- 0.12 Beta – Mejoras de HTTPS para carátulas en Android 4.0 y audio PulseAudio en kernels sin `memfd`.
- 0.11 Beta – Entrada de la clave mediante un código QR escaneado con la cámara.
- 0.10 Beta – Corrección de la codificación TAR en Alpine y nuevos efectos Rhythm and Waves y temas de Sony.

</details>

## Spotify Soloist y marcas

Este proyecto es independiente de Spotify y no cuenta con su respaldo. Spotify Soloist es software de Spotify y su uso y distribución están sujetos a sus condiciones y [directrices oficiales](https://developer.spotify.com/documentation/soloist).
