# KoC2 ↔ VPW2 Move-by-Move Side-by-Side — WORKLOG

Goal: for each of the 47 wrestlers in both VPW2 (N64, 2000) and King of Colosseum II (PS2, 2004), a side-by-side moveset comparison — same / different / unique to each game.
Mars's instruction (2026-11-20): hunt for PRE-DECODED resources first; don't redo decoding that already exists somewhere.

## 2026-11-20 ~08:40 — Kickoff
- Workdir created: ~/workspace/koc2-vpw2-moveside/ (sources/aki, sources/koc2, work).
- Two hunter subagents spawned in parallel: AKI-engine hunt + KoC2 hunt.
- Parent (this agent) doing local inventory meanwhile.

## 2026-11-20 ~08:50 — Local inventory findings (parent)
- Local "Jerrold FAQ" (lane-koc2/faq-koc2-jerrold.txt) is a 38-line Neoseeker Cloudflare block page, NOT the FAQ. KoC2 hunter told to fetch the real one from GameFAQs.
- M3_NOMERCY.md: No Mercy per-wrestler movesets NOT decoded (184-byte bit-packed arrays, no parser). VPW2's WERE decoded by W2 (see below). K3: KoC2 motion data all gap (MVS bitstream undeciphered) — but that's motion, not moveset assignments.
- **kactusken/King-of-Colosseum-II-English (MIT) cloned** to sources/koc2/kactusken/. Its tools/rosterdb.py decodes the FULL KoC2 moveset per wrestler (285 slots, values index the 2008 move list). Ran it against our extraction via a symlink tree (work/kc2-extracted/) -> work/koc2-rosterdb.json (7.97 MB): 155 wrestlers, 441 costumes, 155 Edit samples. KoC2 side SOLVED via pre-decoded source.
- **VPW2 decoded_movesets.json found locally** (w2-jp-re/work/): 98 wrestlers, 14,118 moves, 10,572 named (ROM-verified bitstream decode). Names attached to slots 11+ are WRONG (fictional nobodies), but movesets are keyed by slot 0-97 and the TRUE roster by slot comes from the ROM's file 0x006C (verified vs hidden25: slot 39 Chono, 40 Tenzan, 26 Hashimoto). Re-map by slot fixes it. Slot map saved to work/vpw2-006c-slotmap.json. All 47 covered.
- Hunters updated with narrowed focus (AKI: unnamed-move name resolution + decomp docs; KoC2: Jerrold FAQ + beyond-rosterdb sources).

