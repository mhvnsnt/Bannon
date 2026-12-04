# MDickie Newest-Material Pull — REPORT

**Lane:** MDickie newest-pull, spawned 2026-12-04 14:01, Mars's order (Bannon side chat).
**Workdir:** `~/workspace/mdickie-newest-pull/`
**Status:** Search phase DONE. Deep code read DONE (v1.8.0 decompile in hand). **Newest code (1.8.1) NOT in hand** — blocked on one browser step (see §1.3). All mechanism answers below are from the v1.8.0 code we hold, verified line by line this session. The 1.8.1 changelog gives no reason to expect the reversal/blending/failure systems changed, but that is a changelog inference, NOT a code diff — the code diff waits on the APK.

## 0. What we hold (build-from, not redo)

- **Wrestling Empire v1.8.0 FULL C# decompile** — `~/workspace/godwithin-we-devilwithin/sources/we-decompile/decompiled/Assembly-CSharp/` — 89 `.cs` files, 212,784 lines. Steam app 1620340, depot 1620341, pulled 2026-10-23, full depot 517 MB, ilspycmd 8.2. Version proof: `Characters.cs:10` `latestVersion = 1.8f`.
- **v1.8.0 manual + modding guides** — `~/workspace/godwithin-we-devilwithin/sources/we-decompile/docs/` (`Manual.txt`, 2,288 lines).
- **Wrestling MPire 2008 source (Blitz3D)** — verified in hand: `~/workspace/godwithin-sources/sources/mdickie/extracted/sourcecodes/wmpire_code.zip` (211,871 bytes) — `Gameplay.BB`, `MOVES.BB`, `ANIMS.BB`, `AI.bb`, `VALUES.BB`, `Booking.bb`, `CREATE.BB`, etc.
- **IngoH mod tools** — `~/workspace/godwithin-we-devilwithin/sources/IngoHHacks_CLWEAR/` (CLWEAR assembly remapper) and `IngoHHacks_SWEAR/`.
- **Prior reversal base** — `~/workspace/bannon-move-variation/revision/d-reversal-systems.md` (2026-11-29). This report CORRECTS it in several places — see §9.

## 1. Newest version — what it is, where it lives, what is NOT in hand

### 1.1 Current version: 1.8.1 (mobile only so far)

| Platform | Version | Date | Size / id |
|---|---|---|---|
| Android | **1.8.1** | Oct 23, 2026 | XAPK 286.61 MB, package `com.MDickie.WrestlingEmpire`, versionCode 88, SHA256 `c783bc88f1e648cdfbfbccb3fcb209a604eef2de23836a64f90e39f39b415a36` (per apkcube) |
| iOS | **1.8.1** | Nov 14, 2026 | App Store |
| Steam | **1.8.0** (still) | latest news Oct 19, 2026 ("v1.8.0 Mods" / "Clockwork Carnage") | app 1620340, depot 1620341 — already held, no new pull needed |

**1.8.1 changelog (all sources agree):** enhanced Android compatibility, improved advertising, Sudden Death for tied Most Falls Wins matches, the new van breaks properly, improved AI, bug fixes & balancing. No reversal, grapple, blending, or animation-system change is listed.

### 1.2 Already-done search: NO public 1.8.1 decompile exists

GitHub + community searched 2026-12-04: hits are mods only — `JustSomeGuy1234/WrestlingEmpireCustomMusic` (updated 2026-12-01), Thunderstore `GeeEm/NoFireFurnitureDamage`, IngoH's WECCL mod support (Steam thread: obfuscation changes every update, WECCL must be remapped each time, MDickie releases the deobfuscation map). No 1.8.1 unpack, decompile, or teardown anywhere public.

### 1.3 BLOCKER — one browser step unblocks the newest code

