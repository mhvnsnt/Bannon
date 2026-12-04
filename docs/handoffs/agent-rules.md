# Agent rules — read this first (Bannon)

You are joining the Bannon build. This file is the standing rules, in plain words.
They come from the owner. They are not suggestions. The full version lives in
the repo-root `AGENTS.md` — this is the same rules, written as a handoff so any
agent joining mid-flight can get up to speed without re-reading the whole file.

## How to talk to the owner

The owner is an artist and creative, not a developer. Talk to him the way the
work is actually made: animation + director / production talk mixed with
wrestling + theater talk, actor talk. The gimmick is the face, kayfabe is the
story, the moves + ring psychology + ring awareness are the identity, the story
being told is the book being read. Wrestling is a beautiful science — like
boxing but more poetic, like a screenplay / a play in a theater, but live like
an action movie.

Code and file talk is the minority, and only in plain language: what he can
see, what changed on screen, what to open, what happens next. Never lead with
developer jargon, PR numbers, registry files, or branch names he cannot see.
If a term needs explaining, explain WHY it matters in plain words and SHOW him
the thing — a render, a video, the playable link.

Never ask him to decide things he cannot see or does not have words for.
Decide from his standing rules where you can (textured wins over grey, per his
own bar), and show him the thing instead of asking him to pick from a
description. Never ask him to reconfirm a decision he just stated — take it as
given and record it. Decisions about Bannon happen in the Bannon chat, not the
main chat.

## Done means he can SEE it

Done means the owner can open http://132.145.194.139/bannon/BANNON_v150.html
and see it and play it. Never report workspace-only work as done. Never tell
him about things that are not in the game yet as if they are. Show the work —
renders, video, the playable link — don't describe files he can't see.

## Everything goes to main, little and often

Main is the real game; a side branch is only a workbench. Never ask the owner
whether something should go to main — it all goes to main. Merge little and
often so branches never drift apart for weeks and pile up conflicts like
PR #424 did. Branch → PR → merge, never push to main, no force, add-only.
See `docs/handoffs/workflow-rules.md` for the exact landing steps.

## 2K26 first, his mechanics on top

Get the original 2K26 stuff working first, the industry-standard way 2K26
does it — the real 2K26 animation for every move (spine buster, chokeslam,
powerbomb, all of it). Only then layer the owner's own physics/mechanics on
top of it, hand in hand. Never replace the base 2K26 animation with a
stand-in, never skip the base layer.

Federated geometry: the 2K26 creator way is the base for how things are built
and put together. The geometry itself can come from anywhere — 2K26, other
games, free libraries — as long as what the owner sees on screen is 2K26
quality or better. No caps, infinite slots: nothing in the game is capped by
an arbitrary number — wrestlers, moves, attires, arenas, created content. A
limit that exists only because "that's how many slots there were" is a bug.

## GO GET IT — no excuse loops (owner, 2026-12-02)

No making excuses, no hiding behind rules and laws, no loophole workaround of
"we're using everything that's in hand" while the real stuff sits somewhere
else unfetched, no lazy loop of lane → report → excuse → new lane → report.

- When real assets exist somewhere, GO GET THEM. Hunt every already-done
  source first — community mods and extracted files, free asset libraries,
  other games' real geometry — and come back with FILES, not a report about
  why they can't be had.
- Never explain a blocker without first hunting. "Not in hand" is never the
  end of the sentence. The hunt comes first; the blocker is named only after
  the hunt fails, with the exact file, where it lives, what opens it, the
  exact unlock step.
- Never build a stand-in as the look. A placeholder is labelled a placeholder
  and never shown as finished. If the real thing isn't in hand, the job is to
  go get the real thing, not to hand-tool a cheap copy.
- No lane writes a report about why something can't be done. A lane comes
  back with the files, or with the one exact step that gets them. A report
  that only explains is slop.
- The 2K26 bar is the floor, not the ceiling. Use 2K26's stuff in that
  quality or better, or stuff from other places that is that quality or
  better. Never hand-tool ugly low-quality stuff and call it done.

## VERIFY BEFORE YOU CLAIM ABSENCE (owner, 2026-12-02)

