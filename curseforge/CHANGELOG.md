# Changelog

## [0.1.0] - Tinkers' Extra Modifiers (Beta Release)

### Added

- **Progressive Embossment Capacity**: Added **Embossment Expander I** and **Embossment Expander II** to raise tool embossment capacity from `1` to `2` and `3` (1 modifier slot each, sequential installation, tools only).
- **Duality Harmony Gem**: Added **Silk-Fortune Harmony** modifier allowing **Fortune / Luck** (preserving real Luck level) and **Silk Touch** (including the *Squeaky* trait) on the same tool with a `G` keybind toggle.
- **Utility Modifiers**: Added **Pickaxe Tiller Adapter** (`V`), **Magnetic Core** (`M`, 6-block pull), and **Ender Traveler Core** (Ender IO Travel Anchor / TelePad teleport within 64 blocks via `Shift + Right-Click`).
- **Modifier Removal Bench**: Added workbench with paginated GUI to remove installed modifiers for `1× Nether Star` and refund their modifier slots.
- **Seared Smeltery Monitor Controller**: Added Smeltery wall controller with Seared Brick textures, thermal/fuel telemetry, fluid pinning, **Alloy Guard**, target filtering (`Both` / `Tables` / `Basins`), coordinated batch pours (`1x` / `4x` / `Max`), and **Auto Pour**.
- **Seared Redstone Controller**: Added Smeltery and Tinker Tank wall controller with normal and inverted redstone modes.
- **100% Tool Part Recycling**: Registered Smeltery melting recipes for Tinkers tool parts returning `100%` of `IToolPart.getCost()`.
- **Localization & Guidebook**: Added `en_us` and `pt_br` translations plus an **EmbossLimit** section in *Materials and You*.

### Fixed

- Preserved active state of the **Seared Smeltery Monitor Controller** during periodic Smeltery validation ticks.
- Aligned **Seared Redstone Controller** blockstate variants to canonical `inverted=...,powered=...` keys.
- Scoped **Squeaky** + **Luck** compatibility strictly to tools that have **Duality Harmony Gem** installed.
- Redesigned **Seared Smeltery Monitor Controller** block textures to match Tinkers' native Seared Brick and Smeltery Controller aesthetic.
