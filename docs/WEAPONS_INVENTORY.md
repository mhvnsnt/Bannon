# WEAPONS INVENTORY (boss order 2026-12-14)

## Headline: real WWE 2K weapons EXIST in Bannon repo, never packed
- `assets/models/2k26/weapons/` = 60 GLBs, 28,620,364 bytes (27.3 MB), connector-verified 2026-12-14, each with .gate.json. Game HTML already references all 60 + `assets/data/weapons-2k26.json`.
- NONE are in local pack / Bannon-play yet (no assets/models/2k26/ locally) — that's why builder used KayKit blocky table/barrel/torch. Those cards REMOVED.
- Builder catalog now 34 cards: 16 real 2K weapons + 10 packed 2K arena props + crowd x2 + wrestlers x6. Weapon cards render placeholder until queue below is downloaded+packed (zip route).

## Download queue PRIORITY 1 — wired in builder (16)

- assets/models/2k26/weapons/0005-table.glb 2,422,778
- assets/models/2k26/weapons/0011-ladder.glb 535,339
- assets/models/2k26/weapons/0161-ladder-12ft.glb 291,044
- assets/models/2k26/weapons/0004-dent-able-chair-black.glb 510,499
- assets/models/2k26/weapons/4112-kendo-stick.glb 1,192,776
- assets/models/2k26/weapons/2989-hhh-sledgehammer.glb 58,248
- assets/models/2k26/weapons/0167-trash-can.glb 246,437
- assets/models/2k26/weapons/4326-trash-lid.glb 215,160
- assets/models/2k26/weapons/4322-stop-sign.glb 77,423
- assets/models/2k26/weapons/4118-barbed-wire-bat.glb 652,091
- assets/models/2k26/weapons/4029-baseball-bat.glb 169,330
- assets/models/2k26/weapons/6333-elias-samson-guitar.glb 904,749
- assets/models/2k26/weapons/4113-shovel.glb 141,200
- assets/models/2k26/weapons/4115-crutch.glb 261,303
- assets/models/2k26/weapons/4116-light-tube.glb 90,721
- assets/models/2k26/weapons/0151-2x4.glb 146,263

## Queue PRIORITY 2 — remaining 2K weapons (44)

