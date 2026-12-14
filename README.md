# Wild West: Dust & Lead

A standalone Minecraft Forge mod for **Minecraft 1.20.1**, **Forge 47.2.0** and **Java 17**.

## Current implementation

- Three wearable cowboy hats with distinct 3D head shapes, 32x32 pixel-art inventory icons and individual 64x32 armour UV textures.
- Hat perks: Prospector (Luck I), Morgan (15% faster horse and 35% less fall damage), Sheriff (Resistance I while at or below half health).
- Outlaw riders use Pillager combat AI, a recoloured western outfit texture, a dedicated cowboy-hat render layer and randomized horse coats.
- Server-side encounter rolls in deserts, savannas and badlands; safe loaded-chunk checks; Peaceful and doMobSpawning respect; persistent per-player cooldowns; nearby-gang duplicate prevention; and a 20-minute outlaw lifetime.
- Localized encounter shouts in Russian and English.
- Three western/RDR-inspired advancements.
- Optional TaCZ revolver pack, built separately; TaCZ is not required by the core mod.

## Recipes

| Hat | Ingredients |
| --- | --- |
| Prospector Hat | 3 leather + 1 gold ingot |
| Morgan's Hat | 3 leather + 1 lead |
| Sheriff's Hat | 3 leather + 1 iron ingot |

## Build

Use Java 17 and Gradle 8.8:

    gradle build

The build produces:
- build/libs/wildwest-0.1.1.jar
- build/distributions/WildWest-TaCZ-Gunpack.zip

GitHub Actions first runs tools/verify_assets.py, which validates all JSON resources, PNG signatures/CRCs/dimensions, hat models/textures/recipes and the TaCZ gunpack capacity/model links. It then compiles the Forge mod and publishes both archives as the wild-west-build artifact.

## Optional TaCZ pack

See integrations/tacz/README.md. The ZIP goes into .minecraft/tacz/; the main mod remains playable without TaCZ.

**Weapon note:** the Frontier Revolver currently reuses TaCZ's detailed Taurus 500 revolver geometry, texture, cylinder animation and sounds, with a western-named entry and custom balance. It is a five-round model, not a custom Colt Single Action Army mesh. A bespoke western mesh and UV artwork are still a separate art task.

## Testing boundary

CI validates all JSON/PNG resources, compiles the Forge mod, checks the JAR/ZIP contents and starts a dedicated Forge server to its ready state. It does not replace a client-side visual pass; hat fit, mounted bandit rendering and TaCZ reload animation still need to be inspected in a real 1.20.1 game client.
