# WAVE 3j (Batch A) — CANON

Batch A of the model-count hunt (2026-11-21/22): 8 procedural-only
characters get real models, 14 GLBs. 7 are confirmed book characters
already in the engine as canon `_addChar` entries; VINCE_M is the
exception (game-only, see below).

## Characters

| Key | Book name | Real wrestler | Faction | Archetype | Default |
|---|---|---|---|---|---|
| CRUX | Crux | Christian Cage | Agents of Chaos | technician | Christian 2K22 |
| VINCE_M | — (game-only) | Vince McMahon | Corporate Structure | powerhouse | 1998 |
| CAPTAIN_UNITY | Captain Unity | D'Lo Brown | Corporate Structure | brawler | Fully Loaded |
| X_KID | X-Kid | X-Pac | Corporate Structure | highFlyer | Syxx 2K25 |
| AGENT_CANUCK | Agent Canuck | Gedo | Alliance | highFlyer | Gedo (Dimma 2K19) |
| MACHINE_TIGER | Machine Tiger | Toshiaki Kawada | Corporate Structure | technician | Kawada (Dimma 2K19) |
| ASS_MAN_BILLY | Ass-Man Billy | Billy Gunn | Corporate Structure | brawler | AEW (Grix 2K19) |
| COLD_FROST | Cold Frost | Hiroshi Hase | Corporate Structure | technician | Hase KoC2 |

Labels, factions, bios, and archetypes are verbatim from the engine's
`_addChar` entries (BANNON_v150.src.html) for the 7 book characters.

## VINCE_M — game-only, NOT a book character

"The Chairman — game-only manager, ZERO book hits. A Vince McMahon mod
would fill him; route TBD by stock audit. (Edwin Kennedy is the book's
Vince.)" — docs/model-mapping/roster-completeness/ROSTER_GAP_LIST.md.

So VINCE_M is status **candidate** with null `canon_name` in
model_sources.json ("The Chairman" is his roster label, not a book
canon name), and he is deliberately NOT in NEW_CANON — the candidate
branch of gen_model_wiring.py picks his defaults row up automatically.
Adding him would emit his row twice (the THE_MIZ precedent). He was
not in the engine at all before this PR; the brick's canon/candidate
registration adds his CHAR_META / MOVESET_DB / ROSTER_SPEC entries.

## Attires

| Character | Attires (slot order) |
|---|---|
| CRUX | christian_2k22 (ring1, default) |
| VINCE_M | 1998 (ring1, default), 1998_suit (entrance1), 1980s_announcer (ring2) |
| CAPTAIN_UNITY | fully_loaded (ring1, default), judgement_day (entrance1), no_way_out (ring2) |
| X_KID | syxx_2k25 (ring1, default), xpac_2022 (entrance1) |
| AGENT_CANUCK | gedo (ring1, default), gedo_koc2 (entrance1) |
| MACHINE_TIGER | kawada (ring1, default) |
| ASS_MAN_BILLY | aew (ring1, default) |
| COLD_FROST | hase_koc2 (ring1, default) |

Defaults: the hunt's pick where it named one (Vince '98; D'Lo Fully
Loaded = the mod's own default slot), else the newest/best full model
(Syxx 2K25 over the attire-only X PAC 2022; Dimma 2K19 over the KoC2
alt). Every version stays as an attire; nothing was demoted (all 8
were procedural-only — there was no previous default to preserve).

## Numbers

Not computed (manifest has 0,0,0). None of the 8 is a numbered
character. Numerology + astrology are null in model_sources.json
until Mars supplies them.

## NOT in this batch (separate routes)

- Fenix — JOEMASHUPS + Dabas 2K25 mods are Discord/Linktree-distributed;
  needs a browser/Discord-capable lane.
- Chainmail (Onita) — VPW2 parts in repo, NOT assembled; arcade-side
  assembly job.
- Chief Red Cloud (Nakota) — KoC2 roster entry verified, no GLB built
  yet; hand to the KoC2 lane.
- Grixf (Shinzaki/Hakushi) — Mega BLOCKED (API error -16 / EBLOCKED from
  two IPs); VPW2 assembly is the backup.
