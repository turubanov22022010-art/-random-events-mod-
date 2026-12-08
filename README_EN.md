# Random Events

**Random Events** is a Minecraft 1.21.1 NeoForge mod focused on unpredictable single-player survival. It adds **150 registered events** that vary the flow of a world through hostile encounters, survival challenges, exploration objectives, movement trials and temporary effects.

## Features

- 150 registered events with unique IDs.
- Automatic event scheduler with fixed or randomized intervals.
- Scheduler state and event settings saved with world data.
- Per-event enable/disable controls.
- Configurable selection weight for each event.
- Cleanup for temporary entities and restoration of effects captured before an event.
- Russian and English localization.
- A lightweight FPS/coordinates HUD that can be disabled in the config.
- A dedicated icon for the Minecraft Mods list.

## Installation

1. Install Minecraft 1.21.1 and a compatible NeoForge 21.1.x build.
2. Place the Random Events JAR in your `mods` folder.
3. Launch the NeoForge profile.

The mod is designed primarily for single-player. Back up important worlds before testing development builds.

## Commands

All commands use the `/rev` root.

| Command | Purpose |
|---|---|
| `/rev start` | Start the scheduler |
| `/rev stop` | Stop the scheduler and end the active event |
| `/rev pause` | Toggle scheduler pause |
| `/rev skip` | End the active event and attempt to start another |
| `/rev trigger <id>` | Trigger a specific event manually |
| `/rev list` | List registered event IDs |
| `/rev status` | Show scheduler status |
| `/rev interval 30s` | Set a fixed interval |
| `/rev interval random 30s 5m` | Set a randomized interval |
| `/rev enable <id>` | Enable an event |
| `/rev disable <id>` | Disable an event |
| `/rev weight <id> <number>` | Set selection weight; 0 excludes the event from random selection |

Intervals accept seconds (`s`), minutes (`m`) and hours (`h`). The allowed range is 1 second to 10 hours. Settings-management commands require permission level 2.

## Configuration

NeoForge common config: `config/random_events-common.toml`. Options: `enabled` (scheduler toggle), `hudEnabled` (FPS/coordinates HUD) and `intervalTicks` (default interval in ticks).

## Building from source

Requirements: Java 21.

```bash
./gradlew build
```

The built JAR is placed in `build/libs/`.

## License

This project is distributed under the MIT License. See `LICENSE` for the full text.

## Quality status

CI verifies compilation and JAR packaging. This does not replace in-game testing. Before a public release, test all event mechanics, world save/load, dimension changes and event behavior during real survival gameplay.
