## 2026-11-22 — All-animations wiring, first decode batch (mod moves)
- Branch `muse/all-animations-mod-moves` -> `muse/web-upgrade`. PR (open): mod-move
  registry (35 moves / 137 clips, Dexter + Golden Modders) + first decode batch
  (24 clips: Coup De Grace 2 #54889 x5, Rope Walk Coup De Grace #40944 x6,
  Standing Shooting Star Kamigoye #55256 x9, Stinger Splash - Butterfly Suplex
  #55257 x4). All UNDECODED at open — decode via vendored AnimIT K26 on VM.
- Source answer (owner question): ALL FOUR named moves are MODS, not stock
  2K26 game files. They are 2K26-format `.clip`/`.move` files made by community
  modders (Dexter "Debut Pack - South and Dex"; Golden Modders @ARMITAGETHREE),
  reusing/remixing 2K26 animation data. The `.move` files name NO wrestler and
  NO model. Best model for Coup De Grace: Finn Balor 2019 GLB in workspace
  (177 joints, 0 animations, 0 embedded images) — CANNOT be shown doing it
  until a clip is decoded. No Sting / Kota Ibushi / Big E model exists here.
- Live state unchanged: ring kit (PR #351) + chop 4662 (PR #353) only.
