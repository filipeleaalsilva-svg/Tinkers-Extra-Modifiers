# Checklist de teste in-game — Tinkers’ Extra Modifiers

## Preparação

- [ ] Usar Minecraft 1.12.2 com Forge 14.23.5.2864.
- [ ] Instalar `TinkersExtraModifiers-0.1.0.jar`, Tinkers’ Antique e dependências.
- [ ] Fazer backup do mundo de teste.
- [ ] Ativar HEI e cheats/op para obter blocos, fluidos e ferramentas.
- [ ] Registrar versão do mod, Forge e dependências no resultado do teste.

## 1. Seared Smeltery Monitor Controller

- [ ] Montar uma Smeltery mínima válida com controlador, tanque, mesa/bacia e monitor.
- [ ] Colocar o monitor voltado para norte, sul, leste e oeste; confirmar que a tela frontal fica na face correta.
- [ ] Confirmar que o monitor apagado aparece apagado no mundo e no inventário.
- [ ] Aguardar vários ciclos de validação; a tela deve acender sem perder configurações.
- [ ] Salvar uma preferência do monitor: fluido fixado, filtro, proteção de liga ou Auto Pour.
- [ ] Desmontar uma parede da Smeltery; a tela deve apagar e deixar de controlar a estrutura.
- [ ] Reconstruir a parede; a conexão deve voltar automaticamente.
- [ ] Recarregar o mundo; a tela deve manter vínculo e preferências.

## 2. Seared Redstone Controller

- [ ] Confirmar o bloco e o item no inventário do HEI.
- [ ] Testar sinal desligado/ligado com inversão desligada.
- [ ] Ativar a inversão e repetir sinal desligado/ligado.
- [ ] Confirmar as quatro combinações visualmente e verificar que o estado da Smeltery reage corretamente.
- [ ] Quebrar e recolocar o bloco; confirmar orientação, item e estado inicial.

## 3. Modifier Removal Bench

- [ ] Confirmar o bloco no HEI e inspecionar tampo, pés, laterais e partes vazadas.
- [ ] Colocar a bancada nas orientações disponíveis e verificar faces adjacentes.
- [ ] Abrir a interface com uma ferramenta válida contendo um modificador removível.
- [ ] Remover o modificador e confirmar a devolução do custo/slot conforme a regra do mod.
- [ ] Reabrir a bancada e confirmar que ferramenta, inventário e estado persistem após salvar/recarregar.

## 4. Recuperação integral de peças fundidas

- [ ] Fundir uma peça com custo de 72 mB e confirmar retorno de 72 mB.
- [ ] Fundir uma peça com custo de 144 mB e confirmar retorno de 144 mB.
- [ ] Repetir com peças de 288, 432 e 1152 mB.
- [ ] Testar pelo menos dois materiais com fluidos diferentes.
- [ ] Confirmar que receitas já fornecidas por outros mods continuam prevalecendo.
- [ ] Verificar que não há perda, duplicação ou fluido incorreto no tanque.

## 5. Duality Harmony Gem + Luck/Squeaky

- [ ] Aplicar a gema em uma ferramenta com Luck e Toque Suave tradicional.
- [ ] Alternar para Toque Suave I; confirmar drops de bloco íntegro.
- [ ] Alternar para Fortuna; confirmar o nível real de Luck e drops de Fortuna.
- [ ] Aplicar a gema em uma ferramenta com Squeaky e Luck.
- [ ] Confirmar que Squeaky fornece Toque Suave I sem exigir um segundo modificador de Toque Suave.
- [ ] Alternar entre os dois modos e confirmar drops em ambos.
- [ ] Reparar a ferramenta e repetir a alternância.
- [ ] Salvar, recarregar o mundo e confirmar que o modo e os encantamentos permanecem corretos.
- [ ] Confirmar que ferramentas sem a gema continuam sujeitas às regras normais de Squeaky/Luck.

## 6. Seared Faucet com sinal contínuo

- [ ] Preparar uma mesa ou bacia com destino inicialmente vazio.
- [ ] Manter a alavanca ligada; o vazamento deve iniciar sem novo pulso.
- [ ] Esvaziar a mesa/bacia mantendo o sinal; o vazamento deve retomar automaticamente.
- [ ] Repetir com um tanque inicialmente vazio e destino inicialmente cheio.
- [ ] Aplicar um pulso curto e confirmar que o acionamento manual continua funcionando.
- [ ] Cortar o sinal durante o vazamento; novas retiradas devem parar.
- [ ] Confirmar que o fluido já retirado chega ao destino sem perda ou duplicação.
- [ ] Testar Auto Pour do monitor com a torneira sem sinal.
- [ ] Testar duas torneiras simultaneamente e confirmar que não há varredura/duplicação indevida.

## Resultado

- [ ] Cliente: nenhum crash, textura ausente ou modelo incorreto.
- [ ] Servidor dedicado: nenhum crash e sem divergência entre cliente e servidor.
- [ ] Logs revisados após os testes.
- [ ] Anotar falhas com reprodução mínima, coordenadas, seed, versões e `latest.log`.
