# Wrestling Game

The standalone wrestling game — separated from [Western Heart](https://github.com/mhvnsnt/western-heart) per owner directive 2026-10-13.

## Why separate?

Wrestling GAMES contribute mechanics to Western Heart (moveset slots, CAW parts, AKI grappling, arena traversal). But wrestler CHARACTER MODELS are realistic while Western Heart fighters are stylized — they don't belong in the same roster visually.

So: mechanics stay federated, models live here.

## Roster sources

| Source | Models | Status |
|--------|--------|--------|
| WWF No Mercy (N64) | ~2,700 | In `mhvnsnt/wwe-wrestler-models` — migrating here |
| WWE WrestleMania XIX (GC) | 126 | In `mhvnsnt/wwe-wrestler-models` — migrating here |
| Def Jam: Fight for NY (PS2) | TBD | Pull in progress |
| Community models (DeviantArt etc.) | TBD | Ongoing |

## Relationship to Western Heart

- Western Heart's `CHIMERA-ARCHITECTURE.md` documents the separation
- Wrestling mechanics (moveset system, CAW, grappling) are shared
- A wrestler model may enter Western Heart ONLY with a deep reskin to match WH art style
- Default: wrestlers live here, not in Western Heart

## Structure

```
wrestling-game/
├── README.md
├── wrestlers/          # Character models by source game
│   ├── no-mercy/       # WWF No Mercy models
│   ├── wmxix/          # WrestleMania XIX models
│   └── def-jam-ffny/   # Def Jam: Fight for NY models
├── animations/         # Wrestling animation data
├── arenas/             # Wrestling arenas/rings
└── docs/               # Design docs
```
