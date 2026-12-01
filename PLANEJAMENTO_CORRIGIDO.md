# EmbossLimit — revisão e planejamento corrigido

> Registro histórico da revisão inicial. A implementação e a auditoria posteriores estão documentadas em `README.md`, `docs/TECNICO.md` e `docs/VALIDACAO.md`. As observações de ausência de código/JARs abaixo descrevem o estado anterior à implementação.

## Objetivo e estado verificado

Criar um addon para Minecraft 1.12.2 com capacidade de 1, 2 ou 3 embossments, controlada por dois Expanders que custam um modifier slot nativo cada. Abranger ferramentas, armas, arcos e projéteis modificáveis do Tinkers; excluir armaduras. Preservar itens antigos, inclusive os que já tenham mais de três embossments, bloqueando novas aplicações acima da capacidade.

A pasta atual contém apenas as texturas. Os dois arquivos em `texture/` têm cabeçalho PNG com dimensões 16×16, profundidade de 8 bits e tipo de cor 6 (RGBA). A transparência efetiva dos pixels ainda deve ser validada. Não há projeto Gradle nem implementação para corrigir neste momento. O caminho da instância de jogo ainda não foi informado; a auditoria binária das versões exatas permanece pendente.

## Problemas do planejamento original e soluções

| Problema ou risco | Correção |
| --- | --- |
| “Nunca permitir quatro” conflita com preservar ferramentas antigas. | Três é o teto para novas aplicações. Itens antigos acima dele permanecem intactos e não recebem mais embossments. Não existe migração automática. |
| Java 25 do jogo é confundido com o Java de compilação e do Gradle. | Fixar separadamente JVM do Gradle, toolchain de compilação Java 8 e runtime Cleanroom Java 25. `sourceCompatibility` e `targetCompatibility` sozinhos não impedem chamadas a APIs posteriores ao Java 8. |
| Escolher ForgeGradle ou RetroFuturaGradle sem validar a versão do Forge pode produzir um build para outro ambiente. | Usar RetroFuturaGradle como candidato inicial, já presente em outro projeto local, mas aprovar a configuração somente após confirmar Forge 14.23.5.2864 e reobfuscação. Não substituir silenciosamente a versão do Forge. Fixar plugin, wrapper, mappings e dependências. |
| As assinaturas e o conteúdo de `ExtraTraitAspect` são tratados como fatos já auditados. | Inspecionar os JARs exatos com `javap -p -c -s` antes de implementar. Verificar se o aspect também impõe restrições de materiais, duplicação ou elegibilidade; preservar essas regras, substituindo apenas o limite numérico. |
| Alterar todos os `ModExtraTrait` pode atingir armaduras que compartilhem essas instâncias. | Restringir a política aos equipamentos elegíveis. Para armaduras e outros itens fora do escopo, delegar aos aspects originais preservados, sem mudar o comportamento. Os Expanders também precisam rejeitar armaduras explicitamente. |
| Supor que `ToolModifier` já fornece exatamente os aspects desejados pode duplicar persistência ou cobrança. | Auditar construtor e herança. Manter uma única ocorrência dos mecanismos de aplicação única, persistência e custo. Usar `freeModifier` uma vez por Expander; nunca descontar slots manualmente. |
| Usar apenas `current < capacity` sem conhecer o fluxo da receita pode permitir ou bloquear aplicações incorretamente. | Inspecionar a semântica de `stack` e `original`, a ferramenta temporária e a ordem dos modifiers. Validar sobre o estado correto da operação, incluindo múltiplos ingredientes e chamadas repetidas da prévia. |
| `postInit` não garante sozinho que outro mod não alterará os aspects depois. | Confirmar mod IDs e ordem de carregamento dos mods envolvidos. Instalar o patch após a integração relevante e verificar sua integridade ao terminar a inicialização. Não criar um patch periódico. |
| Reflection pode falhar silenciosamente e deixar o mod sem sua função principal. | Centralizar acesso, validar estrutura antes de alterar e executar a substituição de forma idempotente. Em incompatibilidade, interromper a inicialização com diagnóstico claro; não iniciar alegando que a política está ativa. |
| Prefixo `extratrait` e estrutura NBT foram especificados sem evidência do binário alvo. | Confirmar a representação real e fixtures do NBT. Depois contar entradas da lista `Modifiers` cujo `identifier` começa com `extratrait`, uma por entrada, sem contar traits nem todos os `BaseModifiers`. Divergência exige revisar o contrato antes de codificar. |
| `ResourceLocation` e registro individual são tratados como garantia contra erros binários. | Compilar contra APIs reais e conferir também os descriptors emitidos, incluindo retorno e tipos apagados por generics. A forma de chamada sozinha não corrige um classpath incorreto. |
| A configuração unlimited desligada é apenas uma recomendação, apesar de ser condição do alvo. | Mantê-la como requisito da instalação suportada. Conferir a configuração efetiva, não apenas a presença de uma linha em qualquer arquivo. Configuração divergente impede aprovação da integração oficial. |
| A etapa “Gradle funcional” vem antes de estabelecer Forge e dependências. | Validar primeiro um projeto mínimo com a cadeia real de desenvolvimento. Compilar um projeto Java vazio não demonstra que o mod é compilável. |
| Bytecode major 52 e `javap` são tratados como prova suficiente. | Combinar inspeção com execução do JAR reobfuscado no cliente e servidor. O JAR deve conter apenas classes e recursos do addon, sem dependências ou stubs embutidos. |
| Nomes Ore Dictionary e chaves de tradução são presumidos. | Confirmar os nomes no ambiente alvo e os padrões de localização usados pelas APIs reais. Usar receitas `forge:ore_shaped` compatíveis com 1.12.2. |

