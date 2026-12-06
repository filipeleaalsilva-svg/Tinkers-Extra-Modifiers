---
tags:
  - changelog
  - releases
---

# 07 — Histórico de Versões

Registro consolidado das versões publicadas até o momento (fonte: `CHANGELOG.md`).

## `0.2.1` — *Seared Glass Drain, Ender Blink, Harmony Squeaky & Monitor Routing*
- **CurseForge File ID:** `10090387` (`Beta`)
- **Adicionado:**
  - Bloco `Seared Glass Drain` (`embosslimit:seared_glass_drain`, `CUTOUT`, compatível com Smeltery e Tinker Tank).
  - Modo **blink livre** (até `16` blocos) no `Ender Traveler` quando não há *Travel Anchor*/*TelePad* na mira.
  - Suporte de backend para roteamento de fluidos por estação (`stationRoutes`, `tryDirectPour`, `dispatchSingleStation`) no Monitor da Fundição.
  - Notificador in-game de nova versão via Forge `updateJSON` (`update.json` + `UpdateNotifier`).
- **Corrigido:**
  - Compatibilidade da `Duality Harmony Gem` com o trait `squeaky` via `HarmonySqueaky` e checagem de `Traits` no NBT.
- **WIP:** `Tool Cosmetic Bench` marcado explicitamente como em desenvolvimento.

## `0.2.0` — *Bancada Cosmética & Tinkers' Antique 2.13.0.210+*
- **Adicionado:** `Tool Cosmetic Bench` *(Beta)* e `docs/BUG_REPORT_TEMPLATE.md`.
- **Alterado:** compatibilidade com `Tinkers' Antique 2.13.0.210+`, nova GUI industrial `233×186` do Monitor da Fundição e novas texturas do Monitor + `Seared Redstone Controller`.
- **Corrigido:** preservação de estado e fila do monitor durante ciclos da Smeltery.

## `0.1.0` — *Release Inicial*
- **Adicionado:** `Embossment Expander I/II`, `Reach Gear I/II`, `Excavation Gear I/II`, `Aetherullyn` (liga, bloco, lingote e traits), `Duality Harmony Gem`, `Pickaxe Tiller`, `Magnet Core`, `Ender Traveler`, `Modifier Removal Bench`, `Smeltery Monitor Controller`, `Seared Redstone Controller`, reciclagem 100% de peças, traduções `pt_br`/`en_us` e seção no livro *Materials and You*.

---
Voltar para [[00 - Home (MOC)]] | Ver próximos passos em [[01 - Roadmap]]
