# Handoff: owner-requested source integration

This is a handoff for an owner-assigned agent or person.

The owner (mhvnsnt) has repeatedly asked for the items below. He says he has permission from the people involved, and he says they need to be done. BannonBot is not doing them itself, so they need an owner-assigned agent or person.

## Items

- **Wire WWE 2K26 / 2K source and systems into Bannon.** This includes gameplay, controls and timing, character creation and body templates (some are already in [mhvnsnt/western-heart](https://github.com/mhvnsnt/western-heart)), camera logic and angles, entrances, lighting and environment, and other new 2K26 features.
- **Wire in the newer Wrestling Empire / MDickie world and files.**
- **Pull in files from Neckbreaker: Visceral Pro Wrestling and Ultra Violence Pro Wrestling if obtained.**

## Current state for whoever picks this up

- The target engine is UE5 + Lyra, mobile-first (owner decision, Nov 19, 2026).
- The Three.js web build `BANNON_v150.html` is legacy.
- Open PRs: [#95](https://github.com/mhvnsnt/Bannon/pull/95) (zone height fix) and [#96](https://github.com/mhvnsnt/Bannon/pull/96) (entrance sequence). Neither is merged.
- The struggle/botch lifts PR is in progress.
- The Unreal migration plan is in progress.

### Local copies of related files on the shared box

As of 2026-11-19 (America/New_York):

- `/workspace/wwe2k19` — present on the box.
- `/workspace/wt-sweep2` (teardown dirs `wwe-2k`, `wwe2k19`, `wwe2k20`, `wwe2k22`, `wwe-wrestlemania-xix`, `wwf-no-mercy`) — not present on the box at this writing. These were the last known paths; confirm before assuming the trees are gone.
- `/workspace/gre-fp` — present. The firepro and wrestling-empire teardowns are at `/workspace/gre-fp/teardown/firepro` and `/workspace/gre-fp/teardown/wrestling-empire`.

## Pantera and Yukihyō movesets and animations

Added 2026-11-19 (America/New_York) alongside the character import (`assets/characters/CHARACTER_IMPORT_LOG.md`).

The owner wants Pantera's King moves and animations working in Bannon alongside the 2K-style fighting. Pantera's moveset is based on Tekken's King, and Yukihyō shares that base. The character import brought over the models, skeletons, the owner's position mapping (`assets/characters/pantera/moveset/pantera-moveset.json`) and move-name lists (`assets/characters/{pantera,yukihyo}/moveset/MOVE_NAMES.json`). The data and animation files below come from Tekken. They are still in [mhvnsnt/western-heart](https://github.com/mhvnsnt/western-heart) (paths as of commit `967495e630729e4713a6a306eafb41d6a4466d91`) and were not copied into Bannon, so they are listed here for whoever does this integration.

### Move data
- `game/assets/movesets/pantera.json`, `game/assets/movesets/yukihyo.json`: full move lists with inputs and frame data, generated from the T3 bank plus T7 motbin / TekkenBot data. Bannon has only the names, in `MOVE_NAMES.json`.
- `game/assets/king_moves.json`
- `data/t7-frame-data/t7-king-lp-rp-lk-rk.json`
- `game/assets/anim/dw/moves.pantera.pack.json`
- `game/assets/anim/t7/clip-maps/pantera-clip-map.json`, `game/assets/anim/t8/clip-maps/pantera-clip-map.json`

### Animations
- `game/assets/anim/t3/king/`, `t3/armor_king/`, `t3/armorking/`, `t3/king_on_pantera_leoman/`, `t3/t7_king/`: decoded T3/T7 King and Armor King clips, including a set already retargeted onto the Pantera Leo man rig.
- `game/assets/anim/t7/king/`: graph clips and `moves.pack`.
- `game/assets/anim/made/pantera/`: MADE adaptations of the T3 King clips.
- 42 T3 King clips embedded in `roster/pantera/attires/leomon/model-rigged.glb`. The Bannon copy, `assets/characters/pantera/pantera_attire02.glb`, has the same mesh and 22-joint skeleton with those clips removed.
- Release asset `leoman-restore-20261020/pantera_leoman_t3real.glb`: the Leo man model with T3 King animations.
- `anim_ref` targets in `pantera-moveset.json` point at clip paths under western-heart `teardown/` (No Mercy clips), which were not copied.

### Audio
- King voice/sfx `.ogg` files used by the Pantera move set in western-heart `game/assets/`.

### Integration notes
- Pantera's in-repo rigs are the 22-joint WH-Canonical-22 skeleton (`pantera_attire02.glb`) and the 53-joint Mixamo-style skeleton with Tail1–4 (`pantera_attire03.glb`). Yukihyō's three attires share a 73-joint Mixamo-style skeleton. The `t3/king_on_pantera_leoman` set is already on the 22-joint rig.
- The owner's own Pantera originals to keep alongside the King set: Battle Itself, Honest Hold, Tail-Tip Lunge, Pantera Claw Driver and Pantera's Hunt. Yukihyō's are Storm Shadow's Lesson and Whiteout.

## WWE 2K arena creator source and arena assets

Added 2026-11-19 (America/New_York).

The owner requested integration of the WWE 2K arena creator's source and files and its arena assets, so Bannon's custom arenas can be rebuilt with them. This needs an owner-assigned agent or person.

The Unreal side is ready to accept them:
- Each arena is a `UBannonArenaDefinition` (`unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`), split into the same categories as the 2K creator: venue, stage, titantron, mini-trons, ramp, ring (posts, ropes, turnbuckles, mat, aprons, LED apron, steps), ringside (barricades, floor mat, announce tables, layout), lighting, crowd, ribbons/signage and props.
- Every surface is an `FBannonArenaPart` with soft mesh, material and texture slots, so supplied meshes, materials and images drop in without code changes.
- All of Bannon's custom arenas are preserved as definitions in `unreal/Content/Data/Arenas/*.json`. Details are in `docs/arenas/ARENA_CREATOR_DESIGN.md` and `docs/arenas/ARENA_CATALOG.md`.