## Contrato de comportamento

| Expanders presentes | Capacidade para novas aplicações |
| --- | --- |
| Nenhum | 1 |
| Apenas I | 2 |
| I e II | 3 |
| Apenas II, em NBT antigo ou adulterado | 1 |

- Tier I e Tier II só podem ser aplicados uma vez cada; Tier II exige Tier I previamente instalado. Não suportar instalar ambos na mesma operação: rejeitar a combinação sem consumir itens.
- Cada Expander exige pelo menos um slot livre e consome exatamente um slot pelo mecanismo nativo. Embossments continuam sem cobrança adicional de slots introduzida pelo addon.
- Atingir ou exceder a capacidade bloqueia o próximo embossment. Nenhuma tentativa rejeitada modifica a ferramenta ou consome ingredientes.
- Não conceder capacidade extra com base no número de embossments antigos. A capacidade autorizada depende exclusivamente dos Expanders válidos.
- Não modificar traits, materiais ou NBT de itens apenas ao carregar o mundo. Atualizações normais do Tinkers durante operações válidas devem preservar os dados existentes.
- Preservar as demais regras do Tinkers, como elegibilidade de peças e materiais. Expanders aumentam capacidade; não tornam qualquer combinação de embossments válida.
- Manter IDs, nomes, receitas e traduções especificados no documento original. Sem configurações novas de balanceamento, comandos ou rede personalizada.

## Implementação incremental

### 1. Auditar dependências e estabelecer o build

Obter os JARs exatos de Mantle 1.3.3.55, Tinkers Antique 2.13.0.209 e TMM 1.0.5; registrar origem e SHA-256. Inspecionar também Tinkers Evolution 1.1.7 e Antique Armory 1.3.0 para os testes. Confirmar mod IDs, descriptors, formato NBT, semântica de aspects e interferências do TMM. Não usar código da branch atual como prova da versão instalada.

Preparar wrapper e versões fixas, compilação com JDK 8, dependências reais deobfuscadas para desenvolvimento e JAR final reobfuscado. Tinkers e Mantle são dependências diretas; manter TMM no ambiente de integração e no classpath de compilação apenas se houver referência real à sua API. Não empacotar esses mods no addon. Separar o servidor Forge de desenvolvimento da validação no runtime Cleanroom.

Critério de saída: `gradlew.bat clean build` gera o mod mínimo; todas as classes próprias têm major 52; a versão resolvida do Forge corresponde ao alvo e o artefato distribuível é identificado sem ambiguidade.

### 2. Itens e recursos

Registrar individualmente `embosslimit:embossment_expander_1` e `embosslimit:embossment_expander_2`. Isolar model registration no lado cliente. Copiar as texturas existentes para os nomes minúsculos finais sem alterar os originais, preservando seus pixels. Validar RGBA, dimensões e pixels transparentes. Adicionar models, receitas, traduções e metadados do mod.

Critério de saída: cliente inicia, os dois itens renderizam e as receitas produzem os itens corretos. Servidor dedicado inicia sem carregar classes exclusivas do cliente.

### 3. Expanders e capacidade

