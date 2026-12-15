# Wild West: Dust & Lead

A standalone Minecraft Forge mod for **Minecraft 1.20.1**, **Forge 47.2.0** and **Java 17**.

## Download

**[Download the ready-to-install Forge JAR](https://raw.githubusercontent.com/makarkondrayenkosalym-a11y/cowboy/feature/initial-wild-west-mod/releases/wildwest-0.1.1.jar)**

Put the JAR into the `mods` folder of your Forge 1.20.1 instance. The optional TaCZ pack is separate and is not required by the core mod.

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
- `build/libs/wildwest-0.1.1.jar`
- `build/distributions/WildWest-TaCZ-Gunpack.zip`

After successful validation, GitHub Actions copies the JAR into `releases/wildwest-0.1.1.jar` and commits it to the branch, where it can be downloaded directly from this repository. CI also publishes a temporary ZIP artifact containing both files.

## Optional TaCZ pack

See [integrations/tacz/README.md](integrations/tacz/README.md). The ZIP goes into `.minecraft/tacz/`; the main mod remains playable without TaCZ.

**Weapon note:** the Frontier Revolver currently reuses TaCZ's detailed Taurus 500 revolver geometry, texture, cylinder animation and sounds, with a western-named entry and custom balance. It is a five-round model, not a custom Colt Single Action Army mesh. A bespoke western mesh and UV artwork are still a separate art task.

## Testing boundary

CI validates all JSON/PNG resources, compiles the Forge mod, checks the JAR/ZIP contents and starts a dedicated Forge server to its ready state. It does not replace a client-side visual pass; hat fit, mounted bandit rendering and TaCZ reload animation still need to be inspected in a real 1.20.1 game client.
