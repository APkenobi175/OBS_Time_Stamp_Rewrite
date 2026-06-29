# OBS Sessions

A desktop companion for OBS Studio. Mark timestamps during recording via button or global hotkey, optionally with comments. Saves session data as JSON files alongside your recordings.

Built with Kotlin + Compose Multiplatform Desktop.

## Requirements

- JDK 21+
- OBS Studio with WebSocket server enabled (v5+)

## Run

```
./gradlew run
```

## Test

```
./gradlew test
```

## Package

```
./gradlew packageMsi
```

Output will be in `build/compose/binaries/main/msi/`.

## Configuration

Settings are stored in `%APPDATA%\RoxmaStudiosLLC\OBSSessions\config.json` (compatible with the Python version). Default OBS connection: `localhost:4455`.

Session files are wire-compatible with the original Python app's JSON format.
