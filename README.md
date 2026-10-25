# MicaSong

App Android para que niños desde 9 años mejoren su técnica de canto jugando.
Cuatro islas (Calentamiento, Respiración, Afinación y Ritmo), estrellas, notas
para ganar, racha diaria y personajes que se desbloquean.

La app escucha por el micrófono en tiempo real y nunca graba ni envía audio.
No tiene cuentas, anuncios ni conexión a internet. Limita el canto a 20 minutos
diarios y pide un calentamiento antes de cada día de práctica.

## Estructura

- `core/`: lógica en Kotlin puro (detector de notas YIN, respiración, ritmo,
  estrellas, niveles y reglas del juego) con pruebas automáticas.
- `app/`: la app Android con Jetpack Compose (micrófono, sonidos, pantallas).

## Compilar

```
./gradlew :core:test          # pruebas, no necesita Android SDK
./gradlew :app:assembleDebug  # APK, necesita Android SDK
```

Cada cambio en GitHub ejecuta las pruebas y genera el APK de prueba en la
pestaña **Actions** (artefacto `micasong-debug-apk`).

## Instalar en el teléfono

1. Descarga el artefacto `micasong-debug-apk` del último build en Actions y descomprímelo.
2. Copia `app-debug.apk` al teléfono y ábrelo.
3. Android pedirá permitir la instalación de "orígenes desconocidos": acéptalo para esta app.
