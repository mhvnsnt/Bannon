# EXTRACTION + WIRING PLAN — boss order 2026-12-14
Every packed set 100% unpacked/extracted/decoded and wired somewhere. No study-only.
Sources: WIRING_MAP.md, 2K28_INVENTORY.md, workflows/README.md, REPO_UNPACKED_AUDIT.md

## Boss system mapping (explicit)
- Overgrowth -> modes, physics, God Within, combat, physics into WWE 2K systems
- MDickie Wrestling Empire -> exploration + physics (+roster/career)
- HFF -> grip/climb/soft-body; TRAUMA -> moves/entrances/models/arenas; Gang Beasts -> multi-man/Rumble; Toribash -> submission torque; Fire Pro -> AI/creation/promoter; Red Faction -> destruction; Def Jam/AKI/No Mercy -> moves/combat

## Priority order
P0 Census first (workflows/census.yml): true size/counts, settles 101 vs 150-160GB, uncapped clip counts.
P1 Moves: 2K28 zip list+extract (smoke test set=2k28-moves), 2K19 moves pack, clips-animit-retargeted registration (1000+, 0 refs).
P2 Entrances: 1100 .pac decode (BLOCKER: no decoder vendored; CakeTools/rePac/PacEditor unverified candidates), .bk2/.wem transcode attached same record.
P3 Models: retargeted-2k26rig 5 models/194 GLB parts reassemble (cat+SHA), 2K26 exe parts inventory/data tables.
P4 Alt games: Overgrowth (runner disk blocker ~16GB > 14GB standard; larger/self-hosted or streaming list), HFF, Trauma (AssetStudio-class tool needed), Wrestling Empire exploration/physics.
Publish: artifacts or chunked sibling Bannon-retail-archive (repo+token don't exist yet); never bulk back into Bannon.

## Ready to upload (browser lane)
workflows/census.yml, extract-retail.yml, pac-decode.yml -> .github/workflows/ mhvnsnt/Bannon (public, Actions free)
Run order: census -> extract 2k28 list smoke -> extract rest -> pac inventory (fails loud until decoder supplied)
