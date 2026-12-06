---
tags:
  - arquitetura
  - codigo
  - forge
---

# 02 — Arquitetura Técnica

## Stack e Restrições
- **Minecraft:** `1.12.2`
- **Forge:** `14.23.5.2864+`
- **Dependência obrigatória:** `mantle@[1.12-1.3.3.55]` e `tconstruct@[1.12.2-2.13.0.209,)` (*Tinkers' Antique `2.13.0.210+`*).
- **Dependências opcionais (`after:`):** `tconmodmod`, `tconevo`, `conarm`, `enderio`.
- **Bytecode alvo:** Java 8 (`verifyBytecode` no `build.gradle`), compilável com Cleanroom JDK 25 / Java 8.
- **Zero Mixins / Zero ASM:** toda extensão usa APIs públicas do Forge/Tinkers ou substituição controlada em registros (`TinkerRegistry`, `TinkerSmeltery.validSmelteryBlocks`, etc.).
- **Regra de registro:** nunca usar `IForgeRegistry.registerAll`; registrar itens e blocos individualmente em `EmbossLimitItems`.

---

## Ciclo de Inicialização (`EmbossLimitMod`)

1. **`preInit` (`FMLPreInitializationEvent`)**
   - Instancia os 10 modificadores (`EXPANDER_TIER_1/2`, `PICKAXE_TILLER`, `ENDER_TRAVELER`, `TOOL_MAGNET`, `SILK_FORTUNE_HARMONY`, `REACH_GEAR_1/2`, `EXCAVATION_GEAR_1/2`).
   - Chama `AetherullynMaterial.preInit()` (fluido, material e stats).
   - No cliente: `ClientRegistration.initMaterialRender()`.
2. **`init` (`FMLInitializationEvent`)**
   - `ToggleTillingMessage.init()` — registra canal de rede e pacotes.
   - `AetherullynMaterial.init()` — registra receitas de liga na Smeltery e integração de material.
   - `NetworkRegistry.INSTANCE.registerGuiHandler(this, this)` — registra GUIs (`0`: Removal Bench, `1`: Smeltery Monitor, `2`: Cosmetic Bench).
   - No cliente: `ClientRegistration.init()` (livro *Materials and You*, keybindings, modelos e `VisualToolOverrideInstaller.install()`).
3. **`postInit` (`FMLPostInitializationEvent`)**
   - `ModifierAspectAccessor.install()` — injeta política de capacidade de embossments (`EmbossLimitAspect`).
   - `SilkFortuneInstaller.install()` — instala `HarmonySilktouch`, `HarmonyLuck` e `HarmonySqueaky`.
   - `ToolPartMeltingInstaller.install()` — registra derretimento de 100% do custo das peças sem sobrescrever receitas existentes.
   - `SmelteryMonitorInstaller.install()` — integra o monitor com a Smeltery.
   - Atualiza `TinkerSmeltery.validSmelteryBlocks` (`+SEARED_GLASS_DRAIN`) e `TinkerSmeltery.validTinkerTankBlocks` (`+SEARED_REDSTONE_CONTROLLER`, `+SEARED_GLASS_DRAIN`).
4. **`loadComplete` (`FMLLoadCompleteEvent`)**
   - Verificações finais (`aspectAccessor.verify()`, `SilkFortuneInstaller.verify()`, `SmelteryMonitorInstaller.verify()`).

---

## Estrutura de Pacotes Java
- `br.filipe.embosslimit` — `EmbossLimitMod` (entry point + `IGuiHandler`).
- `br.filipe.embosslimit.item` — `EmbossLimitItems`, `ItemEmbossmentExpander`.
- `br.filipe.embosslimit.client` — `ClientRegistration`, `UpdateNotifier`, `VisualToolOverrideInstaller`.
- `br.filipe.embosslimit.tconstruct` — Lógica de modificadores, `AetherullynMaterial`, traits, TileEntities, Containers, GUIs e coordenador da Smeltery.

---
Voltar para [[00 - Home (MOC)]] | Próximo: [[03 - Modificadores e Expansores]]
