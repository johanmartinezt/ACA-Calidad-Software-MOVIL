# GestCafé móvil

Aplicación Android en Kotlin y Jetpack Compose para gestionar fincas cafeteras mediante la API de GestCafé.

## Requisitos

- Android Studio con Android SDK Platform 36.
- JDK 21 como Gradle JDK.
- Dispositivo Android 7.0 (API 24) o posterior.
- Acceso al backend de GestCafé y una cuenta registrada.

## Compilar e instalar

Abre este directorio en Android Studio, sincroniza Gradle y ejecuta la configuración `app` en un dispositivo autorizado para depuración USB. Desde PowerShell también puedes compilar:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

La APK de desarrollo queda en `app/build/outputs/apk/debug/app-debug.apk`. Para instalarla desde la consola, con el teléfono visible en `adb devices`:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Para repetir el análisis estático de Android y consultar su resultado en `app/build/reports/lint-results-debug.html`:

```powershell
.\gradlew.bat :app:lintDebug
```

La URL predeterminada de la API se define en `app/build.gradle.kts`. Para usar otro servidor HTTPS, configura la propiedad `gestcafeApiUrl` en el `gradle.properties` de tu usuario y vuelve a sincronizar y compilar. Las credenciales y el token no deben incluirse en el repositorio.

## Funciones conectadas

- Inicio de sesión con `POST /api/usuarios/login` y consulta de fincas vinculadas.
- Registro de usuarios con `POST /api/usuarios`; para propietarios también se registra la suscripción con `POST /api/suscripciones`. La cuenta requiere habilitación antes de iniciar sesión.
- Recuperación de contraseña con `PUT /api/usuarios/reset-password/{idUsuario}`.
- Consulta, registro y edición de fincas para el propietario.
- Gestión diaria por finca: semana activa, trabajadores, asignaciones, kilos, adelantos y pagos. Los historiales individuales consultan la API.
- Historial de pagos por finca y página.
- Registro, edición, consulta y estadísticas de ventas de café.

Después de guardar, las pantallas de fincas, gestión diaria y ventas vuelven a consultar el servidor. La pantalla de ventas también se actualiza al abrirla o pulsar «Actualizar ventas», para ver cambios hechos desde otros dispositivos. El precio de recolección por arroba inicia en 10.000 COP y se puede cambiar durante la sesión. La API todavía no ofrece una tarifa compartida entre dispositivos.

## Organización del código

- `domain`: modelos, contratos de repositorio y reglas de cálculo.
- `data`: traducción entre JSON HTTP y modelos Kotlin.
- `ui`: pantallas Compose y ViewModels que administran los estados de carga, error y resultados.
- `app/src/test`: pruebas unitarias del contrato de datos y cálculos.

Recorrido típico: pantalla Compose → ViewModel → repositorio → cliente HTTP → API. El token se mantiene en memoria durante la sesión y se envía en el encabezado `Authorization: Bearer`.

## Alcance pendiente

La suma semanal de kilos dentro del formulario de ventas es una ayuda local; el backend de ventas guarda únicamente la cantidad total. Tampoco expone un campo de comprador ni un recurso de tarifa compartida. La firma y validación del JWT y la autorización de fincas deben resolverse en el backend antes de usar datos sensibles.

El registro de usuarios tiene pruebas de contrato HTTP, pero aún requiere una prueba funcional con una cuenta de prueba. El backend debe verificar la titularidad antes de permitir el restablecimiento de contraseñas.

El flujo activo de Gestión diaria está en `ui/management`. Los prototipos locales de Gestión diaria y Nómina se retiraron del código; su evolución se conserva en Git y en la bitácora del proyecto.