**Direct download routes all failed (tried 2026-12-04):** Aptoide API ("Application not found"), APKPure 403 even with full browser headers, apkdone redirects to home, Uptodown download button is JS-driven (no direct link in HTML), APKMirror/APKFab bot-blocked, archive.org has only an old 1.74 portable. `gpapi` (installed in this lane's `venv/`) fails at anonymous login — this build needs email/pass or gsfId/authSubToken.

**Exact unblocking step (for the parent / browser agent):** open `https://wrestling-empire.en.uptodown.com/android/download` in the live browser and click Download. That yields the 1.8.1 XAPK (~287 MB). Then: unpack (`apktool`/unzip), pull `lib/arm64-v8a/libil2cpp.so` + `assets/bin/Data/Managed/Assembly-CSharp.dll` (Mono build — SteamDB confirms "Mono SDK", so a managed DLL exists to decompile with ilspycmd, same as v1.8.0), decompile, and diff against v1.8.0. **Do NOT use a Steam route for 1.8.1 — Steam is still 1.8.0.**

## 2. THE BLENDING MECHANISM — how a move animation blends into a reversal (core question)

**Short answer: there is no per-transition authored blend. The logic switches anim ids instantly (hard, at frame boundaries); the VISUAL blend is a computed, phase-matched Unity `Animator.CrossFade` that runs every frame for every wrestler in one central driver. The prior lane's claim "no CrossFade exists" is WRONG — see §9.1.**

### 2.1 The driver: `FEACEIIIAHK()` — `DFOGOCNBECG.cs:33133-33300`, called once per frame from `BBICLKGGIGB()` at L50219

The wrestler class (`DFOGOCNBECG`) holds a `public Animator MPMGGCCFCOP` (L146, fetched at L59742 via `GetComponentInChildren<Animator>()`). Every frame, `FEACEIIIAHK()` runs for layers 0–3:

- **Layer 0** = base/full-body anim: `OHBOIDGNIOE[0]` = current anim id, `EJPKJOFMIAI[0]` = current frame, `APGBHKEPNMJ[0]` = rate. Layers 1–3 inherit from layer 0/1 when unset (upper-body overlays).
- **On any anim change**, the blend base is the AVERAGE of the two clips' per-frame normalized lengths:
  `num5 = (BKCAJIALAPC[new] + BKCAJIALAPC[old]) / 2` (L33196-33200), where `BKCAJIALAPC[i] = 1f / NIMHPNKOPAE[i]` (`MBLIOKEDHHB.cs:328`) — i.e. one frame's worth of normalized time for that clip.
- **A blend weight** `PGMGMKJHIAI[num]` resets to `1.5f` on change and decays by `1f / (num4 * 2f)` per frame toward a floor of `0.5f` (L33190-33210). So the first frames after a change crossfade LONGER (1.5×), settling to 0.5×.
- **Transition duration:** `num3 = num5 * num4 * PGMGMKJHIAI[num]` (rate × weight), with framerate compensation (`if (fps > 30 && unscaledDeltaTime > 0.04f) num3 *= (1f + 0.034f / unscaledDeltaTime) / 2f`, L33217-33221) and a floor of `num5 * 2 * GJGFOKOEANG` (L33222-33225).
- **The call itself (L33230):**
  `MPMGGCCFCOP.CrossFade(MBLIOKEDHHB.NNEMALOMALN(num2), num3, num, EJPKJOFMIAI[num] / MBLIOKEDHHB.NIMHPNKOPAE[num2]);`
  — crossfade to the clip named by `NNEMALOMALN`, with the computed duration, on layer `num`, **starting at normalized time = current frame / clip length**. The new clip starts at the same relative position as the old clip's frame: **phase-matched blending**. If only one wrestler is in the scene (`ANFMAHGLGJN <= 1`), it uses hard `Play` with the same normalized time instead (L33232-33235).
- **Slow-mo:** `PEKICPAIMHL` is a slow-down timer; while > 0 the Animator runs slow; at 0, `speed = 1` (L33237-33252).
- **Watchdog:** if anim 50 sits on the same frame for > 200 frames, it logs `"stuck on same frame"` and resets the wrestler (L33141-33155).

### 2.2 Clip names and lengths: `MBLIOKEDHHB.cs`

- `NNEMALOMALN(id)` (L1967): default `"Standard" + id` (2 digits); special cases 21–43: odd ids = `Execute01`…`Execute11`, even ids = `Receive01`…`Receive11` (43 = `Assist11`). **Paired moves are Execute/Receive clip pairs.**
- `NIMHPNKOPAE[61]` (L287-324): clip lengths in FRAMES (default 6; e.g. 0:84, 1:159, 8:216, 12:40, 21=22:232, 23=24:107, 35=36:204). **Execute/Receive pairs share lengths** — the pair is the same length on both sides.
- `MCJHGEHEPMD` (L11, default `1f`): the frame-advance/timescale factor; `GJGFOKOEANG = 1f / MCJHGEHEPMD`. (Note: `BAMPCDDGJDM.cs:33-92` sets `MCJHGEHEPMD` to 2/4/5/6/10 for different taunt/celebration poses — it is a per-pose rate, not a global framerate.)

### 2.3 How a reversal blends IN — the parry entry

The parry is anim **209** (no name in the move table `DDIJBPJLEBF` — it is a system anim, not a move). It is entered from exactly three sites, all via `ELPIOHCPOIJ.JOMGNBHDNBB(this, 209)` — the DEFENDER performs move 209 on the attacker:

- `DFOGOCNBECG.cs:2768` — inside anim **649 Samoan Strike**'s timeline, at frame 28: `if (Random.Range(-1000f, defender.HNFHLLJOFKI[3]) > 50f)` — an agility roll. Chance ≈ (agility − 50) / (agility + 1000).
- `DFOGOCNBECG.cs:2857` — inside anim **650 Targeted Punch**'s timeline, same frame-28 agility roll.
- `DFOGOCNBECG.cs:44966` — inside `GOIDLMAMLJI()` (the general counter gate, §3), for incoming classes 10/13/5/7.

On entry the parry block (`DFOGOCNBECG.cs:68108-68236`, `if (NLDPMDNKGIC == 209)`) does the blend-in:

1. `APGBHKEPNMJ[0] = 3f` — rate 3 on layer 0.
2. `OHBOIDGNIOE[0] = FKKLIBPMCPJ[1]; EJPKJOFMIAI[0] = HCOOOBEKNKB[1];` — **the defender is forced onto the attacker's animation id and frame** (the attacker's incoming move, saved at parry entry: `FKKLIBPMCPJ[1] = 37`, `HCOOOBEKNKB[1] = 49/50/51/52` — the incoming class, set at L2770-2771 / L44970-44985).
3. `ELPIOHCPOIJ.OHBOIDGNIOE[0] = FKKLIBPMCPJ[1] + 1; ELPIOHCPOIJ.EJPKJOFMIAI[0] = HCOOOBEKNKB[1];` — **the ATTACKER is pushed to anim id +1 at the same frame — the Receive side of the pair.** Defender on Execute, attacker on Receive, both phase-matched at the same frame. The driver then CrossFades each body into its new clip.
4. `DFGHBFKFMLO(ELPIOHCPOIJ, 8.4f, 180f, APGBHKEPNMJ[0])` — the attacker is turned 180° to face the defender.
5. The parry pose itself is ALSO baked into move timelines: anim **617 Leapfrog** (L1944-2061) plays clip 208 at frames 25–30, the impact call at frame 30, then clip **209** at frames 31–36, then recovery. The reversal window is choreographed inside the attack's own timeline.

### 2.4 The pairing rule (general, not just parry)

The per-frame sync block (`DFOGOCNBECG.cs:79824-79855`) locks paired wrestlers together every frame:

- `OHBOIDGNIOE[0] = KKKBPAJALIJ; EJPKJOFMIAI[0] = PEMBMCFPCJI; APGBHKEPNMJ[0] = KHFANIEOHBD;` — self on slot N, current frame, current rate.
- Partner (`ELPIOHCPOIJ`, when `DPHHFKLDOOG > 0`): `OHBOIDGNIOE[0] = OALIFNALECF` (= `KKKBPAJALIJ + 1`, captured at move start), same start frame `MKDFIFJFLKF`, same rate. **Performer on N, partner on N+1, same frame.**
- Third participant (anims 550–599, `IPJICMNJEDK > 0`): `KKKBPAJALIJ + 2`.
- Special: `KKKBPAJALIJ == 23 && PEMBMCFPCJI == 107f` forces rate 5 on both.

### 2.5 Blend OUT — how the reversal resolves into whatever happens next

The parry block resolves at **frame ≥ 7** (`FDIDJMFDFBO >= 7f`, L68138):

