# WWE 2K19 Arena PAC Index

> Source: Modding Militia WWE 2K19 Essential Pack, `pac/arena/` (163 PACs, 1.22 GB packed),
> plus `pac/root/misc01_start.pac` + `pac/root/misc04_arena.pac` + 8 `pac/mov/ss_ramp/` voice PACs.
> Indexed 2026-11-19 (A1 lane) by unpacking every PAC one at a time on the Oracle VM and recording
> its contents. Machine-readable index: `arena-index.json` (same directory as this file).
> The arena cross-reference (`arena-xref.json`) maps all 181 `arenaInfo` slots to names and part IDs.
> `arenaInfo.json` is the game's own arena table, parsed from `misc04_arena.pac`.

## How to read this index

- **PAC name -> arena slot.** `arentrance#####` = the entrance set for arena slot `#####` (proven by
  texture names inside the PACs, e.g. `arentrance00105` contains `WM31_logo` -> WrestleMania 31).
  `arfloor#####` / `arapron#####` / `arceilinglight#####` / `arstadium#####` are part IDs referenced
  by `arenaInfo#####` (see `arenaInfo.json`, parsed from `misc04_arena.pac`).
- **Names.** `[locator]` = from the mod pack's own locator filenames (authoritative). `[texture]` =
  from texture names inside the PAC. `[sheet]` = from the community Google Sheet arena list (stale in
  places - e.g. it maps slot 15 to WM31, but the locator proves 15 is WrestleMania 34).
