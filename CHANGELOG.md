# Changelog

Todas as mudanças notáveis deste projeto são documentadas neste arquivo.

## [0.2.1] — Seared Glass Drain, Ender Blink, Harmony Squeaky & Monitor Routing

### Adicionado

- **Seared Glass Drain (`Dreno de Vidro Selado`)**: novo bloco transparente (`CUTOUT`) compatível com *Smeltery* e *Tinker Tank*, mantendo todas as funções do *Seared Drain* nativo (*Faucets*, *Casting Channels* e pipes), com texturas próprias e receita (`Seared Drain` + `Seared Glass`).
- **Ender Traveler — Modo Blink Livre**: além da prioridade para *Travel Anchors* e *TelePads* do Ender IO na mira (até `64` blocos), agora realiza **blink livre** de até `16` blocos na direção da mira quando nenhuma âncora estiver selecionada.
- **Roteamento por Estação no Monitor da Fundição**: suporte no backend (`SmelteryCastCoordinator` e `TileSearedMonitorController`) para vincular fluidos específicos por estação (`stationRoutes`) e vazar diretamente para cada estação (`tryDirectPour` / `dispatchSingleStation`).

### Corrigido

- **Gema da Harmonia (`silk_fortune_harmony`) + Trait `squeaky`**: corrigida a detecção de `squeaky` na tag `Traits` do NBT e instalado `HarmonySqueaky` em `TinkerRegistry`, `TinkerTraits` e materiais registrados, permitindo combinar `luck` + `squeaky` apenas com a gema e preservando o modo Fortuna ao reparar ou reconstruir a ferramenta.

### Em Desenvolvimento (WIP)

- **Bancada Cosmética de Ferramentas (`Tool Cosmetic Bench`) *(WIP)*:** este recurso **ainda está em desenvolvimento (WIP — não está 100% finalizado)** e segue recebendo ajustes de compatibilidade com materiais/addons e UI.

## [0.2.0] — Bancada Cosmética & Tinkers' Antique 2.13.0.210+

### Adicionado

- **Bancada Cosmética de Ferramentas (`Tool Cosmetic Bench`) *(Beta — em teste in-game)***: novo bloco com visual estilo *Tool Forge* (tampo *Seared Stone* escuro + pernas metálicas claras) e GUI industrial unificada para personalização 100% visual de ferramentas e armas do Tinkers' Construct e addons (`ToolCore`), sem alterar atributos, durabilidade, traits ou slots de modificadores e sem uso de Mixins *(compatível inclusive com lazy baking / VintageFix)*:
  - **Transmog de Materiais por Peça**: slots visuais para cada componente real da ferramenta com busca, indicador de cor, restauração individual (**Orig**) e aplicação em todas as peças (**Todas**).
  - **Controle de Overlays de Modificadores**: oculte ou exiba individualmente os overlays de modificadores instalados com toggle de olho (**Visível** / **Oculto**) e botões rápidos **Mostrar Tudo** / **Ocultar Tudo**.
  - **Nome, Cor & Multicor**: renomeie ferramentas com paleta clicável das 16 cores vanilla, modo **Multicor (Arco-Íris)** letra por letra, **Negrito** e **Itálico** com preview em tempo real.
  - **Preview Ampliado em Tempo Real (3×)** antes de confirmar; aplicar consome apenas `1×` **Lápis-Lazúli** (bloqueado automaticamente se não houver alterações pendentes) e **Reset** é gratuito.
  - **Tooltip Discreto**: indica ferramentas personalizadas e detalha os overrides ao segurar `Shift`.
- **Template de Relato de Bugs**: adicionado [`docs/BUG_REPORT_TEMPLATE.md`](docs/BUG_REPORT_TEMPLATE.md).

### Alterado

