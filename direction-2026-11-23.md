# Direction addendum — 2026-11-23 (Bannon chat)

Plain-words record of what the owner said on 2026-11-23, what we agreed, and where the game is heading. Written so any lane, now or later, can read this and know the direction without re-asking the owner. Everything below is the owner's word or a direct consequence of it — nothing invented.

## 1. The owner played the live game — it is unplayable (owner, 2026-11-23 ~07:49 EST)

He played the live build on his phone (http://132.145.194.139/bannon/BANNON_v150.html) and reported, in his own words:

- It loads really slow — about five minutes before he can move his character at all.
- Once it runs, it is under 2 frames a second, often under 1, hitting zero. That is unacceptable.
- The characters move like ragdoll puppets held up by strings (his comparison: Human Fall Flat) — no weight, no stepping like WWE 2K26, not walking like real wrestlers.
- The fight does not work: he can start a grapple (a spine buster) and lift the other wrestler, but he cannot deliver or finish any move. Strikes do not work. The fight buttons do not answer when he taps them. He got stuck holding the other wrestler in a spine buster and all he could do was move him around.
- The one thing that DOES work is his own carry mechanic — the "forklift stick": while holding a wrestler, he can carry and move him around. That stays exactly as it is. The finish has to work WITH it, not replace it.

What this means for the work: the game must get fast enough to play on a phone, the characters must walk and move with weight like 2K26, and every move must start AND finish. "It loads and you can see a ring" is not done. Done is: he opens the link, it loads fast, it runs smooth, and he can fight a full match.

## 2. The architecture rule — the rule for everything (owner, 2026-11-23)

Get ALL the 2K26 stuff working FIRST, the way 2K26 does it — the real, original 2K26 animation for every move (spine buster, chokeslam, powerbomb, all of it). Only then do the owner's own physics and mechanics layer on top of it, hand in hand.

- Never replace the base 2K26 animation with a stand-in. Never skip the base layer.
- 2K26 animation is the base layer. Bannon physics, ragdoll, and the owner's mechanics sit on top.
- Why this order matters (owner's words): without the working commercial standard, his hand-tooled stuff feels like a prototype. And without his innovations working, the old stuff stays boring. The two have to come together to feel like something new and different.
- His game has specific mechanics and physics no other wrestling game has. Those are what make it his — but they only work if the standard base underneath them works first.

This rule settles arguments. If a lane has to choose between "get the 2K26 move working" and "build the owner's twist on it," the 2K26 move comes first, every time.

## 3. Standing rules (owner, 2026-11-23 — already recorded in the handoff, repeated here so this addendum stands alone)

- Everything merges cleanly into main. Always. Main is the real game; a side branch is only a workbench. Never ask the owner whether something should go to main — it all goes to main. Merge little and often so branches never drift apart for weeks.
- Done means the owner can open the live game link and SEE it. Never report workspace-only work as done. Show renders, video, the playable link — do not describe files he cannot see.
- Never ask the owner to decide things he cannot see or does not have words for. Explain WHY a question matters in plain words, decide from his standing rules where possible, and SHOW him the thing instead of asking him to pick from a description.
- Do not redo work from scratch. Do not delete, revert, or rebuild when a small correction fixes it. Fix what is actually broken, keep what is already right, prove small first, and never send a broken cut.
- All Bannon decisions happen in the Bannon chat, not the main chat. Main chat is only where approval cards show up.

## 4. The referee — keep the big file, just make it all work (owner, 2026-11-23 ~07:45 and 07:54 EST)

The owner was shown the referee side by side: the big web copy of referee_f_10 next to the small main copy and a sibling referee. He confirmed: keep her file, just make it all work.

- The big file (4,883,812 bytes) is the correct model. The merge keeps it. The small copy is the same woman with no pictures at all; the sibling is a different person (a bald man).
- Why it is bigger, measured from the actual file: it is not a bigger body. Same body, same 16,169 triangles, same 10 parts, same 188 joints. The whole extra size is pictures inside the file: hair picture 2,824,891 bytes (her hair in a bun — the bald refs do not carry one), body picture 1,258,062 bytes (striped shirt and pants, skin, face, and a small WWE badge), eye 1,115 bytes, pink corner of the eye 25,047 bytes.
- The textures on the render were WRONG and are being fixed before they are shown again: one leg brown while the other is striped, a grey square on the chest, and thin noisy stripes instead of clean bold ones. Same defects on the sibling. Fix the texture assignments, then show all three again. Do not re-render the same broken textures.
- The hair picture alone is 2.82 MB and heavy for a phone — worth shrinking later for phone weight, after the merge. Do not shrink it by deleting her hair.

## 5. Work running now (2026-11-23, after the playtest)

- Performance lane: find exactly why the game loads in ~5 minutes and runs under 1 frame a second on the phone, and fix it — fastest look that still moves fast, cleaned up and optimized for the PWA and phone.
- Playability lane: trace why a grapple has no finish, why strikes do not fire, why the fight buttons do not answer on touch, and why nobody walks with weight — and wire the real 2K26 animations to the moves so a spine buster delivers, keeping the forklift-stick carry working.
- Referee texture-fix lane: correct the texture assignments on the referee models (see section 4) and re-render.
- North Star research lane: reading the North Star files and the important repo documents, listing what they are called and what they say in plain words, and inventorying the owner's own mechanics against the industry-standard base they sit on. Its findings go into this same direction record when they arrive — see section 6.
- The merge: PR #424 is still open. The game server does the merge itself through its helper (self-hosted runner oracle-bannon on the VM). Buckets A/B/C carry the reconciled handoff and checkpoint, the authored text merges, the animation-live kit, and the file pick lists; the merge job file goes last because its arrival starts the job. The Integrity check cannot run right now because of a GitHub billing / spending-limit block — the owner has not yet decided whether to fix the billing or move that check onto the runner. Do not add a payment method without the owner.

## 6. Still open — to be folded in here when it lands

- North Star findings (lane running 2026-11-23): the named list of the North Star documents, what each one says, the inventory of the owner's mechanics, and how each one sits on its industry-standard base. When that lane reports, append its summary to this addendum — do not leave it in a side record only.
- The GitHub billing / spending-limit decision (owner, asked 2026-11-23): fix the billing, or move the Integrity check onto the self-hosted runner.
- TerraBox sign-in: the owner was asked for a one-time Google code (2026-11-23) and has not sent it. Backup transfer route only — the GitHub/runner route is the way the merge lands.

## Tripo inventory (2026-11-23)

Owner-confirmed: "Triple 3D" is **Tripo** (Tripo AI / Tripo3D Studio) — spoken as
"Triple" through speech-to-text; every document says Tripo. The owner's original/book
characters are Tripo-made statues (zero skinned bones), being upgraded to the 2K26
rig, BANNON first. **Inventory: `assets/models/TRIPO_INVENTORY.md`** — **120
Tripo-confirmed files** (52 documented in `assets/models/` top level + 67 attires in
`assets/characters/` + 1 in model_sources.json), 82 UNKNOWN top-level files (no doc
names them Tripo — parsing will resolve them via `tripo_` material names), 1 NOT
TRIPO. Measured 3 (all ~18k tris — the "500k+" claim does not hold); 199 still owed
by browser download in batches. Attire order: Tripo first, then 2K26/2K mods, then
lesser-quality last. **Lands via Bucket D follow-up push** — Bucket A already went up
without it.
