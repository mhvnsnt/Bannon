# Where the real assets live — 2026-12-02 (Worker D)

Every path below was checked on disk on 2026-12-02 before it was written
here. If a path says "verified", the files were listed. If it says "not
confirmed from here", it was checked and the check failed — that is the
honest answer, not a guess. The ceiling-light miss is the lesson: never
repeat a path nobody checked.

## Real 2K26 prop `.mcd` files — verified

`~/workspace/bannon-list3-work/mcd-stage/` — **36 `.mcd` files total**,
counted 2026-12-02. These are the real extracted 2K26 prop models, not
hand-made copies. The named ones:

| What it is | Path under `mcd-stage/` |
|---|---|
| Announce table — `0005_table.mcd` | `GOLDEN MODDERS PACK/MODDED WEAPONS (@WILDJUMBO2K)/1 - CHOOSE 1 TABLE REPLACEMENT/Chair bundle with legos/0005_table/` and the `without legos` twin, plus `JUMBO'S DEATHMATCH STARTER PACK vol.1/1 - LIGHT TUBE TABLE/0005_table/` — **7 copies** in mcd-stage (8 across the whole workspace). The old "x29" count was wrong. |
| Safety cone — `0046_Safety_Cone.mcd` | `GOLDEN MODDERS PACK/MODDED WEAPONS (@WILDJUMBO2K)/2 - BARBED WIRE TRAMPOLINE (safety cone)/0046_Safety_Cone/` |
| Guitar — `6333_Elias_Samson_Guitar.mcd` | `GOLDEN MODDERS PACK/.../3 - CHAIR WITH LIGHTTUBES (guitar)/6333_Elias_Samson_Guitar/` and `JUMBO'S DEATHMATCH STARTER PACK vol.1/4 - LIGHT TUBE CRUTCH (guitar)/6333_Elias_Samson_Guitar/` |
| Casket — `9299_Casket.mcd` | `GOLDEN MODDERS PACK/.../4 - BARBED WIRE CASKET (casket match replacement)/9299_Casket/` |
| Breakable door — `4412_Large_Door_Breakable.mcd` | `GOLDEN MODDERS PACK/.../5 - BOARD WITH TUBES AND WIRES (door)/4412_Large_Door_Breakable/`, plus copies in the Deathmatch Starter Pack, Running With Scissors, and Halloween Pumpkin packs |
| Kendo stick — `4112_Kendo_Stick.mcd` | `ICEPICK RULZ! WEAPONS PACK (WildJumbo2K)/1.1 - BAMBOO SWORD variation 1, lighter colors)/4112_Kendo_Stick/` and `1.2` (darker colors) |
| Crowbar — `4128_Juggling_Pin.mcd` | `ICEPICK RULZ! WEAPONS PACK (WildJumbo2K)/3 - CROWBAR/4128_Juggling_Pin/` |
| Royal Rumble chair — `4328_Royal_Rumble_Chair.mcd` | `JUMBO'S DEATHMATCH STARTER PACK vol.1/3 - JAPANESE STYLE CHAIR (royal rumble chair)/black|blue|brown/4328_Royal_Rumble_Chair/` |

Also in mcd-stage, verified: Enzo Amore + Big Cass ports
(`EnzoAndCassPorts/`), Elias port (`EliasPorts/`), Finn Balor 2019 entrance
port (`FinnBalorEntrancePort/`), thumbtacks (`BakeMe/Props/9426_Thumbtack/`,
`9431_Thumbtacks_Pouch/`), clown shoe / clown horn props.

## Real 2K26 ceiling light — verified

`arceilinglight00007.glb` is the real 2K26 ceiling light, converted and
textured. Verified copies on disk:

- `~/workspace/bannon-actual-arenas/glb/arceilinglight00007.glb` — 9,874,120 B
- `~/workspace/bannon-stages-textured/glb-arena-textured/arceilinglight00007.glb` — the textured copy
- `~/workspace/bannon-rings-6-8/viewer/glb/arceilinglight00007_textured.glb` — symlink to the textured copy above
- Renders to look at: `~/workspace/bannon-stages-textured/renders-2k19/arceilinglight00007_wide.png` and `..._close.png`

NOT confirmed: the brief placed this light in
`bannon/brands/ring-kit/gap5/faction-environments` viewers. That path does
not exist on this machine and the GitHub tree lookup for it returned a 500,
so do not cite that viewer path until somebody checks it on the machine
that actually holds it.

## Extracted arena packs — verified

`~/workspace/bannon-mods/extracted/` — all 9 directories listed 2026-12-02:

- `arenas-free-pack-1-rev`
- `eras-2k26-b4g`
- `hell-in-a-cell-2009`
- `light-tube-deathmatch-propset`
- `the-colosseum-xeno`
- `tlc-2009-ses`
- `wrestlemania-20`
- `wrestlemania-30`
- `wrestlemania-42-heisenfick`

## Poly Haven — free, fetchable, no account

https://polyhaven.com — CC0 (free to use, no credit needed), no account,
free API with no key. The counts to work from: 990+ HDRIs, 850+ textures,
520+ models. When a gap needs a sky, a floor, or a background prop and the
real 2K26 file is not in hand, this is the first place to fetch from —
real files, not hand-made stand-ins.

## 2K26 `.cak` packs — NOT confirmed from here

The `.cak` packs were reported to live on the game VM at:

- `/data/2k/downloads/2k26/WWE 2K26/`
- `/data/2k/extracted/2k26/`

Checked 2026-12-02: `/data` does not exist on this workspace VM at all.
Those paths can only be verified on the game VM itself. Do not cite them
as in-hand until somebody runs `ls` there.

## Rule for this file

Every new entry here needs the same treatment: run `ls` / `find` first,
write the path only if the files are actually there, and write the byte
count or file count you saw. A path nobody checked does not go in this
file.
