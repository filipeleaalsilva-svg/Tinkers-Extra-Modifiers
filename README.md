# Tinkers' Extra Modifiers

![Minecraft 1.12.2](https://img.shields.io/badge/Minecraft-1.12.2-62B47A?style=for-the-badge)
![Forge 14.23.5.2864](https://img.shields.io/badge/Forge-14.23.5.2864-DF6D1B?style=for-the-badge)
![Tinkers' Antique 2.13.0.209](https://img.shields.io/badge/Tinkers'_Antique-2.13.0.209-9A4DFF?style=for-the-badge)
![Java 8 Bytecode | Cleanroom JDK 25](https://img.shields.io/badge/Bytecode-Java_8_%7C_Cleanroom_JDK_25-3B82F6?style=for-the-badge)
![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)

Addon para **Minecraft 1.12.2** e **Tinkers' Antique** que amplia a personalização de ferramentas, a manutenção de modificadores e a automação da **Smeltery** sem substituir o sistema nativo de slots do Tinkers' Construct e sem uso de Mixins ou ASM.

> 🇧🇷 **Português** | 🇺🇸 [English Overview (CurseForge)](curseforge/DESCRIPTION.md)

---

## Índice

- [Destaques e Filosofia](#-destaques-e-filosofia)
- [Modificadores de Ferramentas](#-modificadores-de-ferramentas)
  - [Progressão de Embossments](#progressão-de-embossments)
  - [Engrenagens de Progressão](#engrenagens-de-progressão)
  - [Modificadores Utilitários](#modificadores-utilitários)
- [Material Endgame — Aetherullyn](#-material-endgame--aetherullyn)
- [Oficina e Automação da Smeltery](#-oficina-e-automação-da-smeltery)
- [Atalhos e Controles](#-atalhos-e-controles)
- [Receitas de Crafting](#-receitas-de-crafting)
- [Requisitos, Instalação e Compatibilidade](#-requisitos-instalação-e-compatibilidade)
- [Desenvolvimento, Build e Testes](#-desenvolvimento-build-e-testes)
- [Documentação Técnica e Licença](#-documentação-técnica-e-licença)

---

## Destaques e Filosofia

- **Integração Nativa sem Mixins/ASM:** Todas as extensões operam diretamente sobre as APIs do Forge, Mantle e Tinkers' Antique.
- **Equilíbrio Preservado:** Cada upgrade de capacidade ou utilidade consome **1 slot livre de modificador** pelo mecanismo nativo do Tinkers.
- **Segurança para Mundos Existentes:** Ferramentas legadas mantêm todos os seus *embossments*, *traits* e materiais intactos, mesmo que já ultrapassem o novo teto.
- **Localização Completa:** Suporte nativo em **Português (PT-BR)** e **Inglês (EN-US)**, incluindo página dedicada no livro *Materials and You*.

---

## Modificadores de Ferramentas

### Progressão de Embossments

Substitui o limite fixo de 1 *embossment* por uma progressão de até **3 *embossments*** por ferramenta (`ToolCore`: ferramentas, armas, arcos e projéteis). **Armaduras não são alteradas.**

| Upgrades Instalados | Capacidade Máxima | Custo em Slots |
| --- | :---: | :---: |
| Nenhum | **1** | 0 slots |
| **Embossment Expander I** | **2** | 1 slot |
| **Embossment Expander I + II** | **3** | 2 slots no total |

- Aplique na **Tool Station** ou **Tool Forge** em operações separadas (**Expander II** exige o **Expander I** instalado previamente).
- O tooltip da ferramenta exibe `Embossments: usados/limite` (em dourado quando o limite é atingido ou excedido).
- Ferramentas antigas com 4+ *embossments* não são modificadas ao carregar o mundo, mas não aceitam novos *embossments* acima da capacidade autorizada.

![Receitas dos Expansores](docs/crafting-recipes.png)

### Engrenagens de Progressão

Modificadores em 2 níveis que custam **1 slot livre de modificador** por nível (o **Tier II** exige o **Tier I** instalado previamente):

| Modificador | Elegibilidade | Efeito |
| --- | --- | --- |
| **Engrenagem de Alcance I & II**<br>(`reach_gear_1` / `reach_gear_2`) | Qualquer `ToolCore` | Concede **`+2` blocos** (Tier I) e **`+4` blocos** totais (Tier II) de alcance (`EntityPlayer.REACH_DISTANCE`) enquanto a ferramenta estiver na mão. |
| **Engrenagem de Escavação I & II**<br>(`excavation_gear_1` / `excavation_gear_2`) | Ferramentas de mineração | Alternável pela tecla **`H`** (`Desligado` → `Linha +2L` → `Área +2×2`). Expande ferramentas `1×1` para **`3×1`** / **`3×3`** e *Hammers/Excavators* para **`5×3`** / **`5×5`**. Receita de custo endgame. |

### Modificadores Utilitários

Todos os modificadores abaixo são de **aplicação única** e custam **1 slot livre de modificador**:

| Item / Modificador | Elegibilidade | Funcionamento |
| --- | --- | --- |
| **Gema da Harmonia (Dualidade)**<br>(`silk_fortune_harmony`) | Qualquer `ToolCore` | Permite combinar **Fortuna / Sorte** (preservando o nível real I–III) e **Toque Suave** (via *Silky Jewel* ou trait *Squeaky*) na mesma ferramenta, alternando via atalho. |
| **Adaptador de Arado para Picareta**<br>(`pickaxe_tiller`) | Apenas **Picaretas** do Tinkers | Quando ativado pelo atalho, permite arar terra `1×1` com clique direito, consumindo `1` de durabilidade. |
| **Núcleo Magnético**<br>(`magnet`) | Qualquer `ToolCore` | Quando ativado pelo atalho e com a ferramenta em mãos, coleta drops minerados diretamente e atrai itens e XP em um raio de `6` blocos. |
| **Núcleo de Viagem (Ender Traveler)**<br>(`ender_traveler`) | Qualquer `ToolCore` | Destaca *Travel Anchors* e *TelePads* do **Ender IO** em até `64` blocos e teleporta para o alvo mirado com `Shift + Clique Direito` (`5` de durabilidade, recarga de `0,5s`). |

---

## Material Endgame — Aetherullyn

Liga metálica endgame obtida na **Smeltery** pela fusão de **Manyullyn**, **Cobalt** e **Ardite**:

- **Receita de Liga na Smeltery:** `288 mB Manyullyn + 144 mB Cobalt + 144 mB Ardite → 144 mB Molten Aetherullyn` (`1100 °C`, cor `#9A3B82`).
- **Blocos e Itens:** `Lingote de Aetherullyn` (`aetherullyn_ingot`) e `Bloco de Aetherullyn` (`aetherullyn_block`, craftável em grade `3×3` e conversível de volta em `9` lingotes).

| Parte da Ferramenta | Estatísticas |
| --- | --- |
| **Cabeça (Head)** | Durabilidade `1450` · Velocidade `13.5` · Ataque `10.5` · Nível de Mineração `Cobalt` |
| **Cabo (Handle)** | Multiplicador `1.35×` · Durabilidade Extra `+180` |
| **Extra** | Durabilidade Extra `+220` |
| **Arco (Bow)** | Velocidade de Saque `0.75` · Alcance `1.35×` · Dano Bônus `+5.5` |

### Traits do Aetherullyn

- **Soberania do Nether** (*Nether Sovereignty*): Aumenta a velocidade de mineração em **`+30%`** em qualquer dimensão (**`+50%`** no Nether) e aplica **`+25%` a `+40%`** de dano bônus escalando com a vida máxima do alvo (de `20 HP` até `200+ HP`).
- **Ressonância Catalítica** (*Catalytic Resonance*): Concede **`+1` slot livre de modificador** e **`+10%`** de durabilidade, velocidade e ataque na ferramenta (aplicado de forma idempotente uma única vez por ferramenta).

---

## Oficina e Automação da Smeltery

- **Bancada Removedora de Modificadores** (`modifier_removal_bench`):
  - Bloco de oficina com interface paginada para remover qualquer modificador escolhido de uma ferramenta elegível.
  - Custa **1× Estrela do Nether** por remoção e **devolve os slots de modificador** correspondentes ao item.
- **Monitor Controlador da Fundição** (`seared_monitor_controller`):
  - Bloco integrado à parede da Smeltery com textura em **Seared Brick** alinhada ao visual nativo da forja.
  - **Telemetria em Tempo Real:** Exibe temperatura, combustível ativo e barra de preenchimento do tanque da forja.
  - **Lista Paginada, Scroll & Pin:** Navegue pelos fluidos com os botões `<` / `>` ou pela roda do mouse, visualize barras proporcionais por fluido e clique em qualquer fluido para fixá-lo na saída dos Drains.
  - **Alloy Guard Multi-Liga:** Bloqueia a formação acidental de ligas metálicas na Smeltery, permite alternar entre múltiplas ligas candidatas (`<` / `>`) e liberar lotes específicos sob demanda.
  - **Vazamento Coordenado & Controle de Lote:** Filtro de destino (`Ambos` / `Mesas` / `Bacias`), lotes pontuais (`1x`, `4x`, `Max`), botão **`Parar Lote`** para cancelar vazamentos em andamento e **Auto Pour** contínuo com reserva de fluido em trânsito entre múltiplas Faucets.
  - **Descarte Seguro de Resíduo:** **`Shift + Clique Direito`** em um fluido na lista descarta apenas sobras quebradas menores que `1` unidade inteira (`1–15 mB` em metais / `1–665 mB` em gemas), sem nunca drenar baldes ou lingotes inteiros.
- **Controlador de Redstone Selado** (`seared_redstone_controller`):
  - Válido em paredes de **Smeltery** e **Tinker Tank**.
  - Desativa a estrutura ao receber sinal de redstone (clique direito alterna entre modo normal e **invertido**).
- **Reciclagem Integral de Peças (100%)**:
  - Registra receitas de fusão na Smeltery para peças do Tinkers devolvendo **100%** do custo definido em `IToolPart.getCost()`, sem sobrescrever receitas já registradas por outros mods.

---

## Atalhos e Controles

| Tecla Padrão | Ação |
| :---: | --- |
| `V` | Alternar **Arado da Picareta** (*Pickaxe Tiller*) |
| `M` | Alternar **Ímã de Mineração** (*Mining Magnet*) |
| `G` | Alternar **Fortuna / Toque Suave** (*Gema da Harmonia*) |
| `H` | Alternar **Engrenagem de Escavação** (*Desligado / Linha / Área*) |

*(Todos os atalhos podem ser reconfigurados no menu de Controles do Minecraft, na categoria **Tinkers' Extra Modifiers**.)*

---

## Receitas de Crafting

<details>
<summary><strong>Ver todas as receitas 3×3 (forge:ore_shaped)</strong></summary>

| Item / Bloco | Padrão 3×3 | Ingredientes |
| --- | --- | --- |
| **Expansor de Embossment I** | `GCG` / `ADA` / `MMM` | 2× Bloco de Ouro, 1× Bloco de Cobalto, 2× Bloco de Ardite, 1× Bloco de Diamante, 3× Bloco de Manyullyn |
| **Expansor de Embossment II** | `MDM` / `GNG` / `MDM` | 4× Bloco de Manyullyn, 2× Bloco de Diamante, 2× Bloco de Ouro, 1× Estrela do Nether |
| **Engrenagem de Alcance I** | `PIP` / `IDI` / `EGE` | 2× Pistão, 3× Bloco de Ferro, 1× Bloco de Diamante, 2× Pérola do Ender, 1× Bloco de Ouro |
| **Engrenagem de Alcance II** | `YMY` / `GDG` / `YMY` | 4× Olho do Ender, 2× Bloco de Manyullyn, 2× Bloco de Ouro, 1× Bloco de Diamante |
| **Engrenagem de Escavação I** | `CHC` / `ANA` / `MDM` | 2× Bloco de Cobalto, 1× Cabeça de Martelo (`tconstruct:hammer_head`), 2× Bloco de Ardite, 1× Estrela do Nether, 2× Bloco de Manyullyn, 1× Bloco de Diamante |
| **Engrenagem de Escavação II** | `MNM` / `DCD` / `MNM` | 4× Bloco de Manyullyn, 2× Estrela do Nether, 2× Bloco de Diamante, 1× Bloco de Cobalto |
| **Gema da Harmonia (Dualidade)** | `LGL` / `EDE` / `LGL` | 4× Lápis-Lazúli, 2× Barra de Ouro, 2× Esmeralda, 1× Diamante |
| **Adaptador de Arado para Picareta** | `GEG` / `EKE` / `GEG` | 4× Barra de Ouro, 4× Esmeralda, 1× Cabeça de Kama do Tinkers (`tconstruct:kama_head`) |
| **Núcleo Magnético** | `RIR` / `IGI` / `LIL` | 2× Redstone, 4× Barra de Ferro, 1× Barra de Ouro, 2× Lápis-Lazúli |
| **Núcleo de Viagem (Ender Traveler)** | `PEP` / `EYE` / `PEP` | 4× Pérola do Ender, 4× Esmeralda, 1× Olho do Ender |
| **Bloco de Aetherullyn** | `AAA` / `AAA` / `AAA` | 9× Lingote de Aetherullyn *(e conversão reversa 1 Bloco → 9 Lingotes)* |
| **Bancada Removedora de Modificadores** | `GGG` / `DCD` / `OOO` | 3× Barra de Ouro, 2× Diamante, 1× Bancada de Trabalho, 3× Obsidiana |
| **Monitor Controlador da Fundição** | `BSB` / `GCG` / `BQB` | 4× Tijolo Selado (`ingotBrickSeared`), 1× Vidro Selado, 2× Barra de Ouro, 1× Comparador de Redstone, 1× Quartzo do Nether |
| **Controlador de Redstone Selado** | `.B.` / `RTR` / `.B.` | 2× Tijolo Selado (`ingotBrickSeared`), 2× Redstone, 1× Tocha de Redstone |

</details>

---

## Requisitos, Instalação e Compatibilidade

### Ambiente Obrigatório

- **Minecraft:** `1.12.2`
- **Minecraft Forge:** `14.23.5.2864`+
- **Mantle:** `1.12-1.3.3.55`
- **Tinkers' Antique:** `1.12.2-2.13.0.209`

### Instalação

1. Faça backup do seu mundo antes do primeiro teste.
2. Instale **`TinkersExtraModifiers-0.1.0.jar`** na pasta `mods/` do **cliente** e do **servidor**.
3. **Nunca** instale os arquivos `-dev.jar`, `-sources.jar` ou `-runtime-tests.jar` em mundos de produção.

### Compatibilidade

- **Ender IO** *(opcional)*: necessário apenas para detectar e teleportar até *Travel Anchors* e *TelePads* com o **Ender Traveler**.
- **Tinkers' Modifier Modifier (TMM 1.0.5)**: compatível; mantenha desativado o modo ilimitado em `config/tconmodmod.cfg`:
  ```text
  B:globalUnlimitedEmboss=false
  B:globalUnlimitedEmbossConArm=false
  ```
- **Tinkers' Evolution (`1.1.7`)** e **Antique Armory (`1.3.0`)**: testados em conjunto no ambiente alvo (**Cleanroom 0.6.11-alpha + Java 25**).

---

## Desenvolvimento, Build e Testes

### Estrutura do Repositório

```text
├── curseforge/        # Descrição, changelog e guia de publicação no CurseForge
├── docs/              # Documentação técnica, checklist in-game e evidências
├── gradle/wrapper/    # Gradle Wrapper fixado (9.7.0)
├── libs/              # JARs auditados de terceiros (não versionados; hashes em docs/DEPENDENCIES.sha256)
├── src/
│   ├── main/          # Código-fonte do mod (Java 8) e recursos/assets
│   ├── test/          # Testes unitários JUnit
│   └── runtimeTest/   # Suíte opcional de integração in-game (não empacotada no JAR final)
├── tools/             # Scripts PowerShell de build, verificação de artefato e smoke tests
├── build.gradle       # Configuração RetroFuturaGradle 2.0.3 + tarefas verifyAssets / verifyBytecode
├── CHANGELOG.md       # Histórico de versões do projeto
└── README.md
```

### Dependências para Compilar

Coloque os 4 JARs auditados em `libs/` (os hashes SHA-256 esperados estão documentados em [`docs/DEPENDENCIES.sha256`](docs/DEPENDENCIES.sha256) e são validados automaticamente pela tarefa `:verifyDependencies`):

- `forge-1.12.2-14.23.5.2864-universal.jar`
- `Mantle-1.12-1.3.3.55.jar`
- `TinkersAntique-1.12.2-2.13.0.209.jar`
- `tconmodmod-1.12.2-1.0.5.jar`

### Comandos

```powershell
# Compilar, rodar testes JUnit, verificar texturas 16x16 e bytecode Java 8 (major 52)
.\gradlew.bat --gradle-user-home .gradle-home clean build --console=plain

# Apenas verificações (testes + assets + bytecode)
.\gradlew.bat --gradle-user-home .gradle-home check --console=plain

# Suíte completa (build + verificação de artefato + smoke test Cleanroom/Java 25)
.\tools\test-all.ps1 -JavaHome "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
```

O artefato final reobfuscado é gerado em `build/libs/TinkersExtraModifiers-0.1.0.jar`.

---

## Documentação Técnica e Licença

- [Changelog completo (`CHANGELOG.md`)](CHANGELOG.md)
- [Documentação Técnica (`docs/TECNICO.md`)](docs/TECNICO.md)
- [Relatório de Validação (`docs/VALIDACAO.md`)](docs/VALIDACAO.md)
- [Checklist de Testes In-Game (`docs/CHECKLIST.md`)](docs/CHECKLIST.md)
- [Histórico do Planejamento Inicial (`docs/HISTORICO_PLANEJAMENTO.md`)](docs/HISTORICO_PLANEJAMENTO.md)

Distribuído sob a **[Licença MIT](LICENSE)**.
