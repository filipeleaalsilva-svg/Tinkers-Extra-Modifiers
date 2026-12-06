---
tags:
  - controles
  - rede
  - build
  - update
---

# 06 — Atalhos, Rede e Builds

## Atalhos Padrão (`ClientRegistration`)

| Keybinding | Tecla Padrão | Função |
| --- | :---: | --- |
| `key.embosslimit.toggle_tiller` | `V` | Alterna *Arado de Picareta* |
| `key.embosslimit.toggle_magnet` | `M` | Alterna *Núcleo Magnético* |
| `key.embosslimit.toggle_silk_fortune` | `G` | Alterna *Fortuna ↔ Toque Suave* (`Duality Harmony Gem`) |
| `key.embosslimit.toggle_excavation` | `H` | Alterna modo da *Engrenagem de Escavação* (`Off` → `Linha` → `Área`) |

- **Ender Traveler:** `Shift + Clique Direito` com a ferramenta na mão.

---

## Rede e Notificador de Atualizações

- **Canal de Rede:** `ToggleTillingMessage` (gerencia alternância de modificadores e ações da `SmelteryMonitor` / `ModifierRemovalBench` / `ToolCosmeticBench`).
- **Notificador In-Game (`UpdateNotifier.java` + `update.json`):**
  - Configurado via `updateJSON` no `@Mod` de `EmbossLimitMod.java` apontando para `https://raw.githubusercontent.com/filipeleaalsilva-svg/Tinkers-Extra-Modifiers/master/update.json`.
  - No cliente (`ClientTickEvent`), verifica `ForgeVersion.getResult` uma vez por sessão quando o jogador entra no mundo e envia mensagem no chat com link clicável para o CurseForge quando há versão mais nova (`OUTDATED`).

---

## Comandos de Desenvolvimento e Build

No Windows (`BypassSandbox: true` ao executar Gradle/Git):

```powershell
# Compilar, rodar testes JUnit, verificar assets 16x16 e bytecode Java 8
.\gradlew.bat build --no-daemon

# Apenas testes unitários
.\gradlew.bat test --no-daemon
```

- **Artefato gerado:** `build/libs/TinkersExtraModifiers-<versao>.jar`
- **Validações automáticas do `build.gradle`:**
  - `verifyAssets`: valida PNGs `16×16` de itens e blocos em `src/main/resources/assets/embosslimit/textures/`.
  - `verifyBytecode`: garante compatibilidade de bytecode Java 8.

---
Voltar para [[00 - Home (MOC)]] | Próximo: [[07 - Histórico de Versões]]
