# Random Events

Minecraft 1.21.1 · NeoForge · Java 21 · GeckoLib

Single-player random-event mod. The integrated server is authoritative; client HUD and visual effects receive synchronized state.

## Requirements
- Minecraft 1.21.1
- NeoForge 21.1.x
- Java 21
- GeckoLib for NeoForge 1.21.1

## Build
Run: gradle wrapper --gradle-version 8.10.2
Then: ./gradlew build
The distributable JAR is created in build/libs/.

## Commands
- /rev start — start the scheduler
- /rev stop — stop the scheduler and clean up the active event
- /rev pause — pause or resume the scheduler
- /rev skip — end the current event and trigger another
- /rev interval 30s|5m|1h — set a fixed interval
- /rev interval random <min> <max> — choose a random interval
- /rev trigger <id> — trigger an event
- /rev list — list registered events
- /rev enable <id> / /rev disable <id> — toggle an event
- /rev weight <id> <number> — change selection weight
- /rev status — show scheduler status

## Event verification checklist
For every event: manual trigger; natural selection; start/tick/end; cleanup on death and dimension change; save/reload; disabled state; zero weight; inspect server log.

## Known limitations
- Event content is implemented in numbered batches; completeness requires all 100 IDs to be registered.
- Single-player is the target mode; one active player is scheduled.
- Some world-altering events can have irreversible consequences by design.
- GeckoLib is a required runtime dependency for animated custom content.
