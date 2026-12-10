# Llista de la compra

Projecte Android de Xavier Hijós i Javier Santos per al DevChallenge2 del Projecte Intermodular de DAM2. L’objectiu és crear una aplicació per gestionar la llista de la compra.

## Estat del projecte

L’aplicació permet iniciar sessió, crear i compartir llistes de la compra, gestionar-ne les categories i marcar els productes com a completats. Inclou un catàleg de productes i suggereix categories a partir del nom del producte.

## Tecnologies

| Tecnologia | Ús al projecte |
| --- | --- |
| Kotlin, Jetpack Compose i Material 3 | Interfície, tema i navegació entre pantalles. |
| Gradle amb Kotlin DSL | Configuració de la compilació, dependències i proves. |
| Firebase Authentication i Cloud Firestore | Autenticació i desament de llistes, categories i productes. La configuració de Google Services es troba a `app/google-services.json`. |
| AndroidX Credential Manager i Google ID | Inici de sessió amb Google. |

## Estructura del codi

- [`MainActivity.kt`](app/src/main/java/org/insbaixcamp/llistadelacompra/MainActivity.kt) és el punt d’entrada i [`AppNavigation.kt`](app/src/main/java/org/insbaixcamp/llistadelacompra/ui/AppNavigation.kt) defineix la navegació.
- [`ui/theme/`](app/src/main/java/org/insbaixcamp/llistadelacompra/ui/theme/) defineix el tema de Compose, els colors i la tipografia.
- [`app/build.gradle.kts`](app/build.gradle.kts) i [`gradle/libs.versions.toml`](gradle/libs.versions.toml) defineixen la configuració del mòdul Android i les versions de les dependències.
- [`app/src/test/`](app/src/test/java/org/insbaixcamp/llistadelacompra/data/) conté els tests unitaris del catàleg, la classificació automàtica i la detecció de noms de llista duplicats.
