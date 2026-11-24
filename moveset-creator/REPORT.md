# 2K26-First Moveset Switcher — Lane Report

**Status: SHIPPED LIVE 2026-11-22 ~00:25 UTC.** No branch/PR from this lane (parent owns PR sequencing).

## What shipped

Live at http://132.145.194.139/moveset/ (cache-bust `app.js?v=10`):

| File | Live md5 | Size |
|---|---|---|
| `app.js` | `ce047da8a0d8340f504da4f319068d34` | 174,258 B |
| `index.html` | (new; `?v=10`) | 4,326 B |
| `data/moveset_priority_209.json` | new file | 34,047 B |

Base was the live v9.1 + renders + KoC2 Part B file (md5 `e4ef42aea61803228a83ecf6e705c2e0`, verified unchanged immediately before deploy). 13 anchored edits; `arena/glb/` and `data/wrestlers/` untouched.

### UI surface
- **Roster detail strip:** new MOVESET row — the character's source order chain, e.g. `2K26 ▸ KoC2 ▸ LEGACY · 2K26 PENDING`.
- **Moves view:** new MOVESET SOURCE row after COPY FROM SUPERSTAR, showing the active source.
- **New `source` view** (mirrors copy-from): switchable alternatives, detail panel with re-fill counts + warning, CONFIRM button; clearly-marked **Legacy** section (procedural always last, never offered as a switch; count computed from the pool — 0 today).
- Switching re-fills all 358 slots from the PRISTINE file (switches repeatable, never compound); displaced moves return to unslotted; `edits[id].source` records the active source; copy-from clears it. Finishers/signatures/AI untouched. RESET TO DEFAULT restores the file.

### Re-fill algorithm (pure, harness-tested)
Greedy, from the wrestler's OWN slotted + unslotted pool only; category-matched via `SLOT_TO_CAT`; `vpw2_koc2` is one tier covering VPW2+KoC2; unordered real sources rank below ordered ones but above procedural; `fill` matches nothing.

### 2K26 honesty (the important bit)
Target `2k26` with `k26_landed === false` returns `{restoreBase: true}` — the 2K26-first view IS the base fill; the switcher NEVER re-fills toward 2K26 from pooled-library filler (that would fake a real 2K26 moveset). When the real movesets land, `k26_landed` flips true in the priority file. The UI says **REAL MOVESET PENDING** wherever the 2K26 view is pending.

## Verification

- **Unit harness** (`harness.js`, extracts the SWITCHER-CORE block from the patched app.js): **89/89 PASS**. Re-fill counts: Nakamura→KoC2 51/216, Vader→VPW2 14/248, Muta→VPW2+KoC2 61/215, AKIRA→KoC2 56/211. All invariants hold (slot count, no duplicates, own-pool-only, category-matched, deterministic, displaced→unslotted, primary slots untouched).
- **Local CDP** (`cdp_check.js`, phone 390×844, byte-identical file): **19/19 PASS**.
- **Live CDP** (`cdp_vm.js`, run ON the Oracle VM against nginx localhost — Chrome on this VM cannot reach the Oracle IP through the egress proxy, and direct egress is blocked): **19/19 PASS** on the deployed site. Zero uncaught JS exceptions in both runs. Live screenshots in `shots-live/` (real arena behind the panels).
- Live serving verified: app.js 200/174,258B, index.html 200, priority JSON 200/34,047B, roster.json 200, SWITCHER marker present in served bytes. No stray Chrome left on the VM (port 9229 free); VM test artifacts removed.

## Honest-limit list

- **2K26-first view is REAL for nobody yet; PENDING for the 7 in 2K26:** Nakamura (charId 630), Vader (337), Great Muta + Keiji Mutoh (1117), AKIRA/Tozawa (707), D-Lo Brown (1328), Jamal (1301). Their 2K26 movesets are verified to exist in the 2K26 data, but the real moves are NOT pinned into the 358 slots yet (the 66MB 673-moveset library is not landed; the variants pins are staged separately). Their current view is the base fill with ~77–87 pooled-library 2K26 filler moves per wrestler — clearly flagged PENDING in the UI.
- **The other 202 characters' own-game-first view is REAL:** 107 `[koc2, procedural]`, 53 `[vpw2, procedural]`, 42 `[vpw2_koc2, procedural]`. Switching between their real sources re-fills from their own pooled moves — verified working.
- **Legacy section = 0 moves** for every character today (no procedural moves exist in the 13,499-move library). The section is wired and will populate if procedural moves ever land.
- **No unclassified characters in the 209** (0 of 209) — every creator wrestler has an order. The no-switcher path for unclassified is implemented + unit-tested but unexercised in the UI.
- Titan split respected: Abyss/Khali are standalone in the priority data; Titan has no 2K26 moveset and is not offered 2K26 moves. (Titan is not one of the 209, so this is data-level, not UI-verified.)
- The 2K26 index covers only charIds 1117 + 337 of the six 2K26 charIds in the 209 — 630/707/1328/1301 have verified 2K26 movesets per the 209 file but NO index entry (data-lane gap, not a UI issue).

## Sequencing hazard — read this before the next deploy

**The next deploy to `/var/www/arcade/moveset/` MUST be built on the CURRENT live app.js (md5 `ce047da8…`) or the switcher will be clobbered.** In particular the KoC2 full-color deploy (cron 21:05 EST) and the preview-clips lane deploy must NOT push an app.js copied from the pre-switcher live file. If either lane only deploys images/data files, there is no conflict.

## Workdir

`~/workspace/moveset-creator-switcher/` — `merge_switcher.py` (re-runnable merge), `switcher_section.js` (the switcher code), `harness.js`, `cdp_check.js`, `cdp_live.js` (does NOT work — egress proxy blocks Chrome→Oracle IP), `cdp_vm.js` (the working live variant), `app/` (deployed tree), `data/` (PR #278 files + derived `moveset_priority_209.json`), `live/` (pre-patch live copy), `shots/` (local CDP), `shots-live/` (live CDP).

## Incidents

- The rsync deploy call timed out on session-metadata registration but the deploy had RUN anyway (verified by md5 before any retry — AGENTS.md lesson).
- Two `pgrep` self-matches during cleanup (my own shell matched the pattern); verified with the bracket trick that no stray Chrome remains.
