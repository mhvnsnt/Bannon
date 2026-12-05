# Native analysis — PROGRESS (part 3: address scheme + driver correction)

## 2026-12-04 ~21:30 — ADDRESS SCHEME SETTLED (verified by byte + BL evidence)
- method_map.csv addresses are VIRTUAL ADDRESSES (VA). .text: VA = file offset + 0x4000.
- Cpp2IL ISIL addresses are FILE OFFSETS but shifted +0x4000: Cpp2IL treated the VA
  as a file offset, so every ISIL block starts 0x4000 bytes (file terms) AFTER the
  true function entry and overshoots 0x4000 past its end. ISIL method attribution
  is therefore UNRELIABLE near boundaries — adjacent functions get conflated.
- Proof: FHOILGIKDNJ map 0x0162627C (VA) -> prologue at FILE 0x162227C (sub sp +
  saves); file 0x162627C is mid-function (fcsel/cmp). DCHAGNHCIJN map 0x0180FA68
  (VA) -> prologue at FILE 0x180BA68; file 0x180FA68 is mid-function (ldr w8,[x0+0x4e0]).
  BL to DCHAGNHCIJN (VA 0x180FA68) exists from file 0x17A5440 (one caller).
- adis.py is CORRECT (uses ELF program headers; prints file offset + VA).
  Cpp2IL raw disassembly prints BL targets as FILE OFFSETS; capstone/adis prints
  them as VAs. Convert: file offset = VA - 0x4000.
- Animator.CrossFade 4-arg wrapper = VA 0x02DCD888 (file 0x02DC9888).
  Animator.Play(string,int,float) = VA 0x02DCDBD0.
- CrossFade BL call sites in whole .text (exactly 4): file 0x1664CF4 (World.NNPFJGGPAHJ),
  0x166CBDC (World.OEJFKOFJIKO), 0x166F874 (World.MJDMJOKOBCC), 0x180C1A0
  (KFHLBCLAEBF.MOFHNCCJINK). The other three are World methods, NOT the wrestler class.

## CORRECTION — BLEND DRIVER IS MOFHNCCJINK, NOT DCHAGNHCIJN
- The dump lane's "Confirmed" driver (DCHAGNHCIJN = ONLY CrossFade caller) is WRONG.
  DCHAGNHCIJN's true code (file 0x180BA68+, VA 0x180FA68) contains NO CrossFade BL.
  The ISIL block labelled DCHAGNHCIJN contains a CrossFade call at ISIL #473, but
  no CrossFade BL exists in that function's file range — the ISIL attribution is
  an artifact of the +0x4000 shift conflating MOFHNCCJINK's code into the block.
- The real (and only) wrestler-class CrossFade caller is MOFHNCCJINK:
  map VA 0x1809130, true entry FILE 0x1808D30, ISIL start file 0x1809130.
  Raw BL to CrossFade at file 0x180C1A0 (BL 0x2DC9888 file = VA 0x2DCD888).
  MOFHNCCJINK signature: void (int, int = 0). It takes (animId, ?).
  Its ISIL resolved-call names are unreliable (no CrossFade/Play/set_speed in the
  ISIL section) — use RAW disassembly + adis.py for this method.
- DCHAGNHCIJN (true entry file 0x180BA68) is a SYNC/PARTNER method: takes
  (this, partner=[this+0x28]), scans the roster array for the best matching
  wrestler (min distance, init 11.0, threshold 90.0), calls pairing (file
  0x176582C) + anim setter CHMKEONANPP (file 0x1759EF4). NOT the blend driver.
  Its sole BL caller is file 0x17A5440 (method TBD).
- EABOGCKBODL (VA 0x180F630) calls the function at file 0x180F884 (BL at
  0x180F3C4, X1=[this+0x28] partner) — that function is inside DCHAGNHCIJN's
  range; identity TBD (possibly DCHAGNHCIJN's inlined tail or a nested entry).
- The dump lane's AKEDLANAKCM->DCHAGNHCIJN callgraph edge is NOT supported by
  raw BL evidence (no BL from AKEDLANAKCM's range to the driver). Flag as suspect.

## NEXT
- Read MOFHNCCJINK true body (file 0x1808D30-0x180C694) with adis.py; extract
  blend numbers: duration formula, weights (1.5/0.5?), framerate comp, watchdog,
  Play fallback, layer loop. Duration computation sits just before the CrossFade
  BL at file 0x180C1A0 (raw ~0x180C080-0x180C1A0; ISIL #405-473 in the misattributed
  block is the same code — use it as a map, verify against raw).
