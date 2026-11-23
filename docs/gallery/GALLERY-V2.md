# Version Gallery v2 — real renders where they exist

Built 2026-11-22 for Mars's order (~12:52): show ACTUAL pictures of the
models — renders of the converted models — not the mod authors' listing
screenshots. v1's sheets are untouched in `sheets/`; v2 lives in `sheets-v2/`.

Rebuilt a second time the same evening: the Bannon conversion lane kept
rendering while v2 was being built (36 idle-front renders across the landing
workdir + the tilt-fix dirs, up from the 25 first known), so the second
pass picked up 18 more versions. This document describes the final rebuild.

Re-swept a third time late the same evening (~19:15 EST): the Extreme
Invitational Pack rest batch landed (Brain Damage, Sawyer Wreck, Super
Dragon — all three NEW version rows on sheet 05, which grows to 10
panels), plus the WS7 renders (Mil Muertes, Morrison '21 3 attires,
Johnny Nitro, Johnny Elite retexture) and the retarget re-render that
fixes Tanaka's boot glitch. The gallery is now 74 versions, 43 real.
Counts and tables below describe this re-sweep.

## Counts

- **Versions with a REAL RENDER: 43 / 74**
- **Versions still on the listing preview: 31 / 74**
- Contact sheets: 14 JPGs in `sheets-v2/` (4.3 MB), same 14 sheets / same
  panel order as v1 (sheet 05 grew from 7 to 10 panels in the re-sweep),
  each panel now badged:
  - `● REAL RENDER — converted model` (green) = render of the converted
    2K26 model in the idle pose, from the Bannon conversion lane
  - `○ LISTING PREVIEW — render coming` (amber) = still the PWM listing
    image; no render exists yet
- Each sheet's subtitle carries its own count ("X of N real renders").
- Render sources: 63 PNGs in `renders-src/` (56 MB), copied from
  `~/workspace/bannon-newer-models-landing/*/renders/` and
  `~/workspace/bannon-idle-rig-koc2-celeb/renders/` with Mars's go-ahead
  (plain `cp` of image files only; no git commands, no scripts from those
  workdirs). 61 are used on the sheets; 2 are held (see below). Full-size
  renders stay in `renders-src/` for a closer look.

Per-sheet real counts: 01 Nakamura 2/2, 02 Muta 1/5, 03 Liger/Tiger Mask
2/3, 04 Low Ki 1/4, 05 newer 10/10, 06 2K19-a 5/7, 07 2K19-b 5/7,
08 2K19-c 2/7, 09 2K19-d 3/6, 10 2K19-e 2/6, 11 Suicide 2/6,
12 Mil Muertes 1/2, 13 Morrison-a 5/5, 14 Morrison-b 2/4.

## What changed vs v1

- **Kaval '10 (Low Ki, sheet 04 top-left) is FIXED** — the unreadable
  collage preview is replaced by a clear full-body render of the converted
  model (orange KAVAL attire, "WORLD WARRIOR" vest).
- Multi-attire versions show ALL their attires as a labeled composite:
  Nakamura '15-19 pack (6), Liger 2K25 pack (4), Tenta (Tag + Sumo),
  Norton (Default + Attire 2), C.W. Anderson (Default + Alt 1),
  Kobashi (Orange + Black attire).
- The Extreme Invitational Pack panel is a 5-up composite of the converted
  pack members (Gladiator, Vansack Acid, Mike Awesome, Trent Acid, Sabu),
  each labeled. The pack's remaining three members (Brain Damage, Sawyer
  Wreck, Super Dragon) got their OWN panels in the re-sweep — see below.
- **Re-sweep (~19:15 EST, +7 versions):** Brain Damage, Sawyer Wreck and
  Super Dragon (new rows, sheet 05); Mil Muertes (sheet 12 — its panel
  previously had NO model photo at all); Morrison '21 (3-attire
  composite, sheet 14); Johnny Nitro (sheet 14); Johnny Elite retexture
  (sheet 13 — the gold/black retexture is visibly distinct from the
  default green). Tanaka's panel swapped to the retarget re-render
  (boot glitch fixed — see Flags).
- Renders are auto-cropped to the figure (the source frames are ~45% empty
  background) so the model fills the panel.
