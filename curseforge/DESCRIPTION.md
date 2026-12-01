# Tinkers' Extra Modifiers

**Tinkers' Extra Modifiers** is an addon for **Tinkers' Antique (Minecraft 1.12.2)** that expands tool customization, tool maintenance, endgame metallurgy, and Smeltery automation without replacing Tinkers' Construct's native modifier slot progression or using Mixins/ASM.

---

## Progressive Embossment Capacity

Instead of hardcoding a single embossment per tool or making embossments unlimited, this addon introduces a two-tier upgrade path tied to your tool's normal modifier slots:

| Upgrades Installed | Max Embossments | Modifier Slot Cost |
| --- | :---: | :---: |
| None | 1 | 0 slots |
| Embossment Expander I | 2 | 1 slot |
| Embossment Expander I + II | 3 | 2 slots total |

- Apply **Embossment Expander I** and **II** in a **Tool Station** or **Tool Forge**.
- **Expander II** requires **Expander I** to have been installed in a previous operation.
- Works on eligible Tinkers tools, weapons, bows, and projectiles (`ToolCore`). **Armor is not affected.**
- Existing legacy tools keep all of their embossments, traits, and materials untouched, even if they already exceed 3.
- Tooltips display `Embossments: used/limit` (highlighted in gold when at or above capacity), and *Materials and You* includes a dedicated **EmbossLimit** section.

---

## Progression Gears

Two-tier modifiers costing **1 normal modifier slot** per tier (**Tier II** requires **Tier I** to be installed first):

- **Reach Gear I & II**: Grants **`+2` blocks** (Tier I) and **`+4` total blocks** (Tier II) of extra interaction and mining reach (`EntityPlayer.REACH_DISTANCE`) while holding any eligible `ToolCore`.
- **Excavation Gear I & II**: Endgame mining area expansion toggled via **`H`** (`Off` → `Line +2W` → `Area +2×2`). Expands `1×1` tools to **`3×1`** / **`3×3`**, and expands **Hammers / Excavators** to **`5×3`** / **`5×5`**.

---

## Utility Tool Modifiers

Each utility modifier can be applied once per eligible tool and consumes **1 normal modifier slot**:

- **Duality Harmony Gem** (*Silk-Fortune Harmony*): Unlocks combining **Luck / Fortune** (preserving your actual Fortune level I–III) and **Silk Touch** (either via *Silky Jewel* or the *Squeaky* trait) on the same tool. Press **`G`** to toggle between modes on the fly.
- **Pickaxe Tiller Adapter** (*Pickaxe Tiller*): Pickaxe-only modifier. Press **`V`** to toggle `1×1` soil tilling on right-click (consumes 1 durability per use).
- **Magnetic Core** (*Mining Magnet*): Press **`M`** to toggle direct drop collection and a `6`-block radius item & XP pull while holding the tool.
- **Ender Traveler Core** (*Ender Traveler*): Highlights **Ender IO** *Travel Anchors* and *TelePads* within `64` blocks and lets you teleport to the targeted anchor with **`Shift + Right-Click`** (costs `5` durability, `0.5s` cooldown).

---

## Endgame Material — Aetherullyn

A late-game alloy forged in the **Smeltery** by combining **Manyullyn**, **Cobalt**, and **Ardite**:

- **Smeltery Alloy**: `288 mB Manyullyn + 144 mB Cobalt + 144 mB Ardite → 144 mB Molten Aetherullyn` (`1100 °C`).
- **Items & Blocks**: **Aetherullyn Ingot** and **Aetherullyn Block** (`3×3` crafting and `1 → 9` uncrafting).

| Tool Part | Stats |
| --- | --- |
| **Head** | Durability `1450` · Mining Speed `13.5` · Attack `10.5` · Harvest Level `Cobalt` |
| **Handle** | Modifier `1.35×` · Extra Durability `+180` |
| **Extra** | Extra Durability `+220` |
| **Bow** | Draw Speed `0.75` · Range `1.35×` · Bonus Damage `+5.5` |

### Traits

- **Nether Sovereignty**: `+30%` mining speed in all dimensions (`+50%` in the Nether) and `+25%` to `+40%` bonus attack damage scaling with target max HP (`20 HP` to `200+ HP`).
- **Catalytic Resonance**: Grants **`+1` free modifier slot** and **`+10%`** durability, mining speed, and attack damage (applied idempotently once per tool).

---

## Workshop & Smeltery Automation

