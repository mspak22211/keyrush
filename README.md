# KEYRUSH

Client-side hotbar and offhand reaction trainer for Minecraft Java 1.21.11 (Fabric).

**The JAR is not built yet.** Use one of the two options below.

## Option A: build on GitHub (nothing to install)

1. Create a new repository on github.com.
2. Unzip this project. Choose **Add file > Upload files** and drag in everything *inside* the `keyrush` folder, then commit.
3. Check that `.github/workflows/build.yml` is in the repository. If it is missing, use **Add file > Create new file**, type that path as the name, and paste the file's contents.
4. Open the **Actions** tab and wait for **Build KEYRUSH** to finish.
5. A green run has a **keyrush-jar** download. Unzip it to get `keyrush-1.0.0+1.21.11.jar`.
6. A red run means a compile error. Copy the error text from the log and send it to Claude.

## Option B: build on Windows

1. Install JDK 21 (for example Eclipse Temurin 21).
2. Open Command Prompt in the `keyrush` folder.
3. Run:

        gradlew.bat build

4. The mod is `build\libs\keyrush-1.0.0+1.21.11.jar`.

The first build downloads Gradle, Minecraft and Fabric, so it needs internet.

## Install

1. Install Fabric Loader for Minecraft 1.21.11 (Java 21).
2. Put Fabric API for 1.21.11 and the KEYRUSH JAR in `.minecraft/mods`.
3. Launch the Fabric profile.
4. Open Options > Controls > Key Binds, find **KEYRUSH**, and assign **Toggle KEYRUSH Training**.
5. Join a world or server and press that key to start. Press it again to stop, and again to close the results.

Servers have their own rules about client mods, so check them before joining with this one.

## Notes

- Your real hotbar and offhand keys still act in the game, so offhand prompts really swap your items.
- Reaction time is measured when Minecraft processes input, so it is only precise to about one frame.
- Records are saved in `.minecraft/config/keyrush_stats.json`.

## Logic tests

Needs a Gson JAR (any 2.x):

    javac -d out -cp gson.jar src/main/java/com/keyrush/core/*.java logic-test/LogicTest.java
    java -cp "out;gson.jar" LogicTest

On Linux or macOS use `out:gson.jar`.
