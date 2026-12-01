# Changelog

## 0.1.0 — Tinker's Extra Modifiers

### Adicionado

- Embossment Expander I e II com progressão de capacidade de embossments.
- Duality Harmony Gem com alternância entre Fortuna e Toque Suave.
- Compatibilidade da gema com Squeaky como fonte de Toque Suave I.
- Pickaxe Tiller, Mining Magnet e Ender Traveler.
- Modifier Removal Bench para remoção controlada de modificadores.
- Seared Smeltery Monitor Controller com filtros, Auto Pour e controle de lotes.
- Seared Redstone Controller com sinal invertido.
- Seared Faucet com acionamento por sinal contínuo.
- Modelos, texturas, receitas e traduções em português e inglês.

### Corrigido

- Recuperação de peças fundidas alterada para devolver 100% do custo de `IToolPart.getCost()`.
- Blockstate do Seared Redstone Controller alinhado à chave canônica `inverted=…,powered=…`.
- Estado ativo do monitor preservado durante a validação periódica da Smeltery.
- Compatibilidade entre Squeaky, Luck e a Duality Harmony Gem limitada às ferramentas que possuem a gema.

### Verificação

- Build, testes unitários, verificação de assets e bytecode Java 8 aprovados.
- Testes in-game de Smeltery, HEI, bancada e torneira devem ser executados conforme [checklist.md](checklist.md).
