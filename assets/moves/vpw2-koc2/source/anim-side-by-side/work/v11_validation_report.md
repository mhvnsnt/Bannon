# KoC2 v1.1 German validation (work/v11_validate.py)

Composed world poses = v1.1 local pose + root channel (scale 0.10 m/unit). All distances in meters.

## G1 lock-up contact (P1 hands -> P2 pelvis)
| f | haL->pelvis | haR->pelvis | haL->waist surf | haR->waist surf |
|---|------|------|------|------|
| 0 | 0.461 | 0.267 | 0.389 | 0.253 |
| 1 | 0.442 | 0.251 | 0.369 | 0.229 |
| 2 | 0.423 | 0.239 | 0.350 | 0.210 |
| 3 | 0.402 | 0.231 | 0.328 | 0.195 |
| 4 | 0.385 | 0.230 | 0.311 | 0.190 |
| 5 | 0.370 | 0.234 | 0.297 | 0.191 |
| 6 | 0.359 | 0.221 | 0.288 | 0.180 |
| 7 | 0.352 | 0.211 | 0.282 | 0.175 |
| 8 | 0.349 | 0.210 | 0.284 | 0.180 |
| 9 | 0.344 | 0.210 | 0.282 | 0.187 |
| 10 | 0.320 | 0.197 | 0.264 | 0.183 |
| 11 | 0.290 | 0.177 | 0.240 | 0.174 |
| 12 | 0.247 | 0.143 | 0.200 | 0.143 |
| 13 | 0.196 | 0.103 | 0.154 | 0.103 |
| 14 | 0.187 | 0.126 | 0.161 | 0.126 |
| 15 | 0.193 | 0.167 | 0.186 | 0.167 |
| 16 | 0.299 | 0.315 | 0.299 | 0.315 |
| 17 | 0.579 | 0.613 | 0.579 | 0.613 |
| 18 | 0.735 | 0.791 | 0.735 | 0.791 |
| 19 | 0.796 | 0.858 | 0.796 | 0.858 |
| 20 | 0.801 | 0.869 | 0.801 | 0.869 |
| 21 | 0.777 | 0.858 | 0.777 | 0.857 |
| 22 | 0.757 | 0.852 | 0.757 | 0.849 |
| 23 | 0.730 | 0.837 | 0.730 | 0.832 |
| 24 | 0.717 | 0.835 | 0.717 | 0.829 |
- best (pelvis centre): f13 haL 0.196 / haR 0.103, mean 0.150
- best (waist surface): f13 haL 0.154 / haR 0.103, mean 0.129
- GATE G1 (mean hand->pelvis <= 0.15 m): PASS

## G2 bridge geometry
- end phase1 (f64): P1 pelvis (-0.19,0.62,+0.01) P2 pelvis (-0.89,0.90,+0.00)
  P2 pelvis behind P1 pelvis by +0.70 m in x (OK)
  P1 head (-0.86,0.37,-0.19) P2 head (-0.86,0.15,-0.05); head dx +0.00 dz +0.14
  P2 head height 0.15 (shoulders on mat ~0.1); P1 head height 0.37 (bridging on head ~0.1)
- mid hold (f90): P1 pelvis (-0.20,0.68,+0.01) P2 pelvis (-0.89,0.90,+0.00)
  P2 pelvis behind P1 pelvis by +0.70 m in x (OK)
  P1 head (-0.87,0.45,-0.19) P2 head (-0.91,0.15,-0.05); head dx -0.04 dz +0.14
  P2 head height 0.15 (shoulders on mat ~0.1); P1 head height 0.45 (bridging on head ~0.1)
- end hold (f119): P1 pelvis (-0.19,0.62,+0.01) P2 pelvis (-0.89,0.90,+0.00)
  P2 pelvis behind P1 pelvis by +0.70 m in x (OK)
  P1 head (-0.86,0.37,-0.19) P2 head (-0.86,0.15,-0.05); head dx +0.00 dz +0.14
  P2 head height 0.15 (shoulders on mat ~0.1); P1 head height 0.37 (bridging on head ~0.1)
- P2 pelvis height: max 1.20 at f19, end phase1 0.90, end 0.69

## G3 root trajectory sanity
- P1: total path 0.62 m, net 0.02 m, phase-1 travel 0.19 m
  max per-frame step 0.0205 m at f22 (=1.23 m/s peak)
  hold-phase (f65-119) max deviation 0.0077 m
  root start [-0.0, 0.0] end [-0.019, 0.0111]
- P2: total path 2.13 m, net 1.77 m, phase-1 travel 1.21 m
  max per-frame step 0.0777 m at f22 (=4.66 m/s peak)
  hold-phase (f65-119) max deviation 0.0000 m
  root start [0.3184, 0.0089] end [-1.307, -0.6959]

## G4 phase-seam continuity (max joint jump, world)
- phase1->hold (f64->f65): max joint jump 0.0049 m (haR)
- hold->release (f119->f120): max joint jump 0.0654 m (ftR)

## World snapshot (pelvis / head, per key frame)
| f | tag | P1 pelvis | P1 head | P2 pelvis | P2 head |
|---|---|---|---|---|---|
| 0 | start | (+0.00,0.69,+0.00) | (-0.17,1.42,-0.12) | (+0.32,0.76,+0.01) | (+0.34,1.53,-0.00) |
| 10 | grab cue | (+0.00,0.68,-0.01) | (-0.42,1.29,-0.15) | (+0.16,0.77,+0.01) | (-0.12,1.49,+0.00) |
| 13 | lock-up (best contact) | (+0.04,0.68,-0.01) | (-0.53,1.17,-0.15) | (+0.09,0.67,+0.01) | (-0.42,1.25,-0.00) |
| 16 | lift | (+0.07,0.77,-0.01) | (-0.61,1.09,-0.15) | (-0.02,0.86,+0.01) | (-0.71,1.19,-0.01) |
| 19 | flip apex | (+0.07,0.71,-0.01) | (-0.67,0.85,-0.15) | (-0.19,1.20,+0.01) | (-0.95,1.16,-0.03) |
| 24 | inverted | (+0.01,0.67,-0.01) | (-0.73,0.63,-0.15) | (-0.52,0.92,-0.01) | (-1.08,0.40,-0.05) |
| 32 | pin impact | (-0.14,0.63,+0.01) | (-0.82,0.39,-0.19) | (-0.85,0.90,-0.04) | (-1.05,0.17,-0.04) |
| 64 | bridge | (-0.19,0.62,+0.01) | (-0.86,0.37,-0.19) | (-0.89,0.90,+0.00) | (-0.86,0.15,-0.05) |
| 90 | hold | (-0.20,0.68,+0.01) | (-0.87,0.45,-0.19) | (-0.89,0.90,+0.00) | (-0.91,0.15,-0.05) |
| 120 | release | (-0.19,0.62,+0.01) | (-0.86,0.37,-0.19) | (-0.90,0.90,+0.00) | (-0.84,0.16,-0.05) |
| 140 | roll-away | (-0.06,0.90,+0.01) | (-0.58,0.43,-0.23) | (-1.13,0.34,-0.45) | (-0.71,0.11,+0.15) |
| 160 | end | (-0.02,0.15,+0.01) | (-0.77,0.17,-0.14) | (-1.31,0.69,-0.70) | (-1.43,0.54,+0.04) |

