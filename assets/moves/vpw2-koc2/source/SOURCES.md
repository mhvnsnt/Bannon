# Sources — VPW2 ↔ KoC2 moveside project

Pre-decoded / pre-decompiled resources gathered 2026-11-20 for the
move-by-move side-by-side of the 47 wrestlers in both VPW2 and KoC2.
**No ROMs/ISOs/whole-game binaries anywhere in this tree.**

## What was actually used for the build

| Resource | What it gave | License |
|---|---|---|
| W2 `decoded_movesets.json` (local, `bannon-verify-and-complete/lanes/w2-jp-re/work/`) | All 98 VPW2 movesets, ROM-verified bitstream decode, 14,118 moves, 10,572 named | (our lane's own work) |
| VPW2 ROM file 0x006C (local, `vpw2-english-complete/work/beta3-006C.bin`) | The TRUE 98-wrestler roster by slot — used to re-label the decoded movesets (their attached names are wrong for slots 11+) | (game data, read-only use) |
| kactusken `King-of-Colosseum-II-English` `tools/rosterdb.py` (`sources/koc2/github-kactusken/`, HEAD `fac0190b`) | Full KoC2 moveset model: 155 wrestlers × 441 costumes, 285 move slots each, resolved to English names + finisher/signatures/parameters | MIT |
| W2 `decoded_params.json` (local, same dir as the movesets) | VPW2 per-wrestler params as raw fields — finisher mapping still open (see gaps) | (our lane's own work) |

## Hunted sources (indexed per side)

- **AKI side:** `sources/aki/SOURCES.md` (~116 MB) — AKI-Club/vpw2 decomp,
  VPWStudio (MIT), snesmaster40's VPW2 move list FAQ (2,122 moves),
  Default VPW2 Movesets pack (all 98 + 3 CAWs), Marty Monero's AKI
  move-format doc, VPW2/VPW64/No Mercy/WM2000 Recomps (reference only),
  OSR text movesets (4 of the 47), dead ends documented.
- **KoC2 side:** `sources/koc2/SOURCES.md` (~29 MB) — kactusken repo
  (full clone + generated rosterdb outputs), Jerrold's GameFAQs FAQ
  (recovered via Wayback — the local copy was a Cloudflare block page),
  3 more GameFAQs FAQs, bartlomiejduda's KoC2 tool (GPL-3.0), Xentax
  spec, ResHax threads, Melonbread Fan Guide PDF, dead ends documented.

## Still needs decoding from scratch (gaps)

1. **VPW2 finishers** — no finisher field exists in VPWStudio, and the
   params field semantics (f37–f40, 12-bit move-index-like values) are
   unmapped anywhere found. Path: VPW2 decomp code, or OSR/Impact Zone
   text movesets (only 5 of the 47 available; rest need browser fetch).
2. **KoC2 MVS motion data** — no public format doc anywhere; a move-by-move
   *animation* comparison needs original RE.
3. **KoC2 per-move damage table** — none exists publicly.
4. **KoC2 variant movesets** — only variant 0 compared; 24 of the 44 have
   variants with different movesets (data is in hand, comparison is a
   follow-up, not new decoding).
