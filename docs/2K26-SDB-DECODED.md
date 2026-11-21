# 2K26 SDB Strings — Decoded (Tier 1 Unblocked)

**Lane:** bannon-decrypted/sdb-hunt · **Date:** 2026-11-21 · **Branch:**
`muse/sdb-decrypted-strings` vs `muse/web-upgrade` · **Source game:** WWE 2K26
v1.06 (FitGirl), `bakedfile03.cak` `Sdb/`

Tier 1 of the 2K26 pull tiers (`docs/2K26-PULL-TIERS.md`) was BLOCKED: all 12
`.sdb` files were whole-file encrypted and every community decoder tested
(2026-11-20) failed. This PR unblocks it. The decoder was **found, not built**:
AuroraForge NT100 **2.2.25** (free All-Source release, 2026-11-20) ships
`sdb-container-2k26.js`, a complete public decoder for the outer container
layer. The pull-tiers lane worked from Aurora 2.1.14, which did not have it.

## What landed

| What | Where | Count |
|---|---|---|
| Decoded string tables, 6 languages × (main + Orion) | `assets/data/wwe2k26-sdb/*.strings.json` | **714,104 strings** |
| Manifest (counts, SHA-256s of raw/decoded/JSON) | `assets/data/wwe2k26-sdb/_manifest.json` | 12 files |
| Container decoder (vendored, verbatim) | `tools/2k26-pull-tiers/sdb-container-2k26.js` | AuroraForge 2.2.25 |
| String codec (vendored, verbatim) | `tools/2k26-pull-tiers/sdb-2k26.js` | AuroraForge 2.2.25 (= 2.1.14 copy, byte-identical) |
| Decode driver (reproduces the JSONs) | `tools/2k26-pull-tiers/decode-sdb.js` | this lane |
| This doc | `docs/2K26-SDB-DECODED.md` | — |

Per-file counts (main DBs: ENG 112,310; ARA/FRA/GER/ITA/SPA 112,344 each —
the non-English DBs are strict supersets of ENG's ID set + 34 localized
additions; every Orion DB: 6,679). Format: flat JSON
`{ "<u32 string id>": "<text>" }`, records in file order (ascending ID).

The `*_Orion` DBs are The Island dialogue/quest text (213 IDs overlap the main
DBs) — not move names.

## Provenance

- **Decoder source:** AuroraForge NT100 2-Series v2.2.25 All-Source zip,
  <https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/tag/v2.2.25>
  (`AuroraForge-NT100-All-Source-2.2.25.zip`, 41,599,195 B, SHA-256
  `66e380d7…121bd9a4`, verified against the release's published SHA256SUMS).
  Free public release; no purchase, no Patreon. The module's own header says
  the derivation came from decompiled Discovery Meta "Bakery.Core" /
  "Bakery.Crypto" (tool-forensics 2026-11-02) and was "verified byte-for-byte
  against the live Sdb/ENG.sdb in bakedfile03.cak".
- **Raw inputs:** the 12 `.sdb` files extracted on the Oracle VM at
  `/data/2k/extracted/2k26-subsets/bakedfile03/Sdb/`, fetched read-only.
  ENG.sdb MD5 `4aebc3b24e1d99b78a2c3ededc6e50fc` matches the local copy the
  pull-tiers lane worked from.
- **The two layers** (per the module header): stored bytes are encrypted
  twice — ChaCha20 (constant key/nonce/sigma, whole entry) outside
  RotateCryptV9_9 (first 256 bytes only, per-entry file-mangling key derived
  from the archive key, stored size and data offset). The decoder also has a
  key-recovery fallback using the known raw tag `00 01 00 00`; this lane used
  the fallback path (no archive key supplied) and the module's own structural
  validation passed on all 12 files.
- **Inner string codec:** `sdb-2k26.js` (SDBEditor 2.0.6 StringTransform,
  offset-keyed) — identical to the copy the pull-tiers lane already had from
  Aurora 2.1.14. The outer container was the only missing piece.

## Verification (all measured 2026-11-21, not asserted)

1. **Container decode:** all 12 files decode to a valid raw SDB (version 256,
   sane count, index table exactly filling to the string pool, all record
   offsets in-bounds, all IDs unique) — enforced by the decoder's own
   `validateRawSdb`, which throws otherwise.
2. **StarPhrases join — 63/63.** The pull-tiers lane's `StarPhrases.jsfb`
   decode (63 `[charId, f1, sdbHash]` rows, independent of SDB) resolves
   63/63 hashes to real in-character phrases in ENG, e.g. charId 100 (The
   Rock) → "Finally The Rock has come back to your phone.", charId 611
   (Becky Lynch) → "The Man has arrived.", charId 109 (Hulk Hogan) →
   "Well lemme tell ya something, dude!".
3. **Content spot checks:** commentary, objectives, tutorials, UI text,
   mode text and base move names all present and readable (e.g. `Spear` id
   1347023978, `Suplex` 315326906, `Sharpshooter` 978258772,
   `Sweet Chin Music` 3973874651).
4. **Cleanliness:** 0 control-character strings across all 714,104; 42 empty
   strings per main DB, 92 per Orion DB (shared empty-string IDs).
5. **Determinism:** ENG decoded twice independently — decoded `.sdb` SHA-256
   prefix `75f2f3f574040b2f` both times, `ENG.strings.json` MD5
   `f0523989476a32160d3df006a4aee347` both times.
6. **Ruled out (same day):** PWMods/StringDB_Cryptor v1.01 ("2K26 SDB
   Update", 2026-03-14) was built from source and run against the real
   ENG.sdb — it rejects the file ("Could not parse unknown SDB format")
   because it needs a raw header; its `demangle_string_2026` routine is
   byte-identical to Aurora's `sdb-2k26.js` transform (same algorithm, inner
   layer only) and does not strip the outer layer. Full hunt log:
   `~/workspace/bannon-decrypted/sdb-hunt/SDB_HUNT.md`.

## Caveats — read before joining

- **Numbered move names are NOT in the SDB.** "Spear 16", "F-5 1", "GTS 4"
  and the other Create-A-Moveset numbered names do not appear as exact
  strings in any DB (main or Orion). Only 49/8,516 of the movesets lane's
  display names appear as exact SDB strings. Base names ("Spear", "Suplex")
  exist; the numbered variants are composed at runtime or live in another
  table (CAMMoveData / MotionParameter). The movesets lane owns that join —
  do not assume `move_id` maps to an SDB id (move records carry small-int
  `move_id` + u64 hashes, not SDB u32 guids).
- **Team/belt names:** resolvable now in principle (the strings are here),
  but the join from TeamsTable/Belt tables to SDB ids is still open — the
  tables carry hashes whose function is unknown. Same for MatchCreator
  definition hashes (not FNV-1a-32 of known names, per the pull-tiers lane).
- **bf01 copies not decoded:** the 12 files here are the bf03 copies. The
  CAK overlay rule (higher CAK wins) makes bf03 authoritative where paths
  overlap; bf01's `.sdb` copies were not extracted separately.
- **Not in-game verified:** strings are decoded and cross-checked, not yet
  displayed in Bannon. A lookup brick is follow-up work.

## Reproduce

```sh
node tools/2k26-pull-tiers/decode-sdb.js <raw-sdb-dir> <out-dir>
```

Needs the 12 raw `.sdb` files (Oracle VM
`/data/2k/extracted/2k26-subsets/bakedfile03/Sdb/`, or any 2K26 install's
extracted `Sdb/`). Re-running reproduces the landed JSONs byte-for-byte.