- **Roll:** `HPEBJPGFHFL = PMEEFNOLAGF(-12, 12)` — uniform int −12..12. If `LLGHFGNMCGF > 0` (defender grounded/held), the roll is forced to 1 (always a move counter).
- **Roll ≤ 0 → parry with strike** (L68144-68158): damage both (`PDECNBJMEIL(..., -5f)` self, `ELPIOHCPOIJ.PDECNBJMEIL(0, -15f)` attacker), both `OIHGGHEDIFF = 100f` (stun), then `NGBACNKEJJJ()` — **unlinks the pair** (`DFOGOCNBECG.cs:81048`: clears `DPHHFKLDOOG`/`MKKDHANKPEN` pairing pointers) and both return to neutral. Blend-out = unlink + driver crossfades each body back to its own next state.
- **Roll > 0 → parry into a move** (L68159-68216): pick from the defender's moveset filtered by the incoming class (full tables in §3.2), then `JOMGNBHDNBB(ELPIOHCPOIJ, nOLKIINBMHA, num2)` — the defender performs counter move `nOLKIINBMHA` on the attacker, with `num2` as the **start frame** (e.g. 7, 14, 23–27). **The counter move starts MID-TIMELINE — it skips its setup and begins at the meat.** That is the blend-out: the parry pose crossfades (via the driver) into a counter clip that starts part-way through.
- `JOMGNBHDNBB(target, moveId, variant=0)` (`DFOGOCNBECG.cs:40810-40860`): links the pair (`NNMDEFLLNBF`/`JNNBBJKLEFK`, `DPHHFKLDOOG`/`MKKDHANKPEN`), calls `PDECNBJMEIL(moveId)` on self (sets `NLDPMDNKGIC = moveId`, `FDIDJMFDFBO = variant`) and `PDECNBJMEIL(-1)` on the target, resets holds/stun/positions, randomizes facing. `PDECNBJMEIL(id, frame)` (L43994) is the anim setter: saves old anim, sets new anim id + frame counter.
- **What happens to the attacker when the reversal fires:** forced onto the Receive clip (anim+1) at the shared frame, turned 180°, and then either takes −15 damage + stun 100 (strike path) or becomes the RECEIVER of the defender's counter move (same `JOMGNBHDNBB` pairing, roles swapped).

### 2.6 What changed vs the old "hard-switch" answer

The old answer was half right: the GAME LOGIC switches anim ids hard and instantly (no per-transition blend authored in the parry block). What it missed: **the visual blend is real and universal** — every anim change, including every reversal, goes through the `FEACEIIIAHK()` CrossFade with a computed duration and a phase-matched start frame. So the reversal FEELS blended because the driver crossfades; the logic underneath is a hard switch. No `CrossFade` call exists inside the parry block itself — the blend lives one level down, in the driver.

## 3. DYNAMIC SELECTION — what move comes from which move (Mars 14:09 Q1)

**Short answer: it is a two-stage system. Stage 1 — a gate roll decides IF a counter fires at all (agility + size/weight + momentum + difficulty + state). Stage 2 — the incoming move's class selects WHICH table, and a second roll picks the move from that table (from the defender's own moveset or a fixed list). There is no single "reversal table" — there are at least four parallel selection systems (parry block, general counter gate, hold function, double-grapple).**

### 3.1 Stage 1 — the gate roll: `GOIDLMAMLJI()` — `DFOGOCNBECG.cs:44828-45130`

Called on the ATTACKER with the defender as the argument ("does the defender counter my move?"). Guard conditions first (L44831-44847): defender must be in a counterable state (anim < 0, == 20, or 210–599), same platform, within 10 m, not already paired, defender not stunned/grounded/weapon-holding in ways that block it, etc.

The roll range (L44848-44879):

```
num2 = 150f - defender.HNFHLLJOFKI[3]        // defender's agility (stat[3])
num2 *= NPOCCMLMFCL(defender)                // size/weight ratio (below)
if (attacker.anim >= 1100) num2 /= 2f         // 1100s attack anims are MORE counterable
if (attacker.PLIFAHLHEJJ > 0f) num2 *= 2f     // attacker has momentum: LESS counterable
if (difficulty == 0 && defender is AI) num2 *= 10f
if (difficulty >= 4) num2 *= 0.9f             // (and >= 5: another 0.9x)
if (defender grounded) num2 /= 10f            // grounded defender counters MORE
if (defender holds a weapon) num2 *= 5f       // (each hand)
if (already paired) num2 /= 2f
if (defender GDIEPKEPCAJ() > 0) num2 /= 2f    // (and /3 more if attacker anim == 200)
if (KBMAFHDOBIN != 0) num2 /= 10f
HPEBJPGFHFL = PMEEFNOLAGF(0, RoundToInt(num2)) // uniform int 0..num2
if (roll > 3 || distance >= 10 || defender.DEGOPKHEKJO() != 0) return;  // NO counter
```

**The numbers:** the counter fires only on a roll of 0–3 out of 0..num2 — probability ≈ 4/(num2+1). Defender agility 80 → num2 ≈ 70 → ~5.6% per check. Agility 140 → num2 ≈ 10 → ~36%. A bigger/heavier attacker pushes num2 up (fewer counters); a smaller attacker gets countered more. This check runs repeatedly during the attack, so the per-attack chance compounds over frames.

**Size/weight factor — `NPOCCMLMFCL()` (`DFOGOCNBECG.cs:34148-34165`):**
`num = (my JNLAJNFCDHA / their JNLAJNFCDHA) × (my PMOHCLPCHDC() / their PMOHCLPCHDC())` — my size scale over theirs, times my weight over theirs. Squared if `AOANDECDAMC == 2`, cubed if `== 3` (difficulty/size setting). **Weight — `PMOHCLPCHDC()` (`Character.cs:1059-1062`):** `1f + (bodyMass + muscleMass) / 400f`. So a 100-mass wrestler weighs 1.25× a 0-mass one in this ratio.

**Stats — `HNFHLLJOFKI[7]` (`DFOGOCNBECG.cs:88`, filled at L68563 from `Character.stat[7]`, `Character.cs:55`):** `[0]` health, `[1]` popularity (110 default; `EMGGNLCKOHF()` in some modes), `[2]` **strength** (named in a Debug.Log at L51829: `"Move impact at level=" + … + " from strength=" + HNFHLLJOFKI[2]`), `[3]` **agility** (the counter-gate base), `[4]` **skill** (hold-transition probability `JCGBPCMJLJD = 0.5f + (stat[4] − 50f) / 75f` at L4996/5053; also the parry bonus rolls), `[5]`/`[6]` unresolved from the code (one feeds a per-frame accumulation at L12825, one decays with training at L2284-2292).

**Random helpers — `NAEEIFNFBBO.cs`:** `PMEEFNOLAGF(min, max)` = uniform int (inclusive); `PMEEFNOLAGF(0, 6, 1)` = 3-arg variant used for the 1-in-7 rewind roll (§6.2); `CFPJBJFFJFH(a, b)` (L719-726) = **50/50 pick between a and b** — NOT a range (this corrects the prior doc, §9.2); `AOCKLDOMEKJ(a, b, c)` = pick among three.

### 3.2 Stage 2 — the incoming-class table: `num4` in `GOIDLMAMLJI()` (L44889-44933)

The attacker's current anim id maps to an incoming class. (Anim ids 1000+ are the attack states.)

