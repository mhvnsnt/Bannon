# WE 1.8.1 native analysis — (d) tug-of-war / rewind numbers, (f) mutual-fall trigger

Workdir `~/workspace/mdickie-181-native/`. libil2cpp.so (Unity 6000.3.25f1, metadata v39).
Address scheme: method_map.csv gives VAs; file offset = VA − 0x4000. All VAs below are
virtual addresses, verified by raw BL scan (adis.py) — never by ISIL names or ordinals.

## 0. Field map (wrestler offsets, all confirmed by use)

| offset | name (1.8.0) | role |
|---|---|---|
| 0x178 | FDIDJMFDFBO (float) | frame counter |
| 0x17c | (float) | per-frame accumulator / rate-ish value, reset to 0 in many blocks |
| 0x170 | (int) | current anim id |
| 0x28 | (ptr) | partner wrestler |
| 0x47c | (int) | paired flag (>= 1 = paired) |
| 0x3c | (int) | per-wrestler state machine (gate branches on ==1, ==-5, ==-6) |
| 0x41c | FBLGKBJIABL (float) | momentum / finisher flag |
| 0x4b4 | AKKCBDILHNL (float) | **rewind target** |
| 0x4b8 | CKIJFACIBAA (int) | sync anim id (performer) |
| 0x4bc | NGPLNNHHPDI (int) | sync anim id (partner, = [0x4b8]+1) |
| 0x4c0 | KPJOIJLNOPG (float) | sync frame (performer) |
| 0x4c4 | (float) | sync frame (partner, usually = [0x4c0]) |
| 0x4c8 | KHFANIEOHBD (float) | **sync rate** |
| 0x49c | BJBIJFHBJPI (float) | NEW in 1.8.1 — see §6 |

Static object behind the per-frame factor and the random scale: GOT slot VA 0x328CF78 →
object → `[0xB8]` → sub-object with floats at `[0x18]` (per-frame factor, added to the
frame by the push; doubled and subtracted by the sync rewind) and `[0x1C]` (k, scales
mode-1 random max). Both are runtime statics; neither value is recoverable from file bytes.

## 1. Random helper FIIPCPLKKFF (VA 0x164F60C) — decoded from its own body

