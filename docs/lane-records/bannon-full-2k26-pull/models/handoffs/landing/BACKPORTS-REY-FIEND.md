# Backports — Rey Mysterio (no mask) + The Fiend

**To:** LANDING lane (2fd05a4b) — conversion queue · **From:** lane (b)5, 2026-11-23

Downloaded after the disk gate passed (post-packs workspace 130G
logical → ~13 GiB headroom; gate needs ≥5 GiB). Both were link-only
in the hunt report (Find 2, PWM) and are now verified on disk.

## Rey Mysterio 2K26 ported to 2K25, no mask (PWM 14089)

- Staged: `~/workspace/2k26-preextracted-hunt/downloads/modding/rey99 ported to 2k25.rar`
- Source: https://drive.google.com/file/d/1DfeDgees-aRCmb4m4CwmSQr7H6fU7Pk0/view?usp=sharing
- Size: 79,822,172 B — exact match vs Drive HEAD
- sha256: `1c7941eb0d282fe2e02586af7eb194bd30b7d6d8dcfd3fdca08b95b90a2d7ec9`
- Integrity: `unrar t` — All OK
- Contents: 76 entries — `reyrey/923_Default_Attire/reyfa.mcd` +
  `reyrey/BaseModel/baseModel.mcd` + full .jmtl/.dds texture set,
  .hpl/.ywa hair, .ycl
- Status: **VERIFIED — ready to convert** (standard 2K25 backport
  structure, same class as the Kelly Kelly / HBK / Eddie trio)

## The Fiend 2K26 Backport (PWM 14533)

- Staged: `~/workspace/2k26-preextracted-hunt/downloads/modding/The Fiend 2K26 Port.rar`
- Source: https://drive.google.com/file/d/1ov5tvr0XuVZ9Uzw6bId79vW-HXHdY6AD/view?usp=sharing
- Size: 333,169,532 B — exact match vs Drive HEAD
- sha256: `216cfd7cca1335ee8f04f35c87bf0e02ecb8ce3db27d31543d919eb5fad152d0`
- Integrity: `unrar t` — All OK
- Contents: 10 entries — **6× `.pac` files (2K19 format), NO raw
  .mcds**, + 3 preview PNGs:
  - `ch39802_2020.pac` (41,349,120 B)
  - `ch39804_2020.pac` (51,097,600 B)
  - `ch39812_Burnt.pac` (55,103,488 B)
  - `ch39822_Wrestlemania 37.pac` (46,186,496 B)
  - `ch39832_Final.pac` (46,067,712 B)
  - `ch39834_Final.pac` (61,032,448 B)
- The .pacs are **EPK8 containers** (magic `EPK8`, verified by
  extracting ch39802_2020.pac and reading its header — no raw `MCD!`
  strings inside; the model data is packed, not stored raw).
- Status: **VERIFIED as downloaded — needs a .pac/EPK extraction
  step before conversion.** The landing lane needs an EPK8-capable
  extractor for 2K19 .pacs (X-Packer class tooling; NOT in the
  current in-hand set — AuroraForge/PortIT cover CAKs, not EPK).
  Flag to the coordinator if no EPK tool is in hand.
