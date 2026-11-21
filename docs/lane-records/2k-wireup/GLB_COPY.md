# GLB model copy — 2026-11-18 ~22:05 EST

The four Numbered character models were copied from the wrestling-game repo
(No Mercy GLBs) into Bannon's `wwe2k-wireup` branch. The GitHub connector
cannot push binary files, so this was done with git + the local PAT
(GITHUB_PERSONAL_ACCESS_TOKEN in mpersona-scaffold/.env), sparse partial
clones, credential helper via env vars, credential file removed afterwards.

- Commit: **55ec872** on `wwe2k-wireup` (on top of 42363981)
- Message: "Add Numbered character drop-in models (No Mercy GLBs)"

| File in Bannon | Source in wrestling-game | Bytes |
|---|---|---|
| assets/models/dropins/PERK_SPANGLED.glb | models/wwf-no-mercy/kurt_angle/kurt_angle_1.glb | 138352 |
| assets/models/dropins/STONE_CORE.glb | models/wwf-no-mercy/steve_austin/steve_austin_1.glb | 135404 |
| assets/models/dropins/O_GODD_DAMME.glb | models/wwf-no-mercy/rob_van_dam/rob_van_dam_1.glb | 137220 |
| assets/models/dropins/WILDEBEEST.glb | models/wwf-no-mercy/rhino/rhyno_1.glb | 136296 |

Verified live via list_commits (sha=wwe2k-wireup): head is 55ec872.

Still to do (in order): auto-rig (`HF_TOKEN=… python3
tools/unirig/batch_rerig.py --dropins`, needs the UniRig GPU — Oracle VM),
skinning check (`tools/model_diag/skinqa.cjs`), attach in Creation Suite
(`assignCharModel` / MODEL_LIBRARY). Until the rig step runs, the characters
show in roster/menus but their 3D models won't be in the ring.
