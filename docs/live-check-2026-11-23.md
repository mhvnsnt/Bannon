# Live build check — 2026-11-23 00:39 UTC (fresh, this turn)

URL: `http://132.145.194.139/bannon/BANNON_v150.html`

- `curl -I`: **HTTP 200**, `Content-Length: 5614597`,
  `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT`,
  `ETag: "6b031d2a-55ac05"`, nginx/1.24.0.
- Full download: **5,614,597 B**, sha256
  `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`
  — byte-identical to the 2026-11-23 00:30 UTC download. **Build unchanged
  since 2026-11-22 16:49:46 GMT; no Tier 0 landing has deployed yet.**
- Note: first download attempt in this turn truncated at ~1.1 MB
  (curl rc 23) because `/tmp` was 100% full (512M tmpfs); re-downloaded
  to workspace scratch and verified full size + sha256. Stale `/tmp`
  live-engine copies removed.

## Marker counts in the fresh live engine (grep -c -F)

| String | Hits | Meaning |
|---|---|---|
| `<!-- BANNON · 2K26_MODES` (old underscore marker) | 0 | old marker matches nothing |
| `<!-- BANNON · 2K26 MODES` | 1 | live, x1 |
| `<!-- BANNON · 2K26 ENTRANCE` | 1 | live, x1 |
| `<!-- BANNON · 2K26 ENTRANCE v2` | 0 | "v2" marker would MISS live → double-append risk (Bug 3) |
| `<!-- BANNON · 2K26 CHAMPIONSHIPS` | 1 | live, x1 |
| `<!-- BANNON · 2K26 MATCH TYPES` | 1 | live, x1 |
| `<!-- BANNON · 2K26 CREATION SUITE EXTENDED` | 1 | live, x1 |
| `<!-- BANNON · 2K26 SDB STRINGS` | 1 | live, x1 |
| `<!-- BANNON · 2K26 CREATION` (old creation marker) | 1 | prefix of the EXT header — false positive (skip-forever setup) |
| `<!-- BANNON · 2K26 CREATION —` (fixed marker) | 0 | CREATION brick genuinely NOT appended |
| `window.BANNON_2K26_CREATION =` | 0 | CREATION brick genuinely NOT appended |
| `BANNON_2K26_TIER0` | 0 | Tier 0 NOT appended |
| `BANNON_2K26_RENAMES` | 0 | modes bricks NOT appended |
| `BANNON_SHOW_MODE_WIRING` | 0 | wiring brick NOT appended |

## Tier 0 JSONs live (fresh)
- `.../bannon/assets/data/wwe2k26-tier0/wwe2k26-tier0-teams.json` → **404**
- `.../bannon/assets/data/wwe2k26-tier0/` → **404**
- `.../bannon/BANNON_v150.src.html` → **404** (only `BANNON_v150.html` served)
