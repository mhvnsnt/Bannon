# Button Inputs — WWE 2K26 Moveset Creator

Companion spec for `button-inputs.json`: the controller input (Xbox glyphs)
that executes each move group in WWE 2K26, for the slot cards in the
phone-first Create-A-Moveset app.

**Rule followed throughout:** only confirmed mappings are in the JSON. A
category missing from the JSON is unconfirmed — the app shows no input line
for it rather than a guessed one. This spec records what each mapping is
grounded in, what is unconfirmed, and why.

**2K25 vs 2K26:** the control scheme is unchanged between the two games.
Magic Game World (2K26 guide): "the developers kept the control scheme from
WWE 2K25 completely unchanged, so your muscle memory remains intact."
2K25 sources are therefore valid grounding for 2K26 inputs, and every
2K25-sourced mapping below is also backed by at least one 2K26 source unless
noted. The reference screenshots in `refs/` are 2K25 (the 2K26 editor layout
is identical — see `refs/REFERENCE.md` §8–§9).

---

## 1. The universal input scheme (why most categories share buttons)

2K26 has one position-independent input scheme; **position decides which
moveset slot fires, the buttons stay the same**:

| Input | Meaning everywhere |
|---|---|
| X | Light attack / light grapple |
| A | Heavy attack / heavy grapple |
| B | Grab (enter grapple state) / Irish whip (B again inside a grab) |
| B THEN X | Light grapple (grab first, then X) |
| B THEN A | Heavy grapple (grab first, then A) |
| LS + button | Directional variant (LS towards / away selects the variant) |
| LT THEN B/X | Running attack |
| RT + X | Signature (Momentum meter full) |
| RT + A | Finisher (Finisher meter has a stock) |
| RT + B | Submission |
| RT + Y | Payback |
| Y | Reversal / dodge (NOT a move button) |

Sources: official WWE 2K25 online manual (2K, cdn.2k.com — the
`GAME CONTROLS` table); The SmackDown Hotel 2K26 controls guide;
spottis.com 2K26 controls (states it mirrors the in-game control screens);
games.gg 2K26 controls guide; RealSport101 2K26 controls guide.

The SmackDown Hotel states the key generalisation explicitly, for both 2K25
and 2K26: grapples are "first entering a Grapple State (lock-up) with circle
/ B … and then pressing the Light or Heavy Attack button to perform a Grapple
move … **The same must also be done for moves on the Ground, as well as in
the Corner, Ropes, Apron, etc.**" That sentence is the grounding for the
grapple entries in `ground`, `rope` and `apron`, where no slot screenshot
exists.

---

## 2. Signatures vs finishers — NOT the same button (confirmed)

**No, signatures and finishers are not on the same button, and no meter
decides between them on one button.** They have two separate meters and two
separate inputs:

- **Signature: RT + X**, when the **Momentum Meter** (blue bar) is full.
  Landing a signature grants one Finisher stock and empties the Momentum
  Meter.
- **Finisher: RT + A**, when the **Finisher Meter** (bottom HUD bar, three
  segments) has at least one stock. Super Finisher = same input (RT + A)
  with all three segments filled.
- **Y is the reversal / dodge button.** It fires neither a signature nor a
  finisher.