## 2026-11-20 ~09:00 — KoC2 hunter COMPLETE (d922796a)
- Independently confirmed kactusken rosterdb run (same 7.97 MB output, saved at sources/koc2/github-kactusken/generated/rosterdb-movesets.json). Recovered the real Jerrold FAQ via Wayback (217 KB, complete) + 3 more GameFAQs FAQs (maikeru Move List v0.70 has per-move owner annotations). Found bartlomiejduda's KoC2 tool (GPL-3.0), Xentax spec, ResHax threads (Noesis .mdl plugin is login-gated), Melonbread Fan Guide PDF. Dead ends checked: ZenHAX, RHDN (closed), Romhack Plaza, TCRF, archive.org.
- NOTE: the hunter's clone replaced my earlier clone — the canonical kactusken copy is now sources/koc2/github-kactusken/ (HEAD fac0190b). My rosterdb run output (work/koc2-rosterdb.json) is unaffected.
- Hunter's "46 of 47 in rosterdb" claim is WRONG — verified by searching all JP+EN name fields: only 44 have KoC2 movesets. Funaki, Minoru Suzuki, Yoshiki Takahashi are all missing (Pancrase cut — see below). Hunter also corrected our 01999 survey: it's 255 index records + 541 packed variant blocks, not "441 records" (same total bytes; the survey's record parse was wrong).
- Gaps the hunter confirmed: MVS motion data (no public format doc anywhere), per-move damage table (none exists publicly), CPU logic weights (raw only, human-readable ref is a Drive-gated spreadsheet), ResHax attachments (need logged-in browser).

## 2026-11-20 ~09:05 — The 3 without KoC2 movesets: Pancrase was cut
- Funaki (02010 idx 416), Yoshiki Takahashi (idx 420): present in the 02010 name roster but flagged STAFF (u32_8=0, byte_29=1, federation 5 = Pancrase), no 01999 WrestlerData record, no rosterdb entry. Minoru Suzuki: in the 02010 roster (faq-full romanization) but no 01999 record either.
- kactusken docs/HIDDEN_CONTENT.md confirms: "No wrestler record belongs to Pancrase: its roster was removed and its parts left behind flag 2" — Funaki, Minoru Suzuki, Y. Takahashi survive only as Edit parts (heads, shirts) behind an unlock flag the game never sets. The Pancrase Match Maker scenario is complete but hard-skipped (slot 6).

## 2026-11-20 ~09:10 — VPW2 side solved: re-label by slot
- decoded_movesets.json (W2, ROM-verified): 98 wrestlers, 14,118 moves, 10,572 named. Attached names wrong for slots 11+ but movesets keyed by slot 0-97 exactly; TRUE roster by slot from ROM file 0x006C (verified vs hidden25: slot 39 Chono, 40 Tenzan, 26 Hashimoto). Slot map: work/vpw2-006c-slotmap.json. All 47 covered (Taiyo Kea = Maunakea Mossman in VPW2).
- The ~3,353 "unnamed" VPW2 moves are EMPTY slots (mod_value 0, no anim_id) — not missing names. The named moves ARE the moveset.
- VPW2 finishers are NOT in the moveset files: Chono's STF, Misawa's Emerald Flowsion, Mutoh's Shining Wizard absent from the named sets; 42 of 44 KoC2 finishers absent from VPW2 named sets. The game's own finish-name table (0069, 129 entries, incl. STF at idx 106) exists, but Shining Wizard / Emerald Flowsion / Dragon Sleeper are NOT in it. Designated finisher likely lives in params (decoded_params.json fields f37-f40 are 12-bit move-index-like values, ranges to 2819) — mapping to names is the remaining RE item.

## 2026-11-20 ~09:15 — Side-by-side BUILT
- work/build_side_by_side.py + work/build_md.py -> side-by-side.json (1.5 MB) + side-by-side.md (636 lines, 170 KB), 47 sections.
- Matching is two-tier: EXACT (normalized name) + FAMILY (same distinctive core after stripping generic modifiers: hold/pin/whip, jumping/diving/running, top-rope/apron/corner, etc.). Variant-level differences NOT matched (Fujiwara Armbar vs Armbar, Tiger Suplex vs Suplex).
- Results (44 compared): 741 shared (451 exact + 290 family), avg 16.8/wrestler; 2,890 VPW2-only, 3,989 KoC2-only instances. Cleaning verified: 0 junk entries left in either side's only-lists (VPW2 slot labels/numbers/taunts dropped; KoC2 system actions dropped: Do Nothing, Cover, Get Up, Guard, Tie-Up, Stalemate, Break Clutch).
- KoC2 variants: 24 of the 44 have alternate versions with DIFFERENT movesets from the default (only variant 0 compared).

## 2026-11-20 ~09:25 — AKI hunter COMPLETE (aa2b0d8c)
- sources/aki/ (~116 MB) + SOURCES.md. Headline finds: AKI-Club/vpw2 real decomp (42 MB, moveset pack/unpack asm = same routines W2 used); VPWStudio (MIT, 71 MB, full editor for all six AKI N64 games, FileTableDB/VPW2.txt labels all 13,090 files); snesmaster40's VPW2->No Mercy Moves Translation FAQ (80 categories, 2,122 numbered moves, via Wayback); Default VPW2 Movesets pack (all 98 + 3 CAWs as raw .bins + ID.txt); Marty Monero's AKI move-format doc (best single format doc: VPW2 2,302 in-game move names, file 0280 = AKI key file, moveset->animation formula); VPW2/VPW64/No Mercy/WM2000 Recomps (jessetbh, reference only); OSR text movesets for 4 of the 47 (Akiyama, Ogawa, Kanemoto, Barton) + Impact Zone (Muta). Dead ends: Xentax/ZenHAX (nothing AKI), RHDN (no VPW2 entry), TCRF (no VPW2 page), Offsetter link dead.
- ID4 CROSS-CHECK (independent confirmation of the slot re-map): ID.txt says Chono=0301, Hashimoto=0201, Misawa=0001, Muta=0307, Mutoh=0303, Tenzan=0302 — exactly matching the decoded movesets' wrestler_id4 values for those slots. The re-map is verified by two independent community sources.
- FINISHER QUESTION — CLOSED as a documented gap: VPWStudio has NO finisher field anywhere in its C# (grep: zero hits) and no VPW2 WrestlerParams.cs (only Revenge/VPW64/WorldTour); ParamDecodeTest confirms the 30-byte params bit widths match W2's but names no fields. Decoded moves carry no finisher marker either (flags/mod_value distributions for Special vs Other moves overlap completely). OSR text movesets mark finishers with (F) but cover only 4-5 of the 47. Remaining path: params field semantics (f37-f40 look like 12-bit move indices) via the VPW2 decomp's code, or fetching the remaining OSR/Impact Zone text movesets (browser fetch; Tapatalk serves JS shells to curl).
- OSR Akiyama validation: raw name overlap with the decoded set is only 15% because OSR names carry numbered variants (Arm Breaker 01) and (F) suffixes — the two namings need the same two-tier matching to compare. Structure (categories/slots) agrees.

## 2026-11-20 ~09:30 — DONE (v1)
- Deliverables: side-by-side.md (636 lines) + side-by-side.json (1.5 MB) + WORKLOG.md + sources/ (aki ~116 MB, koc2 ~29 MB) + work/ (build scripts, rosterdb model, slot map).
- Nothing pushed to any repo (per task). No ROMs/ISOs/whole-game binaries downloaded.

## 2026-11-20 ~09:35 — AKI handoff correction verified + folded in
- Hunter's note was right: the unnamed VPW2 moves are NOT all empty slots. Verified: 3,546 unnamed total = 3,353 empty (mod_value 0, no anim) + 193 REAL moves with animations but no name (14 distinct anims, menu items 55/68 only; 93 of the 193 belong to the 47). Menu 55 sits between Counter Kick Special and Strong Striking; menu 68 between Sitting Strike and Ducking Strike — strike/counter slots, not finishers.
- Resolution attempted and failed: VPWStudio anim labels resolve 0/14 file IDs; Marty Monero doc is silent on them. Leads documented in the MD (AKI key file 0280 in the VPW2 decomp; menu-item->FAQ-category map vs snesmaster40's list).
- Build updated: moves_unnamed vs moves_unnamed_real split in JSON + MD; gap #2 added. Shared totals unchanged (741).
