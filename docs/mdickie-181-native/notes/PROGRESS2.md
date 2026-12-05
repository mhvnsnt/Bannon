# Native analysis — PROGRESS (part 2, from dump-lane anchors)

## 2026-12-04 ~21:10 — dump lane DONE, anchors received
- DUMP-REPORT.md read (221 lines). Cpp2IL 2022.1.0-pre-release.21 works on metadata v39.
- method_map.csv: 62,358 methods, 60,041 with entry addresses (file offsets).
- ISIL: cpp2il_isil/IsilDump/Assembly-CSharp/KFHLBCLAEBF.txt (25 MB, resolved calls).
- Call graph: kfhlbclaebf-callgraph.json.
- CORRECTION to my own earlier work: BJIEHLHHAOE is NOT the blend driver (it is a
  play-clip helper; its BL 0x2DC9BD0 is NOT Animator.CrossFade — likely Animator.Play).
  Real driver is DCHAGNHCIJN 0x0180FA68 (only CrossFade caller in the class).
  MOFHNCCJINK's 0x180C240 call is likewise not CrossFade.
- Anchors (file offsets): driver DCHAGNHCIJN 0x0180FA68; gate ADNFNNMKIBJ 0x017FD924;
  pairing FHNBHPNFAPH 0x0176982C; setter CHMKEONANPP 0x01759EF4; unlink PIDDOJOIMPH
  0x0176AB00; hold dispatch inside KJCPCNJPOMI 0x01764124; finisher flag FBLGKBJIABL
  float @0x41C; rewind target AKKCBDILHNL float @0x4B4; sync fields CKIJFACIBAA int
  0x4B8, NGPLNNHHPDI int 0x4BC, KPJOIJLNOPG float 0x4C0; NEW float BJBIJFHBJPI @0x49C
  (ord 232); unidentified FANOPONNLJC 0x01813884, ELBANEDONKL 0x01783BB4.
- Ordinal alignment REJECTED — do not use. DKGFNCAHKIO is NOT the driver.
- Clip class is MBDBMEJCDEI (not OCLEFBGCNLG — that was the dump lane's earlier
  guess superseded by the report); clip-name lookup MBDBMEJCDEI.FHOILGIKDNJ 0x0162627C.
- Random helpers: DCNFBOBFCDA; FIIPCPLKKFF(int,int,int=0) 0x0164F60C = PMEEFNOLAGF;
  IBINGGLOJAH (50/50) 0x0164F7FC; HAEHDGEEGNB (3-pick) 0x0164F77C.