Confirmed by every 2K26 source checked: The SmackDown Hotel ("Signatures
and Finishers have two distinct meters, and are mapped to different buttons
so that they can be executed independently"), games.gg, spottis.com,
RealSport101 (signature guide + finisher guide), ClutchPoints, and the
official 2K25 manual (`SIGNATURE R + F` / `FINISHER R + S`, i.e. R2+Square /
R2+X on PS = RT+X / RT+A on Xbox).

**Signature is not in the JSON** because it is not one of the 16 v1 slot
categories in the task — but the input is confirmed: if the implementer
wants the SIGNATURES view to show it, the entry is `RT + X`
(`["RT","+","X"]`).

### ⚠️ CONFLICT — the 2K25 finisher slot cards show Y / LS+Y

The two 2K25 finisher screenshots in `refs/` contradict the gameplay
sources on the in-ring / ringside finisher glyphs:

- `2k25-finishers-adam-cole.jpg`: IN RING FINISHER 1/2 and RING SIDE
  FINISHER 1 show a yellow **Y**; RING SIDE FINISHER 2 shows **LS + Y**.
- `2k25-finishers-announce-table.jpg`: 1 vs 2, Catching, Ledge, Hell in a
  Cell and Announce Table finishers all show **RT + A** (matching gameplay).

Every gameplay source — the official 2K manual, and ten independent 2K25
and 2K26 guides — says all finishers execute with **RT + A**. No 2K26
screenshot of the finisher slot list was found to check whether 2K26's
editor still displays Y. The JSON therefore uses the **gameplay input**
(RT + A for every finisher group), since the task asks for the input that
executes the move.

**Consequence for the app:** `app/app.js` `FIN_SLOTS` currently copies the
2K25 editor display (`Y`, `Y`, `Y`, `LS + Y`, `RT + A` …). That display
contradicts the execution input. Parent/implementer decision needed:
show the execution input (RT + A everywhere, as in this JSON) or mirror
2K25's editor display (Y / LS+Y). Recommended: execution input — the Y
glyphs appear to be an editor-display quirk (or stale build), not the real
input, and showing Y would teach players the reversal button.

Related detail the token vocabulary cannot express: when two finishers
share the same position, **tap** RT+A fires the first, **hold** RT+A fires
the second (SmackDown Hotel, games.gg). Both groups are `RT + A` in the
JSON; the tap/hold distinction needs a UI note if the app wants it.

---

## 3. Mappings by category (grounding per entry)

### strike_stand — Standing Strike
| Group | Input | Grounded in |
|---|---|---|
| light | X | Veronica screenshot: SIDE KICK, Light Attack = blue X. Universal scheme (manual, all guides). |
| heavy_neutral | A | AJ Styles screenshot: PHENOMENAL BLITZ NEUTRAL = A. Veronica: HURRICANRANA SPIKE DDT, Heavy Attack = A. |
| heavy_towards | LS + A | AJ Styles screenshot: ENZUIGIRI 5 TOWARDS = LS + A. |
| heavy_away | LS + A | AJ Styles screenshot: PELE KICK 2 AWAY = LS + A. |

Note: towards/away share the LS+A token sequence — the LS *direction*
(relative to the opponent) selects the variant, and the vocabulary has no
direction tokens. No directional light-attack slots were seen (the Veronica
shot shows a single Light Attack slot, plain X), so light has no variants.

### strike_run — Running Attack
| Group | Input | Grounded in |
|---|---|---|
| * | LT THEN B/X | Veronica screenshot: RUNNING KNEE LIFT 2, Running Attack = LT THEN B/X. Corner screenshot: FRONT DROPKICK 2, Running Attack = LT THEN B/X. |

Note: the 2K25 PC key list (defkey) lists running attacks as LT+X / LT+A /
LT+B; the in-game slot cards show LT THEN B/X. The JSON follows the slot
cards ("exactly as 2K does"). No light/heavy split is shown on the cards.

### grapple_front — Front Grapple
| Group | Input | Grounded in |
|---|---|---|
| light | B THEN X | Veronica screenshot: DDT 5, Light Grapple = B THEN X. Manual: after grab, light grapple = LS + X. |
| heavy | B THEN A | Veronica screenshot: FRONT FACELOCK AIRPLANE SPIN 1, Heavy Grapple = B THEN A. Manual: after grab, heavy grapple = LS + A. |

LS direction selects the towards/neutral/away grapple variant (manual:
"LEFT STICK (IN ANY DIRECTION) + F/S"); the slot cards show the chain
without LS, and the JSON follows the cards.

### grapple_back — Back Grapple
| Group | Input | Grounded in |
|---|---|---|
| light | B THEN X | Position-agnostic grab system: the manual's AFTER GRAB section and every guide make no front/back distinction — B grabs from whichever side you stand on, then X/A. Position decides which moveset slot fires. |
| heavy | B THEN A | Same as light. |

Caveat: no Standing → REAR slot screenshot exists in `refs/`. The input is
the same chain as front by the documented system, not by a rear-specific
screenshot. If a rear screenshot later shows otherwise, this entry changes.

### corner — Corner
| Group | Input | Grounded in |
|---|---|---|
| light | X | Corner screenshot: FOREARM SMASH 2, Light Attack = X. |
| heavy | A | Corner screenshot: DOUBLE AXE HANDLE 8, Heavy Attack = A. |
| heavy_grapple_towards | B THEN A | Corner screenshot: TOES INTO RING POST, Heavy Grapple — Towards = B THEN A. |
| heavy_grapple_rear_neck | B THEN X | Corner screenshot: PACKAGE SUPERKICK, Heavy Grapple — Rear Neck = B THEN X. |
| heavy_grapple_away | B THEN B | Corner screenshot: REBOUND SUPLEX, Heavy Grapple — Away = B THEN B. |
| running | LT THEN B/X | Corner screenshot, third column: FRONT DROPKICK 2, Running Attack = LT THEN B/X. |

Note the corner's directional system: unlike standing grapples (LS picks
the variant), the corner heavy grapple's **second button** varies by
direction (A = towards, X = rear neck, B = away). Corner *light* grapple
is NOT in the JSON: no corner light-grapple slot appears in the screenshot,
and the corner's button-per-direction pattern means B THEN X cannot simply
be assumed for it.