| num4 | Attacker anim id | Counter path |
|---|---|---|
| 10 | 1000–1029, 1070–1071, 1083, 1102, 1103, 1105–1107, 1121 | Parry 209, class **49** |
| 13 | 1030–1049 | Parry 209, class **50** |
| 5 | 1050–1059, 1114, 1115, 1131 | Parry 209, class **51** |
| 7 | 1060–1069, 1113, 1120 | Parry 209, class **52** |
| −1 | 1082 (facing < 90°) | Direct counter, no parry (§3.4) |
| −2 | 1089 (defender has skill 9 or 12) | Direct counter, no parry (§3.4) |
| −3 | 999, 1104, 1111, 1112, 1116–1118, 1123 | Direct counter, no parry (§3.4) |
| −4 | 1108, 1109, 1119 | Direct counter, no parry (§3.4) |
| −5 | 1125 (facing < 90°, attacker higher) | Direct counter, no parry (§3.4) |

Extra gate branches (L44995-45005): class 10/13 + **strength** roll (`Random.Range(-50f, defender.HNFHLLJOFKI[2]) > 50f`) → defender does **650 Targeted Punch** (no parry). Class 10 + **agility** roll (`HNFHLLJOFKI[4] > 50f`) → **361 Duck Right Hand** (frame 7). Class 13 + agility roll → **362 Duck Left Hand** (frame 7).

### 3.3 The parry-block tables (incoming class → counter move)

`DFOGOCNBECG.cs:68138-68216`. Base pick first: `nOLKIINBMHA = EMDMDLNJFKP.moveFront[HPEBJPGFHFL]` — the defender's **front-grapple moveset, slot = roll 1..12** (`Character.cs:97`, `moveFront[17]`; defaults: [0]=237 Underhook Facebuster, [1]=240 Suplex, [2]=263 Spear, [3]=263 Spear, [4]=295 Snap Suplex…). Then the incoming class OVERRIDES it at the parry frame:

| Incoming class (frame) | Roll | Counter move (start frame) |
|---|---|---|
| **49** (frame 49) | 0–8 | 0 → **210 Irish Whip**; 1 → **268 Arm Bar**; 2 → **269 Hammerlock**; 3 → 50/50 **208 Trade Blows / 650 Targeted Punch**; 4 + agility roll (`Random(0, HNFHLLJOFKI[4]) > 50`) → **651 Vertebreaker**; else → `moveFront[roll]` |
| **50** (frame 50) | 1–6 | 1 → **273 Hip Toss**; 2 → **299 Arm Drag**; 3 → **208 Trade Blows**; + agility roll (`Random(0, HNFHLLJOFKI[4]) > 70`) → **670 Taste Of Danger** (sub-roll 23–27); else → `moveFront[roll]` |
| **51** (frame 51) | 0–6 | 0/1 (or 1 with `HNFHLLJOFKI[4] >= 70`) → **604 Dragon Screw** (frame 14); 2 → random **246 Samoan Drop / 247 Death Valley Driver / 248 Shoulder Boulder / 249 Tornado Drop / 250 Shoulder Knee Strike**; else → `moveFront[roll]` |
| **52** (frame 52) | agility roll (`Random(50, defender.HNFHLLJOFKI[4]) > 70`) | **Roles flip: the ATTACKER does 603 Enziguri on the defender** (`ELPIOHCPOIJ.JOMGNBHDNBB(this, 603, 14f)`) — a counter to the counter |
| grounded (`LLGHFGNMCGF > 0`) | — | Roll forced to 1 → `moveFront[0]` |

**Weighting:** uniform rolls everywhere — no weighted tables. The "weighting" is in the GATE (agility/size/momentum), not in the pick. Skill (`stat[4]`) gates the bonus moves (651, 670, 604) behind threshold rolls (> 50 / > 70).

### 3.4 The direct-counter tables (no parry pose — defender just does a move)

`DFOGOCNBECG.cs:45005-45130`. These fire for the negative incoming classes:

- **−2** (anim 1089): roll 1–6 → 450 (frame −6), **452 Drag Up**, **453 Slingshot**, **460 Swing**, random **461 Spinning Toe Hold / 462 Side Leglock / 463 Figure 4 Leglock** (frame 6), **465 Powerbomb** (frame 6).
- **−3**: roll 0–5 → ≤1: random **215 Powerbomb / 216 Sitting Powerbomb** (frame 52–67); 2: random **251 Side Slam / 252 Side Backbreaker** (frame 17–24); 3: **263 Spear** (frame 13); 4: **274 Crucifix Powerbomb** (frame 52); 5: random **605 Torture Rack / 606 Reverse Shoulder Breaker / 607 Reverse Shoulder Slam / 608 Over Shoulder Neckbreaker** (frame 31).
- **−4**: roll 0–2 → ≤1: **260 DDT** (frame 15–21); 2: **286 Jumping Facebuster** (frame 13–18).
- **−1** (anim 1082): roll 0–3 → **455 Standing Ankle Lock** (frame 31), **464 STF** (frame 14), random **471 Surfboard / 472 Sideboard / 473 Romero Special** (frame 16), **356 Rolling Knee Bar** (frame 40); defender turns to face the attacker.
- **−5** (anim 1125): roll 0–5 → ≤1: 50/50 **311 German Suplex / 332 Release German Suplex** (frame 14); 2: **315 Back Suplex** (frame 17); 3: **330 Rear Choke** (frame 14); 4: **322 Sitting Roll Up** (frame 7); 5: **318 Russian Legsweep** (frame 23).

**Note the start frames:** counters start at frame 7, 13, 14, 16, 17, 23, 31, 40, 52, 52–67 — mid-timeline, at the impact/delivery portion. The setup is skipped. That is the blend-out (§2.5).

### 3.5 The hold function — a THIRD selection system

Around `DFOGOCNBECG.cs:61325-61869` (the grapple-hold dispatch; enclosing method name not recovered — the function is the hold-state handler). A roll `HPEBJPGFHFL` decides who acts in the hold: **positive = the holder acts** (e.g. roll 2 → random **261 Tornado DDT / 262 Jumping DDT** frame 19; roll 1 → **280 Hurricanrana** frame 35, with `KGJJNOHHNOK = 21f` — the rewind target, §6.2); **negative = the HELD wrestler reverses** (roll −1 → **214 Piledriver** frame 52–64; −2 → **215/216** frame 45/68; −3 → **235 Northern Lights Suplex** frame 23; −4 → **240 Suplex / 241 Brainbuster / 242 Jackhammer / 243 Front Suplex** frame 34; −5 → **260 DDT** frame 21; −6 → **272 Gutwrench Suplex** frame 24; −7 → **286 Jumping Facebuster** frame 18; −8 → **605–607** frame 24; −9 → **652 Alabama Slam / 653 Alabama Drop / 655 Dead Head** frame 20). `num == -2` breaks the hold (`NGBACNKEJJJ()`) and re-rolls 1–2 / −1–−3 for the break-out move (282 Plancha, 280 Hurricanrana).

