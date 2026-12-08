# Random Events

**Random Events** is a large random-event mod for **Minecraft 1.21.1 + NeoForge 21.1.x**. It turns single-player survival into a changing series of challenges: events occur over time and ask the player to adapt, fight, explore, and complete special objectives.

<p align="center">
  <strong>200 events · 150 standard + 50 epic · English / Русский</strong>
</p>

> **Download note:** the published `v1.0.0` release is the previous 150-event build. The full 200-event catalog is part of version `2.0.0`, which has not been published yet. Do not use `v1.0.0` if you need all 200 events.

## Features

- **200 unique events**, each with its own ID.
- **150 standard events** and **50 epic challenges** with multi-stage mechanics.
- Automatic scheduler with fixed or randomized intervals.
- Manually trigger any event by ID.
- Enable or disable events individually.
- Configure each event's random-selection weight.
- Scheduler state and event settings persist in world data.
- Temporary entities and effects are cleaned up when events end; supported mechanics restore modified world state.
- Russian and English localization.
- Compact FPS and coordinates HUD with a config toggle.
- Custom epic creatures, models, animations, and assets powered by GeckoLib.

## Requirements

| Component | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x (the project builds against 21.1.172) |
| Java | 21 |
| GeckoLib | NeoForge 1.21.1, 4.7.6 or compatible |

GeckoLib is a required dependency.

## Installation

1. Install Minecraft 1.21.1 and NeoForge 21.1.x.
2. Install GeckoLib for NeoForge 1.21.1.
3. Download the mod JAR and place it, together with its dependencies, in the `mods` folder.
4. Launch the game using the NeoForge profile.

The mod is primarily designed for single-player survival. Back up your world before using it in an established save: some events temporarily modify the environment.

## Event commands

All commands use the `/rev` root.

| Command | Purpose |
|---|---|
| `/rev start` | Start the scheduler |
| `/rev stop` | Stop the scheduler and end the active event |
| `/rev pause` | Toggle scheduler pause |
| `/rev skip` | End the active event and attempt to start another |
| `/rev trigger <id>` | Trigger an event by ID |
| `/rev list` | List registered event IDs |
| `/rev status` | Show scheduler status |
| `/rev interval 30s` | Set a fixed interval |
| `/rev interval random 30s 5m` | Set a randomized interval |
| `/rev enable <id>` | Enable an event |
| `/rev disable <id>` | Disable an event |
| `/rev weight <id> <number>` | Set event weight; 0 excludes it from random selection |

Intervals accept seconds (`s`), minutes (`m`), and hours (`h`). The allowed range is 1 second to 10 hours. Settings-management commands require permission level 2.

## Configuration

NeoForge common config: `config/random_events-common.toml`.

| Option | Default | Description |
|---|---:|---|
| `enabled` | `true` | Enables the automatic scheduler |
| `hudEnabled` | `true` | Shows or hides the HUD |
| `intervalTicks` | `6000` | Interval between events in ticks (300 seconds) |
| `worldDamageReversible` | `true` | Enables reversible world changes where supported by an event |

Additional scheduling and event-selection controls are available through `/rev` commands.

## Building from source

Java 21 is required.

```bash
./gradlew build
```

Built JAR files are placed in `build/libs/`. CI also verifies the catalog of 200 unique IDs, RU/EN event translations, the build, and a dedicated-server startup smoke test.

## Project status

- The project registers a catalog of 200 events.
- Event ID uniqueness and RU/EN event-name coverage are checked automatically.
- Epic assets have a separate integrity check.
- A successful CI run is not a substitute for full in-game testing: each event should still be exercised in a real Minecraft world.

## License

This project is distributed under the **MIT License**. See [LICENSE](LICENSE) for the full text.

## Links

- [Source code](https://github.com/turubanov22022010-art/-random-events-mod-)
- [200-event development branch](https://github.com/turubanov22022010-art/-random-events-mod-/tree/feature/epic-events-200)
- [GitHub Actions — builds and checks](https://github.com/turubanov22022010-art/-random-events-mod-/actions)
- [Commit history](https://github.com/turubanov22022010-art/-random-events-mod-/commits/feature/epic-events-200)
