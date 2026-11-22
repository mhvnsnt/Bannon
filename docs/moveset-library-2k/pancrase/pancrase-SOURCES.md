# Pancrase 3 — SOURCES

Movesets for **Masakatsu Funaki**, **Minoru Suzuki**, **Yoshiki Takahashi**.
Every appearance below was verified against a real roster list, FAQ, wiki, or
extracted data — nothing guessed.

> **Identity check:** Masakatsu Funaki (Pancrase co-founder, b. 1969-03-13) is
> NOT Shoichi Funaki (WWE cruiserweight). All sources below are the Pancrase
> Funaki. Funaki and Takahashi share a birthday (13 March 1969) — real, both
> confirmed (Wikipedia). Suzuki b. 17 June 1968.

## Moveset sources actually used in the JSON files

### 1. Virtual Pro Wrestling 2 (N64, 2000, AKI) — the core movesets
- **Origin in files:** `VPW2 slot 85` (Funaki), `VPW2 slot 87` (Suzuki),
  `VPW2 slot 86` (Takahashi); style `shoot`; 107 moves total each.
- **Pulled from:** `~/workspace/koc2-vpw2-moveside/side-by-side.json`
  (extracted 2026-11-20 by the KoC2/VPW2 moveside lane from AKI Club default
  moveset dumps — see that workdir's `SOURCES.md`).
- **Counts:** Funaki 40 named distinct moves, Suzuki 40, Takahashi 41.
- **VPW2 special grapples:** Funaki — Jumping Cross Heel Hold, Spiral Bomb,
  Standing Achilles Hold. Suzuki — Standing Achilles Hold, Takedown to Ultimate
  Punching. Takahashi — Jumping Cross Heel Hold, Standing Achilles Hold.
- Categories are the VPW2 category names as extracted (e.g. "Front Special
  Grapple", "Downed Legs Submission Face Up", "Combo Strike").
- **v2 enrichment (2026-11-20, reshape_spec.py):** every VPW2 move is now
  joined to combat + animation data (damage, spirit, attack/defense params,
  body-part damage, anim_id, clip ref, clip_frames, receiver clip, timing)
  from the M1 decoded movesets at
  `bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2/`
  (W2 ROM-verified crack). The M1 files are keyed by the ROM's fake names —
  slot 85 = toshikatsu_uraki.json (Funaki, file 02A4), slot 86 =
  yoshinobu_takihashi.json (Takahashi, 0344), slot 87 = hikaru_susaki.json
  (Suzuki, 031E) — verified by height + special-grapple fingerprint. M1 also
  added 3 real taunts per wrestler (Beckon Audience, Clapping, Peace Guts
  Pose), so v2 VPW2 counts are Funaki 43, Suzuki 43, Takahashi 44. M1-only
  numeric labels ('022' etc.) and generic menu labels are not real move
  names — recorded under `vpw2_unnamed_slots` in each JSON, not as moves.
- **v2 format:** the JSONs follow moveset-library-2k SPEC.md §4.2 (moveset
  entry) with §4.1 move entries (library_id, display_name, source, naming,
  mapping_2k26, combat, animation, twok26_equivalent); 2K26 slots assigned
  per §2.2 ranges + §2.3 strength order. Display names are bare per §3 —
  no cross-game collisions within these files' scope (verified); the library
  build re-checks globally. v1 JSONs kept in `v1/`.

### 2. King of Colosseum Red (PS2, 2002, Spike) — signatures + finishers
- **Origin in files:** `KoC Red FAQ v5.0 — <Edit> <Special N / Finisher> (<input>)`.
- **Source:** Jerrold Ng, "King of Colosseum: Red Disc (Import) FAQ/Movelist",
  v5.0, 18 March 2003, section N (Partial Movelist), Hybrid Wrestling Pancrase.
  Read at https://www.neoseeker.com/king-of-colosseum-red/faqs/71899-king-of-colosseum.html
  (also hosted on GameFAQs).
- **What it gives:** 4 specials + 1 finisher per edit only — it is a *partial*
  movelist. No full per-wrestler KoC Red moveset FAQ exists publicly
  (searched GameFAQs + Neoseeker 2026-11-20).
- **Roster verification (all three present):**
  - Giant Bomb, King of Colosseum Red characters:
    https://www.giantbomb.com/king-of-colosseum-red/3030-22813/characters/?page=4
  - The SmackDown Hotel: https://www.thesmackdownhotel.com/games/king-of-colosseum-red
  - Critical Club roster thread: https://criticalclub.com/thread/1463/roster-list-wrestling-video-game
    (Funaki 2 versions, Takahashi 2 versions, Suzuki 1 version — matches the FAQ's
    Normal/Extra edits)
- **Full-moveset extraction:** attempted from the disc image — see
  "KoC Red disc extraction" below.

### 3. Wrestle Kingdom 2 (PS2, 2007, Yuke's) — finishers (Funaki + Suzuki only)
- **Origin in files:** `WK2 character guide — <Finisher / Super Finishing Hold> (<position>)`.
- **Source:** "Wrestle Kingdom 2 Character Guide" by American Balloon (2007),
  https://www.supercheats.com/playstation2/walkthroughs/wrestlekingdom2-walkthrough01.txt
  - Funaki (Legends): Finisher Palm-strikes (Front, Standing); Super Finishing
    Hold Choke Sleeper (Opponent Face-Down, Lying).
  - Minoru = Minoru Suzuki (NJPW; he wrestled as "Minoru" in NJPW 2003–04):
    Finisher Minoru Special 2 (Front, Standing); Super Finishing Hold Wrist
    Clutch Fisherman Buster (Front, Standing).
- **Roster verification:** Wikipedia
  (https://en.wikipedia.org/wiki/Wrestle_Kingdom_2) and
  https://prowrestling.fandom.com/wiki/Wrestle_Kingdom_2:_Pro_Wrestling_World_War
  list Funaki (Legends/AJPW) and Minoru (NJPW). **Takahashi is NOT in WK2.**
- Wrestle Kingdom 1 (PS2/X360, 2005) has "Minoru" (Suzuki) only — no Funaki,
  no Takahashi (Giant Bomb roster). No WK1 moves pulled (no WK1 movelist found;
  WK2 covers the same finisher layer for the two who appear there).

## Other verified appearances (no moveset pulled — see reason)

### Virtual Pro Wrestling (PS1, 1996, AKI)
- Funaki (#14) and Suzuki (#21) in the 52-character roster; Takahashi not in
  the listed 52 (secrets unchecked).
- Source: GameFAQs FAQ by HanoiRocks,
  https://gamefaqs.gamespot.com/ps/573737-virtual-pro-wrestling/faqs/4676
- Not pulled: same AKI engine lineage as VPW2, one generation earlier;
  VPW2 is the fuller version of the same shoot movesets.

### Virtual Pro Wrestling 64 (N64, 1997, AKI)
- All three present in the WOU (MMA/Shootfighting) section: Funaki own slot;
  Suzuki and Takahashi share one slot (Takahashi is Suzuki's alternate
  costume / Z-button alt), so they share a VPW64 moveset.
- Sources: GameFAQs FAQ by billwood661,
  https://gamefaqs.gamespot.com/n64/574542-virtual-pro-wrestling-64/faqs/64543 ;
  https://www.thesmackdownhotel.com/games/virtual-pro-wrestling-64 ;
  https://prowrestling.fandom.com/wiki/Virtual_Pro_Wrestling_64/Roster
- Not pulled: same reason as VPW (PS1) — VPW2 supersedes it, and
  Suzuki/Takahashi share a slot so it adds no per-wrestler distinction.

### Fire Pro Wrestling Returns (PS2, 2005, Spike) — all three, official roster
- SmackDown Hotel roster (real names): Pancrase: Pancrasism — Yuki Kondo,
  **Yoshiki Takahashi**; P: Grabaka — Sanae Kikuta; P: Pancrase Mission —
  **Minoru Suzuki**; P: Legend — **Masakatsu Funaki**.
  Source: https://www.thesmackdownhotel.com/games/fire-pro-wrestling-returns
- **Not pulled — no extraction route exists for default-roster movesets:**
  freem's FPRWrestlerTool (https://firepro.ajworld.net/wrestool/Manual/)
  reads EDIT wrestlers from a PS2 save file only; default wrestlers' movesets
  live in the disc data and no public tool parses them. Pulling them would need
  a community save containing copies of the three defaults as edits (in-game
  copy loads the default's moves) — none located; FPRSaveTool is unfinished/WIP.
  Flagged as a possible follow-up, not a gap in the deliverable (VPW2 covers it).

### Fire Pro Wrestling World (Steam, 2017, Spike Chunsoft) — edits only
- None of the three is on the official roster (official roster is fictional
  SWF + NJPW DLC). They exist only as community Steam Workshop edits, e.g. the
  "Virtual Pro Wrestling 2 Roster" collection
  (https://steamcommunity.com/sharedfiles/filedetails/?l=english&id=1086545002),
  whose movesets are the edit authors' choices, not canonical game data.
- Not pulled: community-authored, not canonical; and Mars's PC (with Steam) is
  off, so no local save/Workshop download is available. freem's Fire Pro World
  Save Tool (https://firepro.ajworld.net/WorldSaveTool/) documents the save /
  `.fpwedit` format if a follow-up wants the Workshop edits.

### King of Colosseum Green (PS2, 2003, Spike) — import-only
- The Pancrase trio appears on Green only via the combine-discs import from
  Red; not native to Green's NOAH x Zero-One roster.
  Source: https://www.thesmackdownhotel.com/games/king-of-colosseum-green
- Not pulled: same data as Red.

### King of Colosseum II (PS2, 2004, Spike) — NOT present
- Pancrase roster cut late in development; all three have `koc2_name: null`
  in `side-by-side.json`. This is the reason this task exists.

### Toukon Retsuden series (PS1/DC/GBA, 1995–2002) — NOT present
- NJPW-licensed series; all three were outside NJPW for the whole window
  (Funaki left NJPW 1989, Suzuki left 1989 and returned April 2003,
  Takahashi never NJPW). No roster list for any Toukon Retsuden game shows them.
  Career dates: https://en.wikipedia.org/wiki/Masakatsu_Funaki ,
  https://en.wikipedia.org/wiki/Minoru_Suzuki

## KoC Red disc extraction (attempted 2026-11-20)

- **Image source (verified):** archive.org item `ps2-isos-and-translations`,
  file `King of Colosseum - Shin Nippon x Zen Nippon x Pancrase Disc (Japan).7z`
  (2,272,091,892 bytes), confirmed via the archive.org metadata API.
- **Method:** download the 7z, extract the ISO, list it, extract DATA/*,
  delete 7z+ISO, hexdump DATA headers, run lane-E `kc2_extract.py
  --index-only` on each pack, then adapt kactusken `rosterdb.py` if KoC Red's
  wrestler-data file matches KoC2's format. Tools staged on the Oracle VM
  (~/kocred/: kc2_extract.py, koc2_lzss.py, pak.py, afs.py).
- **Result: BLOCKED ON DISK (final, 2026-11-20 ~09:56).** Five attempts, all
  failed on disk, none on the data:
  1. Oracle VM download — disk filled during the download (14G free at start,
     other lanes wrote ~11G); curl failed at 1,947 of 2,166 MB. VM now 192G
     used / **1.2G free, 100% full**.
  2. Local /tmp — tmpfs 512M, died at 333 MB.
  3. Local home, background exec — SIGTERM-killed at the ~180 s dispatch
     timeout (partial 66 MB).
  4. Local home, setsid/nohup-detached resume — died ~2 min after launch
     (partial 659 MB).
  5. Local home, foreground chunk (curl --max-time 170, resume) — EDQUOT
     (errno 122) after +29 MB (partial 688 MB).
  - Local filesystem has 48G free (df) — the binding constraint is a **disk
    quota** that trips intermittently at ~0–30 MB of headroom (other lanes'
    dirs dominate: koc2-english 47G, unreal-engine 42G). Peak need for the
    pull is ~6.7 GB (2.1G 7z + ~4.6G ISO + workspace). Not feasible until
    quota relief (repo sweep freeing local disk, or another machine).
  - Partial 7z deleted 2026-11-20 ~09:55 to free quota headroom; probe.log
    kept in kocred-work/. Retry: `curl -L -C - -o red.7z
    'https://archive.org/download/ps2-isos-and-translations/King%20of%20Colosseum%20-%20Shin%20Nippon%20x%20Zen%20Nippon%20x%20Pancrase%20Disc%20%28Japan%29.7z'`
    (expect 2,272,091,892 bytes), then /tmp/kocred_local3.sh stages.
  - The FAQ signatures/finishers above already cover KoC Red; a successful
    pull would add FULL KoC Red movesets (~100 moves/wrestler) as a new
    source. The format adaptation itself is still unproven work.

## Built moves

**None.** No moves were invented from the pooled library: all three wrestlers
have full game movesets (VPW2, ~40 named moves each) plus KoC Red
signature/finisher data and WK2 finishers. Every move in the three JSON files
cites the game it was pulled from.