- Args (w0=min, w1=max, w2=mode).
- Mode 0: `Random.Range(min, max+1)` — uniform min..max inclusive.
- Mode >= 1: max is multiplied by runtime static k (`[0xB8,#0x1C]`), rounded
  (banker's-ish frintp/frintm ±0.5 handling), then `Random.Range(min, max_eff+1)`.
- Consequence: `(0,6,1)==0` is 1-in-7 **only if k==1.0**; `(0,100,1)==0` is 1-in-101
  only if k==1.0; `(0,300,1)` is 1-in-301 only if k==1.0. k is NOT recoverable from
  the file. Report odds with the k==1.0 caveat.

## 2. Momentum push — CONFIRMED, repeated pattern, bound changed

Shape, repeated in HEJFBBHEIKK, MFCFOFMCJHE, DKDOHGKDHMB, GJDKLJKAACB (dozens of sites):

```
if (self[0x41c] != 0  OR  partner[0x41c] != 0)   // "either" form; some sites are partner-only or self-only
  if (frame <= BOUND)                            // BOUND is a per-move constant
    if ([0x4b4] == 0)                            // no rewind target set
      frame += static[0x18]                      // one extra frame per update
```

Verified site: MFCFOFMCJHE VA 0x169D630–0x169D6CC, in the anim-647 block.
`[x22]` there is a cached pointer to the partner field (prologue: `str x8,[x22,#0x28]!`
makes x22 = &this->[0x28]); the flag read is the PARTNER's `[0x41C]`.
Bound at this site is exactly **11.0** (`fmov s0, #11.0` at VA 0x169D674).
**Change vs 1.8.0:** 1.8.0 said frame < 14; the verified 1.8.1 site uses frame <= 11.
Other sites' bounds were not individually read (the bound is a per-move constant);
the shape is identical everywhere.

## 3. Resistance rewind (1-in-7) — CONFIRMED, exactly one site, same move as 1.8.0

MFCFOFMCJHE VA 0x169ED30–0x169ED44, in the **anim 651 (Vertebreaker)** block
(guard `cmp w8,#0x28B` at VA 0x169ECC0; next guard anim 652 at 0x16A0088):

```
frame = [x19,#0x178]
if frame >= 29.0: skip
if [x19,#0x4B4] != 0.0: skip
if FIIPCPLKKFF(0,6,1) != 0: skip
frame = frame + (-1.0); store
```

Identical to 1.8.0 (Vertebreaker 651, frame<29, target==0, 1-in-7, −1 frame).
The 1-in-7 holds only if k==1.0 (§1).

The other six (0,6,1) sites are a **drain, not a rewind**: roll==0 →
`OOOOOLANMELI(-0.5)` (VA 0x17680E4), i.e. a small health/stamina drain.
Sites: HEJFBBHEIKK 0x168D230, 0x1694940, 0x16953A0; MFCFOFMCJHE 0x169FC08, 0x16A1A20;
OMGJLKBNOFO 0x18017B0 (amount computed via a helper call, not literal −0.5).
No (0,6,0) rewind exists: the only other roll-gated frame−=1 in the class is
CLMHMJEGOAD VA 0x17E9E6C with roll (20,23,0) and no target guard.

## 4. Rewind-target writers — all confirmed

### 4a. Gate ADNFNNMKIBJ (VA 0x17FD924) — the 21.0 and 28–35 targets

- ×3: `[partner,#0x4B4] = 21.0` (`mov w8,#0x41A80000; str w8,[x20,#0x4B4]`,
  VAs 0x17DFD8/0x17FEACC/0x17FFE8C), when partner state `[x20,#0x3C]==1`, after
  `FHNBHPNFAPH(partner, self, 280, 31.0 or 35.0)` — **Hurricanrana 280 → target 21.0**.
  CONFIRMED as in 1.8.0.
- ×1: `[self,#0x4B4] = (float)FIIPCPLKKFF(28,35,0)` (VA 0x17FF828, result stored at
  0x17FF894), when partner state `[x20,#0x3C]==-5`, after
  `FHNBHPNFAPH(self, partner, 211, 45.0)`. Mode 0 → exactly uniform 28–35, no k caveat.
  CONFIRMED as in 1.8.0.

### 4b. ELBANEDONKL (VA 0x1783BB4) — the lift/resistance resolver that SETS the target

Signature (this, partner, intArg w2, floatArg s8). Guards (all must pass):
static field `[x8,#0x20]==50`; `[this,#0x10]>=1`; `[this,#0x47C]>=1`;
`[this,#0x184] > 5.0`; `[this,#0x4B4]==0.0` (no target already set).
Lift value: array element `[this,#0xD0][2 or 3, chosen by s8>0]` + 111.0 −
`[partner,#0xD0][3]` − 0.109375, ×10, × `LAGMDINLGKA(partner)` (VA 0x17771B8),
×0.75 if EITHER wrestler's [0x41C]!=0, ×2 if `[this,#0xCC]>0`, ÷10 or not by
`[partner,#0xCC]`, ×2 if `[partner,#0x250]!=0`, difficulty multipliers on s9,
then s0 = 0.25×s9 (or s9), clamped to >= 2×intArg; w22 = RoundToInt(s0);
roll `FIIPCPLKKFF(0, w22, 1)`; success iff roll <= intArg.
Further guards: `HKEPFGFHCFC` on partner != 0, `[partner,#0x41C] >= 0`,
`POKBGDHKKDP(partner args) >= 1`, both `[0x3E8]==0`.
On success: `[this,#0x4B4] = s8` (the float arg — the rewind target); BOTH
wrestlers' [0x41C] cleared to 0; `[partner,#0x4A4]=0`; [0xC8] transfer.
70 call sites, almost always sequential pairs (N, X) then (M, −1.0): the first
tries to set a positive target X; the second is blocked by the `[0x4B4]==0` guard
if the first succeeded, and if the first failed its roll the second may set
target −1.0 (a break target — see §5). Example DKDOHGKDHMB frame==15:
`(10, 5.0)` then `(5, −1.0)`. Distribution (intArg, floatArg): (5,−1) ×15,
(1,−1) ×12, (10,None) ×5, (3,−1) ×4, (6,−1) ×3, (15,inf) ×3, (15,26.0) ×3,
(10,5.0) ×2, (21,19.0) ×2, (21,inf) ×2, (2,3.0), (6,54.0), (18,31.0),
(5,11.0/7.0/8.0/2.0), (21,13.0), (0,−1) ×1 each ("None"/"inf" = parser
artifacts — s0 loaded outside the 26-insn window).

### 4c. Clear

HLKABGPKNFM clears `[0x4B4]=0` after the break resolves (VA 0x182118C).

## 5. The sync block — CONFIRMED in HLKABGPKNFM (VA 0x1820FB4, 231 insn)

This is the per-frame update dispatcher. Entry zeroes the 16 sync bytes
`[0x4B8..0x4C7]`, then dispatches by anim range to the timeline methods:
anim <300 → DKGFNCAHKIO + DKDOHGKDHMB + GJDKLJKAACB + MFCFOFMCJHE;
300–399 → HEJFBBHEIKK; 400–499 → 0x17B6E10; 500–549 → DNCLKEKMFIJ;
550–599 → 0x1834918.

### 5a. Rewind (VAs 0x1821014–0x1821080)

Runs when anim < 200, paired (`[0x47C]>=1`), and target set (`[0x4B4]!=0`):

```
[0x4C8] = [0x4C8] + 2.0                                  // rate += 2
frame   = frame - 2 * static[0x18]                       // rewind 2 frames per update
if frame <= target: frame = |target|
  if target > 0: clear target, done
  else: BREAK                                            // target <= 0
else (frame > target):
  if frame > 0: keep rewinding next update
  if frame <= 0 and target < 0: frame = |target|, BREAK
```

**Changes vs 1.8.0:** the 2-frame rewind is `2 * static[0x18]` (per-frame factor),
not a literal 2.0; the rate increment lands on [0x4C8] (the sync rate).

### 5b. Break (VAs 0x1821084–0x18210C0)

```
angle = ENLKFBDBKNO(partner, [self,#0x48], [self,#0x50])   // VA 0x1777B6C, facing angle
if angle < 91.0: partner.FHNBHPNFAPH(self, 201, -5.0)       // partner does 201 on you
else:            self.FHNBHPNFAPH(partner, 301, -5.0)       // you do 301 on the partner
[0x4B4] = 0
```

**Changes vs 1.8.0:** facing threshold is exactly **91.0** (0x42B40000), not 90;
the break pairs the fall anim at frame **−5.0** (not 0.0). The facing function is
`KFHLBCLAEBF.ENLKFBDBKNO(float,float)` (VA 0x1777B6C, returns float; calls
BJCNJLKNKKL VA 0x16507C8).

### 5c. Sync write (VAs 0x1821190–0x18212E0)

If `(float)[0x4B8] + [0x4C0] > 0`:
- Self layer-0 arrays: anim = [0x4B8], frame = [0x4C0], rate = [0x4C8].
- If [0x4BC]==0 and [0x4C4]==0: [0x4C4] = [0x4C0], [0x4BC] = [0x4B8]+1.
- Partner layer-0 arrays (if paired): anim = [0x4BC] (= N+1), frame = [0x4C4],
  rate = [0x4C8]. **This is the pairing rule: performer anim N, partner anim N+1,
  same rate.**
- Third participant: if anim in [600,650) and `[0x484]>=1`, the `[x19,#0x30]`
  object gets anim = [0x4B8]+2, frame = [0x4C0], rate = [0x4C8].
  (**Change vs 1.8.0:** the range check is anim ∈ [600,650), not 550–599.)
- Anim 23 at frame 107.0 forces rate 5.0 on both (`[0x1B0]` elem0 = 5.0) —
  identical to 1.8.0 (anim 23, frame 107, rate 5).

Timeline blocks set the sync fields per frame-range, e.g. anim 311 (German Suplex)
in HEJFBBHEIKK: frame [0,6] → [0x4B8]=21, [0x4C0]=22.0, [0x4C8]=4.0;
[7,13] → 21/138.0/4.0; [14,22] → 21/23.0/5.0. DKGFNCAHKIO anim 204:
[0x4B8]=5, [0x4C0]=21.0, [0x4C8]=6.0; frame>=0 → [0x4C8]=min(frame/20+10, 30).

## 6. New field 0x49C (BJBIJFHBJPI) — does NOT participate in rewind/sync

Only 9 accesses in the class, all in PLPDFMBBIAE (str 0x1796558; ldr 0x1796974,
0x1796D80, 0x1796F9C), IFDAOOGPOOP (str 0x17B8E34, ldr 0x17B9040, str 0x17B9498),
OEPFLIMKGED (str 0x17EC150), DDPABEIBFGB (ldr 0x17EDCB0). Zero accesses in
HLKABGPKNFM, DNCLKEKMFIJ, DKGFNCAHKIO, KJCPCNJPOMI, the gate, HEJFBBHEIKK,
MFCFOFMCJHE. What it holds: the return value of the World helper
`DCNFBOBFCDA.CPLAGCEJMKK(float,float,float,float)` (VA 0x1650208), called with
position components ([0x48], [0x50] and a second point) — a spatial value
(distance/angle between two points). It sits next to [0x4CC]/[0x4D0], which hold
sibling spatial values in the same blocks. Report only this: a position-derived
float, unrelated to rewind/sync.

## 7. Other frame mechanics found (tug-of-war-adjacent)

- DKDOHGKDHMB VA 0x16D2BE0 (anim 620/237, frame<21): `frame = ([0x4B4]==0 ? 21.0 : -1.0)`
  via fcsel — a target-gated frame snap, not a roll rewind.
- PFGKCDIMIMI VA 0x16B5344: frame −= 2.0 when a computed angle <= 91.0 — NOT the
  sync rewind (no target gate). It is the ONLY other −2.0 frame write in the class.
- FNCAIOBKNCD VA 0x16FD0C8/0x16FE5D4: frame −= 1.0 when frame>=52/47 and a facing
  check == 0. MOKKNLFCEHB VA 0x17E6240: frame==69.0 and `[0x18C]==1` → frame += 1.0.
- MFCFOFMCJHE VA 0x16A0EB0: frame := 1000.0 (move-end sentinel) after OOOOLANMELI(−1.0).
- DKGFNCAHKIO 201 branches (VA 0x177B600+): ROLL-gated, not target-gated —
  `FIIPCPLKKFF(0,300,1)` (1-in-301 if k==1.0) stored to `[0x3C]`; ==1 + stat gate
  `|[0x424]| <= [0x428]` → SELF does 201; ==2 + partner's stat gate → unlink then
  PARTNER does 201; otherwise → unlink, partner does 201, re-pair, `JNPNJKIOPCM()`.
  Both branches use anim 201 — no 201-vs-301 split by facing angle here (that split
  lives only in the §5b break).
- DKGFNCAHKIO 1-in-101 branches: (0,100,1)==0, frame>20, `PIMMIKJOCEE(...)==69`
  (mutual-availability check, Character VA 0x14B8C2C) → `CHMKEONANPP(205, 0.0)` (×2
  sites); with `PAIGLHONFLO(9)>=1` and `(12)>=1` on both → `CHMKEONANPP(203, 0.0)`.
  Related (0,200,1) branches → 202 (frame 84.0), 204, 206 (frame −6.0).
  Anim 202/203/204/205/206 identities not established.
- FHNBHPNFAPH (VA 0x176982C) pairing targets seen: 201 (DKGFNCAHKIO ×3,
  NGPOGIFCKGK ×1), 301 (HEJFBBHEIKK ×2, NGPOGIFCKGK ×1, HLKABGPKNFM ×1),
  306 (MFCFOFMCJHE ×2), 305 (MFCFOFMCJHE ×2), 307/207 (NGPOGIFCKGK),
  318/328/336/337/325/338 (LFBDOGBCBDL), 263/290, 267/288 (MFCFOFMCJHE),
  611/613 (MFCFOFMCJHE, 50/50), 217 (LFBDOGBCBDL, 1-in-2), 202/203, 520, 211, 280.
  FHNBHPNFAPH sets partner anim to −1 and this to the given anim; it does NOT
  clear [0x4B4].
- Anim 656 block (MFCFOFMCJHE VA 0x16A1380+): sync anim 39 when
  partner[0x4A4]−1 <= 3; 1-in-101 roll → `[0x18C]=rand(−1,1)`; pairings 263/290,
  267/288 (50/50), 306 (frame 7.0), 305 (×2, frame 0.0); then unlink,
  `CHMKEONANPP(1193, 0.0)`, partner gets random anim 802/803, `[0xBC]=200.0` both.
- Anim 201's own block (DKGFNCAHKIO VA 0x1778968+): frame<=0 → sync fields from
  data tables, rate 5.0/8.0; frame>0 → get-up-and-move (distance via CPLAGCEJMKK,
  rate = 1.5/distance, sync fields from tables by [0x17C] thresholds). No 306
  transition inside the block.

## 8. The 201/301 → nip-up mapping — NOT reproduced as in 1.8.0

- 306 IS paired in 1.8.1 (MFCFOFMCJHE anim-656 block, ×2, frames 7.0 and 0.0);
  305 IS paired (same block, ×2, frame 0.0).
- **303 appears NOWHERE** as a FHNBHPNFAPH/CHMKEONANPP target in the whole class
  scan; no CHMKEONANPP(303/305/306) anywhere; no direct `[0x170]` write to
  306/303 in DKGFNCAHKIO or MFCFOFMCJHE.
- No 306 pairing exists inside DKGFNCAHKIO's anim-201 block, and no 303 pairing
  exists anywhere. The 1.8.0 "201 → immediately 306; 301 → 303" chain does NOT
  hold in 1.8.1 as a direct transition. The nip-ups 305/306 exist but are paired
  from anim 656's block, not from 201/301.

## 9. (f) Mutual-fall verdict — NO single confirmed trigger

Candidates checked, all by raw disassembly:

1. **Rewind-break (§5b) — leading candidate, and the ONLY mechanism that puts
   wrestler(s) on the mat out of a lift.** When the target hits <= 0, the exchange
   breaks: one wrestler starts 201 (fall to back) or 301 (fall to front) at frame
   −5.0, the other is set to anim −1 by FHNBHPNFAPH. This is the only path where a
   failed/resisted lift ends on the mat instead of the move completing. BUT it is
   NOT confirmed as a mutual fall: (a) the 1.8.0 "both nip up" half does not verify
   — no 303 target exists, no direct 201→306 transition was found (§8); (b) what
   anim −1 does for the non-201/301 wrestler was not traced; (c) the 201 wrestler's
   own block runs a get-up-and-move sequence, not a kip-up pairing.
2. **Double-grapple 613/217 — present, but move starts, not falls.** 613 paired via
   50/50 (IBINGGLOJAH 611/613) in MFCFOFMCJHE; 217 paired via 1-in-2
   (FIIPCPLKKFF(0,1,0)==0) in LFBDOGBCBDL VA 0x1822678. No fall attached.
3. **Double KO — no code trigger found in the wrestler class.** It is a match-end
   condition (simultaneous elimination), not a lift-failure path; no single
   trigger was located. Not traced further — out of the lift-failure scope.
4. **1-in-101 branches — traced, lead to anims 205/203/202/204/206, not a fall.**
   (DKGFNCAHKIO, gated on PIMMIKJOCEE==69 and frame>20; see §7.)
5. **DKGFNCAHKIO roll-gated 201 branches — a separate tug-of-war resolution**
   (1-in-301 per wrestler + stat gate), not target-hit-gated, not a mutual fall.

**Verdict:** no single confirmed mutual-fall trigger exists in 1.8.1's code. The
rewind-break is the closest mechanism — it is the only lift-failure path that ends
with wrestler(s) down on the mat — but the "both down, both nip up" story from
1.8.0 does not verify: 303 is gone, 201→306 is not a direct transition, and the
partner's anim-−1 behaviour is untraced. If a mutual fall is observed in-game, the
rewind-break is where to look first, with anim −1 and the anim-656 block (which
pairs both nip-ups 305/306) as the two open threads.

## 10. Numbers that could NOT be recovered (and why)

- **k (mode-1 random scale) and static[0x18] (per-frame factor):** runtime statics
  in the GOT 0xF78 object's `[0xB8]` sub-object (`[0x1C]` and `[0x18]`). Their
  values live only in a running game's memory; the file carries no literal.
  Every mode-1 odd (1-in-7, 1-in-101, 1-in-301) is therefore reported as
  "1-in-N if k==1.0".
- **Per-site push bounds:** only anim 647's bound (11.0) was read directly; other
  push sites share the shape but carry per-move constants that were not each read.
- **Anim 202/203/204/205/206 identities** (the 1-in-101/1-in-201 targets) and
  **anim −1 behaviour** (the partner's state after a rewind-break pairing):
  not traced; they need the clip-name table / further timeline reads.
- **[0x424]/[0x428]** (the stat gate in the DKGFNCAHKIO 201 branches) and
  **x22 in DKGFNCAHKIO** (the object behind the 201-branch stat reads): not pinned.
- **NIIEGJGDAAM** (the third rewind-target source in 1.8.0): not traced in 1.8.1;
  the gate + ELBANEDONKL cover the 21.0 and 28–35 sources.

## 11. What changed vs 1.8.0 — summary

- Momentum push bound: 14 → **11.0** at the verified site (per-move constants elsewhere).
- Sync rewind: 2 frames/update now expressed as `2 * static[0x18]`, not literal 2.0.
- Break facing threshold: 90 → **91.0**; break pairs the fall at frame **−5.0**.
- Third participant: anim range [600,650), not 550–599 (per the HLKABGPKNFM check).
- Rewind targets: same sources (21.0 after Hurricanrana 280; random 28–35, now
  confirmed mode 0 = exactly uniform; ELBANEDONKL float args incl. −1.0 break targets).
- 1-in-7 rewind: unchanged — same move (Vertebreaker 651), same frame<29, target==0, −1.
- Nip-ups: 306 still paired, but from anim 656's block, not from 201; **303 is gone**
  (no target anywhere); 305 is the other nip-up pairing. The 201→306 / 301→303
  chain from 1.8.0 does not hold.
- New field [0x49C]: a position-derived float, unrelated to rewind/sync.
- The sync block itself moved into HLKABGPKNFM (the per-frame dispatcher), which also
  routes anim ranges to the timeline methods; the per-frame update methods
  (DNCLKEKMFIJ etc.) are timeline methods for specific anim ranges, not the sync host.

## 12. Evidence files (all under notes/)

- `rewind_MFCFOFMCJHE_adis.txt` (12,006 lines) — full dump of the 600-series timeline
  method (rewind site, push site, anim-656 block).
- `rewind_DNCLKEKMFIJ_adis.txt`, `rewind_DKGFNCAHKIO_adis.txt`,
  `rewind_KJCPCNJPOMI_adis.txt` — full dumps of the other anchor methods.
- `rewind_kfhl_scan.txt` (17,970 lines) — all 381 KFHLBCLAEBF methods: every BL to
  FIIPCPLKKFF / IBINGGLOJAH / FHNBHPNFAPH / CHMKEONANPP / PIDDOJOIMPH with arg
  windows, plus every access to 0x41C/0x49C/0x4B4/0x4B8/0x4BC/0x4C0/0x4C8/0x178/0x170.
- `rewind_frame_writes.txt` (771 sites) — every frame-counter store with 30-insn windows.
- `rewind_elban_sites.txt` — 70 ELBANEDONKL + 1,327 DMPGPOPLJLG call sites.
- `notes/gate_adis.txt` — full ADNFNNMKIBJ dump (target writers).
- `notes/hold_KJCPCNJPOMI.txt` — ISIL extract (superseded by raw disassembly).