- assets/models/2k26/weapons/0003-ringbell.glb 160,148
- assets/models/2k26/weapons/0006-announcer-table.glb 500,361
- assets/models/2k26/weapons/0013-cart.glb 455,449
- assets/models/2k26/weapons/0021-bat.glb 153,147
- assets/models/2k26/weapons/0032-silver-stair.glb 371,608
- assets/models/2k26/weapons/0072-knuckle-duster.glb 86,128
- assets/models/2k26/weapons/0088-shinai.glb 180,391
- assets/models/2k26/weapons/0102-sledgehammer.glb 57,996
- assets/models/2k26/weapons/2671-big-bossman-knight-stick.glb 51,450
- assets/models/2k26/weapons/2741-s-cane.glb 46,353
- assets/models/2k26/weapons/2953-honkyt-guitar.glb 771,255
- assets/models/2k26/weapons/4001-tribal-skull-staff.glb 757,011
- assets/models/2k26/weapons/4002-jacko-lantern-staff.glb 463,654
- assets/models/2k26/weapons/4007-crash-dummy-bat.glb 396,513
- assets/models/2k26/weapons/4022-aggro-bat.glb 125,742
- assets/models/2k26/weapons/4033-shock-bat.glb 259,003
- assets/models/2k26/weapons/4038-nightstick.glb 40,412
- assets/models/2k26/weapons/4108-fish-pole-stick.glb 358,651
- assets/models/2k26/weapons/4109-light-stick.glb 286,574
- assets/models/2k26/weapons/4111-battery-stick.glb 715,259
- assets/models/2k26/weapons/4114-hockey-stick.glb 308,020
- assets/models/2k26/weapons/4127-carnival-hammer.glb 1,404,266
- assets/models/2k26/weapons/4210-jackhammer.glb 471,597
- assets/models/2k26/weapons/4213-tribal-hammer.glb 255,423
- assets/models/2k26/weapons/4217-debris-hammer.glb 269,056
- assets/models/2k26/weapons/4219-engine-hammer.glb 770,925
- assets/models/2k26/weapons/4220-boom-box-hammer.glb 196,936
- assets/models/2k26/weapons/4313-motorcycle-chair.glb 612,091
- assets/models/2k26/weapons/4314-cassette-tape.glb 268,411
- assets/models/2k26/weapons/4323-steel-chair-mocap.glb 568,315
- assets/models/2k26/weapons/4328-royal-rumble-chair.glb 515,824
- assets/models/2k26/weapons/4330-cinderblock.glb 418,958
- assets/models/2k26/weapons/4410-stackable-table.glb 2,303,252
- assets/models/2k26/weapons/4412-large-door-breakable.glb 899,473
- assets/models/2k26/weapons/4418-dynamic-table.glb 1,605,810
- assets/models/2k26/weapons/6072-chainsaw.glb 430,129
- assets/models/2k26/weapons/6083-cane.glb 107,203
- assets/models/2k26/weapons/9016-steam-punk-pipe.glb 427,281
- assets/models/2k26/weapons/9149-cyber-calculator.glb 111,823
- assets/models/2k26/weapons/9150-game-box.glb 275,326
- assets/models/2k26/weapons/9326-ladder-orange.glb 1,000,738
- assets/models/2k26/weapons/9426-thumbtack.glb 8,850
- assets/models/2k26/weapons/9431-thumbtacks-pouch.glb 1,165,311
- assets/models/2k26/weapons/arena-chair-interim.glb 72,880

## Already packed locally (2K arena kit, in builder)
- assets/reference/wwe2k26/glb/arena/0006_announcer_table.glb 567,076; 9404 516,932; 9409 506,544; 9422_announcer_table_wm41 724,984; 4400_announcer_table_19 567,088
- arena_chair.glb 500,944; stadium_chair.glb 274,820; 0012_commentators_chair.glb 392,560
- 0003_ringbell.glb 170,760; 9325_ringbell_black_blue.glb 118,624; 9383_chain_link_fence.glb 214,420; 9438_title_belt_pedestal.glb 210,372
- stairs.glb 371,608; 9286_stairs.glb 690,436; barricade_full_a/b ~54k; barricade_modern_led_lod1 1,506,116

## Alt weapon set in repo, not packed (manifest assets__models__props)
- assets/models/props/weapons/table.glb 634,988; steel_chair.glb 610,296; ladder.glb 414,588; barbwire_bat.glb 1,448,912; baseball_bat.glb 315,928; shovel.glb 470,184 (connector-verified dir)
- assets/models/props/wwe2k22_announcer_desk.glb 953,392 (not packed; local props only mma_octagon/wwe_wrestling_ring + desk copy)

## Rejected blocky/low-poly (boss: ugly)
- KayKit arena_props: table_medium 33,832, table_small 29,908, barrel_large 44,292, torch_mounted, stairs_wood — removed from catalog
- MDickie props: chair 47,028, ladder 11,020, table 73,956 — not used
- No Mercy weapon parts (creation/western-heart, ~1.3-8.5KB each, 35 models) — retro, not used

## Missing named weapons: NONE missing
Kendo (4112, 1,192,776), sledgehammer (0102 + HHH 2989), trash can/lid, stop sign, barbed bat, guitar x2, crutch, light tube, 2x4, chainsaw, thumbtacks — all in 2k26/weapons. Connector search_code returned 0 (binary filenames not indexed); dir listing is proof. Modding-community note: JCW Lunacy arena+weapons pack exists at assets/reference/wwe2k26/arenas/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons/ (profile/instructions only in manifest listing).