- **YOBJ** = a geometry part (Yuke's model format). **DDS** = a texture. **TL** = TextureLibrary blob
  (a packed texture archive inside the PAC). **EB29** = the PAC has one part the unpacker could not
  decompress (zlib truncated stream, part id EB29, same part in all 66 affected PACs - see Known issues).

## Totals

- **173 PACs indexed** (163 arena + misc01 + misc04 + 8 ss_ramp): 1.23 GB packed, 2.84 GB unpacked, 7,624 files, 3,889 YOBJs, 1,026 DDS textures + 119 TextureLibrary blobs.
- Arena YOBJ bytes total ~667 MB - a full conversion of all 163 PACs would be ~600+ MB of GLBs,
  which is why this PR converts a representative set (8 PACs) and indexes the rest.

## Converted to GLB in this PR (8 PACs)

| PAC | GLB | Meshes | Verts | Tris | Size |
|---|---|---|---|---|---|
| `arstadium00029` | Raw shell (arenaInfo01) | 216 | 191,917 | 162,604 | 7.9 MB |
| `arstadium00022` | SmackDown shell (arenaInfo00) - used by 89 arenas | 215 | 191,917 | 162,603 | 7.9 MB |
| `arstadium00011` | WrestleMania outdoor bowl (arenaInfo15/105) | 148 | 34,262 | 24,557 | 1.5 MB |
| `arentrance00105` | WrestleMania 31 stage (arenaInfo105) | 77 | 137,236 | 83,244 | 7.6 MB |
| `arentrance00018` | NXT TakeOver: Arrival stage (arenaInfo18) | 74 | 72,884 | 60,852 | 3.0 MB |
| `arfloor00062` | Arena 106 floor | 75 | 86,123 | 78,380 | 3.6 MB |
| `arceilinglight00007` | WM31 lighting truss rig (arenaInfo105) | 57 | 162,168 | 116,237 | 9.9 MB |
| `arledapron05` | Only LED apron in the pack | 4 | 851 | 384 | 0.1 MB |

All 8 GLBs pass index validation (every triangle index in range) and import into Blender 4.0.2.
Renders: `renders/` (untextured EEVEE validation renders, 1280x720).
Wired arenas: `unreal/Content/Data/Arenas/wwe2k19_{raw,smackdown,wrestlemania34,wrestlemania31}.json`.

## arenaInfo cross-reference (181 slots)

`arenaInfo#####` (from `misc04_arena.pac`, file 0398.bin) is the game's own arena table: each entry
names the Stadium / Apron / Floor / CeilingLighting / Barricade / Crowd part IDs for one arena.
Full table: `arenaInfo.json`. Name sources: `[locator]` authoritative, `[texture]` from PAC textures,
`[sheet]` from the community sheet (may be stale), `unknown` = no name found yet.

| Slot | Name | Stadium | Apron | Floor | Ceiling | Barricade | Crowd |
|---|---|---|---|---|---|---|---|
| 0 | SmackDown Live [locator] | 22 | 74 | -1 | 0 | 16 | 2 |
| 1 | Raw [locator] | 29 | 85 | -1 | 0 | 17 | 0 |
| 2 | NXT [locator] | 3 | 2 | -1 | 1 | 2 | 6 |
| 3 | 205 Live [locator] | 22 | 75 | -1 | 0 | 16 | 0 |
| 4 | Payback [sheet*] | 22 | 15 | -1 | 0 | 16 | 9 |
| 5 | Battleground [sheet*] | 22 | 6 | -1 | 0 | 16 | 9 |
| 6 | Money In The Bank '18 [locator] | 22 | 102 | -1 | 0 | 16 | 4 |
| 7 | Summerslam '17 [locator] | 22 | 97 | -1 | 0 | 16 | 4 |
| 8 | Clash Of Champions '17 [locator] | 22 | 96 | -1 | 0 | 16 | 4 |
| 9 | Hell In A Cell '17 [locator] | 22 | 98 | -1 | 0 | 16 | 4 |
| 10 | Backlash '18 [locator] | 22 | 95 | -1 | 0 | 16 | 4 |
| 11 | Survivor Series '17 [locator] | 22 | 100 | -1 | 0 | 16 | 4 |
| 12 | WWE TLC Tables, Ladders & Chairs '17 [locator] | 22 | 27 | -1 | 0 | 16 | 4 |
| 13 | Royal Rumble '18 [locator] | 22 | 78 | -1 | 0 | 16 | 4 |
| 14 | WWE Fastlane '18 [locator] | 22 | 101 | -1 | 0 | 16 | 4 |
| 15 | WrestleMania 34 [locator] | 11 | 90 | -1 | 21 | 16 | 4 |
| 16 | Extreme Rules '17 [locator] | 22 | 8 | -1 | 0 | 16 | 4 |
| 17 | WWE Main Event '18 [locator] | 29 | 10 | -1 | 0 | 17 | 4 |
| 18 | NXT TakeOver: Arrival (NXT textures) [texture] | 3 | 62 | -1 | 1 | 2 | 6 |
| 19 | unknown | 22 | 1 | -1 | 0 | 16 | 0 |
| 20 | unknown | 14 | -1 | -1 | 0 | -1 | 9 |
| 21 | Elimination Chamber (match) [sheet*] | 22 | 103 | -1 | 0 | 16 | 4 |
| 22 | Royal Rumble (match) [sheet*] | 22 | 78 | -1 | 0 | 16 | 9 |
| 23 | unknown | 22 | 0 | -1 | 0 | 0 | -1 |
| 24 | unknown | 22 | 1 | -1 | 1 | -1 | -1 |
| 25 | unknown | 0 | 0 | -1 | -1 | 0 | 0 |
| 27 | Elimination Chamber '18 [locator] | 22 | 103 | -1 | 0 | 16 | 4 |
| 28 | King of the Ring 96 [sheet*] | 29 | 66 | -1 | 0 | 20 | 1 |
| 29 | Survivor Series 96 [sheet*] | 3 | 66 | -1 | 1 | 18 | 1 |
| 30 | WrestleMania 13 [sheet*] | 21 | 66 | -1 | 0 | 18 | 1 |
| 31 | WCW Monday Nitro '98 [locator] | 22 | 67 | -1 | 5 | 4 | 11 |
| 32 | WCW Halloween Havoc '98 [locator] | 22 | 59 | -1 | 5 | 4 | 11 |
| 33 | WrestleMania 33 [locator] | 31 | 79 | -1 | 15 | 16 | 4 |
| 34 | Raw Is War '98 [locator] | 22 | 53 | -1 | 5 | 20 | 9 |
| 35 | In Your House: D-Generation X [sheet*] | 22 | 82 | -1 | 0 | 16 | 9 |
| 36 | unknown | 22 | 59 | -1 | 5 | 4 | 5 |
| 37 | WrestleMania 14 [sheet*] | 32 | 72 | -1 | 14 | 13 | 2 |
| 38 | Unforgiven [sheet*] | 21 | 66 | -1 | 0 | 18 | 1 |
| 39 | Over the Edge [sheet*] | 22 | 66 | -1 | 1 | 11 | 1 |
| 40 | Raw 1998 [sheet*] | 20 | 59 | -1 | 12 | 10 | 5 |
| 41 | SummerSlam 98 [sheet*] | 22 | 32 | -1 | 0 | 1 | 2 |
| 42 | Rock Bottom [sheet*] | 20 | 36 | -1 | 5 | 4 | 4 |
| 43 | Summerslam '88 [locator] | 20 | 35 | -1 | 5 | 4 | 10 |
| 44 | WrestleMania 15 [sheet*] | 20 | 36 | -1 | 5 | 4 | 4 |
| 45 | Backlash 99 [sheet*] | 31 | 79 | -1 | 15 | 16 | 4 |
| 46 | King of the Ring 99 [sheet*] | 31 | 79 | -1 | 15 | 16 | 4 |
| 47 | Raw 1999 [sheet*] | 22 | 0 | -1 | 0 | 16 | 0 |
| 48 | Fully Loaded [sheet*] | 22 | 1 | -1 | 0 | 16 | 7 |
| 49 | Royal Rumble 01 [sheet*] | 3 | 2 | -1 | 1 | 2 | 1 |
| 50 | No Way Out [sheet*] | 27 | 69 | -1 | 5 | 14 | 5 |
| 51 | WrestleMania 17 [sheet*] | 26 | 70 | -1 | 8 | 13 | 5 |
| 52 | Backlash 01 [sheet*] | 27 | 64 | -1 | 5 | 13 | 5 |
| 53 | Vengeance [sheet*] | 22 | 81 | -1 | 0 | 16 | 9 |
| 54 | SmackDown '00 [locator] | 22 | 71 | -1 | 0 | 20 | 9 |
| 55 | WCW Bash at the Beach [sheet*] | 9 | 59 | -1 | 5 | 4 | 4 |
| 56 | King of the Ring 97 [sheet*] | 20 | 48 | -1 | 5 | 8 | 9 |
| 57 | WrestleMania 12 (wm12_logo) [texture] | 20 | 41 | -1 | 5 | 3 | 9 |
| 58 | ECW November to Remember [sheet*] | 12 | 61 | -1 | 8 | 4 | 11 |
| 59 | Clash of Champions [sheet*] | 22 | 36 | -1 | 5 | 4 | 11 |
| 60 | Tuesday in Texas [sheet*] | 20 | 31 | -1 | 5 | 4 | 10 |
| 61 | Survivor Series 00 [sheet*] | 22 | 63 | -1 | 0 | 20 | 9 |
| 62 | WCW (wcw_logo) [texture] | 22 | 64 | -1 | 5 | 4 | 11 |
| 63 | WCW Supershow [sheet*] | 20 | 4 | -1 | 5 | 4 | 10 |
| 64 | SummerSlam 91 [sheet*] | 20 | 40 | -1 | 5 | 4 | 10 |
| 65 | Halloween Havoc (halloween.dds) [texture] | 22 | 59 | -1 | 5 | 4 | 11 |
| 66 | Performance Centre [sheet*] | 38 | -1 | -1 | -1 | -1 | -1 |
| 67 | unknown | 38 | -1 | -1 | -1 | -1 | -1 |
| 68 | unknown | 23 | -1 | -1 | -1 | -1 | -1 |
| 69 | Performance Centre [sheet*] | 25 | 3 | -1 | 3 | -1 | -1 |
| 70 | Performance Centre [sheet*] | 25 | 3 | -1 | 3 | -1 | -1 |
| 71 | NXT (?) [sheet*] | 17 | 2 | -1 | 1 | 9 | 1 |
| 72 | unknown | 29 | -1 | -1 | -1 | -1 | -1 |
| 76 | Clash of Champions [sheet*] | 0 | 0 | -1 | 0 | 0 | -1 |
| 77 | unknown | 0 | 0 | -1 | 0 | 0 | 0 |
| 78 | unknown | 23 | -1 | -1 | -1 | -1 | -1 |
| 79 | unknown | 23 | -1 | -1 | -1 | -1 | -1 |
| 80 | unknown | 29 | 0 | -1 | 0 | 17 | 0 |
| 81 | unknown | 30 | 0 | -1 | 0 | -1 | 0 |
| 82 | unknown | 0 | 0 | -1 | -1 | 0 | 0 |
| 83 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 90 | unknown | 14 | 0 | -1 | -1 | -1 | 0 |
| 91 | unknown | 37 | 0 | 57 | 19 | 15 | 9 |
| 92 | unknown | 0 | 0 | 0 | 0 | 0 | 0 |
| 93 | unknown | 0 | 0 | 0 | 0 | 0 | 0 |
| 95 | unknown | 31 | 58 | -1 | 10 | 16 | 4 |
| 96 | unknown | 22 | 83 | -1 | 0 | 16 | 0 |
| 97 | unknown | 22 | 16 | -1 | 0 | 16 | 0 |
| 99 | unknown | 29 | 73 | -1 | 0 | 17 | 0 |
| 100 | Starrcade '83 [locator] | 20 | 94 | -1 | 5 | 4 | 11 |
| 101 | NXT TakeOver Brooklyn III [locator] | 29 | 66 | -1 | 0 | 17 | 6 |
| 102 | Mae Young Classic '17 [locator] | 3 | 99 | -1 | 1 | 9 | 4 |
| 103 | NXT TakeOver Chicago [locator] | 22 | 66 | -1 | 0 | 16 | 6 |
| 104 | WrestleMania 29 (WM29_SOL) [texture] | 11 | 25 | -1 | 0 | 1 | 8 |
| 105 | WrestleMania 31 (WM31_logo) [texture] | 11 | 29 | -1 | 7 | 20 | 8 |
| 106 | unknown | 22 | 33 | 62 | 0 | 20 | 9 |
| 107 | unknown | 22 | 19 | -1 | 0 | 20 | 9 |
| 108 | unknown | 11 | 60 | -1 | 6 | 20 | 9 |
| 109 | NXT TakeOver Philadelphia [locator] | 22 | 66 | -1 | 0 | 16 | 6 |
| 110 | unknown | 22 | 34 | 63 | 0 | 20 | 9 |
| 111 | unknown | 22 | 37 | 64 | 0 | 20 | 9 |
| 112 | Backlash 2003 (backlash03) [texture] | 22 | 18 | 61 | 0 | 20 | 9 |
| 114 | NXT TakeOver New Orleans [locator] | 21 | 104 | -1 | 0 | 18 | 6 |
| 115 | WrestleMania 32 (WM32_A/B) [texture] | 11 | 68 | -1 | 13 | 16 | 4 |
| 116 | unknown | 22 | 38 | 65 | 0 | 20 | 9 |
| 117 | unknown | 22 | 12 | 59 | 0 | 20 | 9 |
| 118 | unknown | 22 | 17 | 60 | 0 | 20 | 9 |
| 119 | unknown | 22 | 24 | -1 | 0 | 20 | 9 |
| 120 | unknown | 22 | 20 | 16 | 0 | 20 | 9 |
| 121 | unknown | 22 | 48 | -1 | 5 | 4 | 10 |
| 122 | unknown | 20 | 22 | -1 | 5 | 4 | 10 |
| 123 | WrestleMania 13 (WM13_logo) [texture] | 20 | 41 | -1 | 5 | 4 | 10 |
| 124 | unknown | 20 | 50 | -1 | 5 | 4 | 10 |
| 125 | unknown | 22 | 51 | -1 | 5 | 8 | 9 |
| 126 | WrestleMania 14 (WM14_logo) [texture] | 20 | 52 | -1 | 5 | 4 | 9 |
| 127 | unknown | 20 | 46 | -1 | 5 | 8 | 9 |
| 128 | unknown | 22 | 46 | -1 | 5 | 8 | 9 |
| 129 | unknown | 20 | 54 | -1 | 5 | 20 | 9 |
| 130 | unknown | 22 | 46 | -1 | 5 | 20 | 9 |
| 131 | unknown | 22 | 46 | -1 | 5 | 20 | 9 |
| 132 | WrestleMania 15 (WM15_Logo) [texture] | 22 | 55 | -1 | 5 | 20 | 9 |
| 133 | unknown | 22 | 46 | -1 | 5 | 20 | 9 |
| 134 | unknown | 22 | 49 | -1 | 5 | 20 | 9 |
| 135 | Undertaker / WM29 (screen_Taker, wm29_logo1) [texture] | 22 | 46 | -1 | 5 | 20 | 9 |
| 136 | unknown | 22 | 47 | -1 | 0 | 20 | 9 |
| 137 | unknown | 11 | 56 | -1 | 0 | 20 | 9 |
| 138 | unknown | 22 | 57 | -1 | 0 | 20 | 9 |
| 139 | Armageddon 1999 (armage99_logo) [texture] | 22 | 46 | -1 | 5 | 20 | 9 |
| 140 | unknown | 22 | 105 | 66 | 0 | 20 | 8 |
| 141 | unknown | 22 | 106 | 67 | 0 | 20 | 8 |
| 142 | unknown | 22 | 107 | 68 | 0 | 20 | 8 |
| 143 | unknown | 22 | 108 | 69 | 0 | 1 | 7 |
| 144 | unknown | 22 | 109 | 70 | 0 | 20 | 8 |
| 145 | unknown | 22 | 110 | 71 | 0 | 20 | 8 |
| 146 | unknown | 22 | 111 | 72 | 0 | 20 | 8 |
| 147 | unknown | 22 | 112 | 73 | 0 | 20 | 8 |
| 148 | unknown | 22 | 107 | 74 | 0 | 1 | 7 |
| 149 | unknown | 22 | 12 | 75 | 0 | 20 | 9 |
| 150 | unknown | 22 | 113 | 76 | 0 | 1 | 7 |
| 151 | unknown | 22 | 88 | 77 | 0 | 1 | 7 |
| 152 | unknown | 22 | 109 | 78 | 0 | 1 | 7 |
| 153 | unknown | 22 | 114 | 79 | 0 | 1 | 7 |
| 154 | unknown | 22 | 115 | 80 | 0 | 1 | 8 |
| 155 | unknown | 22 | 116 | 81 | 0 | 1 | 8 |
| 156 | unknown | 22 | 117 | 82 | 0 | 1 | 7 |
| 157 | unknown | 22 | 118 | 83 | 0 | 1 | 7 |
| 158 | unknown | 22 | 119 | 84 | 0 | 1 | 7 |
| 159 | unknown | 22 | 120 | 85 | 0 | 1 | 7 |
| 160 | unknown | 22 | 15 | -1 | 0 | 20 | 8 |
| 161 | unknown | 6 | 30 | 86 | 5 | 4 | 10 |
| 162 | unknown | 5 | 39 | 87 | 5 | 4 | 10 |
| 300 | unknown | 23 | -1 | -1 | -1 | -1 | -1 |
| 301 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 302 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 303 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 304 | unknown | 39 | 91 | -1 | -1 | 13 | 14 |
| 305 | unknown | 45 | -1 | -1 | -1 | -1 | -1 |
| 306 | unknown | 45 | -1 | -1 | -1 | -1 | -1 |
| 307 | unknown | 44 | 91 | -1 | -1 | 13 | 14 |
| 308 | unknown | 45 | -1 | -1 | -1 | -1 | -1 |
| 309 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 310 | unknown | 42 | 72 | -1 | -1 | 13 | 12 |
| 311 | unknown | 46 | -1 | -1 | -1 | -1 | -1 |
| 312 | unknown | 32 | 91 | -1 | 14 | 13 | 14 |
| 313 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 314 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 315 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 316 | unknown | 41 | 84 | -1 | 20 | 24 | 13 |
| 317 | unknown | 40 | 84 | -1 | 1 | 24 | 13 |
| 318 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 319 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 320 | unknown | -1 | -1 | -1 | -1 | -1 | -1 |
| 321 | unknown | 42 | 72 | -1 | -1 | 13 | 12 |
| 400 | Summerslam '13 [locator] | 22 | 88 | -1 | 0 | 20 | 8 |
| 401 | WrestleMania XXX [locator] | 11 | 86 | -1 | 2 | 20 | 8 |
| 402 | Extreme Rules '14 [locator] | 22 | 87 | -1 | 0 | 20 | 8 |
| 403 | Night Of Champions '10 [locator] | 22 | 92 | -1 | 0 | 1 | 7 |
| 404 | Night Of Champions '12 [locator] | 22 | 13 | -1 | 0 | 1 | 8 |
| 405 | NXT '10 [locator] | 22 | 5 | -1 | 0 | 5 | 7 |
| 406 | Velocity '03 [locator] | 22 | 89 | -1 | 0 | 20 | 9 |
| 407 | Raw '13-14 [locator] | 22 | 93 | -1 | 0 | 20 | 8 |
| 1000 | unknown | 29 | 73 | -1 | 0 | 17 | 0 |

## Stadium (13 PACs)

| PAC | Packed | Files | YOBJ | DDS | TL | Notes |
|---|---|---|---|---|---|---|
| `arstadium00005.pac` | 11.9 MB | 79 | 62 | 0 | 1 | 1 arenas |
| `arstadium00006.pac` | 8.0 MB | 59 | 43 | 0 | 1 | 1 arenas |
| `arstadium00011.pac` | 3.4 MB | 89 | 73 | 0 | 1 | 7 arenas |
| `arstadium00013.pac` | 7.8 MB | 69 | 47 | 0 | 1 | unused by arenaInfo |
| `arstadium00016.pac` | 5.0 MB | 83 | 62 | 0 | 1 | unused by arenaInfo |
| `arstadium00018.pac` | 6.1 MB | 86 | 64 | 0 | 1 | unused by arenaInfo |
| `arstadium00019.pac` | 8.1 MB | 85 | 60 | 0 | 1 | unused by arenaInfo |
| `arstadium00021.pac` | 7.7 MB | 69 | 51 | 0 | 1 | 3 arenas |
| `arstadium00022.pac` | 6.5 MB | 76 | 57 | 0 | 1 | 89 arenas |
| `arstadium00029.pac` | 7.8 MB | 75 | 57 | 0 | 1 | 8 arenas |
| `arstadium00031.pac` | 14.6 MB | 74 | 57 | 0 | 1 | 4 arenas |
| `arstadium00037.pac` | 7.2 MB | 87 | 62 | 0 | 1 | 1 arenas |
| `arstadium00040.pac` | 11.6 MB | 72 | 58 | 0 | 1 | 1 arenas |

## Entrance (67 PACs)

| PAC | Packed | Files | YOBJ | DDS | TL | Notes |
|---|---|---|---|---|---|---|
| `arentrance00018.pac` | 9.3 MB | 126 | 46 | 62 | 0 | EB29; NXT TakeOver: Arrival (NXT textures) [texture] |
| `arentrance00056.pac` | 8.1 MB | 87 | 24 | 46 | 0 | EB29; King of the Ring 97 [sheet*] |
| `arentrance00057.pac` | 9.6 MB | 52 | 36 | 0 | 1 | EB29; WrestleMania 12 (wm12_logo) [texture] |
| `arentrance00058.pac` | 4.1 MB | 30 | 2 | 15 | 0 | EB29; ECW November to Remember [sheet*] |
| `arentrance00059.pac` | 18.4 MB | 45 | 28 | 0 | 1 | EB29; Clash of Champions [sheet*] |
| `arentrance00060.pac` | 5.5 MB | 107 | 31 | 60 | 0 | EB29; Tuesday in Texas [sheet*] |
| `arentrance00061.pac` | 18.3 MB | 102 | 41 | 45 | 0 | EB29; Survivor Series 00 [sheet*] |
| `arentrance00062.pac` | 19.3 MB | 52 | 35 | 0 | 1 | EB29; WCW (wcw_logo) [texture] |
| `arentrance00063.pac` | 5.5 MB | 107 | 31 | 60 | 0 | EB29; WCW Supershow [sheet*] |
| `arentrance00064.pac` | 6.2 MB | 80 | 22 | 44 | 0 | EB29; SummerSlam 91 [sheet*] |
| `arentrance00065.pac` | 27.5 MB | 59 | 42 | 0 | 1 | EB29; Halloween Havoc (halloween.dds) [texture] |
| `arentrance00104.pac` | 18.2 MB | 92 | 78 | 0 | 1 | EB29; WrestleMania 29 (WM29_SOL) [texture] |
| `arentrance00105.pac` | 10.8 MB | 75 | 58 | 0 | 1 | EB29; WrestleMania 31 (WM31_logo) [texture] |
| `arentrance00106.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00107.pac` | 14.8 MB | 52 | 36 | 0 | 1 | EB29; unknown |
| `arentrance00108.pac` | 19.2 MB | 72 | 55 | 0 | 1 | EB29; unknown |
| `arentrance00110.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00111.pac` | 2.4 MB | 31 | 14 | 0 | 1 | unknown |
| `arentrance00112.pac` | 2.1 MB | 31 | 14 | 0 | 1 | Backlash 2003 (backlash03) [texture] |
| `arentrance00115.pac` | 20.5 MB | 73 | 55 | 0 | 1 | EB29; WrestleMania 32 (WM32_A/B) [texture] |
| `arentrance00116.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00117.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00118.pac` | 3.9 MB | 29 | 12 | 0 | 1 | unknown |
| `arentrance00119.pac` | 17.3 MB | 64 | 44 | 0 | 1 | EB29; unknown |
| `arentrance00120.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00121.pac` | 20.6 MB | 39 | 23 | 0 | 1 | EB29; unknown |
| `arentrance00122.pac` | 6.5 MB | 89 | 29 | 43 | 0 | EB29; unknown |
| `arentrance00123.pac` | 9.0 MB | 103 | 27 | 61 | 0 | EB29; WrestleMania 13 (WM13_logo) [texture] |
| `arentrance00124.pac` | 10.4 MB | 44 | 28 | 0 | 1 | EB29; unknown |
| `arentrance00125.pac` | 7.1 MB | 76 | 23 | 38 | 0 | EB29; unknown |
| `arentrance00126.pac` | 9.7 MB | 94 | 24 | 55 | 0 | EB29; WrestleMania 14 (WM14_logo) [texture] |
| `arentrance00127.pac` | 18.8 MB | 45 | 28 | 0 | 1 | EB29; unknown |
| `arentrance00128.pac` | 31.7 MB | 58 | 42 | 0 | 1 | EB29; unknown |
| `arentrance00129.pac` | 10.7 MB | 42 | 26 | 0 | 1 | EB29; unknown |
| `arentrance00130.pac` | 23.7 MB | 46 | 30 | 0 | 1 | EB29; unknown |
| `arentrance00131.pac` | 19.2 MB | 110 | 38 | 56 | 0 | EB29; unknown |
| `arentrance00132.pac` | 10.9 MB | 84 | 26 | 43 | 0 | EB29; WrestleMania 15 (WM15_Logo) [texture] |
| `arentrance00133.pac` | 13.1 MB | 57 | 40 | 0 | 1 | EB29; unknown |
| `arentrance00134.pac` | 17.9 MB | 98 | 29 | 54 | 0 | EB29; unknown |
| `arentrance00135.pac` | 15.5 MB | 61 | 43 | 0 | 1 | EB29; Undertaker / WM29 (screen_Taker, wm29_logo1) [texture] |
| `arentrance00136.pac` | 15.0 MB | 99 | 30 | 54 | 0 | EB29; unknown |
| `arentrance00137.pac` | 13.7 MB | 66 | 49 | 0 | 1 | EB29; unknown |
| `arentrance00138.pac` | 13.9 MB | 108 | 37 | 54 | 0 | EB29; unknown |
| `arentrance00139.pac` | 26.3 MB | 91 | 70 | 0 | 4 | EB29; Armageddon 1999 (armage99_logo) [texture] |
| `arentrance00140.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00141.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00142.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00143.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00144.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00145.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00146.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00147.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00148.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00149.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00150.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00151.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00152.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00153.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00154.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00155.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00156.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00157.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00158.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00159.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00160.pac` | 10.1 MB | 63 | 46 | 0 | 1 | EB29; unknown |
| `arentrance00161.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |
| `arentrance00162.pac` | 0.1 MB | 22 | 6 | 0 | 0 | unknown |

## Floor (29 PACs)

| PAC | Packed | Files | YOBJ | DDS | TL | Notes |
|---|---|---|---|---|---|---|
| `arfloor00059.pac` | 16.7 MB | 64 | 47 | 0 | 1 | EB29 |
| `arfloor00060.pac` | 13.8 MB | 67 | 51 | 0 | 1 | EB29 |
| `arfloor00061.pac` | 12.3 MB | 62 | 45 | 0 | 1 | EB29 |
| `arfloor00062.pac` | 12.1 MB | 70 | 53 | 0 | 1 | EB29 |
| `arfloor00063.pac` | 13.3 MB | 71 | 52 | 0 | 1 | EB29 |
| `arfloor00064.pac` | 14.9 MB | 67 | 49 | 0 | 1 | EB29 |
| `arfloor00065.pac` | 15.8 MB | 65 | 46 | 0 | 1 | EB29 |
| `arfloor00066.pac` | 15.6 MB | 61 | 44 | 0 | 1 | EB29 |
| `arfloor00067.pac` | 13.1 MB | 66 | 49 | 0 | 1 | EB29 |
| `arfloor00068.pac` | 17.2 MB | 72 | 55 | 0 | 1 | EB29 |
| `arfloor00069.pac` | 14.7 MB | 67 | 50 | 0 | 1 | EB29 |
| `arfloor00070.pac` | 16.8 MB | 77 | 60 | 0 | 1 | EB29 |
| `arfloor00071.pac` | 15.3 MB | 67 | 51 | 0 | 1 | EB29 |
| `arfloor00072.pac` | 15.9 MB | 67 | 50 | 0 | 1 | EB29 |
| `arfloor00073.pac` | 14.2 MB | 69 | 51 | 0 | 1 | EB29 |
| `arfloor00074.pac` | 18.4 MB | 74 | 56 | 0 | 1 | EB29 |
| `arfloor00075.pac` | 16.5 MB | 79 | 60 | 0 | 1 | EB29 |
| `arfloor00076.pac` | 13.9 MB | 82 | 65 | 0 | 1 | EB29 |
| `arfloor00077.pac` | 15.9 MB | 68 | 51 | 0 | 1 | EB29 |
| `arfloor00078.pac` | 14.9 MB | 73 | 55 | 0 | 1 | EB29 |
| `arfloor00079.pac` | 10.8 MB | 61 | 44 | 0 | 1 | EB29 |
| `arfloor00080.pac` | 14.7 MB | 70 | 53 | 0 | 1 | EB29 |
| `arfloor00081.pac` | 14.4 MB | 68 | 51 | 0 | 1 | EB29 |
| `arfloor00082.pac` | 17.2 MB | 80 | 62 | 0 | 1 | EB29 |
| `arfloor00083.pac` | 14.1 MB | 82 | 64 | 0 | 1 | EB29 |
| `arfloor00084.pac` | 17.4 MB | 77 | 59 | 0 | 1 | EB29 |
| `arfloor00085.pac` | 15.0 MB | 64 | 48 | 0 | 1 | EB29 |
| `arfloor00086.pac` | 4.5 MB | 71 | 27 | 27 | 0 | EB29 |
| `arfloor00087.pac` | 4.5 MB | 73 | 26 | 32 | 0 | EB29 |

## Apron (50 PACs)

| PAC | Packed | Files | YOBJ | DDS | TL | Notes |
|---|---|---|---|---|---|---|
| `arapron00004.pac` | 2.8 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00012.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00017.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00018.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00019.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00020.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00022.pac` | 2.8 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00024.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00025.pac` | 3.4 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00029.pac` | 3.0 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00030.pac` | 2.5 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00031.pac` | 2.8 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00033.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00034.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00037.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00038.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00039.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00040.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00041.pac` | 2.5 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00046.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00047.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00048.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00049.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00050.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00051.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00052.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00054.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00055.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00056.pac` | 2.5 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00057.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00060.pac` | 2.7 MB | 4 | 2 | 0 | 1 | has geometry |
| `arapron00061.pac` | 2.5 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00062.pac` | 2.7 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00063.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00105.pac` | 2.8 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00106.pac` | 2.7 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00107.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00108.pac` | 3.0 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00109.pac` | 2.7 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00110.pac` | 2.8 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00111.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00112.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00113.pac` | 2.8 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00114.pac` | 2.8 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00115.pac` | 2.7 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00116.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00117.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00118.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00119.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |
| `arapron00120.pac` | 2.6 MB | 2 | 0 | 0 | 1 | texture-only |

## Ceiling light (3 PACs)

| PAC | Packed | Files | YOBJ | DDS | TL | Notes |
|---|---|---|---|---|---|---|
| `arceilinglight00006.pac` | 10.8 MB | 71 | 29 | 36 | 0 |  |
| `arceilinglight00007.pac` | 5.4 MB | 38 | 32 | 0 | 1 |  |
| `arceilinglight00009.pac` | 3.6 MB | 74 | 16 | 52 | 0 |  |

## LED apron (1 PAC)

| PAC | Packed | Files | YOBJ | DDS | TL | Notes |
|---|---|---|---|---|---|---|
| `arledapron05.pac` | 0.1 MB | 12 | 3 | 7 | 0 |  |

## Coverage gaps (arenaInfo wants a part the pack does not have)

- **Stadiums missing (20 IDs):** 0, 3, 9, 12, 14, 17, 20, 23, 25, 26, 27, 30, 32, 38, 39, 41, 42, 44, 45, 46.
  Stadium PACs 13/16/18/19 exist but are referenced by NO arenaInfo entry.
- **Aprons missing (55 IDs):** 0-3, 5, 6, 8, 10, 13, 15, 16, 27, 32, 35, 36, 53, 58, 59, 64, 66-73,
  74-75, 78-79, 81-104. This includes the three marquee aprons: **74 (SmackDown), 85 (Raw), 90 (WM34)**.
  Every apron PAC in the pack IS referenced by some arena.
- **Floors missing (3 IDs):** 0, 16, 57. Floor coverage is otherwise complete (59-87 all present).
- **Ceiling lighting missing (14 IDs):** 0-3, 5, 8, 10, 12-15, 19-21 (incl. 21 = WM34). Ceiling 9 exists but is unreferenced.
- **Titantron / Minitron / Wall / Header:** -1 in every arenaInfo entry - those parts live in the
  entrance PACs, not as separate part PACs.

## The smaller arena pack (superset caveat - RESOLVED)

The steam-alt lane deleted a smaller 2K19 arena pack on an unproven superset assumption. Proven
2026-11-19 by parsing the deleted pack's zip central directory via HTTP range request (883 files,
843 PACs): **every real game file in the small pack is also in the Essential Pack** - the arena PAC
sets are identical (163 = 163). The only files unique to the small pack are 486 modder-organized
unpacked menu graphics under `mods/WWE 2K19 Unpacked Arena Graphics/` (locator/nameplate/replay PACs),
not game-install files; they are re-downloadable from archive.org if wanted. Their filenames were
harvested for the arena name mapping above. No arena PAC was lost by the deletion.

