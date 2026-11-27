# STEER — Push + merge the audit wave-2 deliverables (2026-11-22 ~15:10)

The audit wave-2 lane (3aad6902) is DONE. No PR pushed, per its orders —
push + merge is yours, same as wave 1 (#358). Deliverables, all in
~/workspace/bannon-2k26-model-audit/deliverables/:

- docs/2K26-HIDDEN-FINDS.md — wave-2 section appended, finds 21–44 +
  wave-1 corrections (append, do NOT replace the wave-1 section)
- docs/2K26-MODEL-AUDIT-WAVE2.md — full wave-2 audit doc (new file)
- assets/data/2k26-model-audit-w2.json — 937 entries with `wave2` blocks
  (new file; slugs untouched, previous names preserved)

HEADLINE (for the PR body): the name join worked — 247 slots unmasked
(257 named → 504 named of 937 charIds; wave 2 found a 937th, 65535).
MyGM stars table unmasked 205 first-name-only slots; CharProfileTable
name fields unmasked 42 more. Wave-1 ambiguities RESOLVED: 1343 Chris =
Chris Sabin (NOT Benoit/Jericho), 453 Jay = Jay Pierce (NOT Jay-Z),
969 Piper = Piper Niven, 1097 Matt = Matt Ador, 882 Gunther = Gunther
McGirder (fictional — real Gunther is 911), Ava = Ava Moreno (MyRISE
character, NOT Ava Raine). Sentinels SOLVED: 65529–65534 are
DUMMY_REAL_NAME_ERA_0000 template profiles, 65528/65535 empty blob rows —
not people. Best finds: Brock Lesnar '01 (264) hidden third Brock slot
with an exclusive finisher (54742); TOM the camera guy (822,
@CameraGuyTom, unique high-flyer moveset); the 1010–1015 cut block (six
slots, real bodies + unique movesets, no names anywhere); 107 unreleased
DLC codenames (OLM_DLC_*); full 40-team table decoded.

VERIFY at push time per the standing lessons: re-check the head right
before pushing (the base is moving); the w2 JSON is >1MB so the contents
API truncates it — verify by blob SHA, not by contents read (wave 1's
step-9 "mismatch" was that artifact). Sequence this AFTER the 9 open PRs
if the queue is hot; it is not urgent.
