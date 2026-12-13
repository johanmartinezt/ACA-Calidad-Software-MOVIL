# ACA Móvil

Base inicial de una aplicación Android nativa escrita en Kotlin con Jetpack Compose.

## Requisitos

- Android Studio actualizado.
- JDK 17. Android Studio incluye un JDK que puedes seleccionar en Settings > Build Tools > Gradle > Gradle JDK.
- Android SDK Platform 36 instalado desde SDK Manager.

## Abrir y generar una APK

Abre esta carpeta desde Android Studio y espera a que Gradle sincronice las dependencias. También puedes generar la APK desde PowerShell con `.\gradlew.bat assembleDebug`. En Android Studio selecciona Build > Build Bundle(s) / APK(s) > Build APK(s). La APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estructura

- `MainActivity.kt`: entrada de Android; configura Compose.
- `ui/home`: pantalla inicial.
- `ui/theme`: tema visual.
- `domain`: reservado para reglas del negocio.
- `data`: reservado para servicios y almacenamiento.

Los paquetes `domain` y `data` se completarán cuando definamos el proceso que debe resolver la app. El identificador `com.aca.appmovil` es provisional.
