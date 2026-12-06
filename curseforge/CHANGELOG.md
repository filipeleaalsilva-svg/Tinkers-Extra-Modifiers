# Changelog

## [0.2.1] - Seared Glass Drain, Ender Blink, Harmony Squeaky & Monitor Routing

### Added

- **Seared Glass Drain**: New transparent (`CUTOUT`) Seared Drain block compatible with both **Smeltery** and **Tinker Tank**, supporting Faucets, Casting Channels, and fluid pipes with custom textures and recipe (`Seared Drain` + `Seared Glass`).
- **Ender Traveler — Free Blink Mode**: Prioritizes Ender IO Travel Anchors / TelePads on aim (up to `64` blocks) and performs a **free blink** up to `16` blocks along your look vector when no anchor is targeted.
- **Smeltery Monitor Per-Station Routing (Backend)**: Added `stationRoutes`, `tryDirectPour`, and `dispatchSingleStation` support in `SmelteryCastCoordinator` and `TileSearedMonitorController` for direct per-station fluid routing.

### Fixed

- **Duality Harmony Gem (`silk_fortune_harmony`) + `squeaky` Trait**: Fixed detection of `squeaky` in the `Traits` NBT tag and installed `HarmonySqueaky` across `TinkerRegistry`, `TinkerTraits`, and registered materials, properly gating `luck` + `squeaky` behind the gem and keeping Fortune mode active on tool repair/rebuild.

### Work In Progress (WIP)

- **Tool Cosmetic Bench *(WIP)*:** Please note that the **Tool Cosmetic Bench is still Work In Progress (not 100% complete yet)** and is actively being refined for full material/addon and UI compatibility.

## [0.2.0] - Tool Cosmetic Bench & Tinkers' Antique 2.13.0.210+

### Added

- **Tool Cosmetic Bench *(Beta — In-Game Testing)***: Added a Tool Forge-styled workbench (dark Seared Stone top + light metallic legs) with an industrial Seared/Iron GUI for purely cosmetic customization of any Tinkers' Construct & addon tool/weapon (`ToolCore`) without touching stats, durability, traits, or modifier slots (no Mixins required, compatible with VintageFix lazy baking). *Currently under in-game testing — bug reports and feedback are welcome!*
  - **Per-Part Material Transmog**: Visual part slots for each component with live search, color swatches, per-part **Orig** reset, and **All** one-click uniform styling.
  - **Modifier Overlay Toggle**: Individually toggle modifier visual overlays with eye icons (green/gray) plus quick **Show All** / **Hide All** buttons.
  - **Colored & Multicolor Custom Names**: Rename tools with a clickable 16-color palette, **Multicolor (Rainbow)** per-character mode, **Bold**, and **Italic** toggles with live preview.
  - **Live 3× Zoomed Preview**: Preview changes live before applying; applying costs `1×` **Lapis Lazuli** (automatically blocked when no changes are pending), and **Reset** is free.
  - **Cosmetic Tooltip**: Subtle tooltip indicator on customized tools (hold `Shift` for override counts).

### Changed

- **Tinkers' Antique `2.13.0.210+` Support**: Updated build target and relaxed the `tconstruct` dependency range (`[1.12.2-2.13.0.209,)`) so the mod works seamlessly with **Tinkers' Antique `2.13.0.210`**, future patch releases, and `1.12.2-2.13.0.209`.
- **Industrial Seared Smeltery Monitor Controller GUI**: Redesigned interface matching the unified Seared/Iron style with a vertical fluid tank rendering real fluid sprites + graduation ruler, top fill/lava bar, interactive 3D station cards (Casting Table & Casting Basin), square icon buttons (`1x`, `4x`, `Max`/`Stop`, `Auto` + LED), and a riveted Alloy Guard footer with status shield.
- **Seared Monitor & Redstone Controller Textures**:
  - Redesigned **Seared Smeltery Monitor Controller** front textures (**OFF** dark CRT bezel and clean **ON** cyan readout + status LEDs).
  - Updated **Seared Redstone Controller** textures to use the official Seared Brick base with a chamfered redstone core.

### Fixed

- Preserved Smeltery Monitor state and casting queue when the active indicator toggles on or off.

## [0.1.0] - Tinkers' Extra Modifiers (Beta Release)

### Added

- **Progressive Embossment Capacity**: Added **Embossment Expander I** and **Embossment Expander II** to raise tool embossment capacity from `1` to `2` and `3` (1 modifier slot each, sequential installation, tools only).
- **Reach Gear I & II**: Added 2-tier reach modifiers granting `+2` and `+4` total blocks of `EntityPlayer.REACH_DISTANCE` on any `ToolCore` (1 slot per tier; Tier II requires Tier I).
- **Excavation Gear I & II**: Added endgame 2-tier mining area expansion toggled with **`H`** (`Off` → `Line +2W` → `Area +2×2`), expanding `1×1` tools to `3×1`/`3×3` and Hammers/Excavators to `5×3`/`5×5` (1 slot per tier; Tier II requires Tier I).
- **Endgame Material — Aetherullyn**:
  - Added Smeltery alloy (`288 mB Manyullyn + 144 mB Cobalt + 144 mB Ardite → 144 mB Molten Aetherullyn` at `1100 °C`), **Aetherullyn Ingot**, and **Aetherullyn Block**.
  - Added **Nether Sovereignty** (`+30%` mining speed, `+50%` in the Nether; `+25%`–`+40%` damage scaling with target max HP) and **Catalytic Resonance** (`+1` free modifier slot and `+10%` durability, speed, and attack, applied once per tool).
- **Duality Harmony Gem**: Added **Silk-Fortune Harmony** modifier allowing **Fortune / Luck** (preserving real Luck level) and **Silk Touch** (including the *Squeaky* trait) on the same tool with a `G` keybind toggle.
- **Utility Modifiers**: Added **Pickaxe Tiller Adapter** (`V`), **Magnetic Core** (`M`, 6-block pull), and **Ender Traveler Core** (Ender IO Travel Anchor / TelePad teleport within 64 blocks via `Shift + Right-Click`).
- **Modifier Removal Bench**: Added workbench with paginated GUI to remove installed modifiers for `1× Nether Star` and refund their modifier slots.
- **Seared Smeltery Monitor Controller**: Added Smeltery wall controller with Seared Brick textures, thermal/fuel telemetry, overall tank fill bar, paginated & mouse-scrollable fluid list with proportional bars and fluid pinning, **Multi-Alloy Guard** (`<`/`>` alloy cycling and per-batch override), target filtering (`Both` / `Tables` / `Basins`), coordinated batch pours (`1x` / `4x` / `Max`), **`Stop Batch`** cancel button, **Auto Pour**, and **`Shift + Right-Click`** safe broken-remainder purge (`< 1` ingot/gem).
- **Seared Redstone Controller**: Added Smeltery and Tinker Tank wall controller with normal and inverted redstone modes.
- **100% Tool Part Recycling**: Registered Smeltery melting recipes for Tinkers tool parts returning `100%` of `IToolPart.getCost()`.
- **Localization & Guidebook**: Added `en_us` and `pt_br` translations plus an **EmbossLimit** section in *Materials and You*.

### Fixed

- Preserved active state of the **Seared Smeltery Monitor Controller** during periodic Smeltery validation ticks.
- Aligned **Seared Redstone Controller** blockstate variants to canonical `inverted=...,powered=...` keys.
- Scoped **Squeaky** + **Luck** compatibility strictly to tools that have **Duality Harmony Gem** installed.
- Redesigned **Seared Smeltery Monitor Controller** block textures to match Tinkers' native Seared Brick and Smeltery Controller aesthetic.
