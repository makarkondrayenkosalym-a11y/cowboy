# Optional TaCZ integration

The core Forge mod does **not** depend on TaCZ. The build creates a separate file:

`build/distributions/WildWest-TaCZ-Gunpack.zip`

For TaCZ 1.1.4+ on Minecraft 1.20.1, place the ZIP directly in the instance's `.minecraft/tacz/` folder and run `/tacz reload` (or `/reload`). Keep the ZIP intact.

## Frontier Revolver

The gun pack registers a five-round semi-automatic revolver named **Frontier Revolver**. It uses TaCZ's built-in Taurus 500 geometry, five-round cylinder animation, UV texture, HUD and firing/reload sounds. The gunpack supplies its own item definition, five-round capacity, ammunition tuning, ballistic balance, recipe and Russian/English names.

This is a compatibility-first western reskin/variant rather than a bespoke Colt Single Action Army model. The Taurus 500 already has a revolver cylinder and a matching five-round reload rig, so the ammo count is deliberately kept at five. A unique western mesh and hand-authored texture remain a later art-pass task.
