# Checklist de validação

Data: 14/11/2026. A instância original foi usada somente para leitura de dependências e configurações. Os testes executam em diretórios separados dentro deste projeto.

## Ambiente real exercitado

- Minecraft 1.12.2; Forge informado pelo runtime: 14.23.5.2864.
- Cleanroom 0.6.11-alpha; Java 25.0.0, Azul Zulu.
- Mantle 1.12-1.3.3.55; Tinkers Antique 1.12.2-2.13.0.209.
- TMM 1.0.5, com unlimited de ferramentas e armaduras desligado.
- Tinkers Evolution 1.1.7; Antique Armory 1.3.0; LibNine 1.2.2.
- Fugue 0.24.4 e Scalar Legacy 1.0.1, fornecidos pelo pack para compatibilidade com Java moderno.

O Relauncher 1.1.4 está presente na instância. Os testes iniciaram diretamente o runtime instalado por ele, sem passar novamente pelo processo de relaunch. O conjunto isolado não inclui todos os mods e scripts do E2EE.

## Verificações automatizadas

- [x] Build Gradle, testes JUnit e reobfuscação.
- [x] Compilação contra APIs reais; Forge 2864 remapeado à frente no classpath de `main`.
- [x] Major 52 em todas as classes próprias do JAR distribuível.
- [x] Texturas 16×16 com alpha e pixels transparentes. Após a seleção visual, os assets ativos usam as cópias de `texture/ideas/02_cristal`.
- [x] Capacidade 1, 2, 3 e Tier II isolado igual a 1; duplicatas não concedem capacidade adicional.
- [x] Contagem de compounds `extratrait*`, sem contar traits ou modifiers comuns.
- [x] Consultas preservam NBT; fixture incorreta com chave literal `BaseModifiers` não concede capacidade.
- [x] Servidor dedicado chega ao mundo no Cleanroom/Java 25 com os mods listados.
- [x] Patch aplicado a 213 modifiers de embossment; instalação repetida é idempotente.
- [x] Primeiro embossment gratuito; segundo e terceiro liberados pelos respectivos tiers.
- [x] Receitas nativas completas de embossment consomem os ingredientes corretos.
- [x] Bloqueios em 1/1, 2/2 e 3/3; rejeição de novas aplicações em ferramentas antigas sobre o limite.
- [x] Prévias repetidas e tentativa de execução rejeitada preservam ingredientes e NBT.
- [x] Tier I custa um slot; Tier II custa outro; total de dois slots.
- [x] Tier II sem I, aplicação repetida e falta de slots são rejeitados sem consumir itens.
- [x] Tentativa de instalar ambos os tiers na mesma operação não consome o Tier II.
- [x] Modifier comum diamond continua funcionando com seu custo nativo e não aumenta capacidade.
- [x] Reconstrução normal preserva três embossments, capacidade e custo nativo dos slots.
- [x] Serialização e desserialização do ItemStack preservam NBT.
- [x] Ferramentas antigas sem Expanders mantêm seus embossments; quatro embossments não são truncados.
- [x] Expanders funcionam nos equipamentos registrados: ferramentas, armas, arcos, flechas, virotes, shuriken e cetro do Tinkers Evolution.
- [x] Quatro peças reais do Antique Armory rejeitam ambos os Expanders.
- [x] Ore Dictionary contém todos os ingredientes solicitados.
- [x] Ambas as receitas de crafting reconhecem o padrão, retornam o item correto e rejeitam o padrão incompleto.
- [x] Cliente chega ao menu no Cleanroom/Java 25.
- [x] Modelos dos dois itens resolvem as texturas esperadas; captura de tela conferida visualmente, sem textura roxa/preta nos itens do addon.

O servidor final registrou **207 verificações aprovadas** em `docs/runtime-server.log`. O cliente registra `EMBOSSLIMIT_CLIENT_TESTS_PASSED` em `docs/runtime-client.log`. Os três testes JUnit passaram sem erros ou falhas; o relatório está em `docs/junit-results.xml`.

O cliente isolado apresenta avisos de recursos opcionais ausentes de outras integrações do Tinkers Evolution, como Applied Energistics 2, porque esses mods não integram o conjunto mínimo. Nenhum dos dois itens EmbossLimit apresenta textura ausente. Esses avisos não devem ser apresentados como erros corrigidos pelo addon.

## Reprodução

Dois `clean build reobfRuntimeTests` da versão visual anterior passaram e produziram o mesmo JAR, com SHA-256 `7cedb44c5d81931a15ec7a0f1f1f7b7000a138a6bcb8c83c8c2316df346775a2`. Os resultados históricos estão em `REPRODUCIBILITY.json`, com logs `build-clean-1.log` e `build-clean-2.log`.

Na atualização visual posterior, somente as duas texturas do mod foram substituídas pelo conceito de cristal rúnico; a lógica e as receitas permaneceram iguais. O build e a verificação do cliente foram executados novamente. O log está em `build-texture-update.log`, e o SHA-256 atual está em `dist/SHA256SUMS.txt`. Não se atribui ao JAR com as novas texturas o hash ou a repetição de builds limpos da versão visual anterior. `CLASSPATH.txt` e `classpath-check.log` confirmam a API Forge 2864 como primeiro arquivo no classpath de compilação. O script `tools/verify-artifact.ps1` gera os relatórios `javap` e o SHA-256 final.

## Verificação manual restante no pack completo

- [ ] Abrir uma cópia do mundo original com todos os mods, scripts e receitas do pack.
- [ ] Conferir textos e interação visual na Tool Forge em inglês e português brasileiro.
- [ ] Conferir o fluxo de retirada do resultado da Tool Forge por um jogador e alterações por troca física de peças.
- [ ] Conectar um cliente ao servidor e conferir a sincronização no inventário.
- [ ] Conferir ferramentas antigas reais do save, além das fixtures e itens de teste.

As receitas e regras foram exercitadas pelas APIs nativas no servidor, e os itens foram renderizados pelo cliente real. Isso não equivale a afirmar que todos os fluxos de interface, todos os saves existentes ou o modpack inteiro foram testados.

## Reexecutar

Depois de compilar o addon opcional com `gradlew.bat reobfRuntimeTests`, execute `tools/smoke-cleanroom.ps1` informando a pasta de mods e um arquivo de EULA já aceito. O servidor encerra automaticamente após os testes. Depois, execute `tools/smoke-client.ps1`; ele chega ao menu, valida os modelos, gera a captura e fecha o cliente. Nunca copie o addon `-runtime-tests.jar` para a instância de uso normal.

## Tooltip e livro — adição

Build validado em build/build-tooltip-final.log; 3 testes unitários sem falhas. Servidor dedicado: 207 verificações aprovadas em build/tooltip-server.log. O teste cliente verifica o carregamento das três páginas da seção EmbossLimit, o contador 0/1 e a cor dourada em 1/1. Recursos do livro em en_us e pt_br; receitas conferidas contra os JSONs de crafting.

O layout das páginas dentro de um mundo ainda requer conferência manual; o carregamento de conteúdo no menu não valida a renderização da interface do livro com jogador conectado.
