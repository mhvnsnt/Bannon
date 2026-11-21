# LANE E — KoC2 — BROWSER QUEUE

Items needing a live browser (login / JS / human-gated). Lane does not claim
these sources are down — they need the parent's browser agent.

## 1. ResHax attachments — KoC2 LZSS decompressor + sample model
- URL: https://reshax.com/topic/18443-king-of-colosseum-2-tim2-compression/
- What to confirm/fetch: attachments `KoC2.zip` (LZSS decompression script
  + sample .comp/.tim2 files, posted by skstylez 19 Oct 2025),
  `COCK2COMPRESSION.py` / `Lzss_koc2.7z` (Rabatini's compression script,
  Oct 2025), `File1_mdl.zip` (sample .mdl model + .comp, Mar 2026).
- Why: the lane is writing its own LZSS decompressor from the extracted
  .comp bytes; the community scripts would confirm the exact variant and
  save RE time. Direct fetch returned HTTP 403 (login required).
- Priority: MEDIUM — extraction can proceed without it.

## 2. KoC2 modding community — English menu mod + texture packs + saves
- URL: https://sites.google.com/view/kingofcolosseum2/faq
- What to confirm/fetch: Discord invite link; Google Drive folder
  ("Pejiseven2": `ISO & Save File` + `Textures` folders) with the English
  menu textures, wrestler/ring/UI texture packs, and the community save
  file. Access requires joining the Discord and DMing Pejiseven with an
  email address (per the FAQ).
- Why: the English menu textures + save file would let Mars play/test the
  game in English and give us translated menu strings; the texture packs
  are already-extracted game textures.
- Priority: LOW–MEDIUM — human-gated (needs Mars or parent to join
  Discord + DM); not blocking extraction.

## 3. (If archive.org download fails) Alternate ISO sources
- CDRomance KoC2 page: https://cdromance.org/ps2-iso/?ep_filter_genre=wrestling&sorted=downloads
- romsfun / romspure KoC2 listings (search "King of Colosseum II" on each).
- Only needed if the archive.org copy fails hash check. Do NOT buy anything.
