# Tinkers' Extra Modifiers

**Tinkers' Extra Modifiers** is an addon for **Tinkers' Antique (Minecraft 1.12.2)** that expands tool customization, tool maintenance, and Smeltery automation without replacing Tinkers' Construct's native modifier slot progression or using Mixins/ASM.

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

## Utility Tool Modifiers

Each utility modifier can be applied once per eligible tool and consumes **1 normal modifier slot**:

- **Duality Harmony Gem** (*Silk-Fortune Harmony*): Unlocks combining **Luck / Fortune** (preserving your actual Fortune level I–III) and **Silk Touch** (either via *Silky Jewel* or the *Squeaky* trait) on the same tool. Press **`G`** to toggle between modes on the fly.
- **Pickaxe Tiller Adapter** (*Pickaxe Tiller*): Pickaxe-only modifier. Press **`V`** to toggle `1×1` soil tilling on right-click (consumes 1 durability per use).
- **Magnetic Core** (*Mining Magnet*): Press **`M`** to toggle direct drop collection and a `6`-block radius item & XP pull while holding the tool.
- **Ender Traveler Core** (*Ender Traveler*): Highlights **Ender IO** *Travel Anchors* and *TelePads* within `64` blocks and lets you teleport to the targeted anchor with **`Shift + Right-Click`** (costs `5` durability, `0.5s` cooldown).

---

## Workshop & Smeltery Automation

- **Modifier Removal Bench**: A dedicated workshop block with a paginated GUI that removes any chosen modifier from an eligible Tinkers tool at the cost of **1× Nether Star**, refunding the corresponding modifier slot(s).
- **Seared Smeltery Monitor Controller**: A Seared Brick multiblock controller for your Smeltery wall featuring:
  - Live thermal and fuel telemetry.
  - Paginated fluid list with **click-to-pin** output selection at Drains.
  - **Alloy Guard** to prevent unintended alloying (with a per-batch **Allow** override button).
  - **Target Filter** (`Both` / `Tables` / `Basins`), coordinated **Batch Pour** (`1x`, `4x`, `Max`), and **Auto Pour** with in-flight fluid reservation across Faucets so pours never starve each other.
- **Seared Redstone Controller**: Valid block for both Smeltery and Tinker Tank walls that deactivates the multiblock when powered by redstone (or activates it when toggled to **Inverted** mode via right-click).
- **100% Tool Part Recycling**: Registers Smeltery melting recipes for Tinkers tool parts that return **100%** of `IToolPart.getCost()`, without overriding recipes already defined by other mods.

---

## Default Keybinds

| Key | Action |
| :---: | --- |
| `V` | Toggle **Pickaxe Tiller** |
| `M` | Toggle **Mining Magnet** |
| `G` | Toggle **Silk Touch / Fortune** (*Duality Harmony Gem*) |

---

## Crafting Recipes

All recipes use standard `forge:ore_shaped` 3×3 patterns:

- **Embossment Expander I**: `GCG / ADA / MMM` — 2× Block of Gold, 1× Block of Cobalt, 2× Block of Ardite, 1× Block of Diamond, 3× Block of Manyullyn.
- **Embossment Expander II**: `MDM / GNG / MDM` — 4× Block of Manyullyn, 2× Block of Diamond, 2× Block of Gold, 1× Nether Star.
- **Duality Harmony Gem**: `LGL / EDE / LGL` — 4× Lapis Lazuli, 2× Gold Ingot, 2× Emerald, 1× Diamond.
- **Pickaxe Tiller Adapter**: `GEG / EKE / GEG` — 4× Gold Ingot, 4× Emerald, 1× Tinkers' Kama Head (`tconstruct:kama_head`).
- **Magnetic Core**: `RIR / IGI / LIL` — 2× Redstone, 4× Iron Ingot, 1× Gold Ingot, 2× Lapis Lazuli.
- **Ender Traveler Core**: `PEP / EYE / PEP` — 4× Ender Pearl, 4× Emerald, 1× Eye of Ender.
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
