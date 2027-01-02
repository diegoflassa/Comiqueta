# Comiqueta

Comiqueta is a premium comics viewer application for Android, designed for a modern and immersive reading experience with support for multiple archive formats.

## ✨ Features

### 📖 Reading Experience
- **Progress Persistence**: Never lose your place. Comiqueta automatically remembers the last page you read for every comic.
- **Immersive Mode**: Read without distractions. System bars are automatically hidden to maximize screen real estate.
- **Thumbnail Navigation**: Quickly jump to any page using the integrated thumbnail navigation bar.
- **Manga Mode (RTL)**: Read right to left, for one comic or by default: page turns, tap zones,
  two-page order, slider and thumbnails. A comic whose ComicInfo.xml says so opens that way.
- **Pinch-to-Zoom**: Smooth zooming and panning for detailed artwork with gesture-based navigation.
- **Fluid Page Turns**: Beautiful page-curl animations for a natural reading feel.
- **Page-Turn Sound**: An optional sound on each turn, off by default, with its own volume. It is synthesised by
  `tools/sound/generate_page_turn_sound.py`, so it carries no third-party licence.

### 📂 Library Management
- **Smart Organization**: Easily track your progress with visual indicators on comic covers and list items.
- **Metadata Extraction**: Automatic support for `ComicInfo.xml` ensures your library has accurate titles and details.
- **Archive Support**: Read your favorite comics in **CBZ**, **CBR**, **CB7**, **CBT**, and **PDF** formats.
- **External Storage Access**: Full support for SAF (Storage Access Framework) to organize comics across device storage.

## 🛠️ Tech Stack

- **Kotlin** 2.5.0 — Modern, expressive language for Android development.
- **Jetpack Compose** (2026.12.00) — Declarative UI framework with Material 3.
- **Kotlin Coroutines** 1.10.2 — Structured concurrency for smooth, non-blocking operations.
- **Hilt** 2.61 — Dependency injection framework for modular architecture.
- **Room** 2.8.5 — Local persistence with SQLite database.
- **Navigation Compose 3** 1.2.2 — Type-safe, modular navigation.
- **Firebase** (Crashlytics, Analytics, Performance) — Monitoring, analytics, and configuration management.
- **Timber** 5.0.1 — Logging abstraction layer.
- **Coil** 3.7.0 — Image loading and caching.
- **Apache Commons Compress** 1.28.0 — Archive extraction utilities.
- **JunRAR** 8.1.2 — RAR file format support.
- **PDF Renderer** — Built-in PDF rendering via PdfRenderer.

**Build Tools:**
- Gradle 9.9.4
- Java 21 toolchain
- KSP 2.3.16 for annotation processing
- Android Gradle Plugin 9.5.3

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Ladybug or later
- **Java 21** (required for toolchain)
- **Gradle 9.9.4** (included via wrapper)

### Build Instructions

1. **Clone and open the project:**
   ```bash
   git clone <repository-url>
   cd Comiqueta
   ```

2. **Sync Gradle:**
   Open the project in Android Studio and let Gradle sync automatically.

3. **Git hooks (once per clone):**
   ```bash
   pip install pre-commit
   pre-commit install
   ```