### 3.6 The double-grapple — both grab at once

`GOIDLMAMLJI()` L44935-44955: if BOTH wrestlers are in anim 200 (grapple-clash state), neither has momentum, and a 1-in-3 roll passes → log `"Double grapple at distance"`, then 50/50 → **613 Clinch** or **217 Test Of Strength**. (Manual: "More clinches create moments of struggle, as well as an alternative to a 'Test of Strength' when two grapples meet.")

### 3.7 What "unpredictable" actually is in this code

- **Per-frame compounding:** the gate roll (§3.1) re-runs during the attack, so a long move gives the defender many chances.
- **Uniform picks from fixed tables + the defender's own moveset** — the variety comes from the tables being big (the parry block alone can produce ~20 different counters; the direct tables ~30 more; the hold table ~20 more).
- **Mid-timeline starts** make the same counter look different depending on the frame it starts at.
- **The 50/50 helpers** (`CFPJBJFFJFH`, `AOCKLDOMEKJ`) add coin-flip variety inside tables.
- **State multipliers** (momentum ×2 / ÷2, grounded ÷10, weapon ×5, difficulty ×10 / ×0.9) make the SAME situation resolve differently depending on match state.

## 4. FINISHER-REVERSAL — real system or coincidence? (Mars 14:09 Q3)

**Answer: MDickie has NEITHER WWE's coincidence NOR a "finisher move slot" — he has a third design: the finisher is a STATE, not a move. In the adrenaline state, ANY move you trigger IS your finisher. A reversal CAN therefore produce a finisher — but only if the defender is in that state when they counter. The reversal tables themselves contain no finisher-class move.**

### 4.1 The finisher is a state — the game's own words

Tutorial dialogue, `NEGAFEHECNL.cs:6886-6934` (lesson 12, steps 2–8):

- *"Of course, the most powerful move of them all is your unique finisher that you only hit when the time is right."*
- *"Every positive step in a match builds up your momentum, and once the adrenaline kicks in you become unstoppable!"*
- ***"In that state, ANY move you trigger will be your finisher — which is especially powerful and cannot be countered."*** (L6897)
- *"But if you can't wait, you could always attempt a 'premature' finisher with the TAUNT command."*
- *"But without that adrenaline, it will be difficult to pull off — and even if you succeed it will exhaust you!"*
- *"If you're feeling cocky, you can even mimmick your opponent's finisher by pressing ATTACK and RUN!"*

Manual corroboration (`Manual.txt:195`): *"Use the TAUNT command to prematurely attempt your finisher (with a high likelihood of failure)."* (`Manual.txt:773`): *"It's less likely to counter finishers but not impossible."* (`Manual.txt:1189`): *"holding taunt will eventually hit their finisher!"*

### 4.2 What the code shows

