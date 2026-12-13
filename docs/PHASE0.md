# Fase 0 — Reconocimiento del fork

Fecha: 2026-12-12
Fork: `MrKiGg/Workout-Tracker` (de `simonalveteg/Workout-Tracker`), rama `main`.
Plan general: ver `docs/EVA_UI_PLAN.md`.

## Resumen

El proyecto es pequeño y moderno: un solo módulo `:app`, 4 destinos de
navegación, ViewModels con `StateFlow` + eventos, Room con un DAO único y un
temporizador como servicio en primer plano. El rediseño Eva puede limitarse a
la capa de presentación, con dos excepciones anotadas abajo (serie completada
y métricas de inicio).

## Toolchain verificado

| Pieza | Valor |
|---|---|
| Android Gradle Plugin | 8.13.2 |
| Kotlin / plugin Compose | 2.1.0 |
| KSP | 2.1.0-1.0.29 |
| Gradle (wrapper) | 8.14.3 |
| JDK / jvmTarget | 17 |
| compileSdk / targetSdk / minSdk | 36 / 35 / 28 |
| Compose BOM | 2025.11.01 |
| Material 3 | 1.5.0-alpha09 (fijado por encima del BOM) |
| Navigation Compose | 2.9.6 |
| Hilt | 2.54 |
| Room | 2.6.1 |
| namespace / applicationId | `com.alveteg.simon.workouts` |
| versionName | 0.2.0 |

Build scripts Groovy sin version catalog. Debug usa
`applicationIdSuffix ".debug"` («Workouts Debug»). Release tiene minify y un
signingConfig que apunta a `app/signing/workout-keystore.jks`, que no está en
el repo: `assembleRelease` no funcionará en CI hasta configurar secretos.

## Estructura

Base: `app/src/main/java/com/alveteg/simon/workouts/`

- `MainActivity.kt`, `GymApp.kt` (@HiltAndroidApp, notificaciones, WorkManager)
- `db/` y `db/entities/`: Room, DAO, repositorios, preferencias, seed
- `di/AppModule.kt`: providers Hilt
- `timer/TimerService.kt`: servicio del temporizador
- `ui/`: `NavHost.kt`, `UiState.kt`, subpaquetes `home/`, `session/`
  (con `components/`, 14 archivos), `exercisepicker/`, `settings/`,
  `theme/` y `datetimedialog/` (diálogo fecha/hora propio)
- `utils/`: rutas, eventos, conversores, fuzzy search
- `worker/SessionReminderWorker.kt`: recordatorio de sesión activa

## Pantallas y navegación

Solo 4 destinos (Navigation Compose, con `SharedTransitionLayout` experimental):

| Ruta | Pantalla |
|---|---|
| `home` | `HomeScreen` |
| `session/{session_id}` | `SessionScreen` |
| `exercisePicker/{session_id}` | `ExercisePickerScreen` |
| `settings` | `SettingsScreen` |

No hay pantalla de estadísticas: historial y gráfica (Vico) viven en el
bottom sheet de ejercicio (`ExerciseBottomSheet.kt`, `SetHistory.kt`).

## ViewModels

Patrón uniforme: `@HiltViewModel`, `StateFlow` de estado, `Channel<UiEvent>`
para navegación/efectos y `onEvent(Event)` con sealed classes por pantalla.

- **HomeViewModel**: `sessions`, `tagline` (sesiones recientes frente a
  `targetFrequency`), `greeting`. Eventos: abrir sesión, nueva sesión,
  abrir ajustes.
- **SessionViewModel**: `session`, `exercises` con sets, `muscleGroups`.
  Eventos de sets/ejercicios, reordenar, tiempos de inicio/fin y los 4 del
  temporizador.
- **PickerViewModel**: ejercicios filtrados (fuzzy + músculo/equipamiento),
  selección y búsqueda.
- **SettingsViewModel**: preferencias (frecuencia objetivo, unidad kg/lb,
  tema, dynamic color), export/import de la base de datos y borrado total.

## Datos y temporizador

- Entidades Room: `Session`, `Exercise`, `SessionExercise` (FK CASCADE,
  orden, comentario) y `GymSet` (reps, peso, tiempo, distancia, RPE 1–10).
  **`GymSet` no tiene flag de «completada»**: el checklist Eva tendrá que
  derivarlo (reps/peso rellenos) o migrar el esquema.
- BD versión 5, `exportSchema=true`, migraciones 2→3, 3→4 y AutoMigration 4→5.
- DAO único (`GymDAO.kt`) con Flows y CRUD; repositorio que lo envuelve.
- Preferencias DataStore: `targetFrequency` (def. 2, útil para el
  SYNCHRO RATIO semanal), unidad, tema, dynamic color.
- Seed desde `res/raw/exercises.json` al crear la BD.
- Temporizador: `TimerService` en primer plano (`specialUse`),
  `CountDownTimer` de 1 s, 60 s por defecto, incrementos de 15 s, estado a
  la UI por broadcast y notificación con alerta al terminar. La UI actual es
  `TimerBar.kt`. El rediseño debe tocar solo la presentación.

## Tema actual

- Material3 con esquemas claro/oscuro, `AppTheme` LIGHT/DARK/SYSTEM y
  dynamic color opcional.
- Paleta cálida naranja/ámbar, cercana al naranja Eva.
- Archivo / Archivo Black vía Google Fonts descargables (en CI puede caer a
  fuente por defecto: ojo con las capturas automáticas).
- Mezcla Material2/Material3: `Shape.kt` usa shapes M2 y `datetimedialog`
  es código tipo Material Dialogs.

## Pruebas existentes

Prácticamente ninguna: un unit test de ejemplo (`2+2=4`) y un instrumentado
que afirma un paquete antiguo (`com.example.android.january2022`) que no
coincide con el applicationId actual. No incluir instrumentados en CI hasta
corregirlo.

## Licencia

Sin archivo `LICENSE` en la raíz y sin `.github`. El README dice que el
proyecto es open source e invita a hacer fork y enviar PRs, pero eso no es
una licencia formal: antes de publicar APKs fuera de GitHub conviene pedir
permiso al autor o mantener el fork personal sin redistribución.

## Decisiones que esto desbloquea / riesgos

1. CI fase 0: JDK 17 + `platforms;android-36`, `testDebugUnitTest`, lint
   (no bloqueante al principio) y `assembleDebug` con APK como artefacto.
2. No tocar dependencias en los PR de UI: Material3 alpha y APIs
   experimentales (expressive, shared transitions) son frágiles ante bumps.
3. Serie completada y métricas de inicio (volumen, racha) necesitan
   derivación o cálculo nuevo; el objetivo semanal ya existe.
4. Tema Eva frente a preferencias actuales claro/oscuro/dynamic color:
   decidir si Eva sustituye a `AppTheme` o convive como opción.
5. Superficies difíciles: `datetimedialog`, bottom sheets M3, gráfica Vico,
   reordenar por arrastre y shared transitions.
6. Export/import de BD: cambiar applicationId o esquema afecta a los datos.

## No verificado todavía

Que compile en CI (es justo lo que prueba el PR de esta fase), resultado de
lint sobre el código original y comportamiento en dispositivo.
