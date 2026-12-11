# Bolsillo

App nativa de Android para registrar ingresos y egresos, ver totales por periodo y (en la Fase 2) llevar las cuentas por cobrar y por pagar. Uso personal, sin conexión, en español de México (MXN).

## Stack

Kotlin · Jetpack Compose + Material 3 · MVVM con capas `data` / `domain` / `ui` · Room · Hilt · Navigation Compose · DataStore · WorkManager · Vico · Gradle con version catalog.

## Compilar y probar

```bash
./gradlew assembleDebug        # APK en app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # pruebas de dominio y de Room (Robolectric)
```

Cada push a `main` corre lo mismo en GitHub Actions y deja el APK como artefacto `bolsillo-debug-apk`.

## Reglas del dinero

- Montos en `Long` (centavos). Intereses con `BigDecimal` y `HALF_EVEN`.
- Fechas con `java.time` en `America/Mexico_City`; la semana empieza en lunes.

## Licencias

Fuentes Space Grotesk e Inter bajo SIL Open Font License (ver `licenses/`).