- **No finisher move slot exists.** `Character.cs:97-105` — the moveset is five arrays only: `moveFront[17]`, `moveBack[9]`, `moveGround[7]`, `moveAttack[9]`, `moveCrush[9]` (+ `taunt[4]`). There is no `moveFinisher` field. A wrestler's "finisher" is whichever move the game elevates when the adrenaline state is active — the move doesn't change, its damage/effect does, and it "cannot be countered" while in that state.
- **The state flag is momentum/adrenaline — `PLIFAHLHEJJ`.** It is nonzero during the finisher state and is read all over the reversal/failure code: it doubles the counter-gate roll range against an attacker who has it (§3.1), it pushes move timelines forward (§5.2), and it gates the rewind blocks. (The exact setter — momentum accumulation — was not traced this session; the tutorial text + the flag's uses are the evidence.)
- **The counter tables contain no finisher.** The parry-block counters (§3.3) are ordinary moves: Irish Whip, Arm Bar, Hammerlock, Trade Blows, Hip Toss, Arm Drag, Dragon Screw, Samoan Drop, Death Valley Driver, Vertebreaker, Taste Of Danger, Enziguri. The direct tables (§3.4) add Powerbombs, DDTs, Suplexes (including German Suplex 311), submissions (STF, Ankle Lock, Figure 4), and Spear. None of these is "a finisher" as a class — they are just moves. So **a reversal producing a finisher in MDickie is a coincidence of the same kind as WWE's — EXCEPT when the defender is in the adrenaline state, in which case the counter move IS their finisher by definition** (any move = finisher). That state-based version is the real system, and it is the one Bannon should copy: the reversal is a branch point, and the branch can carry the finisher state with it.
- **Finishers CAN be countered, just less likely** (manual L773) — there is no hard immunity in the counter gate for finisher moves; the "cannot be countered" line refers to moves triggered while in the adrenaline state.
- **Mimicry:** ATTACK + RUN performs the OPPONENT's finisher (tutorial L6929) — a separate input, not a reversal outcome.

### 4.3 Mars's rule for Bannon (his words, 2026-12-04 14:11 — SYSTEM RULE)

**ANY move can come out of a reversal.** MDickie's dynamic selection mixed with WWE's real animations; the reversal is a branch point, not a fixed animation. First pairing to wire + prove on video: **The Stomp → RKO** (Orton on Rollins, WrestleMania 31). 2K26 does NOT pair them — The Stomp's own reversal is "Stomp - Reversal" (motion 33994), a plain one, not the RKO. The Stomp→RKO pairing is Bannon's own. (2K26 file facts, checked by the parent: The Stomp 1/2/3 motions 33853/33003/33994, Super Stomp 45034, Springboard Stomp 42242 — Rollins signature/finisher slots; RKO 1/2/4 50426/50670/50478, RKO 3/5/6, Avalanche RKO — all with verified clips.)

## 5. MOVE FAILURE / STRUGGLE / COUNTERBALANCE (Mars 14:12)

**Short answer: there is no single "move fails" function. Failure is four different mechanisms that share one idea — the move's frame counter is a tug-of-war. Momentum pushes the timeline FORWARD; the defender's resistance rolls push it BACKWARD; a rewind target can yank it backward fast; when it hits the target, the exchange breaks and both wrestlers drop. The parry/counter system (§3) is a SEPARATE gate that runs alongside — a move can be countered (gate) OR ground down (tug-of-war) OR both.**

### 5.1 Case 1 — FAILED LIFT / DROP: you try a move or carry them and it fails, you drop them

**Trigger:** the move's timeline is being rewound faster than it advances, OR the hold function breaks the hold, OR the counter gate fires mid-lift.

- **The tug-of-war (per-move timeline blocks, dozens of sites):** during many moves, each frame has a small chance the frame counter steps BACKWARD. Example — anim **651 Vertebreaker**, `DFOGOCNBECG.cs:2916-2919`: `if (FDIDJMFDFBO < 29f && KGJJNOHHNOK == 0f && PMEEFNOLAGF(0, 6, 1) == 0) FDIDJMFDFBO -= 1f;` — a 1-in-7 roll per frame rewinds the move by 1 frame. The same pattern appears in many move timelines (the `KGJJNOHHNOK == 0f` guard is the tell — it marks "this move can be resisted"). The move visibly stalls / slides backward; if it never reaches its delivery frame, it fails and the exchange breaks.
- **The drop itself — the rewind-break in the sync block (`DFOGOCNBECG.cs:79824-79855`):** while paired (`DPHHFKLDOOG > 0`) and a rewind target is set (`KGJJNOHHNOK != 0f`), the frame counter rewinds **2 frames per update** and the rate increases (`KHFANIEOHBD += 2f` — the move visibly slows/reverses). When the frame hits the target: `FDIDJMFDFBO = |KGJJNOHHNOK|`; if the target is ≤ 0, the exchange breaks — **the partner does 201 on you, or you do 301 on the partner** (chosen by facing angle, `IOIOOCKPDHK < 90f`), i.e. the drop. **201 → immediately becomes 306 "Nip To Back"; 301 → immediately becomes 303 "Nip To Front"** (`DFOGOCNBECG.cs:5076-5082`) — both wrestlers hit the mat and kip back up. That is the visible "you drop them" beat.
- **Weight/strength in the failure:** weight enters through the counter gate (§3.1: `NPOCCMLMFCL` size/weight ratio — a heavier attacker is countered less, a lighter attacker more) and through the hold function's +/- roll. There is NO direct "strength vs weight" lift check found — no `if (myStrength < theirWeight) drop` line. The lift fails through the roll-gated rewind + the gate, not through a stat comparison at the moment of the lift. **Stamina/exhaustion:** no stamina meter was found in the failure path this session; exhaustion enters indirectly via `OIHGGHEDIFF` (stun, set to 100 by the parry strike) and the momentum flag. Mark as unverified, not absent.
- **Numbers:** rewind 1 frame on a 1-in-7 roll (Vertebreaker); rewind 2 frames/update in the sync break; rewind targets `21f` (after Hurricanrana 280 — L61629/61699/61869) or random **28–35** (`ELPIOHCPOIJ.KGJJNOHHNOK = PMEEFNOLAGF(28, 35)`, L61794) or `NIIEGJGDAAM` (L61325, value not traced).

### 5.2 Case 2 — COUNTERBALANCE: they shift weight, you start dropping them back down

**This is the tug-of-war itself, and it is the same code as §5.1 — the two directions:**

- **Forward (your lift succeeding):** when either wrestler has momentum (`PLIFAHLHEJJ != 0f`) and the frame is early (< 14), the frame counter steps forward an EXTRA frame per update (`FDIDJMFDFBO += 1f * MCJHGEHEPMD`, `DFOGOCNBECG.cs:883-886`). Momentum literally pushes the move through. The holder also turns the opponent (`GFOHEBKPJOD(NEFHMPLFOAF + 45f/135f, …)` at L875-882 — positional control while lifting).
- **Backward (their counterbalance):** the resistance rolls (§5.1) step the frame counter back 1 frame at a time, and the sync-block rewind (§5.1) yanks it back 2 frames/update once a rewind target is set. The visible result is the lift stalling, then the victim sliding back down — the "dropping them back down" Mars describes.
- **Struggle direction:** the prior doc's "struggle direction" claim was NOT pinned to a line this session. What the code shows is: the held wrestler's struggle is expressed as ROLLS (the rewind rolls + the hold function's +/- roll), not as a directional input read in the wrestler update. Direction DOES matter elsewhere: facing angles gate outcomes (`IOIOOCKPDHK < 90f` chooses 201 vs 301; `num4 == -1`/`-5` require facing < 90°; the turn calls `LerpAngle` the bodies into position). **Honest status: "struggle direction" as an input mechanic is unverified in v1.8.0 — the code shows roll-gated resistance + facing gates, not a direction-matching struggle. Do not repeat the old claim without the trace.**
- **Size/skill in the counterbalance:** size/weight via `NPOCCMLMFCL` (§3.1); skill via `stat[4]` in the hold-transition probability (`JCGBPCMJLJD = 0.5f + (stat[4] − 50f) / 75f`, L4996/5053) and the parry bonus rolls (§3.3).

### 5.3 Case 3 — MID-LIFT REVERSAL: you lift, they reverse you mid-way, you drop and they hit a move on you

**Code path:** the general counter gate `GOIDLMAMLJI()` (§3.1) runs during attacks INCLUDING lifts — and **lifts are MORE counterable: `if (NLDPMDNKGIC >= 1100) num2 /= 2f`** halves the roll range, roughly doubling the counter chance. The three parry-entry sites (§2.3) include two INSIDE move timelines at frame 28 (Samoan Strike 649, Targeted Punch 650) — the reversal fires mid-move, not just at the start. When it fires mid-lift:

1. The defender performs parry 209 on the attacker; the attacker is forced onto the Receive clip at the shared frame (§2.3).
2. At parry frame ≥ 7 the roll picks strike or a counter move (§2.5); the counter starts mid-timeline (frame 7/13/14…).
3. The attacker drops (the rewind-break 201/301 → nip-ups, §5.1) and becomes the receiver of the defender's counter.

**Which counter move:** the full tables in §3.3 (parry) and §3.4 (direct). Notable mid-lift-flavoured counters: the −5 class (anim 1125) can produce **311 German Suplex / 332 Release German Suplex / 315 Back Suplex** — a suplex as the answer to a lift. The hold function's negative rolls (§3.5) produce Piledriver, Brainbuster, Jackhammer, DDT as reversals out of a hold.

### 5.4 Case 4 — MUTUAL FALL: you BOTH just fall down

**No single "both fall down" function was found. The mutual-fall beat is produced by three separate mechanisms:**

1. **The rewind-break (§5.1):** when the exchange breaks via 201/301, BOTH wrestlers go down — one to 306 Nip To Back, the other to 303 Nip To Front — then both kip up. This is the closest match to "you both just fall down": the lift fails catastrophically and both bodies hit the mat.
2. **The double-grapple (§3.6):** both in anim 200 → 50/50 → 613 Clinch or 217 Test Of Strength. A struggle, not a fall — but it is the "both at once" outcome when both initiate.
3. **Double KO (manual):** `Manual.txt:1685` — *"Double KOs eliminate both wrestlers simultaneously and declare the match a draw if necessary."* Simultaneous elimination, not a lift failure.
4. **A 1-in-101 branch** (`DFOGOCNBECG.cs:53339`): while the partner is in anim 201 or 301 (the fall states), a `PMEEFNOLAGF(0, 100) == 0` roll returns 1 from an availability check (the enclosing function was not fully traced — likely "can this wrestler be attacked/pinned right now"). A rare event tied to the fall states, not the fall trigger itself.

**Honest gap:** the exact "both just fall down" trigger Mars describes — a random mutual collapse during a lift/carry — was NOT pinned to one line in v1.8.0. The rewind-break (both down, both nip up) is the best-supported mechanism; whether there is a separate mutual-fall roll (e.g. inside the carry state) needs a runtime trace or the 1.8.1 diff. Do not present the rewind-break as the confirmed answer to case 4 — it is the leading candidate.

### 5.5 How the four cases connect to the parry/counter system

- **Same family, different gates.** The parry (209) and the direct counters are outcomes of the counter GATE (`GOIDLMAMLJI`, §3.1). The tug-of-war/rewind is a SEPARATE mechanism that runs inside move timelines + the sync block. A move can be countered (gate fires) OR ground down (rewind wins) OR both in sequence (gate fires mid-rewind, or rewind follows a failed counter).
- **The hold function (§3.5) is the bridge:** one roll decides holder-acts vs held-reverses, and it sets rewind targets (`KGJJNOHHNOK = 21f`) as a side effect — the two systems touch there.
- **Momentum (`PLIFAHLHEJJ`) is the shared currency:** it makes you harder to counter (gate ×2), pushes your timeline forward (tug-of-war), and in the adrenaline state makes ANY move your finisher (§4).
- **Newest vs v1.8.0 for these four cases:** UNKNOWN from code — the 1.8.1 changelog lists "improved AI" and "bug fixes & balancing" with no detail, and the APK is not in hand. The changelog's "Sudden Death" (tied Most Falls Wins) is the only new match mechanic. The four cases must be re-checked against the 1.8.1 decompile once the browser step (§1.3) lands.

## 6. HIS OTHER WRESTLING STUFF — inventory (Wrestling Empire is the priority; the rest follows)

| Game | Current version | In hand? | Source / route | Status |
|---|---|---|---|---|
| **Wrestling Empire** | **1.8.1** (Android Oct 23 2026; iOS Nov 14 2026; Steam still 1.8.0) | v1.8.0 full decompile ✅; 1.8.1 ❌ | 1.8.1 APK via Uptodown (browser step, §1.3) | §1, §7 |
| **Wrestling Revolution 3D** | Steam build 10481592 (Feb 5, 2023); mobile v1.750.64 | ❌ no code | Steam app **665330**, depot **665331** (48.90 MiB, Windows) — Steam route needs the Oracle VM (Steam downloads don't work on this VM); mobile APK is the same mirror route as §1.3 | GAP — not pulled this lane; same engine family, older codebase |
| **Wrestling Revolution 2D** | Steam (Jun 2021) | ❌ | Steam app **673910**, $4.99 | GAP |
| **Wrestling Revolution (2D mobile)** | v2.150.64 | ❌ | Mobile APK mirrors | GAP |
| **Wrestling MPire 2008** (Career + Management Editions) | 2008, Blitz3D | ✅ **source held, verified** | `~/workspace/godwithin-sources/sources/mdickie/extracted/sourcecodes/wmpire_code.zip` — `Gameplay.BB`, `MOVES.BB`, `ANIMS.BB`, `AI.bb`, `VALUES.BB`, `Booking.bb`, `CREATE.BB`, `MENUS.BB`, `PROMOS.BB`, `Props.bb`, `news.bb`, `subs.bb` | No reversal system — just "Reverse X" named moves (per prior doc; spot-check the MOVES.BB names when the coordinator needs it) |
| **Wrestling MPire Remix: Career Edition** (2011) | — | ❌ | — | GAP |
| **Weekend Warriors MMA** (2015) | v1.240.64 | ❌ | Same engine family, MMA not wrestling | Out of scope except shared engine code |
| **Booking Revolution** (2013) | merged into Wrestling Revolution | ❌ | — | GAP |
| Non-wrestling MDickie (Hard Time, School Days, Old School, etc.) | — | ❌ | — | Out of scope except shared engine code |

**No public decompile exists for WR3D/WR2D/MPire-Remix either** (same GitHub/community search as §1.2 — hits are WE mods only). The pull order if the coordinator wants them: WR3D Steam depot 665331 (48.9 MB, small) via the Oracle VM, then the mobile APKs via the §1.3 mirror route.

## 7. DIFF newest (1.8.1) vs v1.8.0 — reversals / grapple / blending / animation

**From changelogs only (APK not in hand — this is NOT a code diff):**

- Android compatibility, improved advertising — no gameplay effect.
- **Sudden Death for tied Most Falls Wins matches** — new match-resolution rule; no reversal/grapple code named.
- The new van breaks properly — prop/physics fix (vehicle prop).
- Improved AI, bug fixes & balancing — unspecified; COULD touch the gate-roll numbers (§3.1) or the rewind rolls (§5.1), but nothing in the changelog names reversals, grapples, blending, or animation.
- **No reversal / grapple / blending / animation-system change is listed.** The reasonable inference is the systems in §2–§5 are unchanged in 1.8.1 — but that inference is only as good as the changelog. **The code-level diff is owed once the §1.3 browser step lands** (decompile 1.8.1, diff `DFOGOCNBECG.cs` / `MBLIOKEDHHB.cs` / `NAEEIFNFBBO.cs` against v1.8.0, and re-run the §2–§5 line refs).

## 8. WHICH FILES ANSWER WHICH ENGINE QUESTION (for the complete-engine coordinator, agent 72237d9c)

| Engine question (coordinator) | File(s) | What to take from it |
|---|---|---|
| How to blend one move into another / into a reversal | `DFOGOCNBECG.cs:33133-33300` (`FEACEIIIAHK`), `MBLIOKEDHHB.cs:1967-2060` (`NNEMALOMALN`), `MBLIOKEDHHB.cs:280-330` (clip-length + blend tables) | Phase-matched `Animator.CrossFade` with a computed duration (avg of the two clips' per-frame normalized lengths × rate × decaying 1.5→0.5 weight, framerate compensation). Build the Bannon equivalent as: hard logic switch + computed crossfade in the animation driver, NOT authored per-transition blends. |
| How to pair two bodies in one move | `DFOGOCNBECG.cs:79824-79855` (sync block), `MBLIOKEDHHB.cs:1967+` (Execute/Receive pairs) | Performer on slot N, partner on N+1, same start frame; pairs share clip length. |
| How to decide IF a reversal fires | `DFOGOCNBECG.cs:44828-45130` (`GOIDLMAMLJI`) | Gate roll ≈ 4/(num2+1) with num2 = 150 − defender agility, scaled by size/weight ratio, momentum, difficulty, grounded/weapon/paired state. |
| How to decide WHICH counter comes out | `DFOGOCNBECG.cs:68108-68236` (parry tables), `44889-44933` (num4 classes), `45005-45130` (direct tables), `61325-61869` (hold table) | Incoming-class → table → uniform roll → move from defender's moveset or fixed list; counters start mid-timeline. |
| How to do "any move out of a reversal" (Mars's rule) | §4 + `NEGAFEHECNL.cs:6886-6934` (finisher-state tutorial) | Reversal as a branch point; finisher as a STATE (adrenaline) in which any move is the finisher; first Bannon pairing Stomp→RKO (2K26 motions: Stomp 33853/33003/33994, RKO 50426/50670/50478). |
| How to make moves fail / struggle / drop | `DFOGOCNBECG.cs:79824-79855` (rewind-break), `2916-2919` + timeline rewind rolls, `883-886` (momentum push), `5076-5082` (201/301 → nip-ups), `61325-61869` (hold dispatch) | Frame-counter tug-of-war: momentum pushes forward, resistance rolls push back, rewind target breaks the exchange into a drop + kip-up. |
| How a wrestler's stats/weight feed all of the above | `Character.cs:55` (`stat[7]`), `Character.cs:97-105` (movesets), `Character.cs:1059-1062` (`PMOHCLPCHDC` weight), `DFOGOCNBECG.cs:34148` (`NPOCCMLMFCL`), `DFOGOCNBECG.cs:68563` (stat fill) | stat[2] strength, [3] agility, [4] skill; weight = 1 + (bodyMass + muscleMass)/400. |
| Move names for every id in the tables | `MBLIOKEDHHB.cs:359-1965` (`DDIJBPJLEBF`, 397 named moves, ids 208–1366) | The name table — use it, don't guess names. |
| What the 2008 game did (baseline) | `~/workspace/godwithin-sources/sources/mdickie/extracted/sourcecodes/wmpire_code.zip` (`MOVES.BB`, `Gameplay.BB`, `AI.bb`) | No reversal system — "Reverse X" named moves only. The reversal/counter machinery is a Wrestling Empire-era invention. |

## 9. CORRECTIONS to the prior reversal base (`bannon-move-variation/revision/d-reversal-systems.md`)

1. **"No animation crossfade exists — grep CrossFade in DFOGOCNBECG.cs returns nothing" — WRONG.** `CrossFade` is at `DFOGOCNBECG.cs:33230` (the per-frame driver) and `GGKBLABCJFN.cs:1983` (props/furniture driver, clip "Take 001"), plus `World.cs` L539/1925/4896 (cage/ring/rope animators). The prior grep must have missed it. The correct statement: no CrossFade inside the PARRY BLOCK — the blend lives in the driver.
2. **"Blending is hard anim-id switches, no crossfade" — HALF WRONG.** The logic switches hard; the visual is a phase-matched CrossFade on every change (§2.1). The blend is real, computed, and universal.
3. **`CFPJBJFFJFH(208, 650)` is NOT "random move 208–650".** `NAEEIFNFBBO.cs:719-726` — it is a 50/50 pick between the two arguments (208 Trade Blows / 650 Targeted Punch). The "random any move" branch does not exist in the parry tables.
4. **The counter system is much bigger than the parry block.** The prior doc covered only the parry tables (§3.3). The general gate (§3.1), the direct-counter tables (§3.4), and the hold dispatch (§3.5) are separate, parallel systems with ~50 more counter outcomes — including German Suplex, Powerbombs, DDTs, and submissions as reversals.
5. **Parry entry is via `JOMGNBHDNBB(this, 209)` at three sites** (§2.3), not a direct anim set — and the entry roll is at frame 28 of the attacker's move timeline (Samoan Strike 649 / Targeted Punch 650), plus the general gate.
6. **Anim 209 has no move name** (not in `DDIJBPJLEBF`'s 397 names) — it is a system anim. Anim 617 (whose timeline contains the parry pose at frames 31–36) is **Leapfrog**.
7. **"Struggle direction" as an input mechanic is UNVERIFIED** (§5.2) — the code shows roll-gated resistance + facing gates, not a direction-matching struggle. Do not repeat the old claim.

## 10. STATUS + WHAT IS OWED

- **Done this lane:** current version established (1.8.1, mobile-only); already-done search (no public 1.8.1 decompile); v1.8.0 blending mechanism answered precisely with file/line refs (§2); dynamic selection tables fully decoded (§3); finisher-reversal answered — state, not move (§4); move failure / struggle / counterbalance decoded as far as the code goes, with the honest gaps marked (§5); other-games inventory (§6); corrections to the prior doc (§9).
- **Owed — the one browser step (§1.3):** live-browser click on `https://wrestling-empire.en.uptodown.com/android/download` → 1.8.1 XAPK (~287 MB) → unpack → decompile `Assembly-CSharp.dll` with ilspycmd → diff vs v1.8.0 → re-verify §2–§5 line refs + the §5.4 mutual-fall trigger + whether "improved AI" touched the gate-roll numbers.
- **Owed — follow-on pulls (not this lane's blocker):** WR3D Steam depot 665331 via the Oracle VM; WR2D (673910); MPire-Remix; WR 2D mobile. Same engine family, older code — pull only if the coordinator asks.
- **Files in this workdir:** `REPORT.md` (this file), `venv/` (gpapi, dead end — anonymous login fails), `dl_play.py` (failed at login), `uptodown-page.html`, `steamdb-history.html`, `apkfab.html`, `apkmirror.html` (scrape evidence for §1.3).
- **Rules observed:** pre-made parts first (built from the held v1.8.0 decompile + manual + MPire source; named the existing work); verified before claiming absence (ran the GitHub/community/disk searches myself; the 1.8.1 "not in hand" claim rests on the failed download attempts listed in §1.3, not on a report); study/teardown only — no code copied verbatim, only paraphrased mechanics with refs; no other lane's workdir touched.
