# Wild West: Dust & Lead

A standalone Minecraft Forge mod for **Minecraft 1.20.1**, **Forge 47.2.0** and **Java 17**.

## Current implementation

- Three wearable cowboy hats, each with a separate 3D head model, texture and shaped recipe.
- Individual hat perks: Prospector (Luck I), Morgan (faster horse and reduced fall damage), Sheriff (conditional Resistance I).
- Outlaw riders based on the Pillager AI, with their own entity renderer/texture.
- Rare server-side encounter rolls in desert, savanna and badlands biomes. Groups spawn at a distance, receive a per-player cooldown and use safe-ground checks.
- Western callouts are sent to the player when an encounter begins.
- Three western/RDR-inspired advancements.
- Optional TaCZ revolver pack is built as a separate ZIP; TaCZ is not a dependency of the core mod.

## Recipes

| Hat | Ingredients |
| --- | --- |
| Prospector Hat | 3 leather + 1 gold ingot |
| Morgan's Hat | 3 leather + 1 lead |
| Sheriff's Hat | 3 leather + 1 iron ingot |

## Build

Use Java 17 and Gradle 8.8:

`gradle build`

The build produces:
- `build/libs/wildwest-0.1.0.jar`
- `build/distributions/WildWest-TaCZ-Gunpack.zip`

A GitHub Actions workflow builds both files and publishes them as the `wild-west-build` artifact.

## Optional TaCZ pack

See [integrations/tacz/README.md](integrations/tacz/README.md). The gun pack is separate so the main mod remains playable without TaCZ.

**Art note:** The first TaCZ integration is compatibility-first and reuses TaCZ's built-in Taurus 500 model, UV texture, animation and sounds. It is not presented as a custom revolver mesh yet; a bespoke western revolver model and reload animation remain an art-pass task.