4. **Build Debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```
   APK output: `app/build/outputs/apk/debug/cmqt-app-<versionName>-debug.apk`

4. **Build Release APK:**
   ```bash
   ./gradlew assembleRelease
   ```
   _Note: signing is read from `keystore.properties`. Without the key on this machine, the APK comes out unsigned._

### Run on Device/Emulator

- **From Android Studio:** Run > Run 'app'
- **Via Gradle:**
  ```bash
  ./gradlew installDebug
  ```

## 🧪 Testing

### Run All Tests
```bash
./gradlew test
```

### Run Module Tests
```bash
./gradlew :feature-viewer:test
./gradlew :core:test
```

### Run Specific Test Class
```bash
./gradlew :feature-viewer:test --tests "...ViewerViewModelTest"
```

### Code Quality Checks

**Static Analysis (Detekt):**
```bash
./gradlew detekt
```

**Lint Analysis:**
```bash
./gradlew lint
```

CI (`.github/workflows/android-ci.yml`) runs detekt, ktlint and Android Lint on push. Scanner exclusions for Gradle-blind checks live in `.harness-score.json`.

**Code Coverage (Kover):**
```bash
./gradlew koverHtmlReport
```
Report output: `build/reports/kover/html/index.html`

## 📐 Architecture

Comiqueta follows **Clean Architecture** with **MVI (Model-View-Intent)** pattern per feature module:

**Module Structure:**
- **`:app`** — Entry point (`MainActivity`), navigation routing, application setup via Hilt.
- **`:core`** — Shared domain, data layer, DI container, navigation, theme, reusable UI components.
- **`:feature-viewer`** — Core reading experience: gestures, animations, page management.
- **`:feature-ads`** — Google AdMob integration for monetization.
- **`:build-logic`** — Gradle convention plugins for shared build configuration.

**MVI Contract (per feature):**
- `XxxUIState` — Immutable state data class
- `XxxIntent` — Sealed class for user actions
- `XxxEffect` — Sealed class for one-shot side effects via Channel
- `XxxViewModel : ViewModel()` — Hilt-injected; its screen is stateless, `XxxScreen(uiState, onIntent)`, so a preview or a test hands it state rather than a fake view model

**Data Layer:**
- **Room Database** with exported schemas
- **SAF (Storage Access Framework)** for external storage access
- **Repository pattern** for data abstraction
- **Flow-based reactive updates**

For detailed architecture documentation, see [ARCHITECTURE.md](conductor/rules/ARCHITECTURE.md).

## 📝 Development Guidelines

See [CORE_RULES.md](conductor/rules/CORE_RULES.md) for coding standards:

- **UI:** Use `ComiquetaTheme` tokens only — no hardcoded colors or dimensions.
- **Strings:** All user-facing strings in `res/strings.xml` only. Locales: EN, PT, ES, DE.
- **Logging:** Use `TimberLogger.logX(CLASS, "[TAG] msg")` — never `Log.x`.
- **IO:** Always use `DocumentFile` + `runCatching` + `Dispatchers.IO` for external storage.
- **Domain Layer:** Pure Kotlin with zero Android dependencies.
- **Interfaces:** Only where more than one implementation is used, or where the caller may not see the implementation's layer; a use case with one implementation is its class (CORE_RULES §5.4, ARCHITECTURE.md).
- **Navigation:** Nav3 with `@Serializable` keys in `core/navigation/Screen.kt`.

## 📚 Documentation

- **[Architecture](conductor/rules/ARCHITECTURE.md)** — Module graph, MVI pattern, navigation, data layer, key files.
- **[Rules](conductor/rules/CORE_RULES.md)** — Coding standards, build configuration, quality gates.
- **[Workflows](conductor/workflows/INDEX.md)** — Build, test, and distribution commands.

### Knowledge Items

Start at [`conductor/knowledge/INDEX.md`](conductor/knowledge/INDEX.md) and load **only** what the task
matches — the index exists so you never read the whole set.

- [KI-01: Viewer Pinch-to-Zoom Fix](conductor/knowledge/KI-01-VIEWER-PINCH-ZOOM-FIX.md) — Multi-touch gesture lifecycle fix
- [KI-02: Viewer Pinch-to-Zoom NaN State Corruption Fix](conductor/knowledge/KI-02-VIEWER-PINCH-ZOOM-NAN-FIX.md) — IEEE 754 floating-point edge case handling
- [KI-03: Token Audit & Pruning](conductor/knowledge/KI-03-TOKEN-AUDIT-AND-PRUNING.md) — Context optimization strategies
- [KI-04: Log Filters](conductor/knowledge/KI-04-LOG-FILTERS.md) — the catalogue of every `[Comiqueta][X]` log tag; **every new filter is added here in the same turn**
- [KI-05: Model Selection](conductor/knowledge/KI-05-MODEL-SELECTION.md) — which model a deferred task goes to
- [KI-06: Home Bottom Bar](conductor/knowledge/KI-06-HOME-BOTTOM-BAR.md) — the bar's geometry, and the rail that replaces it sideways
- [KI-07: Comic Archive Reader](conductor/knowledge/KI-07-COMIC-ARCHIVE-READER.md) — the five formats, page order, metadata
- [KI-08: Reading Progress](conductor/knowledge/KI-08-READING-PROGRESS.md) — what is saved, and when a comic counts as read
- [KI-09: Single Activation](conductor/knowledge/KI-09-SINGLE-ACTIVATION.md) — one action per tap
- [KI-10: Library Search](conductor/knowledge/KI-10-LIBRARY-SEARCH.md) — what a search matches
- [KI-11: Adaptive Layouts](conductor/knowledge/KI-11-ADAPTIVE-LAYOUTS.md) — the window model, columns, panes and folds
- [KI-12: Reader Controls](conductor/knowledge/KI-12-READER-CONTROLS.md) — bars, slider, reading modes, edges, sound
- [KI-13: Design System](conductor/knowledge/KI-13-DESIGN-SYSTEM.md) — every UI and UX decision; **read it before drawing a screen**

Also in `conductor/knowledge/`: [`TEST_COVERAGE.md`](conductor/knowledge/TEST_COVERAGE.md) (per-module
inventory and known gaps) and [`KI-AUTHORING.md`](conductor/knowledge/KI-AUTHORING.md) (the template — a KI is a
present-tense spec, never a changelog). The backlog of deferred work is kept locally and is not committed.

## 🔧 Troubleshooting

**Build fails with "Java 21 not found":**
- Install Java 21 or update `JAVA_HOME` environment variable
- Android Studio: File > Project Structure > SDK Location > Update JDK location

**APK crashes on startup:**
- Check logcat: `./gradlew logcat` or via Android Studio
- Ensure Firebase configuration (google-services.json) is present in `:app` module

**Navigation not working:**
- Verify `@Serializable` annotations on navigation keys in `core/navigation/Screen.kt`
- Check `NavDisplay.kt` for missing route mappings

## 📦 Distribution

### Firebase App Distribution (Debug)
```bash
powershell -File ./appDistributionUploadDebug.ps1
```

### Firebase App Distribution (Release)
```bash
powershell -File ./appDistributionUploadRelease.ps1
```

### Signing in CI

A push to `main` builds the release on GitHub and needs the signing key there. It is kept in two repository secrets
(Settings > Secrets and variables > Actions), each one a file of this folder in base64:

| Secret | File |
|---|---|
| `KEYSTORE_BASE64` | `keystore.jks` |
| `KEYSTORE_PROPERTIES_BASE64` | `keystore.properties`, as it is |

This puts one of them in the clipboard, ready to paste. Clear the clipboard afterwards, and never commit either file:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\keystore.jks")) | Set-Clipboard
```

