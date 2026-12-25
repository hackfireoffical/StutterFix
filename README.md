# StutterFix — Minecraft 26.4 Fabric port

This branch ports the original MIT-licensed StutterFix by **Wisecase2** to Minecraft 26.4 and Fabric Loader 0.20.1+.

The port keeps the configurable background worker count, worker priority cutoff, client render-thread priority, integrated-server priority, and the in-game Options button.

## Requirements

- Minecraft 26.4
- Fabric Loader 0.20.1 or newer
- Java 25

Fabric API is not required by this port.

## Settings

Open **Options → StutterFix** in-game.

- **Worker threads count:** limits Minecraft's background worker pool. Fewer workers can reduce CPU contention but may slow chunk generation.
- **Worker priority cutoff:** workers at or above this worker ID use Java's minimum thread priority.
- **Render thread priority:** adjusts the client game/render thread priority.
- **Integrated server thread priority:** adjusts the single-player server thread priority.

The settings are stored in `config/stutterfix-config.json`. Set `hide_gui` to `true` to hide the Options button.

The old Remove Yield option is not included in this port because the 26.4 client loop no longer has the old injection target. This port does not promise to eliminate stutter caused by garbage collection, storage latency, or GPU bottlenecks.

## Build

Run:

```sh
./gradlew build
```

GitHub Actions builds this branch on every push and uploads the JAR as an Actions artifact.

## Credits and license

Original mod and core idea: [Wisecase2/StutterFix](https://github.com/wisecase2/StutterFix). This is an unofficial community port and is not endorsed by the original author. Licensed under MIT; see [LICENSE](LICENSE).
