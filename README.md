# LivMic

App Android nativa que captura el micrófono del dispositivo y lo transmite en tiempo real a un dispositivo Bluetooth (auriculares/altavoz) conectado, con control de ganancia y volumen.

## Características

- Captura de micrófono (mono, 44.1 kHz, 16-bit PCM) con `AudioRecord`.
- Reproducción en tiempo real por Bluetooth (A2DP) usando `AudioTrack` con `AudioAttributes` (`USAGE_MEDIA`).
- Control de **ganancia** del micrófono (0.1x – 3.0x).
- Control de **volumen** del dispositivo de salida (0 – 100%).
- Indicador visual reactivo del nivel de micrófono.
- Servicio en primer plano con notificación persistente.
- Detección automática de dispositivos Bluetooth conectados.
- Módulo "Acerca de" con información del autor y stack tecnológico.
- Tema oscuro (Material 3).

## Captura de pantalla

<img width="410" height="917" alt="screenshot" src="https://github.com/user-attachments/assets/583c4ca3-a86c-47d6-97a2-4d96b670e903" />

## Stack tecnológico

- **Lenguaje:** Kotlin
- **Arquitectura:** Clean Architecture + MVVM
- **UI:** ViewBinding, Material Components, ConstraintLayout
- **Audio:** AudioRecord / AudioTrack
- **Bluetooth:** BluetoothAdapter, AudioManager, AudioAttributes
- **Build:** Gradle 8.11.1, AGP 8.1.1, Kotlin 1.9.22
- **SDK:** minSdk 23, targetSdk 34, compileSdk 34

## Requisitos

- Android Studio no requerido (build por CLI).
- JDK 17+ (probado con Temurin 21).
- Android SDK (platform-tools, build-tools 34.0.0).
- Dispositivo Android con Bluetooth (probado en Motorola con HF-4962).

## Compilar

```powershell
.\gradlew.bat assembleRelease
```

## Firmar el APK

```powershell
apksigner sign --ks livmic-release.jks --ks-pass pass:livmic123 --ks-key-alias livemic --key-pass pass:livmic123 app\build\outputs\apk\release\app-release-unsigned.apk
```

## Instalar y probar en dispositivo

```powershell
adb devices
adb install -r apk\livemic.apk
adb shell pm grant com.livmic.app android.permission.RECORD_AUDIO
adb shell pm grant com.livmic.app android.permission.BLUETOOTH_CONNECT
adb shell pm grant com.livmic.app android.permission.BLUETOOTH_SCAN
adb shell pm grant com.livmic.app android.permission.POST_NOTIFICATIONS
adb shell am start -n com.livmic.app/com.livmic.app.presentation.MainActivity
```

## Permisos

| Permiso | Tipo | Uso |
|---|---|---|
| `RECORD_AUDIO` | Runtime | Captura de micrófono |
| `BLUETOOTH_CONNECT` | Runtime | Conexión Bluetooth |
| `BLUETOOTH_SCAN` | Runtime | Detección de dispositivos |
| `POST_NOTIFICATIONS` | Runtime | Notificación del servicio |
| `MODIFY_AUDIO_SETTINGS` | Normal | Enrutamiento de audio |
| `FOREGROUND_SERVICE` | Normal | Servicio en primer plano |
| `FOREGROUND_SERVICE_MICROPHONE` | Normal | Tipo de servicio |

## Autor

**Luis Gonzalez** — [GitHub](https://github.com/lgonzalh) · [LinkedIn](https://www.linkedin.com/in/lgonzalh) · [luis@gonzalh.dev](mailto:luis@gonzalh.dev)

## Licencia

Uso personal/educativo.
