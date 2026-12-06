---
tags:
  - modifiers
  - embossment
  - gameplay
---

# 03 — Modificadores e Expansores

Todos os modificadores consomem **1 slot livre de modificador** pelo mecanismo nativo do Tinkers' Construct e aplicam-se a `ToolCore` (ferramentas, armas, arcos e projéteis), exceto quando indicado. Armaduras não são alteradas.

---

## 1. Progressão de Embossments
Substitui o limite fixo de `1` *embossment* por progressão até `3`:

| Item / ID | Efeito | Pré-requisito |
| --- | --- | --- |
| `embossment_expander_1` (**Expansor de Embossment I**) | Capacidade máxima `1 → 2` | — |
| `embossment_expander_2` (**Expansor de Embossment II**) | Capacidade máxima `2 → 3` | Expansor I instalado |

- Tooltip exibe `Embossments: usados/limite` (dourado ao atingir o limite).
- Ferramentas antigas com mais *embossments* permanecem intactas ao carregar o mundo, mas não aceitam novos acima do limite.
- Classes: `EmbossmentCapacity`, `EmbossLimitAspect`, `ModifierAspectAccessor`, `ModEmbossmentExpanderTier1/2`.

---

## 2. Engrenagens de Progressão (Tiers I & II)

| Modificador (IDs) | Elegibilidade | Efeito | Atalho |
| --- | --- | --- | --- |
| `reach_gear_1` / `reach_gear_2` | Qualquer `ToolCore` | `+2` (Tier I) e `+4` blocos totais (Tier II) em `EntityPlayer.REACH_DISTANCE` enquanto empunhada. | Passivo |
| `excavation_gear_1` / `excavation_gear_2` | Ferramentas de coleta | Alterna entre `Desligado` → `Linha (+2 Largura)` → `Área (+2×2)`. Expande `1×1` para `3×1`/`3×3` e Hammers/Excavators para `5×3`/`5×5`. | `H` |

- Tier II exige sempre o Tier I instalado previamente (`TierRequirementAspect`).

---

## 3. Modificadores Utilitários (Aplicação Única)

| Item / ID | Elegibilidade | Funcionamento | Atalho |
| --- | --- | --- | --- |
| `silk_fortune_harmony` (**Gema da Harmonia**) | Qualquer `ToolCore` | Permite combinar **Fortuna/Sorte** (preservando o nível real I–III) e **Toque Suave** (*Silky Jewel* ou trait *Squeaky*) na mesma ferramenta e alternar o modo ativo. | `G` |
| `pickaxe_tiller` (**Adaptador de Arado**) | Apenas Picaretas | Permite arar terra `1×1` com clique direito quando ativado (`1` de durabilidade). | `V` |
| `magnet` (**Núcleo Magnético**) | Qualquer `ToolCore` | Coleta drops minerados diretamente e atrai itens e XP em raio de `6` blocos com a ferramenta em mãos. | `M` |
| `ender_traveler` (**Núcleo de Viagem**) | Qualquer `ToolCore` | Destaca *Travel Anchors* e *TelePads* do **Ender IO** (até `64` blocos) e teleporta para o alvo mirado; sem âncora na mira, executa **blink livre** de até `16` blocos na direção da mira (`5` durabilidade, `0,5s` recarga). | `Shift + Clique Direito` |

> [!tip] Detalhe Técnico — `Duality Harmony Gem` + `Squeaky` (`0.2.1`)
> `SilkFortuneHarmony.hasSilkTouch(root)` verifica tanto `hasModifier` quanto `TinkerUtil.hasTrait(root, "squeaky")`. `HarmonySqueaky` substitui `TraitSqueaky` em `TinkerRegistry`, `TinkerTraits` e nos materiais já registrados (ex.: *Sponge*), evitando que `TraitSqueaky` recoloque `SILK_TOUCH` quando o modo ativo está em Fortuna.

---
Voltar para [[00 - Home (MOC)]] | Próximo: [[04 - Aetherullyn (Material Endgame)]]
