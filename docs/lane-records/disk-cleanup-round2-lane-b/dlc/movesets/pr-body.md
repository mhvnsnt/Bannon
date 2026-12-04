DLC + persona 2K26 movesets — 130 characters / 33,625 slots

Mars 2026-11-21 ~19:38: get ALL the DLC and season pass moves from WWE 2K26 + the
Street Fighter stuff + all the persona models. This PR lands the moveset half of what is
actually in hand (our snapshot is v1.06).

**moveset_dlc_index.json: 130 characters / 130 charIds / 33,625 assigned slots**, all REAL
2K26 movesets from the CharMoveSetDataTable.jsfb decode (673 movesets, bf02). Unions with
moveset_2k26_index.json (PR #278) — the 50 charIds already covered there are excluded here,
so the two files together cover 181 charIds. New files only; the #278 index is untouched
(the index-gap lane owns that file right now).

- Ringside Pass Season 1 DLC (4): Mr. Iguana 1503, El Hijo del Vikingo 1504, Psycho Clown
  1505, Flammer 1506 — the ONLY confirmed-DLC movesets in the v1.06 snapshot.
- Joe Hendry Pack (1): Joe Hendry 1500.
- Personas (59): 15 named era personas (CM Punk '08/'13, Rock '13, Orton '14, Miz '17,
  Lesnar '13, AJ Lee, …) + 44 short-name-only MyFACTION slots (AJ 1417, Kurt 1418, Dusty
  1460, Jordynne 1461, … — full names pending the SDB name pass).
- Post-launch 2026-only (66): moveset-holding charIds whose titantron year is 2026 only,
  NOT in the #278 index. Proxy-grouped, NOT confirmed DLC — the group includes base-roster
  stars (Rey Mysterio, Cena, Orton, Trish, Kofi, Mr. Perfect); the report says so plainly.

**NOT in hand, NOT invented:** Seasons 2–6, the Street Fighter pack (zero SF strings in the
v1.06 SDB), the Persona Card packs, the WM42 pack — no charIds, no movesets, no models in
any file we hold. They need a newer snapshot (the depot's 15th CAK / DODI download, queued
behind the +200GB Oracle expansion) or community mods for the models (hunt running).

**Model status for the two named priorities:** retro Jeff Hardy ~2000 is DONE except the
merge (Smokey RAW '02 in PR #262, wave 3e — FLAG: 3e used the pre-#264 converter, the #262
resolution should re-convert with the fixed converter). Retro AJ Styles has NO model
anywhere — PWM hunt running for TNA '02–'05 AJ.

Files: assets/moves/moveset_dlc_index.json + tools/moves/build_moveset_dlc_index.py
(generator) + docs/moves/DLC_MOVESETS_REPORT.md. Gitleaks clean (see below).