- **Second wave (+19 versions):** Baba, Kanemoto, Sasaki, Tanaka, Yone,
  Omori, Sugiura, Ogawa, Shibata, Abdullah, Hashimoto, Nakajima,
  Tiger Mask Classic, Morrison 2K25 / '09 / 2K24 / 2K23, Suicide TNA 2K23,
  Nagata (landed during the final rebuild).

## Flags — read before showing Mars

- **Tanaka's boot glitch is FIXED in the re-sweep** — the panel now uses
  the conjugation-retarget re-render (`tanaka_retarget.png`), boots
  normal, no diagonal streak. What REMAINS: dark triangular marks on the
  pecs, present in both the old and the retarget render (in the source
  files, not a pose artifact). The panel note reads "Boot glitch fixed —
  pec marks remain". The old glitched render is kept in `renders-src/`
  as `tanaka.png` (held, unused).
- **Muta tkn57 2K23's only render is a hooded robe — NOT used.** The WS3
  lane rendered `kiko_tanaka_2k23_02` (attire 2), but that attire is a
  long hooded robe that covers the head entirely, so the figure reads as
  headless/draped — it would look broken as the version's representative
  image. The 2K23 panel stays on the listing preview until the default
  (painted, unrobed) attire render lands.
- **The rig-fixed Nakamura re-render was REJECTED — blue skin.** The
  tilt-fix lane's `raja_ascendant_nakamura_rigged_idle_front.png` shows
  Nakamura with BLUE skin (the HELD blue-Raja variant). It is copied to
  `renders-src/nakamura_rigged.png` but is NOT used on any sheet. The
  NOAH panel keeps the earlier normal-skin render (white robe).
- **Kobashi has two attires now** — the rig-fixed re-render shows the
  BLACK-trunks attire; the earlier render shows the ORANGE-trunks attire.
  Both are the same 2K26 Kobashi conversion, shown side by side.
- **Hashimoto + Nakajima renders come from the tilt-fix lane** (rig-fixed
  re-renders of the 2K19 Dimma conversions). Eye-checked: Hashimoto in
  his classic black pants with red stripes, Nakajima in white trunks and
  white boots — both match the 2K19 Dimma models, not KoC2 models.
- **Abdullah's render is the ALT attire** (the default render hadn't
  landed when v2 was rebuilt); panel labeled "Alt attire".

## How renders were matched to versions

Via the conversion lane's own MANIFEST.json files
(canon key → real name → source mod archive), cross-checked against the
round-1 + round-2 version catalogs. Canon map used:

