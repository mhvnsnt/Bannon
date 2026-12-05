# PROGRESS 7 — (d) rewind + (f) mutual fall received from subagent (2026-12-04 ~21:52)

Source: `notes/rewind-mutualfall.md` (323 lines) + dumps `notes/rewind_*.txt`.
All VAs verified by raw BL scan by that lane. Incorporate verbatim into NATIVE-REPORT.md
when the (c) and (e)+(g) lanes land.

## (d) Tug-of-war / rewind
- Field map: frame `[0x178]`, anim `[0x170]`, partner `[0x28]`, paired `[0x47C]`,
  momentum flag `[0x41C]`, rewind target `[0x4B4]`, sync anim `[0x4B8]`/`[0x4BC]`,
  sync frame `[0x4C0]`/`[0x4C4]`, sync rate `[0x4C8]`. New field `[0x49C]` is a
  position-derived float from World helper `CPLAGCEJMKK` (VA 0x1650208); zero
  accesses in any rewind/sync method — does NOT participate in rewind/sync.
- `FIIPCPLKKFF` (VA 0x164F60C): mode 0 = uniform min..max inclusive. Mode >= 1 =
  max scaled by runtime static **k** (`[0xB8,#0x1C]`), rounded, then ranged. So
  mode-1 odds are "1-in-N only if k==1.0" — k is a runtime static, NOT recoverable
  from file bytes. Same caveat for static[0x18] (per-frame factor).
- Momentum push — confirmed, dozens of sites: either wrestler's `[0x41C]!=0` AND
  frame <= per-move bound AND `[0x4B4]==0` → frame += static[0x18]. Verified site:
  `MFCFOFMCJHE` VA 0x169D630, anim-647 block, partner's flag, bound **11.0**.
  CHANGE vs 1.8.0: bound was frame < 14; verified 1.8.1 site uses frame <= 11
  (other sites' bounds vary per move, not individually read).
- Resistance rewind (1-in-7) — confirmed, exactly one site, same move:
  `MFCFOFMCJHE` VA 0x169ED30, **anim 651 (Vertebreaker)**: frame < 29.0,
  `[0x4B4]==0`, `FIIPCPLKKFF(0,6,1)==0` → frame -= 1.0. Identical to 1.8.0.
  The other six (0,6,1) sites are a drain (`OOOOOLANMELI(-0.5)`), not a rewind.
  No (0,6,0) rewind exists.
- Rewind-target writers: gate `ADNFNNMKIBJ`: `[partner,#0x4B4] = 21.0` (x3) when
  partner state `[0x3C]==1`, after pairing Hurricanrana 280 at frame 31.0/35.0;
  `[self,#0x4B4] = (float)FIIPCPLKKFF(28,35,0)` (x1, mode 0 → exactly uniform
  28-35) when partner state ==-5, after pairing 211 at frame 45.0.
  `ELBANEDONKL` (VA 0x1783BB4): on a successful lift roll sets `[this,#0x4B4]` =
  its float arg and clears both `[0x41C]`. 70 call sites, almost always sequential
  pairs (N, X) then (M, -1.0) — the second sets a **-1.0 break target** if the first
  roll failed. Success rule: roll `FIIPCPLKKFF(0, RoundToInt(liftValue), 1) <=
  intArg`, liftValue built from strength arrays, 111.0, -0.109375, x LAGMDINLGKA,
  x0.75 if either `[0x41C]!=0`, x2 modifiers, difficulty multipliers, clamped >=
  2x intArg.
- Sync block — confirmed in `HLKABGPKNFM` (VA 0x1820FB4), the per-frame dispatcher:
  when paired and target set — `[0x4C8] += 2.0` (rate += 2) and frame -= 2 x
  static[0x18] (2 frames/update); on hitting target, frame = |target|; if target
  <= 0 the exchange breaks. Break: facing `ENLKFBDBKNO` (VA 0x1777B6C) < **91.0**
  → partner does **201** on you; else you do **301** on the partner — both at
  frame **-5.0** — then `[0x4B4] = 0`. Sync write: performer anim N / partner anim
  N+1, same frame/rate, into layer-0 arrays; third participant (anim in [600,650),
  `[0x484]>=1`) gets anim N+2; anim 23 at frame 107.0 forces rate 5.0 on both.
  CHANGES vs 1.8.0: rewind is `2 x static[0x18]` not literal 2.0; facing threshold
  91.0 not 90; break frame -5.0; third-participant range [600,650) not 550-599.
- Other paths: `DKGFNCAHKIO` 201 branches are roll-gated (1-in-301 each + stat gate),
  not target-gated. 1-in-101 branches (`PIMMIKJOCEE==69`, frame>20) lead to anims
  205/203 (and 1-in-201 variants to 202/204/206); identities untraced.
  `DKDOHGKDHMB` anim 620/237 frame<21: frame = (target==0 ? 21.0 : -1.0).
  `PFGKCDIMIMI` frame -= 2.0 is angle-gated (<=91 deg), not the sync rewind.

## (f) Mutual fall — verdict: NO single confirmed trigger
- Rewind-break is the leading and only candidate: the only lift-failure path ending
  with wrestler(s) on the mat (one in 201/301, the other set to anim -1). But NOT
  confirmed as a mutual fall: the 1.8.0 "both nip up" half does NOT verify —
  **303 appears nowhere** as a pairing/setter target in the whole class, no
  `CHMKEONANPP(303/305/306)` exists, and no direct 201→306 transition was found in
  `DKGFNCAHKIO`'s anim-201 block (which runs a get-up-and-move sequence instead).
  The nip-ups 305/306 are paired from the **anim-656** block in `MFCFOFMCJHE`, not
  from 201/301. What anim -1 does for the other wrestler was not traced.
- Double-grapple 613/217 — present, but move starts, not falls: 613 paired via
  50/50, 217 via 1-in-2; no fall attached.
- Double KO — no code trigger found in the wrestler class; a match-end condition,
  not a lift-failure path.
- 1-in-101 branches — traced, lead to anims 205/203/202/204/206, not a fall.
- If a mutual fall is observed in-game, the rewind-break is where to look first,
  with anim -1's behaviour and the anim-656 block (which pairs both nip-ups
  305/306) as the two open threads.

## Still pending (two subagents running)
- (c) parry/counter tables.
- (e) finisher setter + (g) Sudden Death + new field BJBIJFHBJPI.
- Final NATIVE-REPORT.md to be written once both land.
