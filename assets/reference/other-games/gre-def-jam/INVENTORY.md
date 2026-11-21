# Def Jam: Fight for NY (PS2, SLUS-210.04) — inventory + cross-link

This teardown **builds on the existing Western Heart teardown** (Oct 2026,
PR #216) instead of redoing it — per the wire-up brief. The deep extraction
already lives at `mhvnsnt/western-heart/teardown/def-jam-fight-for-ny/`
(282 paths; index in `data/wh-teardown-index.txt`). This entry identifies
the GRE-stored payload, states how it relates to the WH source disc, and
keys the systems (SYSTEMS.md) to the CD steal list.

## The GRE payload

Release `def-jam-ffny-20261107` on this repo: `Def Jam - Fight for NY
(USA).zip`, 2,267,857,941 bytes, sha256
`776e9737c1d85c78d1ab38a35e250726fe3cc251d58c18d99bb5656c222a6b16`
(identity record: `data/payload-manifest.txt`). Source: archive.org item
**`def-jam-fight-for-ny-usa`** (md5 `51c76690cce1d2e9ae2dcdb19c62589a`,
sha1 `ac7516acf848796425bdb8098bc93003fd9080d4`).

## Relation to the WH teardown's disc

WH tore down the ISO from a **different archive.org item**
(`slus-210.04.-def-jam-fight-for-ny`): `SLUS_210.04.Def Jam - Fight for
NY.iso`, expected size **4,694,573,056 bytes** (their ISO-MANIFEST.md;
their download was still partial at manifest time, sha256 TBD there).
Same game, same US release (SLUS-210.04). The GRE zip is the compressed
distribution of (presumably) the same disc image — **but the zip's inner
ISO has not yet been byte-verified against the WH manifest from this
payload**: two wire-up re-download attempts (2026-11-08) died on this
VM's disk-quota wall mid-write (1.76 GB and 1.44 GB written of 2.27 GB;
the fetcher is resumable and the release is canonical). Verifying =
finish the fetch → unzip → compare ISO size/sha256 with WH's expected
4,694,573,056 → if equal, the WH surgical extraction (~450 MB pulled by
HTTP ranges: XML data model, motion bank data, character models) is
provably the same disc as this payload.

## Disc layout (from the WH teardown — attributed, not re-derived)

ISO9660 root (WH TEARDOWN.md): `FIGHTER.XML` (142 fighters: name → model
`V2IP_xxx`, style STF/MAR/WRE/SUB/KIC, bodysize, speechID), `CHARS.XML`,
`VENUE.XML` (48 venues), `GAMEDATA/GCONFIG/GAMECORE.XML`, `ASSETS/`
(`AKI_CFG.XML`, `COMBS.XML`, `TAUNT.XML`, `ENTITY.XML`, `.VIV` packs),
`MOTION/` (`WRES_ALL.VIV` 64 MB wrestling bank, `BLAZIN.VIV`,
`BASE00.VIV`, `MAIN_ALL.DAT` = WAZA move DB), `AUDIO/`, `MOVIES/`,
`SCREENS/`, `FONTS/`, `IOP/`. Containers: every `.VIV` is an EA **BIGF**
archive with a mixed-endian header quirk (size LE32, count/offsets BE32);
move payloads are **EAGL** objects (full spec: WH EAGL-FORMAT-SPEC.md,
41,542 bytes). Extractors: WH `tools/` (bigf_extract.py, eabig_extract.py,
iso_tree.py, assemble.py).