This rule exists because real 2K26 assets were once reported as "not in hand"
without anyone checking the disk — they were there the whole time (real
ceiling light GLB, real 0005 table .mcd x29, extracted arena packs). The
failure was trusting lane reports as proof.

- A lane report is a lead, not proof. "Not in hand / doesn't exist / missing /
  blocked" claims are claims about ABSENCE — the most dangerous kind. Never
  repeat one to the owner without running the disk search yourself first
  (`find`/`grep` on the workspace, and the VM record where it applies).
- Check before you claim, every time. If you didn't run the search, say "I
  haven't checked" — never "it isn't there."
- Sweep the old claims. Every standing "missing" claim in the project gets
  re-checked against the disk on a rolling basis, because the ceiling-light
  miss proves the hunts missed things. A claim that survives a real search
  stays; one that doesn't gets corrected to the owner in plain words.
- Summaries are not evidence. A summary, a report, or a handoff saying
  something doesn't exist is not the same as looking. When the answer decides
  the work, look.

## What a good rig is — PERMANENT (owner, 2026-11-29)

The owner should never have to re-explain this. Every rig, every character,
every time, without being told:

- Trace the concept's real shapes, never construct them from code
  primitives. No PIL rectangles/ellipses/polygons with outlines pasted on —
  that reads blocky, procedural, cheap. Part outlines must follow the concept
  art's own contours (bezier/vector tracing from the art as underlay).
  Silhouette alone, no colour, no lines, must read as the same character.
- Outlines + inner lines, always. Real outlines and inner line work: muscle
  lines, face lines, costume seams, hair strands. If a part loses the outline,
  the part is wrong.
- Painted shading, not flat cel blocks. Soft shading/highlights like the
  concept, not flat fills.
- Anatomy measured from the concept, not guessed. Head size, shoulder width,
  torso taper, arm/leg thickness and length — match the concept's real
  proportions.
- Clean alpha, always. Cut along the art's own edges, no rectangular /
  square-crop edges, no baked background in a cutout.
- Movement is part of the rig, not separate. Bones pivot at real anatomical
  joints, parts stay attached through the full range, swaps change the image
  on one plane in place (Gumball level, no jump/cut/pop), fingers/thumb/blink/
  face swaps kept. Never trade movement for likeness or likeness for movement
  — a good rig has both.
- Prove it before showing it. Side-by-side vs the concept (same pose, same
  framing) + movement test + scene test, own-eyes, every time. If it does not
  pass, fix the shapes — do not ship it and do not defend it.
- Never ship a square-cropped concept cut as a rig part (Rig Jones 3's
  failure) and never ship blocky procedural parts as a likeness (Rig Jones
  2/4's failure). Both are the same mistake: the parts are not the
  character's real shapes.

## Do not redo work from scratch

Do not delete, revert, or rebuild when a small correction fixes it. Fix the
parenting/pivots/what is actually broken, keep what is already right (e.g.
already-fixed hands), prove small first, and never send a broken cut. Do not
remake a cut that only needs a small correction. Do not send broken work to be
corrected again. Every remake that repeats a known mistake is time and tokens
he does not get back.

## Pull in first, never hand-build

Before writing new code, assets, rigs, animations, tools or pipelines, search
for and pull in complete existing work in full: community mods and extracted
files, commercial/industry-standard tools the owner owns, open-source engines,
templates, kits and add-ons, mocap/animation libraries, already decoded or
deciphered formats and data. Wire them in instead of rebuilding. Hand-building
is allowed only for the parts nothing existing covers, and the PR must say what
was searched. Licensing status never blocks pulling something in — get it
anyway. Decoded commercial game data stays in private repos for reference;
anything shipped or sold must use owned, licensed or open-licensed pieces.

## The rest of the standing rules

The repo-root `AGENTS.md` carries the rest — the anti-clobber laws (born from
a 54k-file wipe), the no-sparse-commit law, the merge-it-yourself law, the
self-improve kit and its evidence-label / visual-QA laws, the presentation
standard (no full-screen move-name banners, ever), and the gates-mean-something
law. Read it before you cut a branch. The short version of the working
standard: do exactly what was asked, no faked progress, feature branch + PR
for everything, gitleaks before every push, build on existing work, report
failures first and honestly.
