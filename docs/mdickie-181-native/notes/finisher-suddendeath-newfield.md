# Finisher state (e) + Sudden Death (g) + new field BJBIJFHBJPI (0x49C) — 1.8.1 native
Workdir: ~/workspace/mdickie-181-native/. All addresses: method_map.csv = VA.
File offset = VA − 0x4000 (.text; adis.py takes FILE offset, prints file + VA).
ISIL printed addresses are FILE offsets (verified: ISIL MOFHNCCJINK head 0x1809130
== raw bytes at file 0x1809130; ISIL BL targets are FILE offsets, adis BL targets VAs).
Method attribution: VA = ISIL-file-addr + 0x4000 → containing method in method_map.csv.
Status: COMPLETE 2026-12-04. All 24 x0x41C STR sites + all 11 x0x49C sites read in raw
disassembly; string xrefs resolved; readers scanned (339 LDRs of [0x41C]).

## ADDRESS-SCHEME CORRECTION (verified by ret + prologue, 2026-12-04)
PROGRESS4's "blend driver is MOFHNCCJINK" is WRONG on attribution (numbers right, name wrong).
- MOFHNCCJINK true entry: FILE 0x1805130 (prologue str d8/stp x29,x30), VA 0x1809130,
  ends file 0x1808A90 (epilogue BLs), size 0x3964. NOT the driver.
- The driver code (CrossFade BL file 0x180C1A0, Play BL 0x180C240, set_speed BL 0x180C35C,
  watchdog + "stuck on same frame" log file 0x180C580–0x180C694) sits in DCHAGNHCIJN:
  true entry FILE 0x180BA68 (prologue sub sp/stp d15.., VA 0x180FA68 = map VA),
  ends file 0x180C694, next function LHDBOJDFAHP prologue file 0x180C698 (VA 0x1810698).
  The dump lane's original DCHAGNHCIJN = driver claim was RIGHT; PROGRESS3/4's
  reassignment to MOFHNCCJINK was the ISIL-shift artifact (ISIL block labelled
  MOFHNCCJINK starts at file 0x1809130, 0x4000 past the true entry, and its content
  is really LHCHONDGCEH/MPHNOOAPPOJ/DKMNNJJIAKA/OKAHMFCBGEA/DCHAGNHCIJN code).
- Prologues confirming map VAs are true entries: LHCHONDGCEH file 0x1808A94 (VA 0x180CA94),
  DKMNNJJIAKA file 0x1808D7C (VA 0x180CD7C), OKAHMFCBGEA file 0x1808ED0 (VA 0x180CED0).
- Consequence for (e): the partner-0x41C read at ISIL file 0x1809298 is NOT in MOFHNCCJINK
  (file 0x1809298 → VA 0x180D298 → OKAHMFCBGEA). All hit attributions below use VA=file+0x4000.

## STRING-LITERAL XREF METHOD (verified end-to-end)
- Metadata v39: literal table at file 0x17c, 22791 int32 dataIndex entries; data at 0x16598;
  literal i = bytes [data+idx[i], data+idx[i+1]). (Il2CppStringLiteral has NO length field in v39.)
- Literal indices: "Sudden Death!"=13034; "Most Falls Wins"=10215;
  "In that state, ANY move you trigger will be your finisher"=8563;
  "- which is especially powerful and cannot be countered."=2576;
  " stuck on same frame during anim="=1312.
- Native slots: token ((5<<29)|(i<<1))+1 stored as 8-byte LE in a data section; the slot's own
  VA is what code loads. Slots: 13034→VA 0x3378430 (file 0x336C430); 10215→VA 0x3372C20
  (file 0x3366C20); 8563→VA 0x336F888 (file 0x3363888); 2576→VA 0x3363D80 (file 0x3357D80);
  1312→VA 0x3361600 (file 0x3355600). Each literal has exactly ONE slot.
