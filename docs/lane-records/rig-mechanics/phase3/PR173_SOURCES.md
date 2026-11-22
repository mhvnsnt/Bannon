# Movement research — source manifests

The reference sources below are public GitHub repos, fetched as tarballs
(no git, no Steam, no purchases, no accounts). The trees are NOT vendored
into Bannon: they are re-fetchable from the public sources listed here, and
the hash manifests in `sources/` pin the exact bytes the studies were built
from. (Same approach as the 2K26 clip-link lane's handling of AuroraForge:
reference by URL + SHA-256, do not vendor.)

## Gang Beasts

| Repo | What it is |
|---|---|
| `mada-02/Gang-Beasts` | Byte-exact reconstruction of Gang Beasts 0.0.3 — Boneloaf's own C#/UnityScript, verified IL-identical to the shipped game (ildiff distance 0 per method), plus the full Unity project with the player rig in-scene. |
| `muffinmxn/gang-beasts-rust` | Modern game logic ported from the shipping binary (`GameAssembly.dll`, RVAs cited) — `Femur.Actor`, `MovementHandeler`, `ControlHandeler`, `BodyHandeler`. |
| `0xpel/GangBeasts-PunchMod` | Modern class layout (`Femur.Actor`, `_punchForceModifer`, `liftStrength`); confirms IL2CPP + MelonLoader. |
| `utochka228/Active-Ragdoll`, `simonisfiction/Gang-Beasts-Clone`, `CementGB-4-0/GangBeasts.GameLibs` | Clones / modding packaging — skimmed, low value, kept for completeness. |

Hash manifest: `sources/gangbeasts-KEY_FILES.sha256` (20 movement-critical
files). Total staging when studied: 120 MB.

Mars owns Gang Beasts on Steam (11.2 hrs). No game download was needed —
the code turned up from two eras on GitHub.

## Human Fall Flat

| Repo | What it is |
|---|---|
| `2837164889/HumanFallFlat` | Full decompiled HFF source (`Assembly-CSharp.dll`, ILSpy decomp, July 2020 build, 1,595 C# files). |

Tarball SHA-256:
`f7422ed89d539b2f71808ad5f71364356fa69efb42a3ae64e65bdeb196aee1b3`

Hash manifest: `sources/hff-KEY_FILES.sha256` (17 movement-critical files).
Total staging when studied: 24 MB.

Human Fall Flat is NOT owned — sourced from the public decomp above per the
standing sourcing rule. Caveats from the study: the decomp is a 2020 build;
`HumanAPI.dll` ships only as a binary (not decompiled); prefab data (joint
limits, per-body masses, ball SpringJoint params) isn't in code — only
code-visible values are cited.

## WWE 2K26

No separate sourcing — everything came from the full 2K26 pull already in
hand (Bannon PR #169 clip linkage, PR #170 UI, the moveset library, the
models). See `STUDY_2K.md` for file paths. The remaining GameDrive CAKs are
gutted (~12% present); no re-extraction was attempted.
