# Optional TaCZ integration

The core Forge mod does **not** depend on TaCZ. The build creates a separate file:

`build/distributions/WildWest-TaCZ-Gunpack.zip`

For TaCZ 1.1.4+ on Minecraft 1.20.1, place the ZIP directly in the instance's `.minecraft/tacz/` folder and run `/tacz reload` (or `/reload`). Keep the ZIP intact.

## Frontier Revolver

The gun pack registers a separate six-round semi-automatic pistol entry named **Frontier Revolver**. To keep the first integration loadable without bundling TaCZ's assets, it intentionally reuses the built-in Taurus 500 geometry, UV texture, animation, HUD and sounds from the TaCZ default pack. Its ammunition and ballistic tuning are defined by this pack.

That reuse is a compatibility-first placeholder, not a bespoke Colt Single Action Army model. A custom western mesh, UV texture and dedicated reload animation should replace it in a later art pass after they can be validated in the TaCZ in-game viewer.
