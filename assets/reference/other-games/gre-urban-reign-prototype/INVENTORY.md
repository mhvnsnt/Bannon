# Urban Reign — Jul 19, 2005 prototype ("Review" build) — inventory

Payload: GitHub release `urban-reign-prototype-20261107` on this repo —
`Urban Reign (Jul 19, 2005 prototype).7z`, 1,264,932,547 bytes, sha256
`73db3ed05fcb9d412274f72d87eaa6da02f748f6c91e36d8060c205c77fc7cc1`
Source: archive.org item `UrbanReignJul192005prototype`
(md5 `d8b69de0b8b6186eb8eb0726d3c74324`, sha1
`fb4612b85e2792c1aeb16a6d4e08b70afcfd678a`).

## What the prototype is (archive contents — verified by range-read)

The .7z is a **single solid LZMA2 block** (Method LZMA2:26, Solid +, 1
block). Its header was read during this wire-up by fetching the
archive's head + tail over HTTP Range from archive.org and listing a
sparse composite (full listing: `data/prototype-7z-listing.txt`):

| Entry | Size | CRC | Notes |
|---|---|---|---|
| `PS2 - Urban Reign Review.iso` | 4,140,924,928 | 47B61659 | the prototype disc image — a **review build** |
| `PS2 - Urban Reign Review.jpeg` | 1,406,814 | 49FC4F3B | review screenshot (same file IA shows as the item preview) |
| `PS2 - Urban Reign Review.dvd` | 23 | 93903191 | IMGBURN layer-break descriptor |

Build date Jul 19, 2005 — roughly two months before the US retail
release (Sep 2005): a press/review candidate, the last pre-release
milestone class where debug hooks, placeholder content, and
cut/renamed files still differ from retail.

## The base side (retail) — for the diff

Retail Urban Reign (USA) is fully torn down in Western Heart
(`western-heart/teardown/urban-reign/`: TEARDOWN.md, TEARDOWN-ISO-20261013.md,
PPK-FORMAT.md, VGS-FORMAT.md, WIRING-INVENTORY.md, BANK-COMPLETION.md,
afs-map/, missions/, models/, motion/). Its disc content inventory —
the base the diff runs against — is reproduced here from that teardown
(`data/base-iso-listing.txt`, `data/base-dvd000-contents.txt`,
`data/base-dvd001-contents.txt`):

- ISO root: 15 files, content total 2,342,688,431 bytes
- `DVD000.AFS` — 1,077,082,112 bytes, **2,431 files** (character .ppk
  packs under `afs/safe/ppk/`, stages, motion)
- `DVD001.AFS` — 1,258,674,176 bytes, **1,175 files**
- 3,606 AFS files total on the retail side.

## The diff — BLOCKED on disk quota (evidence + resume path)

The prototype-vs-retail AFS inventory diff is this game's headline
deliverable, and it needs the prototype ISO's own AFS tables (mid-image
data). It could not be produced in this pass:

- Three payload downloads died on this VM's **disk-quota wall**
  (btrfs qgroup, ~119 GB used VM-wide): Def Jam attempts wrote
  1.76 GB / 1.44 GB before EDQUOT; the prototype fetch itself died at
  65.8 MB written of 1,264,932,547 (2026-11-08 ~07:15 UTC). This lane's
  own footprint at the time was ~0.2 GB — the wall is VM-wide pressure,
  not this lane's staging.
- Range surgery can't substitute: the .7z is one **solid** LZMA2
  stream, so the ISO's mid-image AFS tables are not range-decodable
  (only the archive header was, and it is captured above).

Resume (any quota-free window): `python3 fetch.py ur
urban-reign-prototype-20261107 ur.7z` in the wire-up scratch (or
re-download the release parts and verify sha256
`73db3ed0…`) → extract the ISO → list `DVD000.AFS`/`DVD001.AFS` tables
with the WH teardown's AFS tooling → diff against the base listings in
`data/`. The release remains the canonical store copy.
