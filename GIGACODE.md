# GIGACODE — jin (JDK 25 LTS)

## Project
Jin — Swing-based GUI chess client for FICS/ICC/ChessClub. ~434 Java files, single application, no tests.

## Run / Build
```
./gradlew run              # launch app
./gradlew installDist      # standalone dist → build/install/jin/bin/jin
```
No separate Gradle install needed — wrapper included.

## JDK
**Java 25** required (toolchain in `build.gradle`). Do not default to JDK 8 or 11.

## Architecture
- `free.jin` — main app, session, connection manager, UI shell
- `free.jin.board` / `free.jin.console` / `free.jin.seek` / `free.jin.scripter` — feature modules (pref panels, ICS consoles, matchmaking, scripting)
- `free.chess` — chess engine layer: `Chess`, `Board`, `Piece`, `Move`, `Position`, variants
- `free.chess.variants.*` — Suicide, Atomic, FischerRandom, Kriegspiel, etc.
- `free.freechess` — ICS protocol abstraction (FICS, ICC, ChessClub connections)
- `free.util` — shared utilities: Swing widgets, audio players, image filters, I/O
- Audio: `JavaSoundAudioPlayer` (javax.sound.sampled) — no native deps

## Key files
- Entry point: `free.jin.JinApplication`
- JVM args (HiDPI): `-Dsun.java2d.uiScale=1.5` in `build.gradle`
- Override scale: `JIN_OPTS="-Dsun.java2d.uiScale=2.0" ./build/install/jin/bin/jin`
- Resources: `src/main/resources/` — `.properties` for localization, `pieces/`, `boards/`, `sound/`

## Conventions
- No test framework — do not add JUnit or expect tests to exist
- No linting/typecheck — `options.compilerArgs += ['-Xlint:none']` in build.gradle
- Encoding: UTF-8
- Package prefix: `free.*` (legacy from original jinchess.com)
- `.travis.yml` references JDK 8 — outdated, ignore

## Gotchas
- Some resources (piece sets, board skins) are ZIP archives loaded at runtime
- macOS-specific code: `os-specific/macosx/free/jin/MacOSXSpecific.java` + `ui.jar`
- Scripter module uses BeanShell (`bsh:2.0b5`) — deprecated API, do not refactor lightly
- Reflection-based plugin discovery (`org.reflections:reflections:0.9.12`)
