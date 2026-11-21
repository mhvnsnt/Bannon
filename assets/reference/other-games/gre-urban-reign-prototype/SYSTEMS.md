# Urban Reign prototype — systems / what it feeds

Evidence standard: the prototype's own content could not be opened in
this pass (disk-quota wall; full evidence and resume path in
INVENTORY.md). What follows separates (a) what the prototype IS, from
archive-level facts verified by range-read, from (b) the base game's
systems, which are already wired from the retail teardown in Western
Heart and are the reason this prototype matters.

## What a Jul 19, 2005 review build adds

Urban Reign shipped in the US in September 2005; this disc is the
**Jul 19, 2005 review build** — the version sent to press. Two months
of final production separate it from retail, which is exactly the gap
where a teardown diff pays:

- **Cut or replaced content** — characters, stages, or moves present in
  the review build and removed/renamed for retail (or vice versa) show
  up as AFS table deltas (retail base: 3,606 files across DVD000/DVD001,
  listings in `data/`).
- **Debug/review hooks** — review builds of this era commonly keep
  debug menus and test stages; any extra entries in the prototype's
  AFS tables are the tell.
- **Earlier motion data** — the base game's combat (the regional
  grappling/partner-AI system CD2 inherits from) lives in the same .ppk
  motion packs; prototype packs may hold move variants that were
  re-timed or cut.

None of these are claimed as findings — they are the diff's questions,
and the diff is blocked (INVENTORY.md has the evidence + resume path).

## The base systems (already wired — cross-link, not re-derivation)

Retail Urban Reign's systems were torn down in Western Heart
(`teardown/urban-reign/`: TEARDOWN.md, PPK-FORMAT.md, VGS-FORMAT.md,
WIRING-INVENTORY.md, BANK-COMPLETION.md, UI-SYSTEM.md, plus the
missions/models/motion/afs-map subtrees, and the CD2 chat's Step 1–2
work built Kid Blue/Brick on this chassis in ConcreteDragon2). For the
CD steal list, Urban Reign is a **Part A / design-lineage** source
(A1 combat feel — partner AI, regional pain, grappling; A2 mission
structure; A5 crowd/world life) rather than an S-item source: the
study's S1–S15 numbers come from the other seven games in this wire-up.
The prototype, once diffed, feeds the same A-lines with pre-release
variants.