- **Compatibilidade com Tinkers' Antique `2.13.0.210+`**: atualizado o build e o range de dependência (`required-after:tconstruct@[1.12.2-2.13.0.209,)`) para suportar `Tinkers' Antique 2.13.0.210` (que removeu o prefixo `1.12.2-` da versão do mod) e futuras atualizações patch, mantendo compatibilidade com `1.12.2-2.13.0.209`.
- **Nova GUI Industrial do Monitor da Fundição (`Seared Smeltery Monitor Controller`)**: interface redesenhada no padrão *Seared/Iron* unificado com tanque vertical exibindo os sprites reais dos fluidos, régua de graduação, barra de nível/lava, cards 3D interativos das estações (*Casting Table* e *Casting Basin*), botões quadrados com ícones (`1x`, `4x`, `Max`/`Parar`, `Auto` + LED) e barra inferior do *Alloy Guard* com escudo de status.
- **Texturas do Monitor & Controlador de Redstone Selado**:
  - `Seared Smeltery Monitor Controller` redesenhado com tela CRT escura dedicada (estados **OFF** e **ON** clean com barras de telemetria ciano e LEDs).
  - `Seared Redstone Controller` redesenhado com base oficial em *Seared Bricks* e núcleo de redstone chanfrado.

### Corrigido

- O monitor da Smeltery preserva o estado e a fila de fundição quando o indicador de atividade acende ou apaga.

## [0.1.0] — Tinker's Extra Modifiers

### Adicionado

- **Embossment Expander I e II**: progressão de capacidade de *embossments* (`1 → 2 → 3`) custando 1 slot de modificador cada, aplicada sequencialmente em ferramentas elegíveis (`ToolCore`).
- **Engrenagens de Alcance (`Reach Gear I & II`)**: modificadores em 2 níveis que concedem `+2` e `+4` blocos de alcance (`EntityPlayer.REACH_DISTANCE`) em qualquer `ToolCore` (Tier II exige Tier I; 1 slot cada).
- **Engrenagens de Escavação (`Excavation Gear I & II`)**: modificadores endgame em 2 níveis alternáveis pela tecla `H` (`Desligado` → `Linha +2L` → `Área +2×2`), expandindo ferramentas `1×1` para `3×1`/`3×3` e Hammers/Excavators para `5×3`/`5×5` (Tier II exige Tier I; 1 slot cada).
- **Material Endgame — Aetherullyn**:
  - Liga na Smeltery (`288 mB Manyullyn + 144 mB Cobalt + 144 mB Ardite → 144 mB Molten Aetherullyn`, `1100 °C`, `#9A3B82`), além de `Lingote de Aetherullyn` e `Bloco de Aetherullyn`.
  - Traits **Soberania do Nether** (`+30%` velocidade de mineração, `+50%` no Nether; `+25%` a `+40%` de dano escalando com a vida máxima do alvo de `20 HP` a `200+ HP`) e **Ressonância Catalítica** (`+1` slot livre de modificador e `+10%` de durabilidade, velocidade e ataque, aplicado uma única vez por ferramenta).
- **Gema da Harmonia (Dualidade)**: modificador `silk_fortune_harmony` que permite combinar **Fortuna / Sorte** (preservando o nível real) e **Toque Suave** (incluindo compatibilidade com o trait *Squeaky*) na mesma ferramenta, com alternância pelo atalho `G`.
- **Modificadores Utilitários**:
  - **Adaptador de Arado para Picareta** (`V`): permite arar terra `1×1` com picaretas do Tinkers.
  - **Núcleo Magnético** (`M`): coleta direta de drops minerados e atração de itens e XP em raio de `6` blocos.
  - **Núcleo de Viagem — Ender Traveler**: destaca *Travel Anchors* e *TelePads* do **Ender IO** em até `64` blocos e teleporta com `Shift + Clique Direito`.
- **Bancada Removedora de Modificadores**: bloco com GUI paginada que remove modificadores instalados por `1× Estrela do Nether` e devolve os slots correspondentes.
- **Monitor Controlador da Fundição**: controlador multibloco da Smeltery com telemetria térmica/combustível, lista paginada de fluidos (`<`/`>` e scroll do mouse) com barra de preenchimento do tanque e barras proporcionais por fluido, fixação (*Pin*), **Alloy Guard** com ciclo de múltiplas ligas (`<`/`>`) e liberação por lote, botão `Parar Lote`, filtros (`Ambos` / `Mesas` / `Bacias`), vazamento em lote (`1x`, `4x`, `Max`), **Auto Pour** coordenado entre Faucets e descarte seguro de resíduo quebrado com `Shift + Clique Direito` (apenas sobras `< 1` lingote/gema).
- **Controlador de Redstone Selado**: bloco válido para Smeltery e Tinker Tank com modos normal e invertido.
- **Reciclagem Integral de Peças (100%)**: registro de receitas de fusão devolvendo 100% de `IToolPart.getCost()` sem sobrescrever receitas existentes.
- **Modelos, Texturas, Receitas e Traduções**: suporte completo em `pt_br` e `en_us` e seção **EmbossLimit** no livro *Materials and You*.

### Alterado

- **Visual do Monitor Controlador da Fundição**: texturas refeitas com base oficial em **Seared Brick** do Tinkers' Construct para integração visual perfeita com a parede da forja nos estados inativo e ativo.

### Corrigido

- Estado ativo do **Monitor Controlador da Fundição** preservado durante os ciclos periódicos de validação da Smeltery.
- Blockstate do **Controlador de Redstone Selado** alinhado à chave canônica `inverted=…,powered=…`.
- Compatibilidade entre **Squeaky**, **Luck** e a **Gema da Harmonia** restringida exclusivamente às ferramentas que possuem a gema instalada.

### Verificação

- Build Gradle, testes unitários JUnit, verificação de assets `16×16` (`verifyAssets`) e bytecode Java 8 (`verifyBytecode`) aprovados.
- Roteiro de validação manual in-game documentado em [`docs/CHECKLIST.md`](docs/CHECKLIST.md).
