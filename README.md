# Tinker's Extra Modifiers 0.1.0

Addon para Minecraft 1.12.2 e Tinkers’ Antique que amplia as ferramentas e a automação da Smeltery sem substituir o sistema de modificadores do Tinkers’ Construct.

## Objetivo

O addon adiciona novos modificadores, utilidades para ferramentas, controladores de Smeltery e uma bancada para manutenção. A proposta é oferecer mais possibilidades de automação e personalização mantendo a progressão, os slots e as receitas do Tinkers.

## Itens, blocos e funções

- **Embossment Expander I**: aumenta o limite de embossments da ferramenta para dois.
- **Embossment Expander II**: aumenta o limite para três e exige o Expander I.
- **Duality Harmony Gem**: alterna entre Fortuna e Toque Suave em ferramentas compatíveis, preservando o nível real de Fortuna. Também trata Squeaky como fonte de Toque Suave I.
- **Pickaxe Tiller**: permite alternar a função de preparar terra com a picareta.
- **Mining Magnet**: atrai itens próximos enquanto estiver ativo.
- **Ender Traveler**: oferece viagem entre pontos configurados e teleporte de retorno.
- **Modifier Removal Bench**: remove modificadores selecionados de uma ferramenta e devolve o slot correspondente.
- **Seared Smeltery Monitor Controller**: acompanha a Smeltery, controla filtros, proteção de ligas, fluido fixado, Auto Pour e lotes de vazamento.
- **Seared Redstone Controller**: ativa ou desativa a Smeltery conforme sinal de redstone, com modo invertido.
- **Seared Faucet**: mantém o vazamento enquanto houver sinal contínuo, retomando quando a mesa ou bacia voltar a aceitar fluido.
- **Reciclagem de peças fundidas**: receitas registradas pelo addon devolvem o custo integral da peça em fluido, sem a perda anterior de 2%.

Os itens funcionam apenas em ferramentas elegíveis do Tinkers’ Construct. Armaduras não são alteradas.

Addon para Minecraft 1.12.2 e Tinkers Antique. Toda ferramenta elegível pode receber um embossment gratuitamente. O Expansor I aumenta a capacidade para dois; o Expansor II aumenta para três e exige o I instalado anteriormente. Cada expansor custa um slot normal de modificador. O addon não modifica armaduras.

O tooltip das ferramentas mostra `Embossments: usados/limite`, em dourado quando a capacidade está cheia ou excedida. O livro do Tinkers inclui a seção **EmbossLimit**, com progressão, custos e receitas dos expansores em português e inglês.

Texturas ativas: **cristal rúnico**, com cristal ciano no Tier I e dois cristais violetas no Tier II. São PNGs transparentes de 16×16 pixels, selecionados de `texture/ideas/02_cristal`. As texturas de entrada anteriores continuam preservadas na raiz de `texture`.

## Instalação

Use uma cópia do mundo para o primeiro teste. Instale **somente `EmbossLimit-0.1.0.jar`** da pasta `build/libs` no cliente e servidor. Não instale arquivos `-dev`, `-sources` ou `-runtime-tests`.

Dependências auditadas: Minecraft 1.12.2, Forge 14.23.5.2864, Mantle **1.12-1.3.3.55** e Tinkers Antique **1.12.2-2.13.0.209**. As versões declaradas de Mantle e Tinkers são verificadas exatamente. O ambiente alvo usa Cleanroom 0.6.11-alpha, Relauncher 1.1.4 e Java 25. TMM 1.0.5 deve manter:

```text
B:globalUnlimitedEmboss=false
B:globalUnlimitedEmbossConArm=false
```

O addon funciona pela API do Tinkers e não referencia classes do TMM. A presença do TMM não é uma dependência de código. Configurações que removam o aspect original ou outros addons que o substituam são incompatíveis e produzem um erro de inicialização explicativo.

Na Tool Station/Tool Forge, aplique o Expansor I e depois, em outra operação, o II. Tentar aplicar os mesmos upgrades novamente não funciona. Ferramentas antigas não são migradas: seus embossments, traits e materiais são preservados, mesmo se excederem três. Elas só recebem outro embossment se estiverem abaixo da capacidade autorizada pelos Expanders.

| Item | Receita 3×3 mais difícil |
| --- | --- |
| Expansor I | Padrão `GCG/ADA/MMM`: 2 blocos de ouro, 1 de cobalto, 2 de ardite, 1 de diamante e 3 de manyullyn |
| Expansor II | Padrão `MDM/GNG/MDM`: 4 blocos de manyullyn, 2 de diamante, 2 de ouro e 1 Estrela do Nether |

G = bloco de ouro; C = bloco de cobalto; A = bloco de ardite; D = bloco de diamante; M = bloco de manyullyn; N = Estrela do Nether. Cada receita produz um expansor.

## Compilar

O wrapper fixa Gradle 9.7.0 e seu SHA-256. Execute o Gradle com JDK 25; a toolchain Java 8 compila o addon para major 52. O primeiro build precisa de acesso aos repositórios e pode baixar toolchains auxiliares.

Coloque em `libs` os JARs auditados (não redistribuídos no código-fonte):

- `forge-1.12.2-14.23.5.2864-universal.jar`
- `Mantle-1.12-1.3.3.55.jar`
- `TinkersAntique-1.12.2-2.13.0.209.jar`
- `tconmodmod-1.12.2-1.0.5.jar`

Com `JAVA_HOME` configurado:

```powershell
.\gradlew.bat --gradle-user-home .gradle-home clean build
```

Alternativamente, `tools/build.ps1 -JavaHome <JDK> -ModsPath <mods> -ForgeJar <universal>` copia as dependências fornecidas, compila e gera também o addon separado de testes. O build verifica os hashes das dependências, texturas e bytecode. O artefato distribuível é `build/libs/EmbossLimit-0.1.0.jar`, já reobfuscado.

Veja [documentação técnica](docs/TECNICO.md) e [checklist de validação](docs/VALIDACAO.md) para limitações e evidências.