- **Modifier Removal Bench**: A dedicated workshop block with a paginated GUI that removes any chosen modifier from an eligible Tinkers tool at the cost of **1× Nether Star**, refunding the corresponding modifier slot(s).
- **Seared Smeltery Monitor Controller**: A Seared Brick multiblock controller for your Smeltery wall featuring:
  - Live thermal, fuel, and overall tank fill-bar telemetry.
  - Paginated fluid list (`<` / `>` buttons and mouse-wheel scroll) with proportional per-fluid bars and **click-to-pin** output selection at Drains.
  - **Multi-Alloy Guard** to prevent unintended alloying, cycle across multiple candidate alloys (`<` / `>`), and allow specific batches on demand.
  - **Target Filter** (`Both` / `Tables` / `Basins`), coordinated **Batch Pour** (`1x`, `4x`, `Max`), a **`Stop Batch`** cancel button, and **Auto Pour** with in-flight fluid reservation across Faucets so pours never starve each other.
  - **Safe Broken-Remainder Purge**: **`Shift + Right-Click`** a fluid in the list to void sub-unit leftovers (`1–15 mB` metals / `1–665 mB` gems) without ever draining buckets or whole ingots.
- **Seared Redstone Controller**: Valid block for both Smeltery and Tinker Tank walls that deactivates the multiblock when powered by redstone (or activates it when toggled to **Inverted** mode via right-click).
- **100% Tool Part Recycling**: Registers Smeltery melting recipes for Tinkers tool parts that return **100%** of `IToolPart.getCost()`, without overriding recipes already defined by other mods.

---

## Default Keybinds

| Key | Action |
| :---: | --- |
| `V` | Toggle **Pickaxe Tiller** |
| `M` | Toggle **Mining Magnet** |
| `G` | Toggle **Silk Touch / Fortune** (*Duality Harmony Gem*) |
| `H` | Toggle **Excavation Gear** (*Off / Line / Area*) |

---

## Crafting Recipes

All recipes use standard `forge:ore_shaped` 3×3 patterns:

- **Embossment Expander I**: `GCG / ADA / MMM` — 2× Block of Gold, 1× Block of Cobalt, 2× Block of Ardite, 1× Block of Diamond, 3× Block of Manyullyn.
- **Embossment Expander II**: `MDM / GNG / MDM` — 4× Block of Manyullyn, 2× Block of Diamond, 2× Block of Gold, 1× Nether Star.
- **Reach Gear I**: `PIP / IDI / EGE` — 2× Piston, 3× Block of Iron, 1× Block of Diamond, 2× Ender Pearl, 1× Block of Gold.
- **Reach Gear II**: `YMY / GDG / YMY` — 4× Eye of Ender, 2× Block of Manyullyn, 2× Block of Gold, 1× Block of Diamond.
- **Excavation Gear I**: `CHC / ANA / MDM` — 2× Block of Cobalt, 1× Tinkers' Hammer Head (`tconstruct:hammer_head`), 2× Block of Ardite, 1× Nether Star, 2× Block of Manyullyn, 1× Block of Diamond.
- **Excavation Gear II**: `MNM / DCD / MNM` — 4× Block of Manyullyn, 2× Nether Star, 2× Block of Diamond, 1× Block of Cobalt.
- **Duality Harmony Gem**: `LGL / EDE / LGL` — 4× Lapis Lazuli, 2× Gold Ingot, 2× Emerald, 1× Diamond.
- **Pickaxe Tiller Adapter**: `GEG / EKE / GEG` — 4× Gold Ingot, 4× Emerald, 1× Tinkers' Kama Head (`tconstruct:kama_head`).
- **Magnetic Core**: `RIR / IGI / LIL` — 2× Redstone, 4× Iron Ingot, 1× Gold Ingot, 2× Lapis Lazuli.
- **Ender Traveler Core**: `PEP / EYE / PEP` — 4× Ender Pearl, 4× Emerald, 1× Eye of Ender.
- **Aetherullyn Block**: `AAA / AAA / AAA` — 9× Aetherullyn Ingot (and `1 Block → 9 Ingots` reverse recipe).
- **Modifier Removal Bench**: `GGG / DCD / OOO` — 3× Gold Ingot, 2× Diamond, 1× Crafting Table, 3× Obsidian.
- **Seared Smeltery Monitor Controller**: `BSB / GCG / BQB` — 4× Seared Brick, 1× Seared Glass, 2× Gold Ingot, 1× Redstone Comparator, 1× Nether Quartz.
- **Seared Redstone Controller**: `.B. / RTR / .B.` — 2× Seared Brick, 2× Redstone, 1× Redstone Torch.

---

## Requirements & Compatibility

- **Minecraft**: `1.12.2`
- **Minecraft Forge**: `14.23.5.2864`+
- **Mantle**: `1.12-1.3.3.55`
- **Tinkers' Antique**: `1.12.2-2.13.0.209`
- **Optional Integration**: Ender IO (for *Ender Traveler* Travel Anchors / TelePads).
- **Tinkers' Modifier Modifier (TMM)**: Compatible; keep `B:globalUnlimitedEmboss=false` in `tconmodmod.cfg`.
- **Installation**: Install `TinkersExtraModifiers-0.1.0.jar` on both client and server. Do not install `-dev`, `-sources`, or `-runtime-tests` JARs.

Licensed under the **MIT License**.
