---
tags:
  - roadmap
  - planejamento
  - embosslimit
---

# 01 — Roadmap de Atualizações

> [!note] Critério de Execução
> Cada entrega abaixo define **o problema a resolver** e **critérios verificáveis** antes de gerar nova build para GitHub e CurseForge.

---

## v0.2.2 — Estabilização Cosmética & UI de Roteamento do Monitor

Foco em finalizar os recursos que entraram como *WIP* ou apenas no backend até a `0.2.1`.

### 1. Finalizar `Tool Cosmetic Bench` (Tirar de WIP)
- **Problemas observados in-game:**
  - [ ] **Nomes internos de materiais** aparecendo na lista (`material._internal_re...`, `material.crude_steel...`) em vez do nome traduzido/legível ou filtragem de materiais internos.
  - [ ] **Materiais que não aplicam** visualmente em certas peças/ferramentas.
  - [ ] **Ferramentas com mais de 3 partes** (ex.: ferramentas avançadas da *Tool Forge* como *Hammer*, *Excavator*, *Cleaver*, *Scythe*): a GUI atual não exibe todas as abas/slots de partes além das 3 primeiras.
  - [ ] **Nome colorido por palavra/segmento:** permitir colorir trechos independentes no mesmo nome (ex.: `PICARETA` em azul, `ULTRA` em amarelo, `PLUS` em rosa), em vez de apenas cor única global ou arco-íris letra por letra.
- **Critérios de pronto:**
  - Nenhuma chave `material.*` crua visível na lista da bancada; materiais internos não selecionáveis.
  - Ferramentas com 4+ partes exibem e aplicam transmog em todas as suas partes.
  - Suporte testado a múltiplos segmentos coloridos no nome customizado + preservação ao reparar/modificar.
  - Remover aviso `WIP` do `CHANGELOG.md`, `curseforge/DESCRIPTION.md` e `05 - Blocos e Bancadas`.

### 2. Expor UI de Roteamento por Estação no `GuiSearedMonitorController`
- **Contexto atual (`0.2.1`):** o backend já possui `stationRoutes`, `findFluidInTank`, `tryDirectPour`, `dispatchSingleStation` e ações `8` e `9` em `ToggleTillingMessage`, mas a GUI industrial (`233×186`) ainda não possui controles para o jogador vincular fluido por estação ou acionar `pourSingleStation`.
- **Tarefas:**
  - [ ] Adicionar controles na GUI industrial para vincular/limpar o fluido roteado de cada estação (*Casting Table* / *Casting Basin*) sem quebrar o layout `233×186`.
  - [ ] Permitir acionar o vazamento direto da estação individual (`pourSingleStation`).
- **Critérios de pronto:**
  - `SmelteryMonitorTest` atualizado cobrindo o fluxo completo + validação in-game de multi-estação com ligas/metais distintos.

---

## v0.3.0 — Qualidade de Vida, Documentação In-Game & Expansão

### 1. Documentação, JEI e Livro *Materials and You*
- [ ] Revisar todas as páginas do livro *Materials and You* (`embosslimit:book`) garantindo que incluam os blocos novos (`Seared Glass Drain`, `Monitor Controller`, `Modifier Removal Bench`, `Tool Cosmetic Bench`).
- [ ] Verificar exibição de receitas e informações no JEI (incluindo liga de **Aetherullyn** e usos dos novos blocos).
- [ ] Expandir cobertura de testes unitários JUnit para lógica pura (`ToolCosmeticLogic`, `ModifierRemovalLogic`, `SmelteryCastCoordinator`).

### 2. Novos Modificadores, Itens e Integrações *(Escopo a Definir)*
Espaço reservado para novas ideias da comunidade/autor:
- [ ] Definir próximo conjunto de modificadores utilitários ou de combate/armadura.
- [ ] Avaliar integrações extras além do Ender IO (ex.: compatibilidades opcionais com outros addons de Tinkers' Construct 1.12.2).

---

## Backlog / Ideias Futuras
- Configurações opcionais via `@Config` do Forge caso haja demanda por balanceamento customizado em modpacks (custos de slots, alcance máximo, blink do Ender Traveler, etc.).
- Padronização contínua de texturas `16×16` e showcase atualizado no CurseForge a cada release minor.

---
Voltar para [[00 - Home (MOC)]]
