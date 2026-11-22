# Steam Runbook Addendum — Lane D Targets (2026-11-19)

Addendum to `docs/STEAM-DOWNLOAD-RUNBOOK.md` (branch `wwe2k-wireup`).
Do not edit that runbook from this lane — this file lists the NEW targets
found by Lane D's research. All app IDs verified live via the Steam store
API on 2026-11-19 (name/type/developer/release checked).

Ownership rule (per the brief): Mars's library check happens when the
Oracle VM is up — every target below is recorded as "verify ownership
when the downloads start." Do not buy anything.

## New targets

| Game | App ID | Developer | Released | Why it matters to Bannon |
|---|---|---|---|---|
| AEW: Fight Forever | 1913210 | YUKE'S | 2023-06-29 | Direct Yuke's lineage to the Wrestle Kingdom / Day of Reckoning engine. Highest-value new target. |
| Neckbreaker: Visceral Pro Wrestling | 3083730 | Steve Masson | TBA | Handoff item (Lane C north star). IS on Steam. |
| RetroMania Wrestling | 1252300 | Retrosoft Studios | 2021-02-25 | Modern retro arcade wrestler; sprite-era feel reference. |
| Action Arcade Wrestling | 1072100 | VICO Game Studio | 2019-10-15 | Indie arcade wrestler; CAW + physics reference. |
| WrestleQuest | 1867510 | Mega Cat Studios | 2023-08-21 | Wrestling RPG; story/career-mode reference. |
| Pro Wrestling X | 297310 | Wrestling Gamers United | 2014-11-18 | Indie sim-leaning wrestler. |
| Total Extreme Wrestling 2013 | 529700 | Grey Dog Software | 2016-12-02 | Booking-sim; career/booking systems reference. |
| WWE 2K Battlegrounds | 1142100 | Saber Interactive | 2020-09-17 | Arcade 2K spinoff; already in scope, ID confirmed. |

## Already in the runbook (confirmed, no change)

WWE 2K25 (2878960), 2K26 (3717070), 2K24 (2315690), 2K19 (**817130** —
not 846350, that's a soundtrack), Wrestling Empire (1620340), Fire Pro
Wrestling World (564230).

## Fire Pro DLC app IDs (seen during research)

Fire Promoter 775630, Parts Craft 1120550, Entrance Craft 1121430.
Record for completeness; ownership to verify with the base game.

## NOT on Steam

- Ultra Violence Pro Wrestling — no Steam result (not on Steam).
  Sourcing is Lane C's problem; do not add to the runbook.
- Virtual Pro Wrestling 2 — Japan-only N64 game, never on Steam.
  Sourced from archive.org (see western-heart teardown).
- King of Colosseum I/II, Wrestle Kingdom, Toukon Retsuden, All Star Pro
  Wrestling, Rumble Roses — console-only, not on Steam. See
  `JAPANESE-GAMES-RESEARCH.md` for where each is obtainable.

## Download order (suggested, when the Oracle VM runs)

AEW: Fight Forever first (Yuke's engine lineage), then Neckbreaker
(handoff), then the indies by size. Same rules as the main runbook:
sequential downloads on the Oracle VM (Steam does not work on the Muse
sandbox VM), DepotDownloader at `~/workspace/depotdownloader/`.
