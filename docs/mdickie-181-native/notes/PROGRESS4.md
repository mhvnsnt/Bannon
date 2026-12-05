# PROGRESS 4 — Blend driver (a) DONE, verified vs 1.8.0

## Method
`KFHLBCLAEBF.MOFHNCCJINK(int, int = 0)` — map VA 0x1809130, true entry FILE 0x1808D30.
Raw disassembly: `notes/driver_MOFHNCCJINK_adis.txt` (3,673 lines, file 0x1808D30–0x180C694).
CrossFade BL at file 0x180C1A0 (VA 0x02DCD888, 4-arg `CrossFade(string,float,int,float)`).
Play fallback BL at file 0x180C240 (VA 0x02DCDBD0, `Play(string,int,float)`).
set_speed BL at file 0x180C35C (VA 0x02DCD7B4). `Time.get_unscaledDeltaTime` BL at file
0x180BC24 (VA 0x02E13760). Debug.Log BL at file 0x180C66C (VA 0x02DDC84C).

## Result: UNCHANGED — every constant matches 1.8.0 exactly

| Item | 1.8.0 (FEACEIIIAHK) | 1.8.1 (MOFHNCCJINK) | Evidence (file offsets in libil2cpp.so) |
|---|---|---|---|
| Weight reset on anim change | 1.5f | 1.5f | `mov w25,#0x3fc00000` @0x180BC48; `str w25,[x10,#0x20]` weights[layer] @0x180BEA8 |
| Weight decay per frame | 1/(rate*2) | 1/(rate*2) | `fadd s0,s13,s13; fdiv s0,s10,s0` (1.0/(rate*2)) @0x180BEBC–0x180BEC8; stored to decrement array [this+0x1C0]; `fsub` decay @0x180BF98 |
| Weight floor | 0.5f | 0.5f | `mov w26,#0x3f000000` @0x180BC50; clamp @0x180BFA0–0x180BFA8 |
| Weight re-clamp when rate < 2*GJGFOKOEANG | 1.0f | 1.0f | `mov w27,#0x3f800000` @0x180BC54; `str w27` @0x180C018 |
| Framerate factor | (1+0.034/dt)/2 | (1+0.034/dt)/2 | static 0.034f @VA 0x7561C8 (bits 0x3D0B4396); `fdiv s0,s0,s8; fadd s0,s0,s10; fmul s0,s0,s11` @0x180BC58–0x180BC60, s8=unscaledDeltaTime |
| Framerate condition | fps>30 && dt>0.04 | fps>30 && dt>0.04 | static 0.04f @VA 0x7561DC (bits 0x3D23D70A, [sp+0x8]); `fcmp s8,s1; ccmp w8,#0x1e` (30) @0x180C040–0x180C044; `fcsel s12,s0,s10,gt` picks factor or 1.0 |
| Low-rate branch threshold | dt>0.035 → duration 0 | dt>0.035 → duration 0 | static 0.035f @VA 0x755B3C (bits 0x3D0F5C29, s15); `fcmp s8,s15` @0x180C0B0 |
| Rate floor | 2*GJGFOKOEANG | 2*GJGFOKOEANG | `fadd s0,s0,s0` (2*static) @0x180BFCC / 0x180BFE8; s13 clamped to it @0x180C01C |
| Rate >1 scaling | rate *= GJGFOKOEANG | rate *= GJGFOKOEANG | `fmul s13,s13,s0` (s0=[static+0x1C]) @0x180BDC4 |
| Duration | max(base*rate*fr*weight, base*2*GJGFOKOEANG) | same | computed `s1 = s13*s9*s12*s14` @0x180C07C–0x180C090; floor `s0 = s9*2*s1` @0x180C094; `fcmp s1,s0; b.pl` picks max @0x180C098 |
| Blend base | (new+old)/2 | (new+old)/2 | `fadd s0,s9,s0; fmul s9,s0,s11` (s11=0.5) @0x180BF58–0x180BF5C |
| Layers | 0–3 | 0–3 | loop `add x20,x20,#1; cmp x20,#4; b.ne` @0x180C2B0–0x180C2BC; loop head @0x180BC70 |
| CrossFade args | (clipName, dur, layer, frame/len) | same | FHOILGIKDNJ clip name @0x180C140; `fdiv s1,s0,s1` (frame/len) @0x180C198; BL CrossFade @0x180C1A0 |
| Play fallback (single wrestler, count<=1) | Play same args | same | `cmp w8,#1; b.gt` @0x180C1BC–0x180C1C4; Play BL @0x180C240 |
| Watchdog | counter>200f, DMEDPMIPBAO<=0, anim not 50/54/55 → log + reset | same | counter [this+0x188] += static @0x180C51C–0x180C54C; 200.0f `mov w8,#0x43480000` @0x180C53C; [this+0xA8]<=0 @0x180C554; anim exclusion bitmask 0xC4000000000000 = bits 50|54|55 @0x180C574; Debug.Log BL @0x180C66C; `CHMKEONANPP(0)` BL @0x180C67C |
| Speed field [this+0x1D8] | PEKICPAIMHL gates CrossFade; decays to 0 → set_speed(1.0) | same | reads @0x180C0B8/0x180C0EC/0x180C2F4; decay+write @0x180C300–0x180C344; set_speed(1.0) BL @0x180C35C |

## Caveats
- GJGFOKOEANG is a runtime static (= 1/MCJHGEHEPMD; MCJHGEHEPMD = 1f in 1.8.0, so
  GJGFOKOEANG = 1f). Its 1.8.1 value is set by the class cctor, not readable from the file
  bytes; the STRUCTURE (same static used in the same 4 places: rate>1 scale, rate floor,
  duration floor, watchdog increment) is identical. Treat the value as "1f by structure,
  not directly verified from file".
- The watchdog outer condition (World field == 50, layer-0 anim/frame match, layers 1–3 < 0)
  is in the pre-loop region @0x180BB74–0x180BC18; not fully decoded, but the numeric core
  (200f, 50/54/55, log, reset) is confirmed.
- [this+0x1D8] = PEKICPAIMHL (the "speed" field). Its WRITER (who sets it nonzero) is a
  separate question — the driver only reads/decays it. (Relevant to (e) finisher state?
  No — PEKICPAIMHL is a different field from FBLGKBJIABL @0x41C. Do not conflate.)

## Next: (b) counter gate ADNFNNMKIBJ (VA 0x017FD924, true entry file 0x17F9924).