### ground — Ground
| Group | Input | Grounded in |
|---|---|---|
| light | X | GameRant 2K25 body-part guide: near a downed opponent, X = light strike (head/legs/arms). |
| heavy | A | Same guide: A = heavy strike to a downed opponent. |
| light_grapple | B THEN X | Same guide: B to grab the downed opponent, then X = light grapple. SmackDown Hotel: the grab system applies to the Ground. |
| heavy_grapple | B THEN A | Same guide: B to grab, then A = heavy grapple. |
| submission | RT + B | Universal submission input (manual R+A, all 2K26 guides); GameRant confirms ground submissions from head/legs/side positions (its PS notation R2+Circle = RT+B; one Xbox label in that article reads "RT+X", a typo contradicted by its own PS notation and every other source). |

### rope — Rope
| Group | Input | Grounded in |
|---|---|---|
| light | X | Universal light-attack button; SmackDown Hotel explicitly includes Ropes in the grab-system statement. Covers opponent-leaning-on-ropes slots. |
| heavy | A | Same. |
| light_grapple | B THEN X | SmackDown Hotel: "The same must also be done for moves on the Ground, as well as in the Corner, Ropes, Apron, etc." |
| heavy_grapple | B THEN A | Same. |

NOT included: the *own-rebound* attack (running into the ropes and
attacking off the rebound) — no guide states its button. See §4.

### whip — Irish Whip — NOT IN JSON (unconfirmed, see §4)

