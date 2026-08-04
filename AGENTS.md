# libGDX Project Guidelines

## Core Tech Stack & Dependencies
* **Framework:** libGDX
* **Language:** Java 17+
* **Build System:** Gradle (use `./gradlew` commands)
* **Key Libraries to consider:** Ashley (ECS), VisUI (UI), Box2D (Physics)

## Project Architecture
* Follow the standard multi-module structure: `core`, `lwjgl3`, `android`, `html`, etc.
* Game state logic and rendering must happen in the `core` module.
* Platform-specific APIs are delegated to their respective modules and accessed via interfaces.

## libGDX Coding Conventions
* **Memory Management:** libGDX relies on manual memory management. Avoid object creation in the `render()` loop to prevent Garbage Collection (GC) spikes.
* **Disposal:** Always implement `Disposable` for textures, sounds, and particle effects. Explicitly call `.dispose()` when they are no longer needed.
* **Math & Vectors:** Reuse static vector and matrix objects (e.g., `Vector2.tmp`) rather than instantiating `new Vector2()` during gameplay.
* **Asset Loading:** Use `AssetManager` to load and unload assets asynchronously to prevent game freezing.
* **Input Handling:** Use `Gdx.input.setInputProcessor()` to handle touch and keyboard events. Chain multiple `InputProcessors` using `InputMultiplexer`.

## Common Commands (Desktop Focus)
* Clean and build project: `./gradlew desktop:dist`
* Run the game: `./gradlew desktop:run`
* Test compilation: `./gradlew compileJava`
* Check for outdated dependencies: `./gradlew dependencyUpdates`

## What to Avoid
* Never create heavy objects (e.g., `SpriteBatch`, `ShapeRenderer`) inside the render loop.
* Do not use standard Java `Thread.sleep()` inside libGDX core code; use Timers or Actions instead.
* Never call `Gdx.app.exit()` directly; instead, use `Gdx.app.postRunnable` to queue it safely.
* Avoid using reflection since it is not supported by the `html` platform.
