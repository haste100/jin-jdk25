Jin (JDK 25 LTS Edition)
========================

Jin is a graphical chess client for the [Free Internet Chess Service](http://freechess.org) (FICS). It was originally written by [Alexander Maryanovsky](mailto:msasha@gmail.com) ([jinchess.com](http://jinchess.com), [SourceForge](http://sourceforge.net)) and later migrated to Gradle by [sjamesr/jin](https://github.com).

This fork (`jin-jdk25`) modernizes the build and runtime environment to run cleanly on modern Linux/Windows/macOS systems with **Java 25 LTS**:

* **JDK 25 LTS & Gradle 9.1.0:** Updated toolchain and build configuration to compile and run on modern Java without legacy JDK 8 dependencies.
* **Native JavaSound Audio:** Replaced outdated native LWJGL/OpenAL libraries with a built-in `JavaSoundAudioPlayer` (`javax.sound.sampled`), requiring zero external native libraries.
* **HiDPI Display Support:** Configured default JVM flags (`-Dsun.java2d.uiScale` and font anti-aliasing) for crisp rendering on high-resolution screens.

Requirements
============

* **Java Development Kit (JDK) 25** (e.g., Eclipse Temurin 25 or OpenJDK 25)
* **Git**

Getting Jin
===========

1. Clone this repository:
   ```bash
   git clone https://github.com
   cd jin-jdk25
   ```

Building and Running Jin
========================

This project uses the [Gradle Wrapper](https://gradle.org), so you do not need to install Gradle separately.

1. **Run directly via Gradle:**
   ```bash
   ./gradlew run
   ```
2. **Build a standalone distribution** (creates a ready-to-run launcher in `build/install/jin/bin/jin`):
   ```bash
   ./gradlew installDist
   ./build/install/jin/bin/jin
   ```

### HiDPI Scaling Adjustment
The default UI scale is set in `build.gradle` (`-Dsun.java2d.uiScale=1.5`). To override it temporarily when running the installed distribution, pass `JIN_OPTS`:
```bash
JIN_OPTS="-Dsun.java2d.uiScale=2.0" ./build/install/jin/bin/jin
```

Developing with Visual Studio Code
==================================

1. Install the **Extension Pack for Java** (`vscjava.vscode-java-pack`) in VS Code.
2. Open the `jin-jdk25` folder in VS Code — the Gradle extension will automatically import the project using the Gradle Wrapper and JDK 25.
3. Run or debug the main class `free.jin.JinApplication`.
