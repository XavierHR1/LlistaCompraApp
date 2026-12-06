# Llista de la compra

Projecte Android de Xavier Hijós i Javier Santos per al DevChallenge2 del Projecte Intermodular de DAM2. L’objectiu és crear una aplicació per gestionar la llista de la compra.

## Estat del projecte

El prototip obre una interfície amb navegació adaptable i tres destinacions: `Home`, `Favorites` i `Profile`. En seleccionar-ne una, canvia l’element actiu i el contingut continua mostrant `Hello Android!`.

La gestió de productes i favorits, l’inici de sessió i el desament de dades són pendents d’implementar.

## Tecnologies

| Tecnologia | Ús al projecte |
| --- | --- |
| Kotlin, Jetpack Compose i Material 3 | Interfície, tema i navegació adaptable. |
| Gradle amb Kotlin DSL | Configuració de la compilació, dependències i proves. |
| Firebase i Google Services | Dependències d’Analytics, Authentication i Realtime Database, amb la configuració a `app/google-services.json`. |
| AndroidX Credential Manager i Google ID | Dependències disponibles per a la integració de l’inici de sessió amb Google. |

## Com executar-lo

Cal Android Studio compatible amb Android Gradle Plugin 9.4.1, l’SDK d’Android API 37 i un JDK 25 per al procés de Gradle. L’aplicació es pot instal·lar en un dispositiu o emulador amb Android 7.0 (API 24) o posterior.

1. Clona el repositori i obre’n l’arrel a Android Studio.
2. Selecciona un JDK 25 a la configuració de Gradle i sincronitza el projecte.
3. Selecciona la configuració `app` i un dispositiu o emulador, i prem **Run**.

Des de PowerShell, pots compilar l’APK de depuració i executar els tests unitaris amb el Gradle Wrapper del repositori:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

En macOS o Linux, executa `bash ./gradlew` amb les mateixes tasques. Per executar la prova instrumentada en un dispositiu o emulador connectat, utilitza la tasca `:app:connectedDebugAndroidTest`.

Les proves incloses són les de plantilla. El test unitari comprova una suma i la prova instrumentada comprova l’identificador del paquet.

## Estructura del codi

- [`MainActivity.kt`](app/src/main/java/org/insbaixcamp/llistadelacompra/MainActivity.kt) és el punt d’entrada i conté la navegació i la pantalla de mostra.
- [`ui/theme/`](app/src/main/java/org/insbaixcamp/llistadelacompra/ui/theme/) defineix el tema de Compose, els colors i la tipografia.
- [`app/build.gradle.kts`](app/build.gradle.kts) i [`gradle/libs.versions.toml`](gradle/libs.versions.toml) defineixen la configuració del mòdul Android i les versions de les dependències.
