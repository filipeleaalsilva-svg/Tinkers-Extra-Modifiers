# Changelog

Todas as mudanças notáveis deste projeto são documentadas neste arquivo.

## [0.1.0] — Tinker's Extra Modifiers

### Adicionado

- **Embossment Expander I e II**: progressão de capacidade de *embossments* (`1 → 2 → 3`) custando 1 slot de modificador cada, aplicada sequencialmente em ferramentas elegíveis (`ToolCore`).
- **Gema da Harmonia (Dualidade)**: modificador `silk_fortune_harmony` que permite combinar **Fortuna / Sorte** (preservando o nível real) e **Toque Suave** (incluindo compatibilidade com o trait *Squeaky*) na mesma ferramenta, com alternância pelo atalho `G`.
- **Modificadores Utilitários**:
  - **Adaptador de Arado para Picareta** (`V`): permite arar terra `1×1` com picaretas do Tinkers.
  - **Núcleo Magnético** (`M`): coleta direta de drops minerados e atração de itens e XP em raio de `6` blocos.
  - **Núcleo de Viagem — Ender Traveler**: destaca *Travel Anchors* e *TelePads* do **Ender IO** em até `64` blocos e teleporta com `Shift + Clique Direito`.
- **Bancada Removedora de Modificadores**: bloco com GUI paginada que remove modificadores instalados por `1× Estrela do Nether` e devolve os slots correspondentes.
- **Monitor Controlador da Fundição**: controlador multibloco da Smeltery com telemetria térmica/combustível, lista paginada de fluidos com fixação (*Pin*), **Alloy Guard** com liberação por lote, filtros (`Ambos` / `Mesas` / `Bacias`), vazamento em lote (`1x`, `4x`, `Max`) e **Auto Pour** coordenado entre Faucets.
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
