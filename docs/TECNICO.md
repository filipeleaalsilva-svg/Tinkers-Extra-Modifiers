# Implementação e build

## Política

IDs de itens: `embosslimit:embossment_expander_1` e `embosslimit:embossment_expander_2`. IDs de modifier: `embossment_expander_1` e `embossment_expander_2`.

`EmbossmentCapacity` consulta a presença dos Expanders com `TinkerUtil.hasModifier`. Na versão auditada, essa API lê a lista de strings `TinkerData.Modifiers`, informalmente chamada de BaseModifiers na especificação. Ela não é uma chave literal `BaseModifiers` na raiz. A contagem de embossments usa exclusivamente a lista de compounds `Modifiers` na raiz, contando identifiers iniciados por `extratrait`.

A presença de Tier I concede capacidade 2; I+II concede 3; II isolado concede 1. A quantidade antiga de embossments nunca concede capacidade extra e nunca é truncada. As consultas não escrevem NBT.

Expanders estendem `slimeknights.tconstruct.tools.modifiers.ToolModifier`. O construtor de `Modifier` os registra automaticamente, portanto não há segundo registro explícito. `SingleAspect`, `DataAspect` e `freeModifier` cuidam da aplicação única, persistência e custo. O Tier II também verifica Tier I no item original. Não há escrita manual nos contadores de slots no código distribuível.

`ModifierAspectAccessor` acessa somente `Modifier.aspects`. O aspect original não é público e é reconhecido pelo nome binário completo `slimeknights.tconstruct.tools.modifiers.ModExtraTrait$ExtraTraitAspect`. Todas as instâncias são verificadas antes da substituição. A posição dos aspects é mantida; o patch pode ser executado novamente sem duplicação. A verificação no loadComplete detecta alterações incompatíveis após postInit.

O aspect substituto verifica a cópia de trabalho da receita, permitindo apenas `quantidade < capacidade` antes de aplicar. Isso conta os embossments adicionados durante a mesma operação. Os mecanismos originais de aplicação única, peças e compatibilidade de traits permanecem ativos. Nenhuma mudança ocorre apenas ao carregar ferramentas antigas.

Somente `ModExtraTrait` é alterado. O `ModExtraArmorTrait` do Antique Armory tem outra hierarquia e permanece intacto. A elegibilidade dos Expanders exige `ToolCore`; armaduras derivadas de `ArmorCore` não passam. Para itens fora do escopo, o aspect novo delega ao original.

## Forge real e limitações do RFG

RetroFuturaGradle 2.0.3 prepara Minecraft 1.12.2 usando internamente os patches Forge 2847. Não existe nesta configuração uma substituição desse ambiente interno por 2864. Isso afeta os launchers de desenvolvimento do RFG.

Para compilar o addon contra a API alvo, `remapForgeApi` remapeia o **JAR universal oficial Forge 2864** de nomes Notch para MCP stable 39 usando SpecialSource fornecido pelo RFG. O resultado fica **antes** do ambiente preparado no classpath de compilação de `main`. Não são criados stubs. A saída do addon é reobfuscada pelo RFG para nomes SRG e testada separadamente no Cleanroom real, que informa Forge 2864.

Não use `runClient`/`runServer` do RFG como prova da versão 2864. Não distribua o JAR universal remapeado nem os JARs de terceiros junto com o addon.

A tarefa fornecida por `tools/verify-classpath.init.gradle` verifica a precedência da API 2864 e salva a ordem efetiva em `docs/CLASSPATH.txt`. O resultado desta execução está em `docs/classpath-check.log`.

Gradle roda em JDK moderno; `main` usa toolchain Azul Java 8. Todas as classes próprias são verificadas como major 52. As tarefas de arquivo desativam timestamps variáveis e fixam a ordem das entradas. A compilação offline não é garantida: o RFG consulta recursos mesmo com caches locais.

## Assinaturas auditadas

Os relatórios em `docs/javap` registram `javap -p -c -s -verbose` das classes do JAR distribuível. Os registros Forge usam:

```text
setRegistryName(ResourceLocation) -> IForgeRegistryEntry
IForgeRegistry.register(IForgeRegistryEntry) -> void
```

Não existe chamada a `registerAll(Object[])`. Os relatórios Forge original e remapeado permitem comparar o descriptor Notch `nf` com `net.minecraft.util.ResourceLocation`. O runtime Cleanroom é a confirmação adicional de linkage.

## Testes isolados

`src/runtimeTest` gera um addon opcional separado. Ele só executa com `-Dembosslimit.runtimeTests=true` e o mundo `embosslimit-test-world`, e encerra o servidor ao terminar. Nunca deve ser instalado no modpack de uso normal.

`tools/smoke-cleanroom.ps1` cria o servidor em `run/cleanroom-smoke`, copia apenas os mods necessários da instância e usa uma cópia de um arquivo de EULA já aceito. O script não aceita a EULA. Inclui Fugue, Scalar e a configuração Fugue da instância porque Tinkers Evolution depende dos ajustes de reflexão no Java 25. A configuração original e os mundos do usuário não são alterados.

`tools/smoke-client.ps1` usa esse conjunto em outro diretório, inicia o cliente com identidade local de teste, chega ao menu e verifica que os modelos usam as texturas dos dois itens. O addon opcional renderiza uma tela de inspeção e salva `screenshots/embosslimit-items.png` antes de encerrar o cliente. A captura conferida está em `docs/embosslimit-items.png`. Esse código de inspeção fica exclusivamente no JAR de testes.