## Known issues

- **EB29 zlib errors (66 PACs):** one part per affected PAC fails to decompress (`zlib decompress
  failed: Error -5 ... incomplete or truncated stream`, part id EB29). Systematic unpacker edge - the
  part's zlib stream appears truncated in the source PAC. Non-blocking: the other parts unpack fine,
  and all 8 converted GLBs validate. Worth one follow-up probe (is EB29 a real part or padding?).
- **Aprons are mostly texture-only:** 36 of 50 apron PACs contain no geometry (a C351 flag file + a
  TextureLibrary with apron_01/02 + normal/pattern maps). Only 14 aprons have YOBJ geometry.
- **Textures are not in the GLBs yet:** DDS/TextureLibrary textures are indexed but not embedded;
  the GLBs are untextured geometry. Texture embedding (DDS -> PNG/KTX2 -> glTF) is follow-up work.
- **Face-format fix:** arena YOBJs use a multi-segment tri-strip header chain the original
  `yobj.py` did not decode (it dropped up to 44% of faces and produced out-of-range indices).
  The fix is in `yobj_fixed.py` in the A1 lane dir; it belongs in western-heart `tools/wwe/` next.

## What remains

1. Convert the remaining 155 PACs (batch job on the VM; ~600 MB of GLBs - consider splitting the
   PR or using Git LFS / releases for the bulk).
2. Embed textures (DDS -> PNG/KTX2) into the GLBs.
3. Wire more arenas from the cross-reference (next best: arena 106 - Stadium 22 + Apron 33 + Floor 62,
   all three PACs present; arena 161/162 - Stadiums 6/5 + Floors 86/87).
4. Push the `yobj.py` face fix + `merge_yobj_glb.py` + `index_arenas.py` to western-heart `tools/wwe/`.
5. Probe the EB29 unpacker edge (66 PACs, one part each).
6. Source the missing marquee aprons (74/85/90) + stadiums from the full game install or another pack.