| Canon key | Real person | Version panel |
|---|---|---|
| HAMMER | Kenta Kobashi | KENTA KOBASHI (2K26), orange + black |
| EBB | Low Ki (Kaval '10) | KAVAL '10 (2K26) |
| SPARTAN_CROSS | The Gladiator | Extreme Invitational Pack |
| ACID_TONGUE | Vansack Acid | Extreme Invitational Pack |
| HANK_HEATER | Mike Awesome | Extreme Invitational Pack |
| TRENT_ACID | Trent Acid | Extreme Invitational Pack |
| SABU | Sabu | Extreme Invitational Pack |
| BIG_TOP_TANNER | Big John Tenta / Earthquake | Earthquake (2 attires, 2K25) |
| MARCO_DANGER | Jushin Thunder Liger | Liger 4-attire pack (2K25) |
| RAJA_ASCENDANT | Shinsuke Nakamura | NOAH (2K23) + '15-19 pack (2K25) |
| SKY_BRIDGE | Hiroshi Tanahashi | Tanahashi (2K24) |
| ORANGE_BULLET | KENTA | Kenta '23 |
| SUMMER_BUTTERFLY | Masahiro Chono | Chono (2K23) |
| NORTH_STERLING | Scott Norton | Norton (2K23) |
| ANACONDA | Hiroyoshi Tenzan | TENZAN (2K19) |
| BUCKSHOT_BAKER | Bull Buchanan | Bull Buchanan RTC (2K19) |
| C_W_ASHFORD | C.W. Anderson | CW ANDERSON backport (2K19) |
| FLANK | Hirooki Goto | GOTO (2K19) |
| KIKO_TANAKA | Great Muta | Muta NOAH (2K23) |
| suicide (ws7) | Suicide | Suicide TNA port (2K22 + 2K23) |
| GIDEON_TALLMAN | Giant Baba | GIANT BABA (2K19) |
| GOLD_ROOT | Koji Kanemoto | KOJI KANEMOTO (2K19) |
| KENJI_BAMBOO | Kensuke Sasaki | KENSUKE SASAKI V2 (2K19) |
| CENTER_FIELD | Masato Tanaka | MASATO TANAKA (2K19) |
| GOLDEN_GRAIN | Mohammed Yone | MOHAMMED YONE (2K19) |
| AXEL_HATCHETT | Takao Omori | TAKAO OMORI (2K19) |
| CEDAR | Takashi Sugiura | TAKASHI SUGIURA V2 (2K19) |
| DEACON_HOLT | Yoshinari Ogawa | YOSHINARI OGAWA (2K19) |
| KINDLE | Katsuyori Shibata | KATSUYORI SHIBATA (2K19) |
| MORT_SWEENEY | Abdullah The Butcher | ABDULLAH (2K19, alt attire) |
| MASATO_IIDA (rigged) | Shinya Hashimoto | SHINYA HASHIMOTO (2K19) |
| SHAOLIN_SHADOW (rigged) | Katsuhiko Nakajima | KATSUHIKO NAKAJIMA V2 (2K19) |
| JACK_HYDE | Tiger Mask | TIGER MASK (CLASSIC) (2K19) |
| EVER_FIELD | Yuji Nagata | YUJI NAGATA (2K19) |
| john_morrison (ws7) | John Morrison | 2K25 Rhaziel port, '09, 2K24, 2K23 |
| BRAIN_DAMAGE | Brain Damage | Extreme Invitational Pack (2K26) |
| SAWYER_WRECK | Sawyer Wreck | Extreme Invitational Pack (2K26) |
| SUPER_DRAGON | Super Dragon | Extreme Invitational Pack (2K26) |
| mil_muertes (ws7) | Mil Muertes | Mil Muertes (2K19 Mod Pack) |
| john_morrison_21 (ws7) | John Morrison | John Morrison '21, 3 attires (2K19) |
| john_morrison_nitro (ws7) | John Morrison | Johnny Nitro, SvR08 port (2K19) |
| john_morrison_elite (ws7) | John Morrison | Johnny Elite AEW Debut retexture (2K22) |

Not used: 10 of the 36 idle-front renders are NOT gallery versions
(John Ford, Kushida, Iron Tusk Hawk, Carmelo Hayes, Chris Bey, Keith Lee,
Tenryu, Wataru Inoue, Trick Williams, Misawa) — they belong to other
Bannon characters, not the 71 hunted versions.

## Per-version status

| Person | Version | Game | Sheet | Status | Render file(s) / note |
|---|---|---|---|---|---|
| Shinsuke Nakamura | Shinsuke Nakamura (NOAH) | WWE 2K23 | 01 | REAL RENDER | raja_ascendant_default_idle_front.png |
| Shinsuke Nakamura | SHINSUKE NAKAMURA '15-19 PACK (6 attires) | WWE 2K25 | 01 | REAL RENDER | raja_ascendant_1519_01..06 idle_front (6-up) |
| Great Muta | The Great Muta (4 attires + 3 base models) | WWE 2K23 | 02 | PREVIEW | ws3 jobs gated-pass; only render so far is the hooded-robe attire 2 (not usable as the version image) |
| Great Muta | The Great Muta (NOAH) | WWE 2K23 | 02 | REAL RENDER | kiko_tanaka_noah_idle_front.png |
| Great Muta | Keiji Muto / The Great Muta (4 attires) | WWE 2K22 | 02 | PREVIEW | ws3 jobs gated-pass, no renders yet |
| Great Muta | The Great Muta - nWo Attire | WWE 2K19 | 02 | PREVIEW | not converted |
| Great Muta | Great Muta's Mask (mask trim CAS part) | WWE 2K25 | 02 | PREVIEW | CAS part only — no character render |
| Jushin Thunder Liger | JUSHIN THUNDER LIGER (4-attire pack) | WWE 2K25 | 03 | REAL RENDER | marco_danger default/blackgold/iridescent/leopard (4-up) |
| Jushin Thunder Liger | Jushin Thunder Liger Bundle (4 attires + WCW title) | WWE 2K24 | 03 | PREVIEW | not converted (2K24 bundle; renders cover the 2K25 pack) |
| Tiger Mask | TIGER MASK (CLASSIC) | WWE 2K19 | 03 | REAL RENDER | jack_hyde.png |
| Low Ki | KAVAL '10 | WWE 2K26 | 04 | REAL RENDER | ebb_front.png |
| Low Ki | LOW-KI | WWE 2K19 | 04 | PREVIEW | not converted (Dimma) |
| Low Ki | Low Ki - Hitman | WWE 2K19 | 04 | PREVIEW | not converted |
| Low Ki | Senshi (TNA Impact) | WWE 2K19 | 04 | PREVIEW | not converted |
| Kenta Kobashi | KENTA KOBASHI | WWE 2K26 | 05 | REAL RENDER | hammer_front.png (orange) + kobashi_rigged.png (black) |
| The Gladiator + Vansack Acid | Extreme Invitational Pack | WWE 2K26 | 05 | REAL RENDER | 5-up: Gladiator, Vansack Acid, Mike Awesome, Trent Acid, Sabu |
| Big John Tenta | Earthquake (2 attires) | WWE 2K25 | 05 | REAL RENDER | big_top_tanner default + sumo (2-up) |
| Hiroshi Tanahashi | Hiroshi Tanahashi | WWE 2K24 | 05 | REAL RENDER | sky_bridge_front.png |
| KENTA | Kenta '23 | WWE 2K23 | 05 | REAL RENDER | orange_bullet_front.png |
| Masahiro Chono | Masahiro Chono | WWE 2K23 | 05 | REAL RENDER | summer_butterfly_front.png |
| Scott Norton | Scott Norton | WWE 2K23 | 05 | REAL RENDER | north_sterling default + attire2 (2-up) |
| Brain Damage | Extreme Invitational Pack | WWE 2K26 | 05 | REAL RENDER | brain_damage_front.png (EIP rest, re-sweep) |
| Sawyer Wreck | Extreme Invitational Pack | WWE 2K26 | 05 | REAL RENDER | sawyer_wreck_front.png (EIP rest, re-sweep) |
| Super Dragon | Extreme Invitational Pack | WWE 2K26 | 05 | REAL RENDER | super_dragon_front.png (EIP rest, re-sweep) |
| Abdullah The Butcher | Abdullah The Butcher | WWE 2K19 | 06 | REAL RENDER | abdullah.png (alt attire) |
| Black Tiger | BLACK TIGER MASK (mask only) | WWE 2K19 | 06 | PREVIEW | mask only — no full-character render |
| Bull Buchanan | Bull Buchanan RTC | WWE 2K19 | 06 | REAL RENDER | buckshot_baker_default_idle_front.png |
| C.W. Anderson | CW ANDERSON 2K24 Backport | WWE 2K19 | 06 | REAL RENDER | c_w_ashford default + alt1 (2-up) |
| Gedo | GEDO | WWE 2K19 | 06 | PREVIEW | NOT in either 2k19 conversion manifest |
| Giant Baba | GIANT BABA | WWE 2K19 | 06 | REAL RENDER | baba.png |
| Hirooki Goto | HIROOKI GOTO | WWE 2K19 | 06 | REAL RENDER | flank_default_idle_front.png |
| Hiroyoshi Tenzan | HIROYOSHI TENZAN | WWE 2K19 | 07 | REAL RENDER | anaconda_default_idle_front.png |
| Jado | JADO | WWE 2K19 | 07 | PREVIEW | 2k19a gated-pass, no render yet |
| Katsuhiko Nakajima | KATSUHIKO NAKAJIMA V2 | WWE 2K19 | 07 | REAL RENDER | nakajima_rigged.png (rig-fixed re-render) |
| Katsuyori Shibata | KATSUYORI SHIBATA (MODERN) | WWE 2K19 | 07 | REAL RENDER | shibata.png |
| KAZ Hayashi | KAZ HAYASHI | WWE 2K19 | 07 | PREVIEW | 2k19a gated-pass, no render yet |
| Kensuke Sasaki | KENSUKE SASAKI V2 (also Power Warrior) | WWE 2K19 | 07 | REAL RENDER | sasaki.png |
| Koji Kanemoto | KOJI KANEMOTO | WWE 2K19 | 07 | REAL RENDER | kanemoto.png |
| Masakatsu Funaki | Funaki | WWE 2K19 | 08 | PREVIEW | 2k19a gated-pass, no render yet |
| Masato Tanaka | MASATO TANAKA | WWE 2K19 | 08 | REAL RENDER | tanaka_retarget.png — boot glitch fixed, pec marks remain |
| Mohammed Yone | MOHAMMED YONE | WWE 2K19 | 08 | REAL RENDER | yone.png |
| Naomichi Marufuji | NAOMICHI MARUFUJI (CLASSIC) | WWE 2K19 | 08 | PREVIEW | 2k19b converted, no renders yet |
| Riki Choshu | RIKI CHOSHU | WWE 2K19 | 08 | PREVIEW | 2k19b converted, no renders yet |
| Ryusuke Taguchi | RYUSUKE TAGUCHI | WWE 2K19 | 08 | PREVIEW | 2k19b converted, no renders yet |
| Satoshi Kojima | SATOSHI KOJIMA | WWE 2K19 | 08 | PREVIEW | 2k19b converted, no renders yet |
| Shinya Hashimoto | SHINYA HASHIMOTO | WWE 2K19 | 09 | REAL RENDER | hashimoto_rigged.png (rig-fixed re-render) |
| Takao Omori | TAKAO OMORI | WWE 2K19 | 09 | REAL RENDER | omori.png |
| Takashi Sugiura | TAKASHI SUGIURA V2 | WWE 2K19 | 09 | REAL RENDER | sugiura.png |
| Takeshi Morishima | TAKESHI MORISHIMA | WWE 2K19 | 09 | PREVIEW | 2k19b converted, no renders yet |
| Takeshi Rikio | TAKESHI RIKIO | WWE 2K19 | 09 | PREVIEW | 2k19b converted, no renders yet |
| Tatsumi Fujinami | TATSUMI FUJINAMI | WWE 2K19 | 09 | PREVIEW | 2k19b converted, no renders yet |
| Toru Yano | TORU YANO | WWE 2K19 | 10 | PREVIEW | 2k19b converted, no renders yet |
| Toshiaki Kawada | TOSHIAKI KAWADA | WWE 2K19 | 10 | PREVIEW | NOT in either 2k19 conversion manifest |
| Yoshihiro Takayama | YOSHIHIRO TAKAYAMA | WWE 2K19 | 10 | PREVIEW | 2k19b converted, no renders yet |
| Yoshinari Ogawa | YOSHINARI OGAWA | WWE 2K19 | 10 | REAL RENDER | ogawa.png |
| Yoshinobu Kanemaru | YOSHINOBU KANEMARU | WWE 2K19 | 10 | PREVIEW | 2k19b converted, no renders yet |
| Yuji Nagata | YUJI NAGATA | WWE 2K19 | 10 | REAL RENDER | nagata.png |
| Suicide | Suicide 2 Attire Pack (Suicide + Suicide X) | WWE 2K19 | 11 | PREVIEW | ws7 conversion now gate 9/9 PASS, but renders not on disk yet (manifest lists them aspirationally) |
| Suicide | Suicide (TNA iMPACT! 2008 port, Character Pack 2) | WWE 2K22 | 11 | REAL RENDER | suicide_tna_2k22_idle_front.png |
| Suicide | Suicide (TNA iMPACT! 2008 port, Character Pack 1) | WWE 2K23 | 11 | REAL RENDER | suicide_tna_2k23.png |
| Suicide | Suicide TNA GFX (entrance graphics only) | WWE 2K19 | 11 | PREVIEW | graphics only — no character model |
| Suicide | Suicide TNA GFX (entrance graphics only) | WWE 2K24 | 11 | PREVIEW | graphics only — no character model |
| Suicide | Suicide GFX (entrance graphics only) | WWE 2K25 | 11 | PREVIEW | graphics only — no character model |
| Mil Muertes | Mil Muertes (from 2K19 Mod Pack) | WWE 2K19 | 12 | REAL RENDER | mil_muertes_default_idle_front.png (re-sweep) |
| Mil Muertes | Mil Muertes GFX (entrance graphics + theme) | WWE 2K19 | 12 | PREVIEW | graphics + theme — no character model |
| John Morrison | JOHN MORRISON (2K22 model port, + moveset + extras) | WWE 2K25 | 13 | REAL RENDER | morrison_2k25.png (Rhaziel port) |
| John Morrison | JOHN MORRISON '09 | WWE 2K25 | 13 | REAL RENDER | morrison_09.png |
| John Morrison | John Morrison (2K22 model port) | WWE 2K24 | 13 | REAL RENDER | morrison_2k24.png |
| John Morrison | John Morrison 2K23 Port | WWE 2K23 | 13 | REAL RENDER | morrison_2k23.png |
| John Morrison | Johnny Elite AEW Debut (attire retexture only) | WWE 2K22 | 13 | REAL RENDER | john_morrison_elite_idle_front.png (re-sweep; retexture visibly confirmed) |
| John Morrison | Johnny Elite Entrance theme (sound file only) | WWE 2K22 | 14 | PREVIEW | sound only — no character model |
| John Morrison | John Morrison '21 | WWE 2K19 | 14 | REAL RENDER | john_morrison_21_01/02/03 idle_front (3-up, re-sweep) |
| John Morrison | Johnny Nitro (SvR08 port) | WWE 2K19 | 14 | REAL RENDER | john_morrison_nitro_idle_front.png (re-sweep) |
| John Morrison | John Morrison GFX (entrance graphics only) | WWE 2K19 | 14 | PREVIEW | graphics only — no character model |

## Gap list — versions still waiting on renders (31)

These come from the Bannon conversion lane as it converts/renders. This
lane does NOT convert mods itself. The lane was actively rendering during
the v2 rebuild (2k19b renders landing every few minutes), so this list
will shrink — a re-sweep + rebuild picks up whatever lands next.

### A. Converted — render run owed (16)

The GLB exists and passed the gate; only the render is missing. A render
pass over these would take the gallery to 59/74 real renders.

- 2k19a (3): Funaki, KAZ, Jado
- 2k19b (10): Marufuji, Choshu, Taguchi, Kojima, Morishima, Rikio,
  Fujinami, Yano, Takayama, Kanemaru
  (2k19b was rendering live during the rebuild — Omori, Sugiura, Ogawa
  and Nagata landed mid-build; the rest are expected the same way)
- ws3 Muta (2 versions, 8 gated-pass jobs): tkn57 2K23 (4 attires),
  tkn57 2K22 "Keiji Muto" (4 attires) — note the 2K23 attire-2 render
  exists but is the hooded robe (see Flags); the default attire render
  is what's owed
- Suicide 2 Attire Pack (ws7): conversion now gate 9/9 PASS for both
  attires, but the renders are not on disk yet

### B. Not converted yet — no conversion job (7)

- Gedo (2K19 Dimma) and Toshiaki Kawada (2K19 Dimma) — **in NEITHER
  2k19 conversion manifest** (verified by grep); the conversion lane has
  not picked them up.
- Liger 2K24 bundle (renders cover the 2K25 pack only)
- Low Ki ×3: Dimma, Hitman, Senshi (the Dimma-attire-on-Senshi-model swap
  Mars ordered is a Bannon-side build job; renders follow conversion)
- Muta nWo attire

### D. Never gets a model render (8)

No character model exists in these entries — the listing preview is the
only image there will ever be:

- Muta mask trim (CAS part), Black Tiger mask (mask only)
- Suicide GFX ×3, Mil Muertes GFX, Morrison GFX (entrance graphics)
- Johnny Elite entrance theme (sound file only)

## Verification

- All 61 used render sources opened + verified before building
  (2 held files verified valid but deliberately unused: nakamura_rigged.png
  = blue-skin reject; tanaka.png = old boot-glitch render, superseded by
  the retarget re-render).
- All 14 v2 sheets opened + verified after building (0 bad).
- Sheets eye-checked: 01 (Nakamura 6-up), 04 (Low Ki — Kaval now clear),
  05 (newer — 10/10 real, 5-up pack composite + 3 new EIP panels),
  08 (Tanaka boot glitch fixed, pec marks remain; Yone real),
  12 (Mil Muertes real render, GFX still preview),
  13 (Morrison 5/5 real, Elite retexture visibly distinct),
  14 (Morrison '21 3-up + Nitro real, theme + GFX still preview).
- Every new render eye-checked individually before use (rigged set +
  15 new renders + Ogawa + Nagata; re-sweep: EIP three + Mil Muertes +
  Tanaka retarget read at full size, Morrison 21/Nitro/Elite verified
  against the WS7 lane's recorded eye-checks + the built sheets).
- Hash check: the re-sweep rebuild changed exactly 5 sheets
  (05, 08, 12, 13, 14); the other 9 are byte-identical to the v2 build.
- v1 sheets untouched in `sheets/` (14 files, mtimes 2026-11-22 16:55–
  16:56 UTC, unchanged by the v2 rebuild).
