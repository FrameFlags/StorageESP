# CallOrbitalCannons — Forge 1.12.2 port

Port of the Fabric 1.21.1 `CallOrbitalCannons` mod to **Minecraft 1.12.2 / Forge
14.23.5.2838 / MCP stable_39 / Java 8**. Same mod id (`callorbitalcannons`),
same gameplay: two single-use fishing-rod weapons, `/orbital` commands, JSON
config with migration/quarantine, full-height Stab drill and 760-TNT Nuke rings.

## Builds run ONLY in GitHub Actions — never locally

Push this folder to GitHub and the `build` workflow compiles, runs the 51
unit tests, validates the JAR, and uploads it as an artifact. This mirrors the
verified SpearMaceBackport setup (ForgeGradle 2.3 + Gradle 4.9 + Java 8).

Forge pin note: newer 1.12.2 builds (e.g. 2860) dropped the v1 `userdev`
package that ForgeGradle 2.3 needs; 14.23.5.2838 still hosts it, and the
game-facing difference for this mod is nil.

## Works in any dimension

- The scheduler stores the **dimension id**, not a world reference, and
  re-resolves `server.getWorld(dim)` at fire time. Strikes fire identically in
  the Overworld, Nether, End, and modded dimensions; unloaded dimensions drop
  their queued strikes with a log line.
- **Nuke**: spawn height walks down past solid rock to the first open air, so
  strikes under the Nether ceiling, in caves, or on modded terrain drop from
  open sky instead of spawning entombed. Open-sky behavior is unchanged.
- **Stab**: drills the full `0 .. world.getHeight()-1` column of whatever
  dimension it fires in, sweeping top-down. Fuses cascade (deeper steps blow
  later, ~2 s for a full column) so the strike visibly drills from top to
  bottom: upper blasts excavate open air and every charge below the front
  detonates at full strength instead of fizzling entombed in rock. Charges
  spawn at every step — including inside solid blocks — all the way down
  until capped: an upper layer of obsidian, bedrock, or other
  non-explodable blocks (resistance ≥ `blastResistanceStop`, default 1200)
  ends the drill there and nothing below it is hit. 1.12.2 reports
  resistances at 1/5th scale; the reading is scaled back up so the threshold
  decides exactly like the original. Water and ordinary terrain never block
  it. Set the threshold to `0` to punch through everything.

## 1.12.2 adaptations (behavior-preserving)

- Weapon data in `ItemStack` NBT (`CallOrbitalRod`/`Weapon`) instead of data
  components; glint is a harmless Lure I enchant (1.12.2 computes glint per
  item, not per stack).
- `RightClickItem` event (cancelled, both sides) instead of `UseItemCallback`;
  `rayTrace` + `TargetRay` fallback unchanged.
- `EntityTNTPrimed.setFuse` / `motionX/Z` / `setNoGravity` instead of
  `TntEntity` setters; `getExplosionResistance(null)` stop rule unchanged.
- `CommandBase` `/orbital` tree (op level 2) instead of Brigadier registration.
- Code-registered `IRecipe` pair (`isDynamic`, hidden from the recipe book)
  instead of `SpecialCraftingRecipe` + JSON stubs.
- Config still JSON (`config/callorbitalcannons.json`) via Gson + log4j,
  same 7 generations, validation, and `.invalid`/`.v1.bak` handling.