### carry — Carry
| Group | Input | Grounded in |
|---|---|---|
| powerbomb_up | RB + LS | Official 2K25 manual (after grab: POWERBOMB = E + LS up); spottis 2K26; RealSport101 2K26; defkey 2K26 (O+W). |
| cradle_down | RB + LS | Manual (CRADLE = E + LS down); spottis; RealSport101; defkey (O+S). |
| firemans_left | RB + LS | Manual (FIREMAN'S CARRY = E + LS left); spottis; RealSport101; defkey (O+A). |
| shoulder_right | RB + LS | Manual (SHOULDER CARRY = E + LS right); spottis; RealSport101; defkey (O+D). |
| slam | A | Manual (FROM CARRY: SLAM = S); spottis; RealSport101; defkey (K from carry). |
| environmental | X | Manual (ENVIRONMENTAL ATTACK = F); spottis; RealSport101; defkey (J from carry). |
| throw_over_ropes | B | Manual (THROW OVER ROPES / OFF STAGE = A); spottis; RealSport101; defkey (L from carry). |

Notes: all four carry positions share the RB+LS token sequence — the LS
*direction* (up/down/left/right) is what differs, and it lives in the group
key because the vocabulary has no direction tokens. The carry entries are
entered from the grab state (B first); the "from carry" actions (slam /
environmental / throw) are the moves the CARRY slots hold. Also confirmed
but not a move execution: interrupt a qualifying grapple into a carry = RB
(manual, spottis, RealSport101); change carry position = RS direction
(manual, spottis).

### apron — Apron
| Group | Input | Grounded in |
|---|---|---|
| light | X | Universal light-attack button; SmackDown Hotel explicitly includes Apron in the grab-system statement. |
| heavy | A | Same. |
| light_grapple | B THEN X | SmackDown Hotel explicit Apron inclusion (see §1). |
| heavy_grapple | B THEN A | Same. |

No apron slot screenshot exists in `refs/`; these rest on the documented
universal system, same basis as `rope`.

### dive — Diving
| Group | Input | Grounded in |
|---|---|---|
| light | X | Magic Game World 2K25 + 2K26 PC controls: "Diving Light Attack — J (While on Top Rope)" (J = light = X). defkey 2K25: J = diving light attack. taourl 2K25: top-rope dive = Square/X. |
| heavy | A | Magic Game World: "Diving Heavy Attack — K (While on Top Rope)" (K = heavy = A). defkey 2K25: K = diving heavy attack. |
| grab | B | Magic Game World: "Diving Grab — L (While on Top Rope)" (L = grab = B). defkey 2K25: L = diving grab. |

Also: dive from the barricade is X/A/B (official 2K25 manual: DIVE FROM
BARRICADE = F/S/A; defkey 2K26: J/K/L). Climbing is setup, not the move:
top rope = hold RB + LS towards corner (manual, all guides).

### springboard — Springboard
| Group | Input | Grounded in |
|---|---|---|
| light | LB THEN X | GameRant 2K25: hold LB to grab the ropes, then LS toward opponent + X/A/B. RealSport101 2K25: standing/corner/apron springboard = LB to grab the rope, then X/A/B. |
| heavy | LB THEN A | Same. |
| grapple | LB THEN B | Same (both sources list B for ropes/corner springboards). |
| running_light | LT THEN X | RealSport101: run (LT) toward the ropes, press X/A/B at the ropes. 411mania Switch 2 review confirms the run-then-press timing. |
| running_heavy | LT THEN A | Same. |
| running_grapple | LT THEN B | Same. |

Notes: LB is *held* (grabbing the rope) while the face button is pressed,
with LS aimed toward the opponent — encoded as LB THEN X/A/B because the
vocabulary has no hold/aim tokens. Minor source conflict: GameRant lists
only X/A (no B) for the *apron* springboard, while RealSport101 lists X/A/B
for all four springboard types. The grapple entry stands on the ropes/corner
confirmation from both sources. 2K26 adds new corner springboard moves
(2K26 tutorial video) but no changed inputs were reported.

### tag — Tag — NOT IN JSON (see §4)
### taunt — Taunt — NOT IN JSON (confirmed input, unencodable — see §4)
### finisher — Finisher — see §2 (all RT + A)
### system — System — NOT IN JSON (see §4)

---

## 4. Unconfirmed / excluded — what is NOT in the JSON and why

### whip (Irish Whip)
The IRISH WHIP category holds the attacks on an opponent rebounding off the
ropes toward you. No control guide states the button for hitting a
rebounding opponent. The only lead is a Steam forum thread (WWE 2K25
General Discussions, "Rebound attack?") in which a player describes the
in-game Performance Center tutorial as: grab, Irish Whip (LS+B), then **X
or A** as the opponent comes back — but the same player says it did not
register as a rebound attack for them, and another poster says rebound
attacks "count as running attacks". One confused forum post is not
confirmation. **Follow-up:** the 2K26 controls tutorial video (YouTube,
`DMaOtKrPbAA`) has a "Rebound Attacks" chapter at 02:54 — watching it, or
the in-game Performance Center, would settle this. The Irish Whip *itself*
is confirmed (B THEN B inside a grab; hold B for the strong whip) but that
is the setup throw, not a moveset slot, so it is not in the JSON either.

### rope — own-rebound attack (partial)
The leaning-on-ropes entries are in the JSON (§3). The attack *you* perform
while rebounding off the ropes yourself has no confirmed button (same
evidence gap as `whip`; the Steam thread suggests rebound attacks share the
running-attack input, but that is not confirmed).

### tag (Tag)
Two confirmed inputs exist but neither maps cleanly onto the app's tag
slots: the **double-team attack** (press **A** when prompted, while a
partner drags/grapples the opponent — spottis 2K26, defkey 2K26) and
**tag in/out** (**LB** at the corner — official manual, all guides). The
v1 `tag` category maps to 2K's OTHER ATTACKS, and what that category's
slots actually hold (double-team moves? other attacks?) was not verified
against a 2K source, so no entry was written. If the implementer confirms
the tag slots are double-team moves, the entry is `["A"]` (prompted).

### taunt (Taunt) — confirmed, but outside the token vocabulary
Taunts are **D-pad** inputs, and the JSON token vocabulary has no D-pad
tokens: **Wake-Up Taunt = D-Pad Up, Crowd Taunt = D-Pad Left, Opponent
Taunt = D-Pad Right** (official manual, all 2K26 guides; D-Pad Down toggles
the primary Payback). If the app wants taunt inputs shown, add tokens such
as `DPAD_UP` / `DPAD_LEFT` / `DPAD_RIGHT` to the vocabulary. Also confirmed
but D-pad-bound: favourite crowd/opponent taunts (RT + D-pad Left/Right
per the 2K26 key list) and the tag-team AI partner commands (LB + D-pad).

### system (System)
The 50 system slots are a Bannon extra, not 2K editor slots: reversals,
evasion, ring in/out, rope climbs, tag/dual, comebacks, get-ups,
environment, system taunts, idle, entrance. They are heterogeneous — no
single per-group execution input exists. Individual system actions *are*
confirmed (reversal/dodge Y, block hold Y, instant recovery RB, climb
RB+LS, pin RS-down, lift RS-up, reposition RS direction), but mapping them
onto the system slots would be inventing a mapping 2K does not have. Left
out deliberately.

### corner light grapple
No corner light-grapple slot appears in the corner screenshot, and the
corner's directional system varies the *second button* by direction
(A/X/B), so the front light grapple (B THEN X) cannot be assumed for the
corner. Left out.

---

## 5. GitHub check (decoded 2K26 move data)

Searched GitHub (code search, via the GitHub connector) for `CAMMoveData`
and `CharMoveSetDataTable`, plus repository search for "wwe 2k26 moveset":

- `CAMMoveData`: 54 hits — the only WWE-related ones are in Mars's own
  `mhvnsnt/Bannon` repo (the project's own decoded-data docs: move IDs,
  slot situations, clip linkage). No input/button info in the surfaced
  fragments.
- `CharMoveSetDataTable`: 23 hits — all in `mhvnsnt/Bannon` (moveset-fill
  docs and tooling).
- Repository search "wwe 2k26 moveset": 0 results.

**No external repo or release with decoded 2K26 move data carrying input
information was found.** The Bannon repo's own CAMMoveData /
CharMoveSetDataTable material describes slot situations (e.g. "rope-hung
grapple", "ring post grapple"), not controller inputs — consistent with
inputs living in the game's control scheme, not the move data. (Per
AGENTS.md, GitHub code search can miss files; the check was code search +
repo search, and the absence finding is limited to those.)

---

## 6. Sources

**Primary (in-game / official)**
- Reference screenshots, `refs/`: `2k25-front-rear-slots-veronica.jpg`,
  `2k25-ai-settings-aj-styles.png`, `2k25-corner-subcats-leaning-rear.jpg`,
  `2k25-finishers-adam-cole.jpg`, `2k25-finishers-announce-table.jpg`
  (all read directly for this spec; see `refs/REFERENCE.md` §5, §7).
- Official WWE 2K25 online manual (2K, PS5):
  https://cdn.2k.com/wwe/wwe-2k25/manuals/ps5/2KSWIN_WWE2K25_PS5_Online_Manual_ENG.pdf
  (GAME CONTROLS tables; button glyphs extract as letters: F=Square/X,
  S=X/A, A=Circle/B, D=Triangle/Y, W=L2/LT, R=R2/RT, Q=L1/LB, E=R1/RB.)

**2K26 control guides**
- The SmackDown Hotel, WWE 2K26 Controls Scheme:
  https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-controls-scheme-full-guide-for-ps5-xbox-series
- spottis.com, WWE 2K26 Controls (read in full):
  https://www.spottis.com/games/wwe-2k26-controls/
- games.gg, WWE 2K26 Controls Guide:
  https://games.gg/wwe-2k26/guides/wwe-2k26-controls-guide-move-ps5-xbox/
- RealSport101, WWE 2K26 Controls Guide:
  https://realsport101.com/article/wwe-2k26-controls-guide-how-to-master-every-mechanic-in-the-game
- Magic Game World, WWE 2K26 Controls Guide (2K25-scheme-unchanged note):
  https://www.magicgameworld.com/wwe-2k26-controls-guide-playstation-xbox-pc-keyboard-layout/
- defkey.com, WWE 2K26 keyboard shortcuts (PC key map: J=light/X, K=heavy/A,
  L=grab/B, O=climb/RB, U=pickup/tag/LB, Space=RT):
  https://local.defkey.com/wwe-2k26-shortcuts?pdf=True&modifiedDate=20260323T181945

**Signature / finisher (2K26)**
- RealSport101, How To Perform A Signature Move:
  https://realsport101.com/article/wwe-2k26-how-to-perform-a-signature-move
- RealSport101, How to Perform a Finisher and Super Finisher:
  https://realsport101.com/article/wwe-2k26-how-to-perform-a-finisher-and-super-finisher
- ClutchPoints, How to Perform Finishers & Super Finishers in WWE 2K26:
  https://clutchpoints.com/gaming/how-to-perform-finishers-super-finishers-in-wwe-2k26

**2K25 guides (scheme unchanged in 2K26)**
- GameRant, How To Target Bodyparts In WWE 2K25 (ground strikes/grapples):
  https://gamerant.com/wwe-2k25-how-target-body-parts-head-legs-arms-back/
- GameRant, How To Use Springboard And Dive Attacks In WWE 2K25:
  https://gamerant.com/wwe-2k25-how-use-springboard-attacks/
- RealSport101, WWE 2K25: How to Springboard:
  https://realsport101.com/article/wwe-2k25-how-to-springboard
- Magic Game World, WWE 2K25 PC Keyboard Controls Guide (diving attacks):
  https://www.magicgameworld.com/wwe-2k25-pc-keyboard-controls-guide/
- defkey.com, WWE 2K25 PC shortcuts (diving + running attacks):
  https://defkey.com/wwe-2k25-pc-shortcuts
- The SmackDown Hotel, WWE 2K25 Controls Scheme:
  https://www.thesmackdownhotel.com/news/wwe2k25/wwe-2k25-controls-scheme-full-guide-for-ps5-xbox-ps4
- Destructoid, Complete WWE 2K25 controls guide:
  https://www.destructoid.com/complete-wwe-2k25-controls-guide/

**Video (not watched — chapters only, flagged as follow-up)**
- WWE 2K26 Controls tutorial (YouTube):
  https://www.youtube.com/watch?v=DMaOtKrPbAA — chapters include Grounded
  Moves (01:05), Rebound Attacks (02:54), Diving Moves (03:50), Apron to
  Ring (05:22), Springboard Moves (06:14), Signature Moves (07:02),
  Finishing Moves (07:26), Charged Finishers (07:52).

---

## 7. Coverage summary

| Category | In JSON? | Groups |
|---|---|---|
| strike_stand | ✅ | light, heavy_neutral, heavy_towards, heavy_away |
| strike_run | ✅ | * |
| grapple_front | ✅ | light, heavy |
| grapple_back | ✅ | light, heavy |
| corner | ✅ | light, heavy, heavy_grapple_towards/rear_neck/away, running |
| ground | ✅ | light, heavy, light_grapple, heavy_grapple, submission |
| rope | ✅ | light, heavy, light_grapple, heavy_grapple (leaning-on-ropes; own-rebound excluded) |
| whip | ❌ | unconfirmed (see §4) |
| carry | ✅ | 4 positions + slam, environmental, throw_over_ropes |
| apron | ✅ | light, heavy, light_grapple, heavy_grapple |
| dive | ✅ | light, heavy, grab |
| springboard | ✅ | light, heavy, grapple + running_light/heavy/grapple |
| tag | ❌ | inputs exist but slot mapping unverified (see §4) |
| taunt | ❌ | confirmed D-pad inputs; no D-pad tokens in vocabulary (see §4) |
| finisher | ✅ | all 9 slots = RT + A (see §2 conflict note) |
| system | ❌ | heterogeneous Bannon-extra slots; no per-group input (see §4) |

12 of 16 categories mapped, 53 input entries. Signatures: RT + X
(confirmed, documented in §2, not a v1 slot category so not in the JSON).
