---
tags:
  - material
  - aetherullyn
  - smeltery
---

# 04 — Aetherullyn (Material Endgame)

Liga metálica endgame fundida na **Smeltery** (`AetherullynMaterial.java`).

## Receita de Liga e Itens
- **Fusão na Smeltery:** `288 mB Manyullyn` + `144 mB Cobalt` + `144 mB Ardite` → `144 mB Molten Aetherullyn`
  - **Temperatura:** `1100 °C`
  - **Cor:** `#9A3B82`
- **Itens e Blocos:**
  - `embosslimit:aetherullyn_ingot` (**Lingote de Aetherullyn**)
  - `embosslimit:aetherullyn_block` (**Bloco de Aetherullyn**) — grade `3×3` de lingotes e reversível para `9×` lingotes (`aetherullyn_block.json`, `aetherullyn_ingot_from_block.json`).
  - **Reciclagem 100% de Peças:** `ToolPartMeltingInstaller` garante derretimento devolvendo 100% de `IToolPart.getCost()` sem sobrescrever receitas existentes.

---

## Estatísticas das Partes

| Parte | Atributos |
| --- | --- |
| **Cabeça (`Head`)** | Durabilidade `1450` · Velocidade `13.5` · Ataque `10.5` · Nível de Mineração `Cobalt` |
| **Cabo (`Handle`)** | Multiplicador `1.35×` · Durabilidade Extra `+180` |
| **Extra** | Durabilidade Extra `+220` |
| **Arco (`Bow`)** | Velocidade de Saque `0.75` · Alcance `1.35×` · Dano Bônus `+5.5` |

---

## Traits Exclusivos

1. **`nether_sovereignty` — Soberania do Nether** (`TraitNetherSovereignty`)
   - **`+30%`** de velocidade de mineração em qualquer dimensão (**`+50%`** no Nether).
   - **`+25%` a `+40%`** de dano bônus escalando com o HP máximo do alvo (de `20 HP` até `200+ HP`).

2. **`catalytic_resonance` — Ressonância Catalítica** (`TraitCatalyticResonance`)
   - Concede **`+1` slot livre de modificador**.
   - Concede **`+10%`** de durabilidade, velocidade e ataque na ferramenta (aplicado de forma idempotente uma única vez por ferramenta).

---
Voltar para [[00 - Home (MOC)]] | Próximo: [[05 - Blocos e Bancadas]]