Criar uma política central de capacidade e leitura do NBT. Implementar dois modifiers simples com aplicação única, persistência e custo nativo, sem duplicar aspects herdados. Acrescentar a exigência do Tier I e a exclusão explícita das armaduras. Não criar infraestrutura genérica de tiers para apenas dois upgrades.

Critério de saída: cada upgrade custa exatamente um slot, mantém o custo após salvar/reabrir e após operações normais de reconstrução do Tinkers, e não pode ser repetido. Tier II isolado e instalação simultânea dos dois tiers são rejeitados.

### 4. Substituição do limite

Implementar `EmbossLimitAspect` e um único accessor de aspects. Auditar todas as instâncias relevantes de `ModExtraTrait`, preservar a ordem dos aspectos não relacionados e substituir apenas a responsabilidade pelo limite. Conservar os aspectos originais necessários para delegação em itens fora do escopo. A instalação repetida não pode duplicar o novo aspect. Não modificar o NBT durante validações de receita.

Critério de saída: progressão 1 → 2 → 3 funciona com `globalUnlimitedEmboss=false`; nenhum quarto embossment novo é aceito; armaduras mantêm o comportamento original. Falhas estruturais produzem diagnóstico de inicialização e não deixam uma integração parcialmente instalada.

### 5. Validação e entrega

Executar testes da política e testes de integração reais. Inspecionar classes compiladas e o JAR final reobfuscado, considerando os mappings esperados em cada fase. Fixar ordenação de arquivos e remover timestamps variáveis do arquivo ZIP; comparar dois builds limpos com os mesmos inputs. Documentar requisitos de rede/cache: reproduzível não significa automaticamente compilável offline.

Entregar fonte, wrapper, recursos, JAR final, SHA-256, instruções de instalação, documentação técnica, relatório das assinaturas e checklist com resultados reais. Distinguir claramente “compilado”, “testado em Forge” e “testado no Cleanroom alvo”. Não declarar aprovação dos testes que não foram executados.

## Matriz mínima de testes

- Capacidade: nenhum tier, I, I+II e II isolado; NBT sem lista de modifiers; traits múltiplas por embossment; modifiers comuns misturados.
- Aplicação: limites 0/1, 1/1, 1/2, 2/2, 2/3 e 3/3; tentativa de quarto embossment; regras originais de material e combinação preservadas.
- Slots: zero slots livres, um slot livre, ambos os upgrades em sequência, tentativa repetida e reconstrução após reparo/troca de peça. Embossment não recebe cobrança de slot do addon.
- Transações: prévia repetida, retirada do resultado, múltiplos ingredientes e tentativa simultânea de tiers; rejeições preservam itens e NBT.
- Legado: ferramentas com 2, 3 e 4+ embossments sem Expanders continuam intactas; instalar um Expander não concede novos embossments enquanto a quantidade existente atingir a capacidade.
- Escopo: ferramentas de mineração, armas, arcos e projéteis elegíveis; armaduras do Antique Armory mantêm suas regras, incluindo tentativa de uso dos novos itens.
- Persistência: salvar/reabrir mundo, reiniciar servidor, sincronização cliente/servidor e operações usuais de atualização da ferramenta.
- Compatibilidade: cliente e servidor dedicado com dependências principais; integração com TMM desligado para unlimited, Tinkers Evolution e Antique Armory nas versões alvo.
- Artefato: startup sem erros de linkage, resources completos, ausência de stubs e dependências embutidas, major 52 em todas as classes próprias e hash reproduzível.

## Pendência para iniciar a implementação

Informar o caminho da instância do modpack ou disponibilizar os JARs exatos. A arquitetura acima define o comportamento desejado; a escolha final das chamadas, do acesso aos aspects e da configuração exata de build deve ser aprovada pela auditoria desses binários. Se o aspect original reunir regras que não possam ser separadas com segurança, interromper essa etapa e revisar a estratégia, sem remover restrições por tentativa.

## Referências consultadas

- Tinkers Antique, repositório oficial: https://github.com/Elite-Modding-Team/TinkersAntique
- ModifierAspect na branch 1.12, referência preliminar, sem substituir auditoria do JAR: https://raw.githubusercontent.com/Elite-Modding-Team/TinkersAntique/1.12/src/main/java/slimeknights/tconstruct/library/modifiers/ModifierAspect.java
- RetroFuturaGradle, releases: https://github.com/GTNewHorizons/RetroFuturaGradle/releases
