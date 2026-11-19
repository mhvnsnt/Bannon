# Hidden 25 — The Wrestlers No Mercy Hid, VPW2 Playable

The No Mercy lane found 25 wrestlers hidden in WWF No Mercy who exist
ONLY as moveset + params data (moveset fids 0x2a6–0x2be) — no models, no
costumes, no names in the game's text. Their real models live in VPW2,
where they are playable. This pull brings them home.

Full manifest: western-heart
`teardown/virtual-pro-wrestling-2/roster/hidden25.json`.

## The 23 mapped (VPW2 slot + fake name where applicable)

| Real name | VPW2 slot | VPW2 name | How mapped |
|---|---|---|---|
| Mitsuharu Misawa | 0 | 三沢光晴 | Direct (real name) |
| Toshiaki Kawada | 2 | 川田利明 | Direct |
| Akira Taue | 3 | 田上 明 | Direct |
| Kenta Kobashi | 4 | 小橋健太 | Direct |
| Jun Akiyama | 5 | 秋山 準 | Direct |
| Vader | 14 | べイダー | Direct |
| Jun Izumida | 18 | 泉田 純 | Direct |
| Bruiser Brody | 21 | キングコング・フレディ | Stable 12 #7 + FAQ; "King Kong Freddy" = King Kong Brody |
| Shinya Hashimoto | 26 | 林 静夫 | Stable 3 #1 + FAQ |
| Kazuo Yamazaki | 29 | 矢島貫太郎 | Stable 3 #7 + FAQ |
| Genichiro Tenryu | 30 | 源流成一郎 | Stable 6 #8 + FAQ |
| Masahiro Chono | 39 | 千倉真樹夫 | Stable 4 #1 + FAQ |
| Hiroyoshi Tenzan | 40 | 寺田久雄 | Stable 4 #3 + FAQ |
| Satoshi Kojima | 42 | 古坂 悟 | Stable 4 #4 + FAQ |
| Kendo Ka Shin | 48 | メンドー・コテ・メン | Stable 5 #3 + FAQ; "Mendo" ~ Kendo (masked) |
| Shinjiro Ohtani | 49 | 大河原忍 | Stable 5 #5 + FAQ |
| CIMA | 54 | パイソンＴＯＫＩＯ | Stable 7 #7 + FAQ (Shima Nobunaga) |
| Hayabusa | 56 | ハヤテ | Stable 6 #1 + FAQ; "Hayate" ~ Hayabusa (masked) |
| Atsushi Onita | 64 | 仁王田剛 | Stable 14 #6 + FAQ |
| Great Sasuke | 66 | 忍者タスケ | Stable 7 #1 + FAQ; "Tasuke" ~ Sasuke (masked) |
| Jinsei Shinzaki | 67 | 薪谷一世 | Stable 7 #2 + FAQ |
| Mil Mascaras | 71 | エル・マスカレード | Stable 12 #2 + FAQ; "Mascaredo" ~ Mascaras (masked) |
| Akira Maeda | 77 | 松長飛鳥 | Stable 13 #2 + FAQ |

Mapping method: VPW2's stable-member bytes are 1-based roster slots
(proven on all 3 AJPW stables against the contemporary 2000 FAQ roster
columns). Only AJPW was licensed in VPW2 — every other wrestler got a
generic fake name, often a pun on the real one. The stable order +
FAQ columns + pun names agree.

## The 2 NOT in VPW2

- **Raven** — not in VPW2's roster (no FAQ or Wikipedia entry).
- **Big Show** — not in VPW2's roster.

Their No Mercy hidden movesets cannot be linked to any VPW2 wrestler by
bytes (params/moveset formats differ between games). Linking them by
decoded move lists needs the bit-packed moveset parser, which does not
exist yet. Do not force a match — record them as unmapped.

## What Bannon gets

For each of the 23: full costume data (all 49 fields), head models
(face/neck/head triples matched by DB label and verified on disk), mask
files for the 4 masked wrestlers, ring-attire parts by body type, and
their moveset/params files. The 1,589 unlabeled body-part models are all
extracted; the per-wrestler torso/limb selection table is game code
VPWStudio doesn't document (recorded gap in the catalogue).
