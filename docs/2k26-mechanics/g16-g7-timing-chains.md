# G16 Timing Coverage + G7 Chain-Payload Hunt (2026-11-29)

## G16 — timing coverage

**Denominator confirmed:** 150 baked clips = **97 full + 24 LIFT + 24 DLV +
5 windowed strikes** (`k26-baked-manifest.json`; spec §S10). The 16 measured
are 5 strikes + 11 grapples (`2k26--k26-contact-timing.json`).

### What is already complete
- **Strikes: 5/5.** All 5 windowed strikes have a measured contact frame
  (clip-roles `contact` field): OVERHAND CHOP f45, LEFT HOOK f54, RIGHT
  OVERHAND PUNCH f59, BACK ELBOW TO GUT f200, SLIDING CLOTHESLINE f16.
- **Grapple DLV: 10/12 ATK segments + 1 full `deliver` clip = 11.** Every
  DLV track in `2k26--k26-opponent-tracks.json` (10 DLV + the Powerbomb 9
  `deliver`) is already in the timing file. The opponent-tracks source is
  **exhausted** — there is nothing left to add from it.

### The real gap (narrowed)
- **2 ATK DLV segments are untimed:** `K26_11753_ATK_DLV_2EA65409`
  (Powerbomb 16, range [332,490]) and `K26_11752_ATK_DLV_E917C4F7`
  (Suplex 11, range [165,490]). Both are **alternate cuts of moves that
  already have a timed DLV** (Powerbomb 16 → `…_2EC4C909` timed;
  Suplex 11 → `…_E8F92FF7` timed), and both lack an opponent-tracks entry —
  that is why they are untimed.
- The 97 full clips and 24 LIFT clips have no single contact/release
  moment (whole move / carry segment), so the honest denominator for
  "measured timing" is 5 strikes + 12 ATK DLV + 1 deliver = **18, of which
  16 are measured**, not 16/150.
- **A VIC hips-min heuristic does NOT reproduce the recorded timing** and
  was rejected. I built it (`g16_timing.py`: world hips height =
  `_root.p[1] + _hipsLocal.p[1]`, 60 fps, min = land) and validated it
  against the 10 timed DLVs: it disagrees everywhere (e.g. recorded
  impact 295 / land 295 vs computed 278 / 278; recorded 391 / 393 vs
  computed 605 / 618; recorded 241 vs computed 337), and the computed
  heights go negative (−0.91 m), so the root+hipsLocal sum is not the
  signal the recorded frames use. The recorded frames come from the
  J_Opponent attacker-anchor track (`extract_opponent_tracks.cjs`), not
  from raw VIC hips height. **No timing values from this heuristic are
  published.** The correct extension is to run the repo's
  `tools/retarget/compute_contact_timing.cjs` /
  `extract_opponent_tracks.cjs` over the two untimed DLV segments (they
  live in the Bannon repo, not locally) — a follow-up, not a local decode.

## G7 — chain-payload hunt: FOUND

**The payload lives in CAMMoveData, keyed by linker name.**

- The linkers table (118 records) is named combo-chain presets:
  wrestler chains (`Triple H 1/2/3`, `Rey Mysterio 1/2/3`, `John Cena
  1/2/3`, `Kofi Kingston 1/2/3`, …) and archetype chains (`Technician`
  ×10, `Striker` ×9, `Powerhouse` ×3, `High Flyer` ×3, `Brawler` ×3, …).
  Each record: f0 = hash, f1 = name string, f2 = u64 hash (61 records).
- **The f2/f0 hashes match NOTHING in CAMMoveData (0/61, 0/117) and
  nothing in CharMoveSetDataTable or CharProfileTable.** The hashes are
  not move references.
- **37 of the 113 named linkers appear as f0 (move-name) strings of CAM
  records** — one CAM record per chain, e.g. record 9301 = `Triple H 1`,
  1216 = `Triple H 2`, 8357 = `Triple H 3`, 7647 = `Rey Mysterio 1`,
  13522 = `John Cena 1`, 11709 = `Vader 1`. (`John Cena 1` occurs 4× in
  the raw bytes — once as f0, three more times elsewhere.)
- **The chain steps are that CAM record's f1/f4:**
  - `Triple H 1` (rec 9301): f1 = f4 = **37101** (single move id).
  - `Triple H 2` (rec 1216): f1 = f4 = **37279**.
  - `Triple H 3` (rec 8357): f1 = **vector of 52 tables**, f4 = **vector
    of 44 tables** — the multi-step chain. (The vector elements decode
    as empty tables at one level of depth; their step contents need a
    deeper read.)
  - All three share f10 = `[0,0,0,0,0,2013265920,…]` (7 u32s),
    f15 = `[7,0]`, f18 = `[0]`, f32/f35/f54 = the usual sparse nested
    tables — so the chain identity is carried by f1/f4, not by the
    shared vectors.
- **The other 76 named linkers (archetypes: Technician, Striker,
  Powerhouse, High Flyer, Brawler, …) have no CAM record under that
  name.** Their payload is not in CAMMoveData under the linker name —
  either they are defined elsewhere (moveset assignment / game code) or
  under different names. That is the remaining G7 open end.
- Side correction: CAM f14 is **not** a string field. The 9,218 "string"
  readings are try_string false positives on a 5-element u32 vector
  (the top "string" is `>>>>>`, i.e. 0x3E bytes). f14 is a vector of 5
  scalars.
