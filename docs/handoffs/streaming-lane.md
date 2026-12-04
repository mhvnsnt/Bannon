# Handoff — Streaming lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Owner bar (2026-11-23): everything must stay saved/stored, easy to
render, easy to load, load ONLY what it needs at a time, work like a real top
game — right now too slow, glitchy, laggy, unplayable.

## What this lane did
- Measured how 2K26 actually loads (from the files in hand): storage is small
  separately-addressable pieces across many archives, never one monolith — 14 CAK
  packs, 137.81 GB installed; one character spans 3+ archives; one animation is
  one `.adef` + one entry in one range bank (78 banks, 25,454 entries); one arena
  is a ~500-byte profile + part files; the mode/rules layer is ~1 MB of tables;
  strings are one 714,104-string database. Every `.mcd` carries 4 detail levels
  (crowd 6) + separate low-poly shadow stand-ins — **Bannon's converter throws
  all of them away, shipping the highest detail only.** Textures are mipmapped DDS
  (11 levels at 1024²) — Bannon converts to WebP (no mip chain).
- Honesty correction: "we have it all decrypted" is NOT true — 38.5% mapped,
  ≤1.8% extracted, ~0.2% decoded, 7 unknown CAKs hold 95.94 GB (87.6% of pack
  bytes) with no file list. And 2K26 is an installed disk game, not a cloud
  streamer — Bannon's "server way" is an adaptation (VM = disk, phone cache =
  install), not a copy.
- Designed Bannon's three layers: server (VM) = the disk (whole 4.48 GB stays
  deployed) → phone cache (service worker) = the install (precached shell + vendor;
  cache-first models/clips by versioned address; resident set pinned, never
  evicted) → resident layer (live menu, loaded once per session) → per-match
  stream-ins during select/entrance, never at the bell. Match start is a handoff,
  not a load event. Clip rule: warm set = only the two fighters' moveset clips;
  everything else lazy per move, one JSON at a time; never the whole 71.1 MB corpus.
- Reconciled the menu (M-1–M-7): resident set is the pair Toxin vs Locomotive;
  menu crowd = flat billboards ~3k tris, match crowd = impostors + near fans;
  FIGHT NOW <5 s / swapped opponent <10 s; M-5 arena/show switching still open;
  M-7 cover/branding is the owner's call.
- Targets: first input <30 s, ≥30 FPS at LOW/POTATO, match census ≈154k tris,
  programs <60 — proven by fresh phone census + the owner's `?boottime`/`?perf`
  + look-checks (V-1–V-14).
- Recorded 16 blocked questions (Q1–Q16, each naming the exact file/table) + 8
  extraction blockers (C-1–C-8) + 12 runtime questions (A-1–A-12).

## What is landed vs what is still workspace-only
- The streaming design is a workspace record:
  `~/workspace/bannon-2k26-streaming.md` (300 lines) — staged as a doc by the
  land-everything sweep. The design itself is implemented by the fixes bucket
  (P0-1/P0-2 loader + resident rule, P0-4/P0-3, P2-12/P0-5, P1-11, P1-6/7/8/9,
  P1-10, P2-13, P2-14 in part) — see the FIXES bucket.
- Still owed: P1-11 gap (settle compile timed +4000 ms, not gated on the bell —
  needs the bell trigger location); P2-14 (defer non-boot JS) does not exist yet;
  menu-to-match crowd swap M-1b still undefined.

## Next step
The fixes bucket carries the streaming implementation through the merge. After
landing: measure first input and FPS on the phone against the targets above,
then close P1-11, P2-14 and M-1b.

## Owner rules that apply
- Load only what the screen needs, when it needs it. Never the whole game at once.
- Done means the owner opens the live link and it moves fast on his phone.
- No vague "blocked" labels — exact file, location, unlock step (owner callout
  2026-11-23 09:43 EST).
