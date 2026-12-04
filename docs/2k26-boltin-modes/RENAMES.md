# RENAMES — 2K26 mode/menu names in Bannon

**These are PROPOSALS for Mars's review. Canon naming is his call.** Every
rename lives in exactly one place — the table in
`tools/bricks-2k26/BANNON_2K26_RENAMES.html` (mirrored in
`assets/modes/bannon-mode-renames.json`). No screen renames by hand, so any
name changes by editing one row, and `BANNON_2K26_RENAMES.setEnabled(false)`
restores the 2K names everywhere the table was applied.

| # | 2K26 name | Bannon name | Status | Why |
|---|-----------|-------------|--------|-----|
| 1 | MyGM | **Promoter** | proposed | MyGM is WWE's GM brand; Bannon already calls the booking career Promoter (play-menu tile + PR #170 mapping). |
| 2 | MyRISE | **Life in Limbo** | proposed | MyRISE is 2K's career brand; the career follows one wrestler's life — Mars's book title *Off the Top Rope: Life in Limbo*. |
| 3 | Showcase | **History** | proposed | Showcase is 2K's replay-history brand; Bannon replays its own history (Bannon canon moments, not WWE's). |
| 4 | The Island | **God Within** | proposed | The Island is 2K's online hub; Mars folded it into God Within's free roam (2026-11-20) — not a separate mode. |
| 5 | MyFACTION | *(not in Bannon)* | not-in-bannon | Card-collecting live-service mode; Bannon has no card mode. BANNON_CARDS is news cards — a different thing. |
| 6 | Performance Center | **The Training Ground** | proposed | Performance Center is WWE's facility brand; Bannon's drills live in training. |
| 7 | Universe | Universe | kept | Already Bannon's name (BANNON_UNIVERSE). |
| 8 | Tournament | Tournament | kept | Generic word, fits as-is. |
| 9 | Superstar | **Wrestler** | proposed | 2K calls its performers Superstars; Bannon's engine calls them wrestlers / fighters. |
| 10 | Ringside Pass | *(not in Bannon)* | not-in-bannon | Battle pass; Bannon has no battle pass. |
| 11 | MySUPERSTAR | **Your Wrestler** | proposed | MyRISE's player character; same Superstar → Wrestler rule, kept personal. |
| 12 | General Manager | **Promoter** | proposed | Same as MyGM → Promoter — one name for the booker role everywhere. |
| 13 | Hall of Fame | Hall of Fame | kept | The engine already has a Hall of Fame (BANNON_CAREER). |
| 14 | Create-A-Superstar | **Create-A-Wrestler** | proposed | Same Superstar → Wrestler rule, applied to the creator's name. |
| 15 | WWE | **Bannon** | proposed | Any WWE label in mode/menu UI reads Bannon. |
| 16 | Raw / SmackDown / NXT | **AWE / JPCW / NWC** | proposed | WWE brands; Bannon's promotions already exist (BANNON_PROMOTIONS). |
| 17 | Money in the Bank cash-in | Cash-In | kept | The Universe story actions already call it Cash-In (UNI_Action_0146). |
| 18 | Showcase: CM Punk | **History: Bannon canon** | proposed | PNK chapters are WWE history; Bannon's History chapters are Bannon canon moments. Structure ported, content ours. |

**Counts:** 18 rows — 12 proposed, 4 kept, 2 not-in-bannon.

## How it works

- Screens ask the table (`BANNON_2K26_RENAMES.nameFor('mygm')` → `"Promoter"`).
  A screen never hard-codes a Bannon name.
- `apply()` relabels text inside the panels the 2K26 bricks own only
  (`k26-modes-hub`, `k26-mode-screens`, `k26-creation-ext`) — never the live
  match HUD or the engine's own menus. Originals are kept in
  `data-orig-label` so `revert()` restores them exactly.
- With the brick absent, screens fall back to the 2K names with a note.
  Nothing breaks; nothing is mislabelled.
