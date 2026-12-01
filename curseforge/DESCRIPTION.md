# EmbossLimit

Expand your tools' embossment capacity with two upgrades that cost normal modifier slots.

EmbossLimit is an addon for **Tinkers' Antique on Minecraft 1.12.2**. It replaces the one-embossment limit with a progression system while keeping the cost tied to your tool's available modifier slots.

## Progression

| Upgrades installed | Maximum embossments | Upgrade cost |
| --- | --- | --- |
| None | 1 | No modifier slots |
| Embossment Expander I | 2 | 1 modifier slot |
| Embossment Expander I + II | 3 | 2 modifier slots total |

Apply the Expanders in a Tool Station or Tool Forge. Each can be installed once. **Expander II requires Expander I to have been installed in a previous operation.** Each upgrade consumes one normal Tinkers modifier slot.

The upgrades work on eligible tools, weapons, bows and projectiles. **Armor is not affected.** Existing tools keep their embossments, traits and materials, including tools that already exceed the new limit. New embossments are blocked when the tool is at or above its capacity.

## Crafting

The upgrades use full 3×3 recipes. All metals and diamonds below are **blocks**.

```text
Expander I:
Gold       Cobalt     Gold
Ardite     Diamond    Ardite
Manyullyn  Manyullyn  Manyullyn

Expander II:
Manyullyn  Diamond      Manyullyn
Gold       Nether Star  Gold
Manyullyn  Diamond      Manyullyn
```

- **Expander I:** 2 gold blocks, 1 cobalt block, 2 ardite blocks, 1 diamond block and 3 manyullyn blocks.
- **Expander II:** 4 manyullyn blocks, 2 diamond blocks, 2 gold blocks and 1 Nether Star.

Each recipe produces one Expander. Crafting Expander II does not consume Expander I; the prerequisite applies when installing the upgrade on a tool.

## Requirements

- Minecraft **1.12.2**.
- **Tinkers' Antique 2.13.0.209**.
- **Mantle 1.3.3.55** for Minecraft 1.12.
- xForge **14.23.5.2864** is the API target.

This build requires the listed Tinkers' Antique and Mantle versions. It is not a release for the original Tinkers' Construct or newer Minecraft versions.

Install the same EmbossLimit JAR on the client and server. Do not install development, sources or runtime-test JARs.

### Using Tinkers' Modifier Modifier

If TMM is installed, keep its unlimited tool embossment setting disabled:

```text
B:globalUnlimitedEmboss=false
```

EmbossLimit does not require unlimited mode. Other addons that replace the same embossment limiter may conflict with it.

## Tested environment

The build was tested on an isolated client and dedicated server using **Cleanroom 0.6.11-alpha and Java 25**, with Tinkers' Antique 2.13.0.209, Mantle 1.3.3.55, TMM 1.0.5, Tinkers' Evolution 1.1.7 and Antique Armory 1.3.0. Three unit tests and 207 server checks passed; the client rendered both upgrade items with their selected textures.

This is an initial **beta**. Testing the complete modpack, existing saves and all multiplayer interface interactions remains recommended. Other dependency versions and a standalone Forge runtime have not been validated.

Licensed under the **MIT License**.
