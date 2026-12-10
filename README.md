# Llista de la compra

Projecte Android de Xavier Hijós i Javier Santos per al DevChallenge2 del Projecte Intermodular de DAM2. L’objectiu és crear una aplicació per gestionar la llista de la compra.

## Estat del projecte

El prototip obre una interfície amb navegació adaptable i tres destinacions: `Home`, `Favorites` i `Profile`. En seleccionar-ne una, canvia l’element actiu.

La gestió de productes i favorits, l’inici de sessió i el desament de dades són pendents d’implementar.

## Tecnologies

| Tecnologia | Ús al projecte |
| --- | --- |
| Kotlin, Jetpack Compose i Material 3 | Interfície, tema i navegació adaptable. |
| Gradle amb Kotlin DSL | Configuració de la compilació, dependències i proves. |
| Firebase i Google Services | Dependències d’Analytics, Authentication i Realtime Database, amb la configuració a `app/google-services.json`. |
| AndroidX Credential Manager i Google ID | Dependències disponibles per a la integració de l’inici de sessió amb Google. |

## Estructura del codi

- [`MainActivity.kt`](app/src/main/java/org/insbaixcamp/llistadelacompra/MainActivity.kt) és el punt d’entrada i conté la navegació i la pantalla de mostra.
- [`ui/theme/`](app/src/main/java/org/insbaixcamp/llistadelacompra/ui/theme/) defineix el tema de Compose, els colors i la tipografia.
- [`app/build.gradle.kts`](app/build.gradle.kts) i [`gradle/libs.versions.toml`](gradle/libs.versions.toml) defineixen la configuració del mòdul Android i les versions de les dependències.
