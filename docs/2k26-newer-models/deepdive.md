# PRIORITY DEEP-DIVE — Era attires on modern models (Mars, 2026-11-22 ~07:14)

Mars's rule: the old-era looks (attires, hairstyles, facial hair from the older
games) get applied onto the NEWEST model. These three cases were hunted first.

## 1. NAKAMURA — young short-haired KoC2-era look (orange boots, silver pants)

**Verdict: NO mod exists with the young look.** All 21 Nakamura character mods
on PWM are 2015-or-later era (long hair) or WWE-era. The young short-hair +
orange-boots/silver-pants look must be BUILT on the 2K26 stock model (charId 630)
via the customization engine.

Closest existing mods (both free, both downloaded into pwm-free/):
- **Shinsuke Nakamura (NOAH)** — JackCrimsonCAWs, WWE 2K23, May 27 2023, PWM
  id 9622, 390 downloads. Black bodysuit with red flame stripes, long hair with
  shaved side, white entrance robe. Preview eye-checked: NOT the young look
  (long hair, wrong attire), but the newest Japan-era Nakamura mod.
  File: `SHINSUKE_NAKAMURA_NOAH_by_JackCrimsonCAWs_2K23.zip` (9,507,313 B,
  SHA-256 fe874547740bfe54a975351ba985bcbbb4819cb1ecafa4b2aae22ee727c4ba22,
  unzip -t clean).
- **SHINSUKE NAKAMURA '15-19 PACK** — SES_HEAD, WWE 2K25, Nov 1 2025, PWM
  id 13443, 789 downloads. 6 attires (2015 NXT → 2019 SmackDown). WWE era,
  long hair. The NEWEST Nakamura mod on PWM.
  File: `SHINSUKE_NAKAMURA_15-19_PACK_by_SES_HEAD_2K25.rar` (154,501,231 B,
  SHA-256 b4a488fc5e2387abd0d2101382f4afe5abd1ec85ddb756b11e8935f0397d3293,
  unar-extracted clean, 6 nested attires verified).

Also found, NOT downloaded: "NJPW Shinsuke Nakamura" by Mind Jam Jay (2K19,
Jul 2020, PWM id 1977) — preview eye-checked: red fringed jacket, long hair,
late-NJPW era; superseded by the 2K23 NOAH mod as the Japan-era pick.
"Shinsuke Nakamura '24" by brad (2K24, PWM id 12330) is explicitly
"Sculpted Longer Hair" — the opposite direction. Web search for a young/2004
Nakamura 2K mod found nothing.

## 2. VADER — KoC2-era (2004 NJPW) gear on a 2K model

**Verdict: NO mod exists with the 2004 NJPW gear.** Vader is in 2K26 stock
(charId 337) — that is the modern base model.

Closest existing mod — SOURCE DEAD:
- **Big Van Vader & Harley Race '93-'94** — thomasjlewis8, WWE 2K25, Jul 25
  2025, PWM id 13153, 360 downloads. Two Vader attires + a Harley Race manager
  attire. Preview eye-checked: black singlet, black tights, red boots, red
  mastodon helmet — WCW '93-'94 era, NOT the 2004 NJPW gear. The Google Drive
  folder source 404s on both endpoints (embeddedfolderview + drive view) —
  deleted or unshared by the author. NOT downloadable. Same failure mode as the
  Mark Henry NOD mod.

Already in hand: **Vader RAW '12** by Breezus (WWE 2K26, PWM id 14410, Sep 16
2026) — `VADER_RAW_12_by_Breezus_2K26.zip` in pwm-free/ from the Nov 21 refresh.
2012 WWE era, not 2004 NJPW. Other Vader mods found: "Vader WWF Attire 5-Pack"
by Tricky McGee (2K19, 1996 WWF attires), "Vader Mastodon Helmet Fix" by
Kreator (2K22, texture-only fix, not a model).

The 2004 NJPW gear must be BUILT on the 2K26 stock 337 model.

## 3. BLACK TIGER — red scorpion tights outfit on a 2K model

**Verdict: NO mod exists with the red scorpion tights outfit.** Black Tiger is
NOT in 2K26 stock. PWM search for "Black Tiger" / "Black Tiger II" returns
exactly 2 items, neither a full character mod.

Only Black Tiger 3D artifact found (free, downloaded into pwm-free/):
- **BLACK TIGER MASK - DIMMA** — Dimma, WWE 2K19, Feb 25 2023, PWM id 8965,
  158 downloads. A MASK mod only (single ch11802.pac). Preview eye-checked:
  black-and-GOLD mask with gold horns, worn over a black singlet with gold V
  trim — NO red scorpion tights. The author warns it "works for some people
  and crashes for others" with no known fix. 2K19 only — nothing for
  2K23/24/25/26.
  File: `BLACK_TIGER_MASK_by_Dimma_2K19.rar` (39,461,303 B,
  SHA-256 608589660560794f4d0b67efda1fda6c6eaa135cef611ce1ce52bd10e3ed2062,
  unar-extracted clean, ch11802.pac verified).

Other "Black Tiger" hits, all false positives: "Incineroar (Pokemon)" by Crusp
(2K25, PWM id 13664 — a joke: "Someone requested Black Tiger but the
instructions were unclear"), "TIGER MASK (CLASSIC) - DIMMA" (2K19 — Tiger Mask,
a different character), a Fire Pro Wrestling World Steam Workshop EDIT by Lord
Worm ("Eddie Guerrero / Black Tiger II", Dec 2021, 17.8 KB — 2D edit data, NOT
a 3D model), and a WWE 2K25 Eddie Guerrero '97 entrance video that only tags
#BlackTiger. Web search found no 2K Black Tiger character mod anywhere.

The red scorpion tights outfit must be BUILT. Natural base: the 2K26 Eddie
Guerrero stock model (charIds 118 / 957) — Eddie WAS Black Tiger II.

## Deep-dive downloads (all free, all verified)

| File in pwm-free/ | Size | SHA-256 |
|---|---|---|
| SHINSUKE_NAKAMURA_NOAH_by_JackCrimsonCAWs_2K23.zip | 9,507,313 | fe874547740bfe54a975351ba985bcbbb4819cb1ecafa4b2aae22ee727c4ba22 |
| SHINSUKE_NAKAMURA_15-19_PACK_by_SES_HEAD_2K25.rar | 154,501,231 | b4a488fc5e2387abd0d2101382f4afe5abd1ec85ddb756b11e8935f0397d3293 |
| BLACK_TIGER_MASK_by_Dimma_2K19.rar | 39,461,303 | 608589660560794f4d0b67efda1fda6c6eaa135cef611ce1ce52bd10e3ed2062 |

Manifest: `~/workspace/joemashups-pull/DEEPDIVE-2026-11-22.sha256`.
pwm-free/ entries: 89 → 92.