- Code loads a slot via ADRP + LDR [GOT] + LDR [slot]; the GOT entry is 0 in the file and
  resolves via an R_AARCH64_RELATIVE rela (addend = slot VA). Validated on the watchdog:
  GOT 0x329FDC8 → rela addend 0x3361600 = literal-1312 slot. Scanner:
  notes/finisher-work/scan_literals.py (output: notes/finisher-work/scan_literals_out.txt).
- Each literal has TWO loads: one in the method's static-init prologue (type-init sequence,
  not a use) and one real use. Real uses are the second load in each case (below).

## STRING XREF RESULTS (real uses)
- "Sudden Death!" (13034): real use in HDOIEPILGEF.KCOEINFBEOE() (VA 0x149F124,
  file 0x149B124) at file 0x149E3C8 (VA 0x14A23C8): passed to MKIODAAAOLK("Sudden Death!",…).
  First load file 0x149B29C is the static-init prologue.
- "Most Falls Wins" (10215): real use in Scene_Match_Setup.Update() (VA 0x14A5B8C,
  file 0x14A1B8C) at file 0x14A8D94 (VA 0x14ACD94): stored into a UI element's string field
  ([x8,#0x88]) when the match-type field [x8,#0xCC]==3 — a match-type LABEL in setup UI.
  First load file 0x14A21F8 is the static-init prologue.
- Tutorial 8563 + 2576: real uses in BCCHLLHPLFH.DOJLAAMPHDO() (VA 0x15C65B0,
  file 0x15C25B0) at file 0x15C85FC (VA 0x15CC5FC, 8563 → entry [x8,#0x28]) and
  file 0x15C8628 (VA 0x15CC628, 2576 → entry [x8,#0x30]). The method builds tutorial
  pages; the finisher text is the page shown when the page counter at [static,#0x34]==4.
  First loads (files 0x15C296C / 0x15C3098) are the static-init prologue.
- " stuck on same frame" (1312): 2 loads, both in KFHLBCLAEBF.DCHAGNHCIJN (VA 0x180FA68):
  file 0x180BAE0 (VA 0x180FAE0) and file 0x180C5E4 (VA 0x18105E4, watchdog). Confirms
  the driver-attribution correction above.

## (e) FBLGKBJIABL — float [wrestler+0x41C]: WHAT IT IS
A SIGNED per-frame meter, not a boolean. Readers compare it against 0.0 only (339 LDRs
scanned in ISIL; ZERO compare against a nonzero constant within 10 lines — no numeric
threshold anywhere): >0 / !=0 = finisher state on; <0 = spent/cooldown (increment sites
skip while negative); 0 = neutral. It is CLAMPED at 20.0 (ALOHBDABEEO, see below).
All increments add the SAME shared static float at [TypeInfo+0xB8]+0x18, loaded via GOT
0x328CF78 (rela addend 0x3339C20). Owning class NOT resolved from file bytes: the slot at
VA 0x3339C20 holds 0x200079EB in the file and has no relocation entry (checked DT_RELA +
DT_JMPREL); the value is a runtime-resolved TypeInfo, not readable statically. Its runtime
value is not in the file either (a static, set by code, not a constant).

### (e) SETTERS — what makes it nonzero (entering finisher state)
No single "set flag = 1" setter exists. The state is ENTERED by accumulation: the meter
climbs by +rate every frame in several per-frame paths, and is set directly to +5.0 at
grapple resolution. Sites (VA = file+0x4000):
1. FBOIBHNNGAO(KFHLBCLAEBF,int,int,…) (method VA 0x1781960) — THE direct setter.
   VA 0x1782184/0x1782188: first clears BOTH wrestlers' flags to 0; then, if this
   wrestler's anim is NOT in 510..549 (anim−0x226 + 0x28 unsigned < 0x28 → skip),
   VA 0x17821A4/0x17821A8: sets BOTH [this+0x41C] and [partner+0x41C] to +5.0
   (0x40A00000) and zeroes both [0x300] fields, then calls FHNBHPNFAPH (VA 0x176982C).
   Gated on the 3rd arg w2 >= 1. This is the grapple-resolution path: after the exchange,
   both wrestlers hold +5.0.
2. BJAHCNLIELK(KFHLBCLAEBF) (method VA 0x181FB90) — VA 0x1820C9C: sets the PARTNER's
   flag [x20+0x41C] to +5.0 (0x40A00000) immediately before bl FHNBHPNFAPH with an anim
   id chosen by a dispatch (0x104=260 / 0x11E=286 / 0x12B=299 / …). Also copies
   [this+0x300] → [partner+0x300] and [this+0x54] → [partner+0x54].
3. Per-frame +rate increments (flag += static[0x18]) — the accumulation that carries the
   meter from 0/negative up into positive territory:
   - HEJFBBHEIKK() (VA 0x167C76C), store VA 0x169532C: PARTNER's flag += rate, gated on
     this anim ∈ {369,370} ([0x170]−0x171 ≤ 1), frame [0x178] ≤ 41.0, partner flag ≥ 0
     (skipped if < 0), and rewind-target [this+0x4B4]==0.
   - MFCFOFMCJHE() (VA 0x1696740), store VA 0x16A19D8: PARTNER's flag += rate, gated on
     this anim == 670 (0x29E), frame ≤ 21.0, partner flag ≥ 0, [this+0x4B4]==0.
     Same method also has a frame-skip: if this flag == 0 and frame == 0 and partner
     flag != 0, sets this frame [0x178] = 21.0 (VA 0x16A1988).
   - PFGKCDIMIMI() (VA 0x16A2228), store VA 0x16A3664: SELF flag += 2×rate (s1 = rate+rate),
     no sign guard visible in the ±0xA0 window — this is the path that climbs the meter
     back out of the negative range. (Movement/physics block; also writes [this+0x78].)
   - ELPJOCMFNNG() (VA 0x17109E0), store VA 0x17114FC: SELF flag += rate, on the path that
     follows a [0x84]×=0.5 decay and random-helper calls; next check is anim == 902 (0x386).
   - BCFKNEHCOKI() (VA 0x183743C), four stores, all SELF flag += rate:
     VA 0x1839DF0 (gated on [0x418]!=0, [0x238]==0, [0xC4]==0.0),
     VA 0x183AE64 (gated on anim == 11),
     VA 0x183B960 (in the block after the [0x418] random-roll handling; following code
       checks anim ∈ {17,18}),
     VA 0x183C608 (following random-helper calls; next check is a static [0x20]==50 and
       anim ∈ {0,10}).
   - ALOHBDABEEO() (VA 0x18323DC), store VA 0x1832750: computed update — flag =
     helper(VA 0x1650410)(flag, 1.0, data-float at 0x755ED8) — for certain anims only
     (anim-classification branches; e.g. anim==10 with [0x418]!=0 skips it). The helper
     itself reads the same shared static rate (GOT 0x328CF78). The data float lives at
     VA 0x755000+0xED8, OUTSIDE libil2cpp.so's segments — value not readable from this file.
     Same method also CLAMPS the flag: VA 0x1832684 — if flag > 20.0, flag = 20.0
     (0x41A00000). This is the only upper bound found.

### (e) CLEARERS / SPENDERS — what takes it to 0 or negative
- CLMHMJEGOAD() (VA 0x17E94B0) — SPEND, not clear:
  VA 0x17E995C: sets SELF flag = −5.0 (0xC0A00000) immediately before bl FHNBHPNFAPH
  with anim 1313/1314 (w21 = 0x521/0x522). Entering the grapple spends the meter to −5.
  VA 0x17EA7C8: sets PARTNER flag = −1.0 (0xBF800000), gated on partner's [0x304] in
  the −128..−111 range (cmn #0x6F / cmn #0x80 range test); then a random roll and
  another FHNBHPNFAPH call (anim 511/512, s0=200.0f).
- CHMKEONANPP(int,float) (VA 0x1759EF4) — the anim setter. VA 0x175A024: when the NEW
  anim is 0 (idle/reset), flag = 0 — EXCEPT when the OLD anim was one of {10,11,15,16,
  17,18,19} (bitmask 0x3E3 over old−10). Old anims {12,13,14} and everything outside
  10..19 → cleared. So returning to idle normally wipes the finisher state.
- DLECDCPLPLK() (VA 0x17810E0) — VA 0x1781148/0x1781154: if [this+0x14] >= 1, clears
  BOTH self and partner ([this+0x28]) flags to 0. (Then does anim 202/203/206 position math.)
- ELBANEDONKL(KFHLBCLAEBF,int,float) (VA 0x1783BB4) — VA 0x1784370/0x1784374: at method
  exit, clears BOTH wrestlers' flags to 0 (also zeroes [this+0x4A4], copies [x20+0x4B4]).
  The hold-break / separation path.
- FBOIBHNNGAO (VA 0x1781960) — VA 0x1782184/0x1782188: clears BOTH flags to 0 first,
  then (if anim ∉ 510..549) sets both to +5.0 (see setter §1).
- OHMIAGNJFJC() (VA 0x17EF9B8) — VA 0x17F2720 and VA 0x17F1FF8: clears SELF flag to 0
  after a CHMKEONANPP call, when |[this+0x424]| == 13 (first site) or == 14 (second site).
- No other STR to [0x41C] exists in the class: 24 STR sites total, all accounted for
  above (8 increment sites in 5 methods, 3 direct +5.0 sites, 1 clamp, 1 computed-update,
  2 negative sets, 9 zero-clears across 5 methods — counts overlap because FBOIBHNNGAO
  has both a clear and a +5.0 set). Context dumps: notes/finisher-work/ctx41c_*.txt (19 files).

### (e) READERS (gate) — for reference
- 339 LDRs of [.., #0x41C] in KFHLBCLAEBF. Every compared read is against 0.0 (nonzero /
  >0 = state on). No nonzero threshold exists in code. Examples: HEJFBBHEIKK VA 0x16952F4
  (partner flag >= 0 gate for the increment), MFCFOFMCJHE VA 0x16A1960/0x16A1998
  (self/partner != 0 checks), ALOHBDABEEO VA 0x1832670 (the 20.0 clamp read).
- The tutorial text (DOJLAAMPHDO page 4) describes the state but the setter is NOT in
  that method — DOJLAAMPHDO only builds display strings.

## (g) SUDDEN DEATH — COMPLETE
- Method: HDOIEPILGEF.KCOEINFBEOE() (VA 0x149F124, file 0x149B124, size 0x3374;
  full disassembly notes/finisher-work/KCOEINFBEOE_adis.txt). HDOIEPILGEF is a static
  class (all-static fields; [x8,#0x24] int ODPEILPFOHA, [x8,#0x50] float, [x8,#0x54] int,
  [x8,#0xB8] int, [x8,#0xCC] int, [x8,#0xDC] int).
- Trigger logic (tail, VA 0x14A2298+): counts wrestlers (roster loop, VA 0x14A2140+) that
  are active ([x24,#0x4E0]==1), alive ([x24,#0x38] float OJFHAILMEGA > 0.0), unmarked
  ([x24,#0x514] float IADHJCIMHEM == 0.0), and whose int [x24,#0x508] HIEFNJJPKEP is
  >= the static threshold [x8,#0x24]. If that count (w19, [sp,#0xC]) >= 2 → Sudden Death
  path; otherwise Debug.Log something else and return 0. Wrestlers below the threshold
  get [x24,#0x514] = 1.0f (marked). The threshold [x8,#0x24] is set by an earlier
  max-tracking pass in the same method (w19=[x9,#4] vs w10=[x9], b.gt to VA 0x14A208C;
  also clamps [x8,#0x50] to 30.0 and calls IDELCHKFEFL(w19, w20)). In game terms this is
  the tie count: ≥2 wrestlers tied at the leading value → Sudden Death. (Which exact
  stat [0x508] is — falls count vs another tally — is NOT pinned by name; the structure
  is: count of wrestlers at/above the leader threshold ≥ 2.)
- Sudden Death path (VA 0x14A22E4+): formats the tie count (Int32.ToString), builds a
  message (String.Concat 3-arg), Debug.Logs it, plays clip DGHEOEDAPFK.GHDCICHMMLC
  (VA 0x18C7CC8, clip, 1.0, 1.0), rolls DCNFBOBFCDA.FIIPCPLKKFF(19, 21, 0) (VA 0x164F60C),
  plays DGHEOEDAPFK.MILEEOJLJPA (VA 0x18C728C, 0, roll, 0.2), then sets the on-screen
  label via HDOIEPILGEF.MKIODAAAOLK("Sudden Death!", s, s) (VA 0x1482310) — this is the
  real use of the "Sudden Death!" literal (file 0x149E3C8 / VA 0x14A23C8). Then if
  [x8,#0xB8] >= 3: more string work + a virtual call (blr x9, vtable slots 0x5E8/0x5F0);
  finally [x8,#0xCC]=5, [x8,#0xDC]=0, branch to shared exit (VA 0x14A1010).
- Callers: EXACTLY ONE BL in the whole .text to KCOEINFBEOE (notes/finisher-work/
  scan_bl.py, bl_callers.txt): from Scene_Game.Update() (VA 0x18F0228) at file 0x18ECDA0
  (VA 0x18F0DA0). No grapple/reversal method calls it.
- Callees: NO grapple/reversal method among its BL targets (grep of the full disassembly
  for 0x176982C / 0x1759EF4 / 0x17FD924 / 0x1764124 found nothing). It calls only:
  HDOIEPILGEF.OPKBGLAEGDB (VA 0x149CF98, ×2), String.Concat (2-arg VA 0x2660B4C;
  3-arg VA 0x266AE60), GHDCICHMMLC, MILEEOJLJPA, FIIPCPLKKFF, UnityEngine.Debug.Log
  (VA 0x2DDC84C), MKIODAAAOLK, LHDLLGNLOCP.IDELCHKFEFL (VA 0x1855CE4), Int32.ToString
  (VA 0x27B808C) and Int32.ToString(string) (VA 0x27B8120).
- "Most Falls Wins": real use is a UI LABEL in Scene_Match_Setup.Update() (VA 0x14A5B8C)
  at file 0x14A8D94 (VA 0x14ACD94): when the match-type field [x8,#0xCC]==3, the literal
  is stored into a UI element's string field [x8,#0x88] (same pattern for type==4 with a
  different literal at GOT 0x328E8A8). Not a rule check — a setup-screen label.
- CONCLUSION (g): Sudden Death is match-flow/end-of-match code, run once per frame from
  Scene_Game.Update. It has NO direct contact with the four grapple/reversal methods in
  either direction (none call it, it calls none of them). The label is set via MKIODAAAOLK.

## NEW FIELD BJBIJFHBJPI — float [wrestler+0x49C], ordinal 232 — COMPLETE
What the code shows, in its own terms (no purpose guessed):
- It is a cached SEPARATION, written by helper VA 0x1650208 and read as a proximity gate.
  Helper 0x1650208 (VA; file 0x164C208) takes two 2D points (s0,s1) and (s2,s3) and returns
  max(|s0−s2|, |s1−s3|) — the max-norm (Chebyshev) separation, NOT Euclidean distance.
  Its inputs are always [wrestler+0x48]/[wrestler+0x50] position pairs (or a computed
  target point in [0x4CC]/[0x4D0] or [0x140]/[0x148]).
- WRITERS (4 STR sites, all `str s0,[..,#0x49C]` right after `bl 0x1650208`):
  - PLPDFMBBIAE(float,float,float,int,float,float) (method VA 0x1795868),
    store VA 0x1796558 (file 0x1792558): separation this ↔ x22 (partner/opponent),
    skipped when the anim id in [sp,#0x30] ∈ {403,404,405} (0x193..0x195).
  - IFDAOOGPOOP() (method VA 0x17B6E10), store VA 0x17B8E34 (file 0x17B4E34):
    separation this ↔ computed target point ([0x4CC]/[0x4D0], derived from partner's
    [0x78] and [0x33C]×7.5); then [this+0x8C] = 0.2f.
    Store VA 0x17B9498 (file 0x17B5498): separation this ↔ partner ([0x28]),
    after FHNBHPNFAPH calls with anims 410 (0x19A) / 450 (0x1C2).
  - OEPFLIMKGED(KFHLBCLAEBF,float,float,float,int,int,float,float) (method VA 0x17EC010),
    store VA 0x17EC150 (file 0x17E8150): separation x20 ↔ x19, written into the OTHER
    wrestler's field [x20,#0x49C], gated on [x20+0x178] (frame) == 1000.0f.
    Immediately after, the same helper measures x20 ↔ x20's own target [0x140]/[0x148]
    and compares it to 1.0 (a "reached target" check).
- READERS (7 sites):
  - PLPDFMBBIAE, VA 0x1796974 (file 0x1792974) and VA 0x1796F9C (file 0x1792F9C):
    if [0x49C] > midpoint([this+0x33C],[x22+0x33C]) × 12.0, skip the following block
    (gated on arg [sp,#0x44] ∈ {5,6}); VA 0x1796D80 (file 0x1792D80): same test with
    × 15.0 (gated on [sp,#0x44]==5). The following block can call FHNBHPNFAPH with
    anim 427 (0x1AB) and s0=150.0f.
  - DDPABEIBFGB(KFHLBCLAEBF,float) (method VA 0x17EDB74), VA 0x17EDCB0 (file 0x17E9CB0):
    if [0x49C] <= 1.0, skip; else (VA 0x17EDCD0, address taken x21 = x19+0x49C) compute
    the fresh separation and require fresh > 2 × stored, else skip — i.e. the stored
    value is the previous separation and the branch fires only when separation has
    more than doubled.
  - IFDAOOGPOOP, VA 0x17B9040 (file 0x17B5040): fresh separation this ↔ target point,
    compared against stored [0x49C] × a data constant (float at VA 0x7550C74, outside
    libil2cpp.so — value not readable from this file); if fresh <= stored × const, skip.
  - PLPDFMBBIAE, VA 0x1797248 (file 0x1793248): address taken (add x0,x19,#0x49C) and
    passed by ref to the boxing helper (VA 0x27CD5A0) — the field value is boxed into
    a params array (not a gameplay gate).
- Placement: immediately before the sync-block fields (rewind target AKKCBDILHNL float
  0x4B4; CKIJFACIBAA int 0x4B8; NGPLNNHHPDI int 0x4BC; KPJOIJLNOPG float 0x4C0) —
  consistent with a per-frame cached value used by the grapple-proximity logic.
  Context dumps: notes/finisher-work/ctx49c_*.txt (11 files).

## UNRESOLVED / LIMITS
- The shared static rate's owning class (GOT 0x328CF78, [TypeInfo+0xB8]+0x18): not
  resolved from file bytes (slot VA 0x3339C20 holds 0x200079EB, no rela entry; checked
  DT_RELA and DT_JMPREL). Its runtime value is also not in the file.
- Data floats at VA 0x755000+ (ALOHBDABEEO helper arg 0x755ED8; IFDAOOGPOOP constant
  0x7550C74; BCFKNEHCOKI random-range floats 0x7550CCC/0x7550DB4; PLPDFMBBIAE 0x7550DB0)
  live outside libil2cpp.so's segments — values not readable from this file.
- In (g), which exact stat the tie-count field [x24,#0x508] HIEFNJJPKEP is (falls count
  vs another tally) is not pinned by name — only the structure (count of wrestlers at/
  above the leader threshold ≥ 2 → Sudden Death).
- The ALOHBDABEEO computed-update helper (VA 0x1650410) was only read at its prologue
  (it takes flag, 1.0, data-float and reads the shared static rate); its exact formula
  (decay / move-toward / clamp) was not fully traced.
