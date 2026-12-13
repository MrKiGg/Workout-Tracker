# Plan detallado: Workout Tracker con UI Evangelion

Fecha: 2026-12-12
Estado: planificación, antes de crear el fork o conectar GitHub.

## 1. Objetivo

Crear un fork de [simonalveteg/Workout-Tracker](https://github.com/simonalveteg/Workout-Tracker)
—app Android en Kotlin/Jetpack Compose con MVVM, Room y Dagger Hilt— y sustituir su
interfaz Material 3 por una interfaz nativa en Compose inspirada en
[Evangelion UI](https://www.ff.bio/ui/evangelion): paneles de telemetría, alarmas,
estados técnicos y estética de sala de control NERV.

Todo el flujo de trabajo será desde GitHub, sin Android Studio:

- Fork y ramas en GitHub.
- Desarrollo asistido por Miku sobre el repositorio conectado.
- Revisión mediante pull requests.
- Compilación, pruebas y APK generados con GitHub Actions.
- Revisión visual mediante capturas automáticas y el APK instalado en el móvil.

## 2. Decisión técnica principal

Evangelion UI es una biblioteca de componentes **React**; Workout Tracker es
**Jetpack Compose**. No se copiarán componentes React ni se meterá la UI en un WebView.

En su lugar:

1. Se conserva la capa de datos y dominio: Room, repositorios, ViewModels, Hilt y la
   lógica de sesiones/temporizador.
2. Se crea un sistema de diseño propio en Compose, `EvaTheme`, que recrea el lenguaje
   visual de Evangelion UI: colores, tipografía, paneles, barras de telemetría,
   estados, tablas técnicas y alarmas.
3. Se sustituye la presentación pantalla a pantalla, manteniendo los mismos estados
   y eventos de los ViewModels siempre que sea posible.

Ventajas: app nativa, rápida, offline, sin dependencias web y con la lógica ya probada
del proyecto original. El coste es que cada componente visual hay que construirlo en
Compose, no importarlo.

Alternativa descartada: reescribir la app en React/React Native para reutilizar los
componentes. Sería rehacer datos, navegación y temporizador, con más riesgo y sin
ganancia para el usuario.

## 3. Principios de diseño

1. **Entrenar manda.** La estética nunca puede hacer más lento registrar una serie.
   Objetivo: registrar peso/repeticiones con el mínimo número de toques y sin leer
   texto decorativo.
2. **Telemetría real, no decoración falsa.** Cada porcentaje, barra o estado debe salir
   de datos reales: progreso de la sesión, series completadas, volumen, racha,
   tiempo de descanso. Nada de cifras inventadas parpadeando.
3. **Claridad bilingüe.** Etiqueta funcional en español (o inglés, a decidir) como
   texto principal; el japonés y los códigos técnicos son acento visual secundario.
4. **Contraste y tamaño táctil.** Texto principal con contraste alto sobre negro,
   objetivos táctiles de al menos 48 dp, números grandes para leerlos de un vistazo
   entre series.
5. **Alarma con moderación.** El rojo y el parpadeo se reservan para fin de descanso,
   sesión sin guardar o errores. Si todo es alarma, nada es alarma.
6. **Movimiento sutil.** Transiciones cortas, barras que se llenan, contador que cambia.
   Sin animaciones que bloqueen la entrada de datos. Respetar la preferencia del
   sistema de reducir movimiento cuando sea viable.

## 4. Sistema de diseño `EvaTheme`

### 4.1 Temas

Evangelion UI ofrece tres temas (Original, Modern, Mono). Plan:

- **MVP: un solo tema**, recomendación: **Original** (negro/naranja/rojo/verde),
  porque es el más reconocible.
- La arquitectura de tokens dejará la puerta abierta a Modern y Mono como variantes
  seleccionables en ajustes en una fase posterior.

### 4.2 Tokens de color propuestos (tema Original)

Valores de partida, a ajustar con capturas reales:

| Token | Valor | Uso |
|---|---|---|
| `background` | `#050505` | Fondo general |
| `panel` | `#0D0D0B` | Fondo de paneles |
| `panelAlt` | `#161511` | Paneles secundarios / filas alternas |
| `line` | `#3A3524` | Bordes y separadores |
| `primary` (naranja) | `#FF7A00` | Acentos, títulos técnicos, selección |
| `primaryBright` | `#FFB000` | Valores destacados, temporizador |
| `alert` (rojo) | `#E60012` | Alarmas, fin de descanso, errores |
| `ok` (verde) | `#3DDC84` o verde terminal `#00C853` | Completado, NOMINAL |
| `textPrimary` | `#F5EFE0` | Texto principal (blanco cálido) |
| `textSecondary` | `#A79F8D` | Etiquetas y metadatos |
| `textDisabled` | `#5C574C` | Estados inactivos |

Reglas: nada de degradados suaves ni sombras Material; bordes rectos de 1 dp,
esquinas vivas o con corte diagonal en cabeceras de panel.

### 4.3 Tipografía

- **Números y datos:** fuente monoespaciada abierta (p. ej. JetBrains Mono, OFL),
  para temporizador, pesos, repeticiones y tablas.
- **Títulos/etiquetas:** sans condensada o grotesca abierta (p. ej. Archivo o
  Inter con tracking amplio y mayúsculas).
- **Japonés decorativo:** solo en etiquetas cortas; comprobar que la fuente del
  sistema lo renderiza bien antes de empaquetar una fuente JP completa (pesan mucho).
  Si hace falta, subconjunto de Noto Sans JP con solo los glifos usados.
- No usar fuentes propietarias asociadas a Evangelion. Todo con licencia abierta y
  atribución en el repositorio.

### 4.4 Componentes Compose a construir

Paquete sugerido: `ui/eva/` dentro del módulo `app`.

| Componente | Equivalente conceptual en Evangelion UI | Uso en la app |
|---|---|---|
| `EvaTheme` | Temas Original/Modern/Mono | Tokens de color, tipografía, formas |
| `EvaPanel` | Panel de telemetría | Contenedor base con borde y cabecera |
| `EvaPanelHeader` | Cabecera técnica bilingüe | Título + código + estado |
| `EvaStatusChip` | NOMINAL / ALERT / CRITICAL | Estado de sesión, serie o ejercicio |
| `TelemetryBar` | Barra de sincronización/energía | Progreso de sesión o semana |
| `EvaButton` | Botón de control | Acciones principales/secundarias/peligro |
| `EvaNumberField` | Entrada de datos técnica | Peso, repeticiones, duración |
| `EvaStepper` | Ajuste +/- de consola | Incrementos rápidos de peso/reps |
| `EvaChecklistRow` | Combat checklist | Serie completada / pendiente |
| `EvaDataTable` | Sector telemetry table | Historial y estadísticas |
| `EvaTimerDisplay` | ACTIVE TIME REMAINING | Temporizador de descanso/ejercicio |
| `EvaAlertBanner` | Alarma | Fin de descanso, errores, avisos |
| `EvaSegmentedControl` | Selector de modo | Filtros, pestañas, unidades |
| `EvaEmptyState` | Panel sin señal | Listas vacías con llamada a la acción |

Cada componente: `@Preview` con datos de ejemplo, estados (normal, seleccionado,
deshabilitado, error) y prueba de captura.

### 4.5 Iconografía

- Iconos Material existentes recoloreados al estilo Eva para no perder claridad.
- Nada de logos oficiales de Evangelion/NERV ni ilustraciones de la serie.
- Icono de la app nuevo: motivo geométrico abstracto (hexágono/panel/alerta) en
  naranja sobre negro.

## 5. Pantallas: traducción al lenguaje Eva

Inventario basado en el README y las capturas del proyecto (Home, Session bloqueada,
Session activa, Picker, Exercise bottom sheet). La fase 0 confirmará el inventario
real en el código antes de tocar nada.

### 5.1 Inicio / lista de sesiones (Home)

- Cabecera: `TRAINING LOG // 訓練記録` + fecha y estado general.
- Panel superior de telemetría semanal:
  - `SYNCHRO RATIO` = sesiones completadas esta semana frente al objetivo semanal
    (si no hay objetivo definido, mostrar sesiones y volumen sin porcentaje inventado).
  - Volumen total, tiempo entrenado y racha como lecturas secundarias.
- Lista de sesiones como registro técnico: código de sesión (fecha), duración,
  ejercicios, volumen y chip de estado (`COMPLETED`, `IN PROGRESS`).
- Botón principal grande: `START SESSION // 開始`.
- Estado vacío: panel `NO SIGNAL` con botón para crear la primera sesión.

### 5.2 Sesión activa

La pantalla crítica; debe ser usable con las manos cansadas.

- Cabecera con cronómetro de sesión y estado `ACTIVE`.
- Cada ejercicio como panel/sector: código (`EX-01`), nombre claro, grupo muscular.
- Series como filas de checklist: número, peso, repeticiones, marca de completada.
  Edición con `EvaNumberField` + steppers de incremento rápido.
- Barra de progreso de la sesión: series completadas / totales.
- Acciones: añadir serie, añadir ejercicio, terminar sesión (`TERMINATE SESSION`
  con confirmación si quedan series sin completar).
- Al completar una serie: se marca en verde y puede arrancar el descanso
  automáticamente si así lo hace ya la app o si se decide añadirlo.

### 5.3 Sesión bloqueada / resumen

- Vista de solo lectura estilo informe final: duración, volumen, ejercicios,
  mejores series, comparativa con la sesión anterior del mismo tipo si los datos
  lo permiten.
- Estado `SESSION CLOSED // 終了` y opción de desbloquear/editar si el original
  lo permite.

### 5.4 Temporizador de descanso

- `EvaTimerDisplay` a pantalla completa o panel dominante:
  `ACTIVE TIME REMAINING // 活動限界まで` con cuenta atrás grande en mono.
- Barra de energía que se vacía; cambio a rojo en los últimos segundos.
- Controles: pausar, +15 s, saltar (`SKIP`).
- Al llegar a cero: alarma visual breve + vibración/sonido según ajustes del
  sistema y de la app. Debe funcionar con la pantalla apagada si el temporizador
  original ya lo soporta; si no, se anota como mejora separada, no se mezcla con
  el rediseño.

### 5.5 Selector de ejercicios (Picker)

- Buscador estilo consola: `SEARCH // 検索` con resultados en tabla técnica.
- Filtros por grupo muscular como `EvaSegmentedControl` o chips con código
  (`CHEST`, `BACK`, `LEGS`…).
- Cada fila: código, nombre, grupo y último peso usado si está disponible.
- Crear ejercicio personalizado con el mismo lenguaje visual.

### 5.6 Detalle de ejercicio (bottom sheet)

- Panel inferior estilo consola: historial reciente en `EvaDataTable`, mejor marca,
  gráfica simple de progresión (línea/barras naranjas sobre negro).
- Acciones: añadir a la sesión, editar, eliminar (con confirmación).

### 5.7 Historial y estadísticas

- Gráficas de volumen/frecuencia estilo «power draw»: barras por semana, línea de
  progresión por ejercicio.
- Tabla de sectores por grupo muscular: sesiones, volumen y estado de equilibrio
  (solo si el cálculo es defendible con los datos existentes).

### 5.8 Ajustes (si existen o se añaden)

- Tema (Original/Modern/Mono, fase posterior), unidades kg/lb, duración de
  descanso por defecto, sonido/vibración del temporizador, objetivo semanal.
- Sección «About» con atribuciones: proyecto original, Evangelion UI y licencias.

## 6. Qué se toca y qué no

**No se toca (salvo bug o necesidad de UI):**

- Esquema Room y migraciones.
- Repositorios y lógica de negocio.
- ViewModels: se reutilizan sus estados y eventos.
- Hilt y estructura de módulos.

**Se toca:**

- Tema y componentes (`ui/eva/` nuevo).
- Composables de pantalla: misma lógica, nueva presentación.
- Recursos: colores, fuentes, icono, nombre de la app.
- CI en `.github/workflows/`.
- README del fork con capturas, atribuciones y cómo descargar el APK.

**Regla de oro:** si una pantalla necesita datos que el ViewModel no expone
(p. ej. objetivo semanal), se añade de forma mínima y probada, en un PR separado
del rediseño visual.

## 7. Flujo GitHub sin Android Studio

### 7.1 Repositorio

1. Fork de `simonalveteg/Workout-Tracker` en la cuenta del usuario.
2. Conectar GitHub con Miku y dar acceso solo a ese fork.
3. Rama principal del fork protegida en la práctica: todo entra por PR.
4. Ramas por fase: `ci/android-build`, `eva/theme`, `eva/home`, `eva/session`,
   `eva/timer`, `eva/picker`, `eva/stats`, `release/setup`.
5. Mantener `upstream` para poder sincronizar mejoras del proyecto original;
   los conflictos se concentrarán en la capa de UI, asumible.

### 7.2 Integración continua (GitHub Actions)

Workflow `android.yml` en cada push y PR:

- Checkout + JDK compatible con el proyecto (se confirma en la fase 0 leyendo
  los `build.gradle`).
- Caché de Gradle.
- `./gradlew test` (pruebas unitarias).
- `./gradlew lintDebug`.
- `./gradlew assembleDebug`.
- Subida del APK como artefacto descargable.
- Pruebas de captura (screenshot tests) con Roborazzi o Paparazzi: generan PNG
  de cada pantalla/componente y se suben como artefactos para revisión visual.
  La elección entre ambos se hace en la fase 0 según compatibilidad con las
  versiones de Compose/Kotlin del proyecto.

Workflow `release.yml` al crear una etiqueta `v*`:

- Compila `assembleRelease` (y/o `bundleRelease`).
- Firma con keystore guardado en secretos de GitHub Actions
  (`KEYSTORE_BASE64`, contraseñas en secretos; nunca en el repo).
- Publica el APK en GitHub Releases con notas de cambios.

### 7.3 Revisión visual sin emulador

1. Capturas automáticas de cada PR (artefactos PNG).
2. APK debug descargable para probar en el móvil real: gestos, teclado,
   temporizador con pantalla apagada, legibilidad entrenando.
3. Comentarios del usuario en el PR o en este chat; Miku itera sobre la misma rama.

Limitación aceptada: sin emulador local, los fallos de interacción fina se detectan
en el móvil real. Para este proyecto es un intercambio razonable.

## 8. Fases y pull requests

### Fase 0 — Reconocimiento (sin cambios visuales)

- Inventario real de pantallas, navegación, ViewModels y estados.
- Versiones: Kotlin, Compose, AGP, JDK, minSdk/targetSdk.
- Confirmar licencia del proyecto original (en la raíz no se vio `LICENSE`;
  el README dice open source: hay que verificarlo antes de redistribuir).
- Confirmar que el proyecto compila tal cual en CI.
- **Entregable:** nota de hallazgos + PR solo de CI con APK del original.
- **Aceptación:** Actions verde y APK original instalable.

### Fase 1 — CI y capturas

- Workflow completo (test + lint + APK + artefactos).
- Screenshot tests de las pantallas actuales como línea base.
- **Aceptación:** cada PR muestra estado y deja APK + capturas.

### Fase 2 — Sistema de diseño

- `EvaTheme`, tokens, fuentes, componentes base con previews y capturas.
- Pantalla interna de catálogo de componentes (solo debug) para revisarlos juntos.
- **Aceptación:** catálogo visual aprobado por el usuario antes de tocar pantallas.

### Fase 3 — Inicio y navegación

- Home con telemetría semanal y lista de sesiones Eva.
- Cabeceras, barras y estados vacíos.
- **Aceptación:** flujo crear/abrir sesión intacto; capturas aprobadas.

### Fase 4 — Sesión activa y temporizador

- La fase más delicada: registro de series, steppers, checklist, descanso.
- Pruebas unitarias de cualquier lógica tocada; prueba en móvil real obligatoria.
- **Aceptación:** entrenar una sesión completa sin fricción añadida frente al original.

### Fase 5 — Selector, detalle, historial y estadísticas

- Picker, bottom sheet de ejercicio, gráficas y tablas.
- **Aceptación:** todas las pantallas con lenguaje Eva coherente.

### Fase 6 — Identidad y publicación

- Nombre, icono, `applicationId` nuevo si debe coexistir con la app original,
  README con capturas y atribuciones, licencia del fork.
- Release firmada en GitHub Releases.
- **Aceptación:** APK de release instalable y actualizable sobre sí mismo.

### Fase 7 — Extras opcionales (solo si apetece)

- Temas Modern y Mono seleccionables.
- Objetivo semanal configurable y SYNCHRO RATIO real.
- Widget de pantalla de inicio estilo panel Eva.
- Sonidos de alarma opcionales (generados, sin audio de la serie).
- Exportar/importar datos si el original no lo tiene.

## 9. Pruebas

- **Unitarias existentes:** deben seguir verdes en cada PR.
- **Capturas:** cada componente y pantalla, en estados clave (vacío, activo,
  completado, error, temporizador en alarma).
- **Manuales en móvil:** sesión completa, descanso con pantalla apagada,
  rotación, teclado numérico, texto grande del sistema, modo avión (offline).
- **Accesibilidad:** contraste, tamaños táctiles, etiquetas para lector de pantalla
  en acciones principales, no depender solo del color para el estado
  (chip con texto además de color).

## 10. Licencias y propiedad intelectual

- Evangelion UI se declara MIT en su página: se puede recrear su lenguaje visual
  con atribución. Aun así, se documentará la inspiración en el README.
- Workout Tracker: verificar licencia antes de publicar APKs fuera de GitHub.
  Si no hay licencia clara, opciones: pedir permiso al autor, mantener el fork
  personal sin redistribución pública, o limitarse a contribuir el tema como PR
  al proyecto original.
- Evangelion/NERV son marcas de sus titulares: proyecto de fan, sin logos ni
  assets oficiales, sin uso comercial y con aviso de no afiliación en el README
  y en «About».

## 11. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| La UI Eva densa perjudica la usabilidad entrenando | Principio 1, pruebas en móvil real, números grandes, pocos toques |
| El proyecto original no compila con CI moderno | Fase 0 lo detecta antes de invertir en diseño; actualizar toolchain en PR separado |
| Conflictos al sincronizar con upstream | Cambios concentrados en `ui/`; sincronizar poco y con PRs pequeños |
| Fuentes JP pesadas o mal renderizadas | Etiquetas cortas, fuente del sistema o subconjunto |
| Licencia del original no clara | Verificar en fase 0; no redistribuir hasta resolverlo |
| Capturas que no reflejan el móvil real | APK debug en cada PR y prueba manual en fases clave |

## 12. Decisiones que necesita el usuario

1. **Tema inicial:** Original (recomendado), Modern o Mono.
2. **Idioma de etiquetas:** español principal con acentos JP/EN, o todo en inglés
   técnico como la referencia.
3. **Nombre de la app:** p. ej. «EVA Workout», «NERV Training Log» o mantener
   «Workouts» con subtítulo. (Ojo con marcas si se publica.)
4. **Coexistencia:** ¿`applicationId` nuevo para instalarla junto a la original,
   o sustituirla?
5. **Objetivo semanal:** ¿quieres definir sesiones/semana para que el
   SYNCHRO RATIO sea un porcentaje real?
6. **Alcance del MVP:** ¿solo rediseño visual, o también alguna función nueva
   de la fase 7?

## 13. Definición de «terminado» para el MVP

- Todas las pantallas existentes con UI Eva coherente.
- Misma funcionalidad que el original, sin regresiones conocidas.
- CI verde con APK y capturas en cada PR.
- Release firmada descargable desde GitHub.
- README con capturas, atribuciones y aviso de proyecto de fan no afiliado.
