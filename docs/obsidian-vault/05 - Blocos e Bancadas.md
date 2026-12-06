---
tags:
  - blocos
  - smeltery
  - bancadas
  - gui
---

# 05 — Blocos e Bancadas

## 1. `seared_monitor_controller` — Monitor Controlador da Fundição
- **Classes:** `BlockSearedMonitorController`, `TileSearedMonitorController`, `ContainerSearedMonitorController`, `GuiSearedMonitorController`, `SmelteryCastCoordinator`, `SmelteryAlloyDetector`, `SmelteryFluidFormatter`, `ControlledSmelteryTank`, `GuardedFluidList`, `GuardedAlloyRecipe`.
- **GUI (`GUI_SMELTERY_MONITOR = 1`):** layout industrial `233×186` (`seared_monitor_controller.png`) com tanque vertical exibindo sprites reais dos fluidos, régua de graduação, telemetria térmica/combustível, cards 3D de *Casting Table* e *Casting Basin*, lote (`1x`, `4x`, `Max`/`Parar`), `Auto Pour` + LED e barra inferior de **Alloy Guard**.
- **Recursos ativos:**
  - Fixação (*Pin*) de fluido na saída e descarte seguro de resíduo quebrado (`< 1` lingote/gema) via `Shift + Clique Direito`.
  - **Alloy Guard:** detecta ligas em risco/retidas e permite liberar por lote.
  - **Roteamento por Estação (Backend `0.2.1`):** `stationRoutes`, `findFluidInTank`, `tryDirectPour` e `dispatchSingleStation` já implementados no servidor/tile.
- **Pendente (`v0.2.2`):** expor controles visuais na GUI industrial para configurar `stationRoutes` e disparar `pourSingleStation` (ver [[01 - Roadmap]]).

---

## 2. `seared_redstone_controller` — Controlador de Redstone Selado
- **Classes:** `BlockSearedRedstoneController`, `TileSearedRedstoneController`.
- **Função:** bloco válido para **Smeltery** e **Tinker Tank** com controle por sinal de redstone (modos normal e invertido; blockstate `inverted=…,powered=…`).
- **Visual:** texturas `seared_redstone_controller.png` e `seared_redstone_controller_active.png` com base de *Seared Bricks* e núcleo de redstone chanfrado.

---

## 3. `seared_glass_drain` — Dreno de Vidro Selado *(Novo na `0.2.1`)*
- **Classe:** `BlockSearedGlassDrain` (estende `BlockSmelteryIO`, usa `TileDrain` nativo).
- **Função:** idêntico ao *Seared Drain* nativo (compatível com *Faucets*, *Casting Channels*, pipes, *Smeltery* e *Tinker Tank*), porém transparente (`BlockRenderLayer.CUTOUT`, `isOpaqueCube = false`, `isFullCube = false`).
- **Receita:** `Seared Drain` + `Seared Glass` (`seared_glass_drain.json`).

---

## 4. `modifier_removal_bench` — Bancada Removedora de Modificadores
- **Classes:** `BlockModifierRemovalBench`, `TileModifierRemovalBench`, `ContainerModifierRemovalBench`, `GuiModifierRemovalBench`, `ModifierRemovalLogic`.
- **GUI (`GUI_REMOVAL_BENCH = 0`):** lista paginada de modificadores instalados na ferramenta; remove o modificador selecionado consumindo **`1× Estrela do Nether`** e devolvendo os slots correspondentes.

---

## 5. `tool_cosmetic_bench` — Bancada Cosmética de Ferramentas *(WIP)*

> [!warning] Status: WIP (Work In Progress)
> Recurso lançado em estado experimental na `0.2.0` / `0.2.1`. Ainda **não está 100% finalizado** — ajustes planejados para a `v0.2.2` ([[01 - Roadmap]]).

- **Classes:** `BlockToolCosmeticBench`, `TileToolCosmeticBench`, `ContainerToolCosmeticBench`, `GuiToolCosmeticBench`, `ToolCosmeticLogic`, `VisualToolOverrideInstaller`.
- **GUI (`GUI_COSMETIC_BENCH = 2`):**
  - Transmog visual de materiais por peça (sem alterar stats, durabilidade ou traits; compatível com lazy baking/VintageFix).
  - Toggle de visibilidade de overlays de modificadores.
  - Renomeação com paleta de 16 cores, Negrito, Itálico e modo Arco-Íris.
  - Preview 3× em tempo real; aplicar consome `1× Lápis-Lazúli`; `Reset` é gratuito.
- **Pendências conhecidas para `v0.2.2`:**
  1. Filtrar/traduzir nomes internos de materiais (`material._internal_re...`).
  2. Corrigir materiais que não aplicam corretamente em determinadas peças.
  3. Exibir todas as partes de ferramentas com mais de 3 componentes (ex.: *Tool Forge*).
  4. Suporte a cor por palavra/segmento no nome (ex.: `PICARETA(AZUL) ULTRA(AMARELO) PLUS(ROSA)`).

---
Voltar para [[00 - Home (MOC)]] | Próximo: [[06 - Atalhos, Rede e Builds]]
