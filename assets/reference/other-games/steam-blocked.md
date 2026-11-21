# Steam-blocked targets — README-only in western-heart, real data in GRE

Five western-heart teardown dirs hold only a README (verified 2026-11-19).
They are Steam-download targets, NOT pullable from western-heart. BUT three
of them already have real extracted data in `mhvnsnt/game-reverse-engineering`
(GRE) — see `notes/gre-decompiles.md`. Do not re-pull what GRE already holds.

| western-heart dir | README size | Game (Steam app) | Status |
|---|---|---|---|
| `teardown/wrestling-empire/` | 998 B | Wrestling Empire (1620340, owned, 71.4 h) | README only here. **GRE HAS IT:** full depot pulled 2026-10-23 (517 MB), 88 decompiled C# files + Manual + Modding Guides. |
| `teardown/firepro/` | 1,922 B | Fire Pro Wrestling World (564230, owned, 133.5 h) | README only here. **GRE HAS IT:** full decompile, 1,792 C# files + 2,886 data files (47.5 MB). |
| `teardown/gang-beasts/` | 1,328 B | Gang Beasts (285900, owned, 11.2 h) | README only here. **GRE HAS IT:** IL2CPP dump (dump.cs 27 MB, il2cpp.h 43 MB, script.json 81 MB) + 1,430 decompiled-signature .cs files. No method bodies (IL2CPP); asset-bundle export NOT done (disk floor). |
| `teardown/wwe2k20/` | 1,022 B | WWE 2K20 (1015500, owned, 57.3 h) | README only. **Nothing extracted anywhere.** Delisted from Steam — needs DepotDownloader + Steam auth on the Oracle VM (Steam protocol is blocked on this VM). |
| `teardown/wwe2k22/` | 1,824 B | WWE 2K22 (1255630, owned, 49.2 h) | README only. **Nothing extracted anywhere.** Delisted from Steam — same Oracle VM path as 2K20. |

## What each one is wanted for (from the READMEs)

- **Wrestling Empire:** wrestling systems (move variety, match types, logic),
  world-building (career/backstage/universe), story-mode design patterns.
- **Fire Pro:** CPU-vs-CPU simulation (Mars watched/simulated 133 h — this is
  his reference for watch mode), creation depth (edit-a-wrestler), AI logic
  programming (tendencies, move preferences). Technique, not assets —
  Fire Pro is sprite-based.
- **Gang Beasts:** floppy/partial-ragdoll physics technique, controlling a
  physics-driven character, grab/throw physics with soft bodies. Feeds
  Bannon's physics directive (authored animation authoritative; physics takes
  over the struck limb/landing, blends back in ~0.25–0.4 s).
- **2K20 / 2K22:** animation libraries, rigs, CAW parts unique to each game,
  showcase/story structure. Same priority set as 2K19 batch 1, extended.

## Blocked-on-VM work (for the steam-runbook / Oracle VM lane)

- 2K20 + 2K22 DepotDownloader pulls (delisted apps — owner license required).
- Gang Beasts asset-bundle export (AssetRipper/UnityPy) — needs disk headroom
  this VM doesn't have.
- Ghidra decompile of Gang Beasts AI/physics method bodies (script.json is
  staged-by-reference in GRE; the work needs Ghidra + GameAssembly.dll).