Without both secrets the run stops before it builds the release.

## ⚙️ Build Configuration

Every SDK level, version and application id lives in one Kotlin object rather than in the module build
files: `build-logic/src/main/java/dev/diegoflassa/buildLogic/Configuracoes.kt`. Change it there, not in
`app/build.gradle.kts`.

| Setting | Value |
|---|---|
| `APPLICATION_ID` | `dev.diegoflassa.comiqueta` |
| `MINIMUM_SDK` | 29 (Android 10) |
| `COMPILE_SDK` / `TARGET_SDK` | 37.1 / 37 |
| Java / JVM target | 21 |
| Kotlin | 2.5.0 |

**`VERSION_NAME` is raised by hand for each release.** A debug build adds its build number to it.

**`VERSION_CODE` auto-increments on build** and is persisted to a properties file — it is not a constant
you edit by hand, and a build will change it under you. In CI it comes from the number of the run. Convention plugins in `build-logic/` (`android-
application-convention`, `android-library-convention`, `detekt-convention`) apply this to every module,
which is why individual build files stay nearly empty.

## 🧭 Project Family

Comiqueta, **Slotify** and **BipSale** are maintained by one developer and share a single AI-workflow
rule set. [`conductor/rules/CORE_RULES.md`](conductor/rules/CORE_RULES.md) §14 is binding: when a
**shared** rule changes in one repo, the same change lands in the other two in the same turn. The three
trees are structurally identical, so the same relative path is the counterpart in each.

| Project | What it is | Platform | Package |
|---|---|---|---|
| **Slotify** | Salon/clinic scheduling — agenda, customers, packages, stock | Kotlin Multiplatform (Android + iOS) | `br.com.slotify` |
| **Comiqueta** | Comics viewer with multi-format archive support | Android | `dev.diegoflassa.comiqueta` |
| **BipSale** | QR-code point of sale, offline-first with Excel export | Android | `dev.diegoflassa.bipsale` |

**Shared** — change one, change all three: stability, git safety, token economy, code style, KI-sync
discipline, planning protocol, log-filter format, composable extraction, string-resource ownership, the
regression-test rule, the changelog rule, and everything in `AI_BEHAVIOR.md` and `GRADLE_RULES.md`.

**Not shared** — adapt or omit, never copy: module graphs, DI framework, logging API, persistence, build
types, locale sets, and everything in `ARCHITECTURE.md`. Slotify is Kotlin Multiplatform on Koin;
Comiqueta and BipSale are Android-only on Hilt.

## 📄 License

This project is proprietary software. All rights reserved. See [`LICENSE`](LICENSE).

## 👨‍💻 Contributing

Follow the coding standards in [CORE_RULES.md](conductor/rules/CORE_RULES.md) and ensure all tests pass before submitting changes.
