# ACA Móvil

Base inicial de una aplicación Android nativa escrita en Kotlin con Jetpack Compose.

## Requisitos

- Android Studio actualizado.
- JDK 21 para ejecutar Gradle en este proyecto. Selecciónalo en Settings > Build Tools > Gradle > Gradle JDK.
- Android SDK Platform 36 instalado desde SDK Manager.

## Abrir y generar una APK

Abre esta carpeta desde Android Studio y espera a que Gradle sincronice las dependencias. También puedes generar la APK desde PowerShell con `.\gradlew.bat assembleDebug`. En Android Studio selecciona Build > Build Bundle(s) / APK(s) > Build APK(s). La APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estructura

- `MainActivity.kt`: entrada de Android; configura Compose.
- `ui/home`: pantalla inicial.
- `ui/theme`: tema visual.
- `domain`: modelos, cálculos del negocio y contrato `SalesRepository`.
- `data`: clientes HTTP y repositorios. `DemoFarms` solo alimenta las vistas previas de Android Studio.

El identificador `com.aca.appmovil` es provisional.

## Login, fincas y ventas

La APK se conecta por defecto al backend HTTPS que usa GestCafé Web. El login exige credenciales reales y no ofrece acceso de demostración. Para apuntar a un servidor de pruebas distinto, define esta propiedad en el archivo `gradle.properties` de tu usuario (fuera del repositorio):

```properties
gestcafeApiUrl=https://servidor-de-pruebas.example
```

El login llama a `POST /api/usuarios/login` y luego consulta las fincas del propietario o administrador autenticado. La pantalla de ventas usa exclusivamente los IDs devueltos por esa consulta. Consulta `GET /api/ventas/{id}`, registra con `POST /api/ventas` y edita con `PUT /api/ventas/editar/{id}`. Los gráficos consultan los tres endpoints de estadísticas anuales por tipo de café. La app envía el token como encabezado `Authorization: Bearer` y lo conserva solo en memoria durante la sesión. Vuelve a sincronizar y compilar después de cambiar la URL. No incluyas credenciales ni claves en este archivo.

“Mis fincas” muestra las fincas vinculadas al usuario que devolvió el login. Si la cuenta no tiene fincas, muestra una lista vacía; el registro de nuevas fincas aún no está implementado en Android. Para probar este flujo sin mocks, usa una cuenta de pruebas con fincas existentes en el servidor de pruebas.

**Límite de seguridad actual:** el backend local revisado firma el JWT con una clave fija en el código y las rutas de fincas y ventas no verifican el token ni la pertenencia a la finca. El filtro móvil reduce errores de uso, pero no impide solicitudes directas a la API. Usa este flujo solo con cuentas y fincas de pruebas hasta corregir el servidor.

### Estructura del módulo de ventas

`ProductionScreen` y `CoffeeAnalyticsScreen` muestran el estado y comunican acciones del usuario. `SalesViewModel` carga ventas, guarda cambios y mantiene el estado de las pantallas durante los cambios de configuración de Android. La interfaz `SalesRepository` separa ese estado del acceso a datos. `RemoteSalesRepository` utiliza `CoffeeSalesApi` para traducir entre modelos Kotlin y JSON HTTP.

```text
Pantallas Compose → SalesViewModel → SalesRepository → API web
```
