# Verify program — records

The Bannon verify program (November 2026) was a multi-lane effort to verify,
complete, and wire up Bannon's content: moves, models, arenas, bios, canon
names, and sourcing, across 41 pull requests (#108, #110–#149). This directory
holds the program's working records — lane reports, scripts, data, and
evidence — swept from the local workdirs into the repo so the history is
preserved and the disks stay clear. The landed game content itself lives in
its own places (`assets/`, `docs/`, `unreal/`); this is the paper trail.

## Start here

- [Coordinator docs](coordinator/) — [BOOK_MATCHES.md](coordinator/BOOK_MATCHES.md),
  [BOOK_MATCHES_ROUND2.md](coordinator/BOOK_MATCHES_ROUND2.md),
  [CANON_NAMES_SUGGESTIONS.md](coordinator/CANON_NAMES_SUGGESTIONS.md),
  [GAP_AUDIT.md](coordinator/GAP_AUDIT.md),
  [SOURCING_RULES.md](coordinator/SOURCING_RULES.md)
- [Visuals](visuals/) — coverage charts, model-coverage charts, move-sequence
  renders ([index](visuals/VISUALS_INDEX.md))
- [Canon docs](canon/) — [CANONIZATION_LIST.md](canon/CANONIZATION_LIST.md),
  [new-characters-2026-11-18.md](canon/new-characters-2026-11-18.md)
- [Grok coordinator](grok/) — Grok-lane coordinator notes + tree-building scripts
- [2K19 PAC toolchain remainder](../tools/2k19-pac/) — YANM catalogs, test renders,
  unpack logs (the core toolchain scripts live in western-heart `tools/wwe/`)

## Lane records

| Lane | What it covered |
|---|---|
| `lanes/arenas-a1/` | Arena audit (A1) |
| `lanes/audit-2k/` | WWE 2K audit |
| `lanes/audit-arena/` | Arena audit |
| `lanes/audit-koc2/` | King of Colosseum II audit |
| `lanes/audit-mdickie/` | MDickie games audit |
| `lanes/audit-northstars/` | North Stars audit |
| `lanes/audit-vpw2/` | Virtual Pro Wrestling 2 audit |
| `lanes/bios-d4a/`, `bios-d4b/`, `bios-d4c/` | Wrestler bios (D4 sections A/B/C) |
| `lanes/bios-normalize/` | Bios normalization |
| `lanes/bios-numbers/` | Bios numerology |
| `lanes/bookchar-numbers/` | Book-character numerology |
| `lanes/bookmatch-a/`, `bookmatch-b/`, `bookmatch-c/` | Book-to-wrestler matching, rounds 001–481 |
| `lanes/bookmatch-audit/` | Book-match audit |
| `lanes/bookmatch-wiring/` | Book-match wiring |
| `lanes/bookmatch2-a/`, `bookmatch2-b/`, `bookmatch2-c/` | Book-match round 2 |
| `lanes/canon-a/`, `canon-b/`, `canon-c/` | Canon passes A/B/C |
| `lanes/canon-deep/` | Deep canon pass |
| `lanes/canon-landing/` | Canon landing |
| `lanes/industry-pull/` | Industry pull (competitor teardowns) |
| `lanes/jhips-root-motion/` | Root-motion analysis |
| `lanes/library-picks/` | Move-library sourcing picks |
| `lanes/mod-content-hunt/` | Mod-content hunt |
| `lanes/model-coverage/` | Model-coverage audit |
| `lanes/model-upgrade-sourcing/` | Model-upgrade sourcing (2K19 GLB evidence) |
| `lanes/moves-k1/`, `moves-k2/`, `moves-k3/` | Move-library passes K1/K2/K3 |
| `lanes/moves-m1/` – `moves-m5/` | Move passes M1–M5 |
| `lanes/naming-n1/` | Naming pass N1 |
| `lanes/physics-s5/` | Physics wireup (S5) |
| `lanes/roster-doc/` | Roster documentation |
| `lanes/side-by-side-viewer/` | Side-by-side move-comparison viewer + shots |
| `lanes/sourcing-2k25-2k26/` | WWE 2K25/2K26 sourcing |
| `lanes/steam-alt/` | Steam alternative sourcing |
| `lanes/study-s1/` – `study-s4/` | Studies S1–S4 (S1: deep dive) |
| `lanes/w1-fixes/` | Week-1 fixes |
| `lanes/w2-jp-re/` | JP reverse engineering (VPW2/KoC2 decodes) |
| `lanes/w3-mdickie/` | MDickie pull |
| `lanes/w3b-we-engine/` | Wrestling Empire engine |
| `lanes/w4-2k19/` | WWE 2K19 pull + validation |
| `lanes/w5-northstars/` | North Stars (W5) |
| `lanes/w6-wmxix/` | WrestleMania XIX (W6) |
| `lanes/w7-wmxix-followup/` | WrestleMania XIX follow-up (W7) |

## Grok lanes

| Lane | What it covered |
|---|---|
| `grok-lanes/lane-2k/` | Grok 2K lane worklog + push manifests |
| `grok-lanes/lane-arena-suite/` | Grok arena-suite lane worklog + push manifests |
| `grok-lanes/lane-jp-sourcing/` | Grok JP-sourcing lane worklog + push manifests |
| `grok-lanes/lane-koc2/` | Grok KoC2 lane worklog + push manifests |
| `grok-lanes/lane-mdickie/` | Grok MDickie lane worklog + push manifests |
| `grok-lanes/lane-multisource/` | Grok multisource lane worklog + push manifests |
| `grok-lanes/lane-northstars/` | Grok North Stars lane worklog |

## Notes

- The verify program's PRs are #108, #110–#149 on this repo.
- Some lane material lives elsewhere by design: the PAC toolchain core is in
  western-heart `tools/wwe/` (merged PR #1763); VPW2/KoC2 teardowns are in
  western-heart PRs #1769/#1770; `STEAM_LIBRARY.md` lives in
  `mhvnsnt/steam-games-list`.
- Never in git: credentials, session cookies, ROMs/ISOs/game binaries, and
  third-party vendored upstream (see the sweep plan's §5/§6).
