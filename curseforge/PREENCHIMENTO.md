# Publicação no CurseForge

Status: pacote completo e verificado para a versão **0.1.0** (`TinkersExtraModifiers-0.1.0.jar`).

1. Entre ou crie sua conta em https://authors.curseforge.com/ .
2. Abra https://authors.curseforge.com/#/projects/create/choose-game e escolha **Minecraft**.
3. Preencha os campos abaixo (conferindo os rótulos do formulário atual):

| Campo | Valor preparado (pronto para copiar) |
| --- | --- |
| **Name** | `Tinkers' Extra Modifiers` |
| **Author** | `Kashmir` |
| **Summary** | `Progressive embossment capacity, Reach & Excavation Gears, toggleable utility modifiers, endgame Aetherullyn alloy, modifier removal bench, and Smeltery automation for Tinkers' Antique.` |
| **Class** | `Mods` |
| **Main category** | `Addons` |
| **Additional categories** | `Armor, Tools, and Weapons`, `Technology`, `Tinkers' Construct` |
| **Logo (Icon 400×400)** | `curseforge/icon.png` |
| **Description** | Cole o conteúdo de `curseforge/DESCRIPTION.md` usando o editor Markdown |
| **License** | `MIT License` |
| **Gallery** | `curseforge/gallery-showcase.png` e `docs/crafting-recipes.png` |
| **File** | `build/libs/TinkersExtraModifiers-0.1.0.jar` |
| **Display name** | `Tinkers' Extra Modifiers 0.1.0 - Minecraft 1.12.2` |
| **Release type** | `Beta` |
| **Game version** | `1.12.2` |
| **Mod loader** | `Forge` |
| **Changelog** | Cole o conteúdo de `curseforge/CHANGELOG.md` |

## Verificação do Artefato (`0.1.0`)

- **Arquivo:** `build/libs/TinkersExtraModifiers-0.1.0.jar`
- **Tamanho:** `197.733` bytes
- **SHA-256:** `48a4909d15e0134af17d410cc60fb8dd62fbd04299fdfc3abe0416b406144849`
- **Bytecode:** Java 8 (`major 52`), validado com `.\gradlew.bat build` e `.\tools\verify-artifact.ps1`.

## Relações de Projeto

- **Required Dependencies**: **Tinkers' Antique** (`1242239`) e **Mantle** (`74924`). Não marque o Tinkers' Construct original como substituto do Antique.
- **Optional Dependencies**: **Ender IO** (para o modificador *Ender Traveler*).
- **Compatibilidades testadas (não obrigatórias)**: TMM (`1.0.5`), Tinkers' Evolution (`1.1.7`) e Antique Armory (`1.3.0`).

## Checklist Pré-Envio

- [x] Logo quadrada `400×400` gerada em `curseforge/icon.png`
- [x] Banner de galeria `1280×720` gerado em `curseforge/gallery-showcase.png`
- [x] Descrição em inglês atualizada em `curseforge/DESCRIPTION.md`
- [x] Changelog em inglês atualizado em `curseforge/CHANGELOG.md`
- [x] JAR de release compilado, testado e verificado (`197.733` bytes)
- [ ] Subir `TinkersExtraModifiers-0.1.0.jar`, configurar dependências (`1242239` e `74924`) e publicar o projeto no painel do CurseForge

> **Importante:** Envie apenas `build/libs/TinkersExtraModifiers-0.1.0.jar`. Nunca envie `-dev.jar`, `-sources.jar`, `-runtime-tests.jar` ou o ZIP do código-fonte como arquivo principal.
