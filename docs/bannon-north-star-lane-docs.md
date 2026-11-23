# Bannon — North Star Files & Important Repo Docs: Research Record

**Lane:** North Star docs research lane, 2026-11-23 (07:54 EST start).
**Repo:** `mhvnsnt/Bannon` (private). **Branches checked:** `main` (head `4f02c164354b17e562a4de0cddddfc10914d8e8b`) and `muse/web-upgrade` (head `73c7a8a87958acbb3649e68758b5f0fa232d7321`).
**Method:** read-only. Files fetched via the GitHub connector CLI (`get_file_contents`, `search_code`), plus copies already in `~/workspace/bannon-424-reconcile/` (verified byte-identical to the live files with `diff -q`). No repo writes, no pushes. North Star files were read in full; the important repo docs were read in full except where noted.

**How to read this record:** each entry is in plain words — what the file says the game is, what it demands, what it rules out. Dates/versions are given where the file states them. Contradictions are flagged, not quietly resolved. Branch sameness is noted per file.

---

## 0. The short version (what the North Stars are)

Bannon has **two north stars** — two indie wrestling games the owner studies and copies the design DNA of:

1. **UltraViolence Pro Wrestling (UVPW)** — solo-dev deathmatch game by "Adam" (@Gackdaw / @UVWPRO). Its thesis is *the logistics of deathmatches*: Shot Caller, combo/rhythm flow, high spots, Create-A-Weapon, light-tube ropes, table scaffolds. **Cancelled May 8, 2026** (indefinite hold, no team). No public build or files exist anywhere.
2. **Neckbreaker: Visceral Pro Wrestling** — physics-driven indie wrestling game by Steve Masson (@StevoMasson), Steam app 3083730. Its thesis is *active ragdoll physics*: no two impacts the same, lift is a strength-vs-exhaustion struggle, environment as weapon, crowd momentum feeds performance. Unreleased, Steam TBA, no build ever uploaded, no developer post since 2026-10-10.

The standing rule (owner, 2026-07-25, `docs/NORTH_STARS.md`): **research both north stars every session and keep pulling from them.** They sit **on top of** the existing MDickie + WWE-2K goals, not instead of them.

The owner's own summary of the feel target (Mars, 2026-11-19, recorded in `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` and the lane-C worklog): *"the game should feel like everything WWE games have always been missing, built on a commercial industry standard — the AKI / 2K / VPW2 / King of Colosseum 2 moves and systems, driven by Bannon's physics (momentum, weight, collision — not canned clips), with the Ultra Violence + Neckbreaker mechanics on top. Shot Caller + Flow ARE that top layer."*

---

## 1. North Star files — named list (exact paths + branches)

All North Star files live in `docs/northstars/` (plus `docs/NORTH_STARS.md`). **Every one of them is byte-identical on `main` and `muse/web-upgrade`** — same sizes, same blob SHAs. There is no branch difference anywhere in the North Star material.

### 1.1 `docs/NORTH_STARS.md` — both branches, 7,153 B, 115 lines

**The standing doc. The one to read first.** Dated 2026-07-25 (owner's rule). It names the two north stars, says why each matters, and lists what to build from each.

- **UVPW** (dev "Adam" / @Gackdaw): solo-developed deathmatch game; the owner is *on Adam's team*; Adam suspended release indefinitely for lack of a team and brought the owner in; the owner has the go-ahead to recreate and build on Adam's game/systems, keeping Bannon as its own game in its own universe, and to exchange progress both ways. Named mechanics to mirror: **Shot Caller** (signature), combo/rhythm system, high spots, Create-A-Weapon, light-tube ropes, six table scaffoldings. 1v1 only at launch by design — "environmental-state depth beats roster breadth".
- **Neckbreaker** (Steve Masson): physics-driven; active ragdoll affects every grapple, slam and strike; lift is a strength-vs-exhaustion struggle; environment as weapon (turnbuckles, rope tangles, balcony/ladder dives, tables, exploding light tubes); crowd momentum feeds performance.
- **What was already built against them at that date (2026-07-25):** `BANNON_IMPACT` kinetic impact model (measured 2.41x spread on identical moves, clamped 0.55–2.05) and `BANNON_LIFT_CHECK` overexertion.
- **Status table at that date:** Shot Caller NOT BUILT, Flow PARTIAL, turnbuckle PARTIAL, ragdoll blend PARTIAL, light tubes NOT BUILT, rope tangle NOT BUILT, Create-A-Ring NOT BUILT, Create-A-Weapon PARTIAL, crowd weapons NOT BUILT, table scaffolds PARTIAL, dive tiers PARTIAL, crowd momentum PARTIAL, overexertion BUILT, impact variance BUILT, reversal meter PARTIAL.
- **IP guardrails:** no real wrestler names/likenesses, no real promotions, no trademarked terms; systems/design DNA only; no copied code/art/text; no partnership claims.

**⚠️ Contradiction (flagged, not resolved):** this standing doc's status table is from 2026-07-25 and was **not updated** after the November wiring. `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` (2026-11-19, §1.3) says all of P1–P9 are now BUILT + WIRED. The standing doc still says Shot Caller NOT BUILT and Flow PARTIAL. Anyone reading only this file gets a stale picture.

### 1.2 `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` — both branches, 18,787 B, 186 lines

**The current state of the North Star work.** Dated 2026-11-19, lane C, branch `muse/owner-northstars`. This is the map of how the two north stars' design DNA became Bannon's own systems (no files were ever obtained for either game — the DNA was designed from research, not copied from source).

- **P1 Shot Caller, P2 Flow (`BANNON_FLOW`), P3 turnbuckle API + corner trap, P4 impact-driven ragdoll blend, P8 crowd momentum → performance — BUILT + WIRED by W5 (2026-11-19)** via a `UBannonCombatResolver` hub on the match manager.
- **P5 light tubes + rope tangle, P6 deathmatch logistics pack (Create-A-Ring, crowd-thrown weapons, announce tables, dive tiers), P7 Create-A-Weapon, P9 overexertion extended — BUILT + WIRED in W5 PR B** (stacked branch `muse/w5-northstars-p5-p9`).
- **Verification, honestly labelled:** native laws CTEST-VERIFIED 20/20 (cmake 3.28 / g++ 13.3, 2026-11-19); UE components STRUCTURALLY_VERIFIED only — no UE toolchain in the sandbox, so the first real UE compile is still ahead. Bannon CI was billing-blocked (Actions minutes exhausted ~Nov 5).
- **Recorded deviation from the gap plan:** dive tiers were deliberately **NOT** put on the existing damage curve (the gap plan said otherwise; the map records the deviation).
- **Open items:** first real UE compile; wiring arriving AKI/2K/VPW2/KoC2 move data into Shot Caller spots (2K rows pass `-1` move id until the move-data lanes land row ids).
- **Shared currency:** `crowdFavor` (0..1) is the shared crowd currency between P8 (crowd momentum) and King of Colosseum 2 crowd psychology.
- **Sourcing rule change (Mars, 2026-11-19):** *"get every game's files from wherever they can be gotten — Steam, archive.org, modding communities, repacks, file-sharing, anywhere. Don't ask, don't wait, never purchase-gated as the fallback."* This supersedes the old ownership gate ("download ONLY if released AND Mars owns it / do not buy"). Current fact unchanged: **nothing to get for either north star right now — WATCH ONLY, do not chase.**
- **Feel target** quoted in §0 above.

### 1.3 `docs/northstars/BANNON_GAP_PLAN.md` — both branches, 8,552 B, 80 lines

**The gap plan.** Dated 2026-10-05. Fifteen targets, P1–P9, in priority order: **P1 Shot Caller first, P2 combo/rhythm second.** Statuses at that date: Shot Caller NOT BUILT, Flow NOT BUILT, turnbuckle PARTIAL, ragdoll blend PARTIAL, light tubes NOT BUILT, rope tangle NOT BUILT, Create-A-Ring NOT BUILT, Create-A-Weapon PARTIAL, crowd weapons NOT BUILT, table scaffolds PARTIAL, dive tiers PARTIAL, crowd momentum PARTIAL, overexertion BUILT, impact variance BUILT, reversal meter PARTIAL. Same IP guardrails as §1.1 (no real names/likenesses/promotions/trademarks; systems/DNA only; no copied code/art/text; no partnership claims). Outreach to both creators: no response as of 2026-10-05. This is the plan the system map (§1.2) later reports as built.

### 1.4 `docs/northstars/NECKBREAKER_DEEP_DIVE.md` — both branches, 4,174 B, 54 lines

**First Neckbreaker research pass.** Research date 2026-10-05. The baseline facts: physics-driven indie wrestling game, active-ragdoll engine, "no two impacts the same", lift as strength-vs-exhaustion struggle, environment as weapon, crowd momentum. Unreleased, Steam TBA, no build uploaded. Engine unconfirmed (Unity best inference, low–medium confidence; Unreal effectively ruled out by the minimum specs). Later overturned/corrected in places by the 2026-11-19 round-2 research (§1.5).

### 1.5 `docs/northstars/NECKBREAKER_RESEARCH.md` — both branches, 31,334 B, 220 lines

**Neckbreaker round-2 research.** Dated 2026-11-19. The deep research file. Key findings:

- Public development since ~2020–2022 (Steam page Jul 16, 2024); SteamDB last modified 2026-07-16; no depots, no build ever uploaded; no announcements ever; 18 Steam discussion topics, no developer replies.
- **No Masson post since 2026-10-10 anywhere** (six weeks of silence as of 2026-11-19). That post was a tribute to wrestler PAC, who died 2026-09-27 — the post was a memorial first, a dev update second ("Regular updates are returning" was attached to the tribute, which may partly explain why no follow-ups came).
- **New finding — the "Spike" impalement mechanic:** a spiked plank (Cope's AEW weapon "Spike") can lodge in a wrestler's back. Masson's Mar 22, 2025 clip shows it, 3 days after the AEW Dynamite Mar 19, 2025 Cope vs Moxley spot. Design note: a persistent embedded-object/impalement system — a weapon that attaches to a wrestler's body and stays there; no released wrestling game is documented to have this. Distinct from UVPW's modular Create-A-Weapon.
- Peer validation: Casual Pro Wrestling's dev (Sep 8, 2024) publicly credited Masson's clips with changing CPW's direction toward more ragdolling — the strongest third-party endorsement found.
- Fans on Steam are asking if the game is vaporware ("this game is never gonna release", Mar 3, 2026; "Any updates?", Aug 2026).
- Engine still UNCONFIRMED; Unity best inference, low–medium confidence.

### 1.6 `docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md` — both branches, 5,699 B, 63 lines

**First UVPW research pass.** Research date 2026-10-05. Baseline: solo-dev deathmatch game by Adam (@Gackdaw), "the logistics of deathmatches" as thesis; dev ~14 years in the industry, on the Arkham games team. Owner is on Adam's team; Adam brought the owner in; go-ahead to recreate and build on his game/systems. Named mechanics: Shot Caller, combo/rhythm, high spots, Create-A-Weapon, light-tube ropes, six table scaffoldings. **Cancelled May 8, 2026** (Gackdaw, indefinite hold). No public build/demo/files anywhere (30+ sources checked). Do NOT confuse with "Ultra Pro Wrestling" (Sam Vallely / Hyperfocus Games, Steam app 2294210) — a different game.

### 1.7 `docs/northstars/UVPW_RESEARCH.md` — both branches, 89,850 B, 391 lines

**UVPW round-2 research, the biggest North Star file.** Dated 2026-11-19. This round **overturns 4 claims from the first deep dive**:

1. **Shot Caller IS documented** — Apr 10, 2021 Dre41 interview: pre-match, both players call 3 spots, shared 3-slot bar, promoter bonus; named Apr 18, 2022; Jun 23, 2026 "spot caller" thread — shared match-points bucket, spots dynamically load in.
2. **A stamina system IS documented** — blue bar, Sep 2021 reveal; GAS attributes Jun 8, 2025.
3. **Tournament modes WERE planned** — including a historic-tournament tape library, which became Jun 2026 "Tapes" (VHS story mode).
4. **A Steam page DOES exist but is private** — a private Steam page + a Steam Deck-tested build exist (Gackdaw, Dec 25, 2025, CRITICAL! Ep 100).

Also new in this round:

- **Ghoul system:** a meter fed by deathmatch spots/weapon use, ghoul finishers, a head-lock feed mechanic, cinematic body-horror cameras.
- **Stat-effect / modular status system** evolved into context tags + GAS.
- **XP / combo scoring:** reversal meter 5 segments, timing bonus like Gears active reload, XP store like SmackDown Mall, weapon bonuses (e.g. "The Razzle Dazzle" 2,000 XP).
- **Create-A-Deathmatch** (THPS skatepark analogy, shareable presets), weapon sockets, Create-A-Weapon (glue templates), Create-A-Ring (per-side ropes, no Create-A-Venue).
- **Match types as building blocks, not presets.** High-spot systems (falling velocities, "helping hand" aim assist, catch counters, stalling grapples). Irish whip as a systems stress test. Portals (SmackDown 2-style area transitions), crowd fighting, blood/ring destruction with persistent debris — "leave a trail".
- **Roster ~15–20 real wrestlers only, waves of 5–6.** Gorlando partnership (10–15 real contraptions + 5–10 new). **~200–250 core moves target.** Dec 2025 build state (contextual weapon placement, down states by stamina/health, climbing/perches, tables as the breaking point where work stopped).
- **Engine: Unreal Engine 4, confirmed high confidence;** GAS-based architecture; custom tools HEAT (move authoring), homegrown context-tag graph chooser, Logic Driver plugin, iClone, Rokoko mocap.
- Gackdaw's design target, quoted: *"I'm just trying to clone WrestleMania 19, dude."*
- **High Dives** confirmed as a separate Gackdaw physics spot-setup sandbox game.

### 1.8 `docs/northstars/UVPW-RESEARCH-INDEX.md` — both branches, 4,865 B, 91 lines

**Index of the UVPW research.** Dated 2026-11-19 research / 2026-11-20 swept in. Points to the research file (§1.7), the files manifest (§1.9), and the UVPW raw evidence under `docs/northstars/sources/uvpw/` (§1.13). Notes that `UVPW_DESIGN.md` is **not in this folder — it lives in PR #123** (open, per `HANDOFF.md`). Verified this lane: `docs/northstars/UVPW_DESIGN.md` does **not** exist on `main` (or on `muse/web-upgrade` — it was not found in either branch's file listing).

### 1.9 `docs/northstars/UVPW-FILES-MANIFEST.md` — both branches, 635 B, 10 lines

**Manifest of the UVPW raw evidence.** Dated 2026-11-19. Lists the `docs/northstars/sources/uvpw/` evidence tree (critical_rss.xml + transcripts/ + tweets/ + video-metadata/). A pointer file, not content itself.

### 1.10 `docs/northstars/FILE_HUNT_LOG.md` — both branches, 16,812 B, 151 lines

**The file hunt.** Hunt date 2026-11-19. The verdict: **no files exist anywhere public for either north star game; the only path is a creator handing over a private build.** Mars contacted both creators; no files delivered yet. Content-farm pages pretending to offer Neckbreaker downloads are spam — **do not download from them.** The hunt is what makes the sourcing-rule change (§1.2) a "watch only" situation: there is nothing to get right now.

### 1.11 `docs/northstars/STEAM-NECKBREAKER-ADDENDUM.md` — both branches, 4,708 B, 93 lines

**Steam/Neckbreaker addendum.** Dated 2026-11-19, updated in W5 the same day. Carries the sourcing-rule change in its full form: get every game's files from wherever they can be gotten — Steam, archive.org, modding communities, repacks, file-sharing, anywhere; don't ask, don't wait, never purchase-gated as the fallback. This is the document that **supersedes the old ownership gate**. Same-day companion to the system map (§1.2).

### 1.12 `docs/northstars/VERIFICATION_2026-11-19.md` — both branches, 4,989 B, 90 lines

**Verification log, lane C.** Dated 2026-11-19. Records what was verified on that date (no files obtained for either game; code survey; native ctest results; the feel target from Mars). **⚠️ Contradiction (flagged, not resolved):** §3 of this log still states the **old** sourcing gate ("download ONLY if he owns it… Do NOT buy it without his say-so") while the addendum from the **same day** (§1.11) says that gate is superseded. The verification log was not updated to match. Anyone reading only this file will follow the old rule.

### 1.13 `docs/northstars/sources/README.md` — both branches, 1,527 B

**Readme for the raw-evidence folders.** Points to the two source trees below. Read in full.

### 1.14 `docs/northstars/sources/neckbreaker/` — both branches, 6 short source notes (read in full)

- **`neckbreaker-coverage-index.md`** (3,889 B): where Neckbreaker has been covered — CRITICAL! podcast Ep 52 (~late Jul 2024, estimated; audio only, no transcript), SmackTalks YouTube early Apr 2025 (only YouTube news coverage found), bethebooker.net (rolling admin placeholder release dates; live pages return 403), Wikipedia's list of upcoming wrestling games, Bluesky @stevemasson.bsky.social (profile exists, no posts rendered). No interview with Masson found anywhere. No YouTube channel, Instagram, TikTok, Discord, or GitHub for Masson/Neckbreaker found.
- **`neckbreaker-cpw-shoutout.md`** (2,056 B): Casual Pro Wrestling's Steam announcement "Delays Announcement," Sep 8, 2024, publicly credits Masson's X clips with changing CPW's direction (more ragdolling than originally planned). By Sep 2024 Masson had been posting dev clips for "several years" — public dev since ~2021–2022 at the latest. CPW itself is a different game (Unity, Early Access Dec 2023) — its facts are context only.
- **`neckbreaker-pac-tribute.md`** (2,294 B): PAC (Benjamin Satterley, AEW's PAC / WWE's Neville) died Sun Sep 27, 2026, aged 40, of bronchial asthma (Cook County Medical Examiner, confirmed Fri Oct 16, 2026). Masson's Oct 10, 2026 post (13 days later) was a tribute first, dev update second — "Regular updates are returning. For now, here's a glimpse at just how much Pac influenced my game." + 9-sec video. 45 replies, 100 reposts, 977 likes, 35K views. No Masson post newer than Oct 10, 2026 found anywhere as of Nov 19, 2026 (caveat: X is blocked for direct text fetch, so this is search-index absence, not a direct timeline read).
- **`neckbreaker-spike-moxley.md`** (3,238 B): the "Spike" identification and evidence chain — Masson's Mar 22, 2025 X post shows a wrestler standing on a dark spiky board; the object is Cope's AEW weapon Spike (black wooden board with nails); the clip demonstrates spikes lodging in a wrestler's back. Evidence: SmackTalks video early Apr 2025 + gist.ly AI summary (second-hand), ScreenRant Mar 21, 2025, CAGEMATCH fan ratings, Tony Khan at the AEW Dynasty scrum. Timing: Dynamite spot Mar 19, 2025 → Masson's clip Mar 22, 2025 (3 days later). Confidence: object identification HIGH; mechanic (spikes lodge in the back) MEDIUM-HIGH (rests on the AI summary; a video transcript would confirm). Design note: persistent embedded-object/impalement system, no released wrestling game documented to have it.
- **`neckbreaker-steam-threads.md`** (2,652 B): Steam Community threads, opening posts recovered via search-index snippets (thread pages not reachable by text fetch; archive.org returned 403). "Any updates?" (R4veZer0, created on/before Aug 22, 2026, 11 replies, last activity Oct 12, 2026); "Vaperware?" (Feb 26, 2025); "is this game still happening?" (Jul 18, 2026); "this game is never gonna release." (Mar 3, 2026). Listing-date correction: the deep dive listed "Any updates?" as Oct 12, 2026 — that is the **last-reply** date, not the creation date. Still unread (bodies not in index): "Future demo", "I have ideas…", ""Co-Op" Mode?", "When is the early access?", "Please give us any updates, even a small one!", "When are we going to get a updated date on the game". Hub: 18 topics, no dev replies, no new topics.
- **`neckbreaker-steamdb-reverify.md`** (1,987 B): SteamDB re-verification, all fetched live Nov 19, 2026. App page unchanged vs the deep dive: last_modified 16 July 2024 08:26:11 UTC; ReleaseState prerelease; Store Release Date "To be announced"; First seen 29 June 2024; Store Asset Modification Time 2 July 2024; excluded from Family Sharing; 1 language (English); full controller support; single trailer (Gameplay Teaser Trailer, Jul 16, 2024). **Still no depots, still no build uploaded.** Steam news hub still empty. Minimum system requirements (via mirrors): CPU Intel Core 2 Duo E8400, GPU NVIDIA GeForce 510, RAM 8 GB — far below anything UE4/5 would list, the strongest (if indirect) evidence on engine identification.

### 1.15 `docs/northstars/sources/uvpw/` — both branches, raw evidence (listed, not read in full)

- **`critical_rss.xml`** (246,606 B) — the CRITICAL! podcast RSS feed (the source for the Dec 25, 2025 Ep 100 private-Steam-page claim).
- **`transcripts/`** — 21 files.
- **`tweets/`** — 3 files.
- **`video-metadata/`** — 28 files.
- These are raw evidence backing `UVPW_RESEARCH.md` (§1.7). Listed, not read in full — they are source material, not direction documents. No separate UVPW source notes exist in the folder (unlike the six Neckbreaker notes in §1.14).

### 1.16 North Star lane records (not canonical North Star docs — listed for completeness)

- **`docs/verify-program/lanes/w5-northstars/W5_NORTHSTARS.md`** — both branches, 11,051 B. W5 done; both PRs open (#117, #118), no merges; audit found 5 systems complete with ZERO callers; what got wired/built; verification honest labels (native 20/20 ctest; UE structural only); still missing: first real UE compile, Blueprint duplication check, 2K move-library row ids, weapon actor classes in C++, spine-damage fighter pool, bleed-risk flag surfacing, mid-air interception stub, barricade distance assumption, per-fighter heat, StrikeMass ratio, `BANNON_CAW_FRONT` / `BANNON_CREATION_SUITE` have no UE references.
- **`docs/verify-program/lanes/w5-northstars/W5_PLAN.md`** — both branches, 3,388 B. Lane working notes (2026-11-19): branches `muse/w5-northstars-wiring` (PR A) and `muse/w5-northstars-p5-p9` (PR B, stacked); design decisions (resolver hub in BannonCore, GAS ability, AKI AnimIds vs 2K -1); NO merges to main; UE structural only, native ctest-verified.
- **`docs/verify-program/grok-lanes/lane-northstars/WORKLOG.md`** — both branches, 6,374 B. Lane C worklog (branch `muse/owner-northstars`, off main `8075e7d`, never merge, no PR, coordinator integrates); verification (no files obtained); code survey at 2026-11-19 (P1/P2 zero refs; turnbuckle + corner-trapped stubs empty; `BANNON_IMPACT` as a named symbol absent from native/UE code; crowd loop open; GAS only `UBannonGodWithinGAS`); build done, ctest 16/16; pushes `947fb49` / `93205c2` / `81397ab` (branch head `81397ab4`); feel target from Mars via parent (quoted in §0).
- **`docs/lane-records/grok-declined/lane-northstars/`** — lane staging copies (native-test/, push1/2/3.paths, stage/) — declined-lane records, not canonical docs. Listed, not read in full.
- The `w5-northstars/` lane folder also contains `pr-a-body.md`, `pr-b-body.md`, `verify_w5_p5p9.py`, `verify_w5_structural.py`, `mktree_w5.py`, `msgs/` — PR bodies and scripts only, not read (not needed for this record).

---

## 2. The important repo docs — named list (exact paths + branches)

Read in full on both branches unless noted. Branch sameness is stated per file.

### 2.1 `docs/HANDOFF_CURRENT_WORK.md` — DIFFERS between branches

- **main:** 101,414 B, 476 lines. **muse/web-upgrade:** 115,919 B, 550 lines. Read in full (main copy; the web copy's extra sections identified by diff).
- **What it is:** the running work log — append, don't rewrite. The live record of what has been done, what is in progress, and what is blocked, from 2026-11-19 through 2026-11-22.
- **Plain words:** it says the game is a living build that keeps getting real systems from real games wired into it, and it records every step honestly — including the failures (CI down for billing, Pages frozen at run #213, 2026-10-14; Oracle VM disk FULL incident 2026-11-21; the live VM build shipping a procedural ring because the deploy tree only ships literally-named files; the phone playtest where Mars said "animations aren't happening… we can't move your model… freezes").
- **What it demands:** the sourcing rule (Mars, 2026-11-19 — get files from anywhere); "pre-made parts first" (Mars, 2026-11-20 — "you don't build a battery for a machine… you order it online"); web-upgrade program rules (multi-source roster, canon program, arena directive, innovative systems the commercial way, no merge to main before Mars's visual confirmation, legacy procedural never deleted); the owner-ordered FULL OPEN-WORK LIST (9 items, 2026-11-22 wave 5): every model on the 2K26 skeleton; decode the clips; paired moves + euphoria ragdoll on top; clean skinning; mobile full speed; arena/ring/crowd from 2K26 files; attire; 2K26-style menus; built on top — Bannon physics/mechanics, UVPW, Neckbreaker, MDickie stacked **ON the 2K26 base, never replacing it**. Owner direction verbatim (wave 3): *"we need the engine to work more like the WWE 2K26 engine but with all our engine stuff built in… top industry standard… Unreal Engine… euphoria type stuff and endorphin type stuff… real endorphin type falls and rag dolls… all really working and wired in on top of the WWE 2K26 stuff."*
- **Branch difference:** the web copy adds two sections main lacks: "2K arena program: crowd — real-model factory (C_00) as opt-in '2k-real' preview — PR #266 (2026-11-21, NO MERGE)" and "Arena systems: 2K26 lighting + seated crowd + ring-surface physics (2026-11-22, NO MERGE)".

### 2.2 `CHECKPOINT.md` (root) — DIFFERS COMPLETELY between branches (different documents, same name)

- **main:** 3,692 B, 37 lines. Title: "CHECKPOINT — land-all". Branch `muse/land-all-bannon-docs-bricks` → `muse/web-upgrade`. A 160-file pack, an append-marker bug. This is the landing-pack checkpoint.
- **muse/web-upgrade:** 9,475 B, 64 lines. Title: "CHECKPOINT — Bannon". A save point: rings wiring + 2K26 100% handoff + hidden-props registry + 135 mod clips.
- **Plain words:** these are **not two versions of one document** — they are two different documents that happen to share a filename. Anyone citing "the checkpoint" must say which branch they mean. **⚠️ Contradiction/ambiguity flagged:** the name collision is a standing trap for every lane that reads it.

### 2.3 `README.md` (root) — IDENTICAL on both branches

- **What it says the game is:** Bannon is a wrestling game inspired by the "Off The Top Rope" book series, drawing on MDickie games, WWE games, and Steve Masson's Neckbreaker active-ragdoll physics. Single-file browser-based 3D engine (Three.js, `index.html` / `BANNON_v150.html`), packaged as an Android app via Kotlin WebView (`com.bannon.game`).
- **⚠️ Contradiction (flagged):** the Status section claims **Unreal Engine 5 under `unreal/` is the primary actively developed version** targeting an installable mobile app, and the Three.js build is kept as **legacy/retro mode** — but `docs/HANDOFF_CURRENT_WORK.md` (wave 5) and the live game the owner plays on his phone are the **web build**; the Unreal project has never compiled (see §2.5). The README's stated primary does not match what is actually played.
- **⚠️ Contradiction (flagged):** the README says the repo is **public** ("All rights reserved… public for development/reference only"), while the web `CHECKPOINT.md` calls the repo **PRIVATE**, and the handoff records the owner deciding 2026-11-21 to make the repo public. The public/private status is stated three different ways in three places.

### 2.4 `INDEX.md` (root) — main ONLY (4,911 B)

- **Web fetch failed** ("path does not point to a file or directory"; a `get git tree` 500 was also seen for the web copy). It does not exist on `muse/web-upgrade`.
- **What it is:** the land-all landing-pack index, updated 2026-11-22 — 129 docs, 18 bricks, 8 registries, `APPEND_FIX.patch` + test; branch `muse/land-all-bannon-docs-bricks` → `muse/web-upgrade`. Scores: show/mode structure 12/28 ≈ 43%; values decoded+wired+playable 0/28. A0 append live on main @ `eb352e4`. 135 decoded mod clips NOT in pack (213 MB); GLB assets (207 files, ~597 MB) NOT in pack.

### 2.5 `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` — IDENTICAL on both branches, 409 lines

**The commercial-grade handoff.** Dated 2026-11-21, Claude → Muse, ACTIVE. Read in full (lines 1–409). The owner asked: turn the procedural Three.js presentation into real commercial-grade game code; keep the good physics; write down what has been going wrong and how to get Bannon to WWE 2K26 / UVPW / Neckbreaker level on Unreal with Lyra.

- **Plain words:** the game must stop being a procedural demo and become a commercial game — the same standard as 2K26, UVPW and Neckbreaker — by doing things the industry way on Unreal, instead of hand-rolling everything in the browser.
- **Ten rules that would have prevented every regression:** fetch + merge main before committing; never merge over a red gate; `BANNON_v150.html` is a BUILD OUTPUT — edit src, run `build_web.cjs`; no engine API unless FETCH-VERIFIED vs real headers; state build state, not "verified" — UNCOMPILED / HEADER-VERIFIED / COMPILED / IN-EDITOR / ON-DEVICE; characters move through CharacterMovement, never SetActorLocation; commit title describes everything; finish one system before starting the next; commercial game files are reference, never shipping content unless a licence is on file; research, don't guess.
- **State measured 2026-11-21:** shipping gate GREEN after reconcile; integration gate GREEN; native ctest 18/18; UE APIs 51 PASS / 0 FAIL vs real 5.8.2 headers; 1,894/1,894 includes resolve. But honestly: the Unreal project is 387 .cpp files — 132 empty shells (34%), 137 thin stubs (35%), 89 partial (23%), 29 substantive (7%); 0 .uasset, 0 .umap; Lyra wired ~0%; **nothing ever compiled — the #1 blocker.** CI + every deploy DOWN — billing block, not code (GitHub: "recent account payments have failed or your spending limit needs to be increased"; Pages frozen run #213, 2026-10-14; phone OTA broken twice over).
- **Phone playtest (§1.2):** Mars verbatim quoted; hosted build 960,817 tris / 246 skinned meshes vs fixed 88,510 / 2; `BANNON_CROWD_2K` 679,662 tris; KayKit fans 223 skinned meshes / 208k tris, 2.8 m giants — opt-in + measured 1.70 m; slow-motion match bug — loop clamped to 50 ms/frame, fixed with substeps; web deploy shipped no game; hosted build drift → deploy-vm.yml, main == playable link. Phone budget: <~150k tris, skinned = wrestlers + ref only, <~150 draw calls, <~60 shader programs.
- **Postmortem (§2):** the build contract was broken by everyone for 2.5 months; merged with no CI; the upgrade that didn't update contracts (PR #98 UE 5.8 vs gate grepping 5.3). "SEARCH-VERIFIED" code that could never compile: `BANNON_GrappleSceneComponent.cpp` (Lane A, `1d69541`, 2026-11-19) used a `ContextualAnimManager` that does not exist, in the wrong plugin path — fixed in `d45aac2`; `GodModeHUD.cpp` and `BANNON_MDickieParser.h` had the same class of miss. Transform authority: the referee glided in idle pose because he was moved with SetActorLocation (fixed: AddMovementInput through CharacterMovement); the dumpster containment teleported a body inside collision (fixed). Breadth over depth: 69% of UE .cpp files are shells or stubs, and several CLAUDE.md sections describe systems as built whose code is a stub or couldn't compile. History: commit `d971e33` ("Ashes", 2026-10-12) deleted 8,995 files; the owner restored 9,005 in `77c82ed` (2026-10-14). Commit `7fa8e2a` (2026-10-06) is a parentless ROOT commit — an 8,560-file snapshot; per-file authorship before it is unrecoverable. The book manuscripts (Books 1–7, cast bible, world-builder notes — 19 files, 3.7 MB) are tracked on `main`; on 2026-11-21 the owner, told explicitly, decided they may become public with the repo — the rule stands for agents: don't add more; cite the canon distillations in `canon/*.md`.
- **Sourcing, reconciled (§3.6):** the owner's rule ("if it isn't on Steam, get it from anywhere else") governs **finding reference material**. CLAUDE.md's OWNER LAW ("licence is a shipping constraint") governs **what ships**. Pulled commercial files (2K, Neckbreaker, UVPW, AKI ROM data, MDickie) live **outside the shipping build** and are used to *measure* — timing, camera angles, move lists, animation curves — then we author our own. Anything that **ships** carries a licence record in `docs/licenses/<source>.md`. The MDickie-extracted assets already in the build ship on owner-asserted permission with no record on file — add one.
- **Unreal + Lyra build order (§4):** don't port the Three.js code line by line — split it three ways. LAWS keep (native `native/include/` physics and match rules — the soul and the IP; Unreal *calls* them, never re-implements them in Blueprint). DATA port as data (movesets, rosters, arenas — 26 already exported to `unreal/Content/Data/Arenas/*.json` — DNA-CAW recipes, clip maps, entrance kits; JSON → importers → DataAssets/DataTables). PRESENTATION replace, don't port (rebuild with Unreal's production systems; the procedural Three.js versions become the spec and the legacy/retro tier). Phase 0 make it compile (#1 blocker; needs the owner — his PC/Mac with UE 5.8, the M. Engine `tools/unreal-worker`, or a cloud GPU VM). Phase 1 Lyra base (Lyra Starter Game matching 5.8 from Fab; `mhvnsnt/lyra` is 5.3 — reference only; Bannon ships as a GameFeature plugin; match types are Experiences; front end CommonUI; camera as Lyra camera modes; GAS for God Within mode only). Phase 2 presentation on industry systems (all verified to ship in UE 5.8.2). Phase 3 physics fidelity (PhysicsControl driven by the native poise law = euphoria-style active ragdoll; native LIFTPHYS drives the paired grapple). Phase 4 mobile shipping (two tiers — PC/console showcase and phone ship; confirm each feature against the UE 5.8 mobile-renderer support docs before planning it for the phone tier).
- **Procedural → commercial port matrix (§5):** system by system — ring, ropes, arena/venues, crowd (MassCrowd vs HISM + AnimToTexture), lighting (Lumen PC tier only after confirming phone support), broadcast grade (port the palmier shaders as LUTs), camera/director (Lyra camera modes or GameplayCameras), entrances/tron (Media Framework, Niagara pyro, Level Sequences), FX (Niagara + decals), fighter bodies (MetaHuman for heroes; MLDeformer), CAW (**Mutable** — runtime-generated characters from parameters; the DNA recipe maps onto Mutable parameters), hair/cloth (HairStrands PC tier, cards on phone; ChaosCloth), locomotion (**Motion Matching / PoseSearch + Chooser** — Epic's Game Animation Sample is the reference), strikes/grapples (MotionWarping, ContextualAnimation experimental for paired scenes, IKRig/retargeter, ControlRig), active ragdoll (KEEP — PhysicsControl driven by the native poise law), AI/referee/match flow (StateTree over native decision laws), UI/HUD (CommonUI), audio (MetaSounds). Plugin availability checked against the real UE 5.8.2 tree (895 plugins), not recalled from memory.
- **The KEEP list (§6) — what stays, untouched, as the source of truth:** euphoria-style active ragdoll (poise-driven motors; the post-constraint velocity clamp that killed the antigravity flail; the on-hit damping spike); **the sine-wave struggle lift (the teeter)** — amplitude ×2.5–3.2, lateral sway, low-stamina violence boost ×1.6–1.9, camera shake past |sine| > 0.7, genuine collapse under the strength/mass floor — **do not damp it** (owner, verbatim: "it was beautiful"); struggle lifts and botched lifts from physics — `BANNON_LIFTPHYS` (fatigue + Hill-type hoist + PD balance, parity-tested, `cd0a3bc`), open exertion PRs #160–#163; two-body PD grapple load coupling, grip IK (contact ≤ 0.15 m), procedural pin (no pin button), the reach band, weight-strike tuning; immutable laws MAX_HP = 10000, DMG_SCALE = 8.0, MAX_BODY_VEL = 3.8 m/s, poise-driven crumple; **no timing-minigame lock-ups (owner veto)**; submissions keep the 2K mini-game with physics layered underneath (owner spec).
- **The path to 2K26 / UVPW / Neckbreaker (§7):** 2K26 teaches content breadth and presentation (moveset depth, CAW, broadcast camera, entrances, two-meter HUD); Neckbreaker teaches active ragdoll ("no two moves alike"; same move, different landings across N runs, variance measured; contact ≤ 0.15 m; zero teleports); UVPW teaches weapons/breakables, hardcore stipulations, damage (per Muse's research, PRs #167 and #180 — read those before acting, don't re-derive); EA UFC/Fight Night teaches weight transfer and strike drive; Fire Pro / KoC2 / AKI teach move-logic priority, crowd heat, grappling depth. The honest order: **compile (Phase 0) → Lyra base → one finished match loop IN-EDITOR → presentation systems one at a time → physics fidelity → phone.** Breadth after depth.
- **§10 (2026-11-22, Claude):** the 2K26 skeleton is the universal rig — ONE TEMPLATE across all 2K bodies (measured on 171 GLBs); clips write local joint rotations onto the same joints, proportions live in the mesh. All 158 converter-inverted skeletons repaired on main (`tools/model_diag/fix_2k_euler.cjs`). 2K26 clips: AnimIT decode, convert q → (w, x, -y, -z), t → rest + (x, -y, -z)/100 (FK-measured, 13 clips). Next, in order: (1) native 2K clip player on J_ bones, final pose pass with blend in/out, root motion from J_Root, paired alignment from J_Opponent; (2) decode locomotion/idle 2K26 clips (no idle/walk/run in the 97 landed); (3) fit the 2K template to non-2K meshes so every body plays every 2K clip; (4) retarget Mixamo captures onto the 2K template once, offline. Owner naming law: files named after commercial games (WWE 2K26 / 2K19 / UVPW / Neckbreaker / MDickie…) are the closest-to-the-real-game data we have — wire them the way that game wires them, then stack BANNON on top.

### 2.6 `000_BANNON_PRIME_DIRECTIVE.md` — IDENTICAL on both branches

**The prime directive — the AI orientation block (v115), binding on every agent.** Read in full.

- **Plain words:** Bannon is an established living engine, not a prototype — deepen, connect and improve it, never reinvent it. Non-destructive additive execution; zero-tolerance anti-regression; superiority veto (live code wins over inferior prompts).
- **Kinetic context it demands:** Apex Forklift grapple lift/carry; Release Matrix (A = SLAM, B = LAZY DROP, X = THROW, Y = TOSS); botch physics from constraint failure, never canned animations; **NO timing-minigame grapples (owner veto)**; poise independent of HP; weapons as physical objects with mass.
- **Immutable constants:** MAX_HP = 10000, DMG_SCALE = 8.0, MAX_BODY_VEL = 3.8 m/s, MAX_STAMINA = 440, fixed step 1/120.
- **Model ownership (owner directive 2026-07-12):** the owner makes all book/canon character models + Onyx's stable; agents generate only game-only fighters (VIPER/KAGE/BRUTUS/ZEPHYR/MORTUS/RONIN/TITAN/GOLEM).
- **Verify-then-claim rule.**
- **⚠️ Contradiction (flagged):** the file's header block says the engine is **~36k lines**, its body says **~50,000-line native C++**, and `BANNON_v150.html` is described as ~36k lines — while `BANNON_FULL_SYSTEM_REALITY_MATRIX.md` (2026-09-01, §2.17) says **60,064 lines**. Three different line counts for the same engine in the same repo.

### 2.7 `AAA_ARCHITECTURE_TARGET.md` — IDENTICAL on both branches

**The same rules in short form.** State verification, anti-regression, superiority veto, immutable baselines (MAX_HP / DMG_SCALE / MAX_BODY_VEL). A condensed restatement of the Prime Directive (§2.6) — read it as the quick-reference version, not a separate direction.

### 2.8 `MUSE_MISSION_BRIEF.md` — IDENTICAL on both branches

**The coordinator briefing.** Dated 2026-10-05, ACTIVE. Read in full.

- Grok bot's verified work (recorder hardening, video certification fail-closed, measured-good GLB batch, roster bug fix).
- The owner's bigger mission: selling **$25–$50/hr AI automation and web/3D build services**; money-machine-hq repo; TRIPPEDD Production studios brand.
- **Hard rules:** no external publishing without owner approval; **never commit secrets** — repo history contained a hardcoded GitHub token and Telegram token, flagged 2026-10-05, revocation in progress; do not auto-promote `*_rig28_candidate.glb`; do not merge Bannon/Brutal Fist identities.
- **Deliverable text policy (owner directive 2026-10-05):** never render placeholder/TODO text in videos/commercials; missing hometown → ask owner, else "parts unknown"; El Toro de Oro hometown unconfirmed (owner suggested Spain, e.g. Pamplona — do not lock in).

### 2.9 `HEY_CLAUDE_READ_ME_FIRST.md` — IDENTICAL on both branches

**The primary hand-off file.** Read in full.

- **Mission:** Unreal / Euphoria / MDickie-level upgrade to AAA quality. Euphoria-style active ragdolls + MDickie + Neckbreaker/VPW stiff impact physics; WWE 2K/VPW-quality combat; visual/model overhaul; Neural Nexus AI; **God Within narrative** (Act 5 Final Boss The Vacancy vs Onyx, Autonomy & Trust Epilogue, New Game Plus "The Queen Ascendant" as Queen Tyneshia).
- **Where it left off** is 2026-07-10-era Living Nexus work — this file is older than most of the others here; treat its "where left off" as history, not current state.

### 2.10 `BANNON_CONTEXT.md` — IDENTICAL on both branches

**The architecture ledger / core memory.** Read in full.

- Physics constants; CAW slots (unrestricted, dynamic JSON); 60 attire layers / 40 body layers; Jolt collision proxies; Verlet cloth; jiggle physics; core UE modules (CharacterBuilder, MeshCompositor, SaveSystem, MemoryManager, CreationUI); design philosophy (no Blueprints for core logic, all C++); combat directives (mocap root motion bounded by MAX_BODY_VEL, hit reactions/active ragdoll, hit-stop 3–5 frames, poise crumple, GGPO rollback); rendering/memory; network/Tailscale bridge (local API 8080); generative commentary; physics-driven crowd; physical pin mechanics (both shoulders within 15 cm of mat); referee AI pathfinding; Android ARM64 + Vulkan only; Epic GameCI; roster/rigging/DNA rules; weapons/procedural audio; ring generalship AI; Verlet ropes; telemetry; dynamic laceration/sweat; instanced crowd; blood fluid dynamics; volumetric fog; director camera; springboard physics; soft body/hair dynamics; GNM morph integration; **Tyneshia's Reality Check mechanic**; voice mapping/TTS (F5-TTS + Coqui XTTSv2, local, no paid APIs; voice refs in `assets/voice_references/`).
- **Plain words:** this is the "everything the engine is supposed to do" ledger. It demands a lot; much of it is not yet built or wired (see §2.5 for the honest measured state).

### 2.11 `UNIFY.md` — IDENTICAL on both branches

**Model unification plan.** Dated 2026-10-09, **DRAFT — owner approval required before any moves.** Read in full.

- No better Stick-Up is hiding in the repos; Brutal Fist/AshLane `STICKUP.glb` is the same broken model as Bannon's (A-pose 28°, 23 mirrored L/R labels, 12.6% weight bleed, mesh severed into 34 pieces). The AshLanev2 Tripo auto-rig family has the best donor skeletons (PABLO_attire2 8/12, 0.0% bleed). **The fix must be BUILT, not found.**

### 2.12 `docs/GAME_SOUL_TOP100.md` — IDENTICAL on both branches

**The design soul, distilled from the 200 most profitable/successful games.** Dated 2026-10-06, grew into a Top-200 synthesis. Read in full.

- **10 design laws:** players first, not payers; monetize love, not power — **cosmetics only, never pay-to-win**; generosity as growth; community as co-designer; trust the player; make it for yourself first; accessibility is respect; freshness without betrayal; earned difficulty / honest rewards; know when to kill/stop.
- **7 second-hundred patterns:** plan for churn; surprise density; emergent stories > written stories; fun-first balancing; earned comprehension; immersion-first, strip the HUD; honesty as operating system.
- **Monetization doctrine:** cosmetics only, no loot boxes/hidden odds, free systems paid content, one fair price, earn the right first, never fracture the audience.
- Per-game docs in `docs/game-soul/<game-slug>.md` (200 files — listed, not read).
- **⚠️ Flag:** a "CONCRETE DRAGON" reference in the "what this means" section is a **different project name leaking into this doc** — it is not Bannon.

### 2.13 `docs/SURROUNDING_GAME.md` — IDENTICAL on both branches

**The game around the combat.** Read in full.

- **Plain words:** the game around the fighting is fragmented; use the MDickie zip (Wrestling MPire, extracted by `tools/bbparse/`) to structure the rest. Seven surrounding systems: Career/Universe, World/Arena, Contracts/Negotiations, News/Events, Tournaments, Promos/Relationships/Turns, Tag Teams.
- **Build order:** Universe/Career loop first, then promos/relationships + news, contracts + tournaments, arena creator + attendance, tag/interference last. Native anchors exist in `bannon_universe.h`.

### 2.14 `docs/AI_WORKING_CONTRACT.md` — IDENTICAL on both branches

**The AI working contract.** Owner directive 2026-07-18, **binding for every AI.** Read in full.

- Build toward **ONE complete cohesive shippable game**; classify scope before writing; FULL-integration protocol (get real source, inventory everything into a checklist, port in full turned proprietary, verify each part in the real game, report honestly); **pull, don't reinvent** (the UniRig lesson — a hand-written skinner produced broken models for months); verify with the senses, never claim what wasn't observed this session; no shallow stubs presented as features; anti-spaghetti; honesty in reporting; **never commit secrets**.

### 2.15 `docs/FORGE_blueprint.md` — IDENTICAL on both branches

**BANNON FORGE — own Tripo3D/Convert3D, free, no credit limits, in-game.** Read in full.

- Prompts + images + book research → one-of-one CAW characters straight into the arena. Three-machine architecture (game → daemon on Railway CPU → forge GPU host with open-weights models; pay pennies-per-second compute). **~80% already exists.** Remaining gaps: in-game image seed UI, storage + roster injection, curated per-character prompts, Forge→DNA on generate.
- **v157 addendum — creation-suite direction (owner spec):** MDickie-breadth × WWE-2K-depth × Blender-level freedom, all in-game/mobile; **runtime-CAW (DNA payload + base-GLB morphs) is the architecture.**

### 2.16 `docs/BANNON_SHOWS.md` — IDENTICAL on both branches

**The 7 weekly shows of the Off The Top Rope universe** (Book 5, Level 99), built with the real 2K26 Create-A-Show system (PR #188). Read in full.

- Monday Night NWC, Wednesday Night Slaughterhouse, Friday Night JPCW, Saturday Night Level 99, Sunday Night Core Unlocked, Monday Night Iron, Wednesday Night Vogue. **Two Mondays + two Wednesdays is CANON** (Act I vs post-Crash lineups).
- Each show: GM (5 of 7 are closest-fit stand-ins — book GMs not in the 20-man engine roster), theme, slogan, colours, 8 participants, 5-match card, titles, divisions, power rankings, match table.
- **Limitations (stated in the file):** 20-man roster gap, no tag titles, Triple Threat / Fatal 4-Way / Rumble weights 0 (card model holds 2 wrestlers/match), arena/logo dependencies.

### 2.17 `docs/CREATION_SUITE.md` — IDENTICAL on both branches

**Models, characters, movesets, entrances (WWE-2K / MDickie style).** Read in full.

- **Live:** drop-in GLB import + attach (IndexedDB library), auto-rig tool step (UniRig GPU, `assets/models/dropins/`), skinning gate, procedural/MDickie-base new characters, moveset editor + Dive Lab.
- **Queued:** entrance editor (music live via JUKEBOX).
- **Data only:** XIX CAW catalog (2,690 rows), No Mercy mesh pool (3,570 entries), 2K26 CAW catalog (54 categories, part decode pending).

### 2.18 `docs/GRAPPLING-SYSTEM.md` — IDENTICAL on both branches

**Grappling design notes, from Def Jam: Fight for NY, adapted from teardown.** Dated 2026-11-19. Read in full.

- Seven ideas: one grappling state machine with N style skins; two-gate finishers (momentum meter + victim danger state); finishers as a separate bank; tag indirection (animation tags, not filenames); combos as data with meter rewards; environmental grapples; analog-pressure grapples (tap-vs-hold, depth in struggle, not input). WAZA vocabulary: 676 tokens staged as data only.
- **Open:** `.orl` bone tracks undecoded; **the D7 build-or-backlog decision is Mars's.**

### 2.19 `docs/controls_and_mechanics_spec.md` — IDENTICAL on both branches

**⚠️ Caveat first: this is a pasted AI-Studio ("Sovereign Strike") chat transcript, not a clean spec.** Read in full, but treat it as early vision raw material, not as a verified spec.

- The owner's early design dump: procedural ragdoll physics, anatomical hitboxes per bone, lift & slam "Point of Attachment", hidden Cut Value / busted-open blood state, limb health + limping, breathing/muscle flex, fatigue animations, mobile Xbox-style contextual virtual gamepad mirroring WWE 2K26, modifier sigil for finishers/signatures/submissions/paybacks, 4 taunts each + 5th with modifier, 5 signature slots + 5 finisher slots, momentum/spirit meter, stun/daze circle gauges, ground fighting, thousands of procedurally generated moves, surface-aware damage — mat vs concrete vs table vs apron vs barbed wire vs glass, etc.
- Plus Gemini 3 Flash session logs ("Sovereign Strike" built with cannon-es, red vs blue wrestlers).
- **Flags:** alternate project name ("Sovereign Strike"), transcript form, AI-session claims unverified against the repo.

### 2.20 `docs/design/THE-BASTARD-GOD-WITHIN-MODE-INTEGRATION.md` — IDENTICAL on both branches

**Concept captured for future implementation — NOT a current production requirement.** Read in full.

- After The Bastard has five full standalone episodes, it becomes a playable narrative addition inside Bannon as a secondary selectable playthrough/mode attached to God Within (sibling choice, direct entry without completing God Within first). *"The show becomes a piece of the game world. The game becomes another way to experience the show."*

### 2.21 `docs/production-bible/KIT_NAMES.md` — IDENTICAL on both branches

**Owner decision, verbatim (2026-10-14):** *"Leave it alone, as long as all agents know what I'm talking about no matter what I call it."* Read in full.

- Entrance kit / promo kit / cutscene kit / promo-cinematic-kit etc. are all names for **ONE method**; do not rename anything. Canonical mapping in western-heart `docs/handoffs/KIT_NAME_MAPPING.md`.

### 2.22 `docs/production-bible/RIG_REPAIR_PIPELINE.md` — IDENTICAL on both branches

**How to fix weight painting on any model** (tools in `tools/rig_repair/`). Read in full.

- Never edit the original; write a new versioned file. Brutal Fist only uses decimated models. Display name STICK UP (real name never shown). Find the true original via git history. Detect; re-transfer/repair from the canonical 58-joint `mixamorig:` rig. Gate with rig_check (6 standard clips). Prove with before/after renders at stress poses + SHA-256.
- Worked example STICK UP (2026-10-14): original commit `6559f3cbda`, 1,117,762 verts / 1,993,339 tris / three 4096² textures, SHA-256 `d4bc9455…a4c8a527`; v1 defects (hands glued to hips, wings); residual: arm bones ~5 cm outside mesh at shoulder/elbow, armpit stretch overhead — skeleton refit is the next step.

### 2.23 `docs/production-bible/ENTRANCE_VIDEO_METHOD.md` — IDENTICAL on both branches, 22,766 B

**"Entrance Video Method — the El Toro de Oro production bible."** Headings + structure read in full; §§0 (rules), 11–14 read in full; §§1–10 skimmed (toolchain, pre-production, model/rig, clips/retargeting/staging, ring/arena/lighting/crowd/pyro, beat grid + EDL, deterministic generated music, code-drawn titantron name plates/cards/fonts, post/compositing/ffmpeg, proof standard).

- **The rules that made it work (§0):** his own model, his own canon — only the owner's rigged GLB is ever on screen; no AI faces, no stand-in humans, no real wrestler names/likenesses, no cloned themes. Every on-screen word traces to a canon line (`Bannon/canon/00_cast_and_world.md`); unknown facts are dropped or read "parts unknown"; v1 showed a grey `[PLACEHOLDER - NOT IN CANON]` hometown, later removed (§12). The music is the clock — one beat grid drives cuts, flashes, pyro, lower thirds and walk cadence. Probe before you render (4 test frames per clip on the real model; reject clips that T-pose, close the feet, or slide). **Never regenerate over existing work** — fixes are per-shot re-renders into a new version, old version kept. Proof or it didn't happen (media-proof-standard: reopened bytes, SHA-256, full decode, check frames actually looked at, before/after pairs of the same frame).
- **Honest gaps (§13):** shoulder flap in v1 (v2 weights PARTIAL), borrowed clips (license UNKNOWN), no crowd/stage/titantron in v1, 2D pyro, rope across torso in S4a, no 9:16 video, no 3D Blender title card, synth-sounding theme, hit at 4.0 s (offer promised ≤2 s).
- **Checklist for the next character (§14):** canon facts table; GLB audit; weight eval + heat map, rotation-error ≤ 3°, gates PASS; kit.json → check → probe (look) → music → render → post; proof + PROOF.md + PROVENANCE.md + SHA256SUMS; save via PR, auto-merge only if clean, CI green, nothing deleted; never post/publish without the owner's OK.
- **Worked example:** the approved El Toro de Oro 50-second entrance video (v1, built Oct 4, 2026 CT), plus the v2 rig/QA layer. Canonical copies also live in money-machine-hq, TRIPPEDD-Production-studios- and God-Molecule-Show-Studio; source of truth for the code is `mhvnsnt/money-machine-hq`.

### 2.24 `roadmap/Evolution_Tracker.md` — IDENTICAL on both branches

**LIVING NEXUS AI evolution roadmap & patch logs.** Read in full.

- Current state v1.0.4 (header) but entries run v1.0.2 → v1.1.12, all dated 2026-07-10: J-Space thought realm, Quantum Chaos Engine / Qiskit, GimmickCompositor (50-block master array, max 3 main + 2 sub-archetypes), NexusMeshForge (Tripo3D alternative, v1–v5), lore corrections (Marquis Whitacre is the man behind the gimmick; "Marquis Bannon" was an incorrect amalgamation; Bannon = mask/resilience, Maime = paint/pain; Onyx background strictly UNKNOWN), 8 non-canon souls with real grounded profiles, God Within physical open-world architecture (Acts 1–5, The Vacancy final boss, Queen Ascendant NG+), Claude handoff v1.1.11–v1.1.12.
- **⚠️ Contradiction (flagged):** the version header (v1.0.4) disagrees with the latest entry (v1.1.12).

### 2.25 `docs/canon/NEW_ROSTER_CANDIDATES.md` — IDENTICAL on both branches

**PROPOSALS ONLY — nothing canon until the owner approves.** Read in full.

- 19 characters from western-heart (Pantera, Yukihyō, King Tyrant, Star, Kronos, Buffalo Bill/Ashes, Theory, Awa Pop, Kinpo, Michiko, Bruno, Doc Frank, Kevin, Cornerstone, Purple Rain, Scimitar, Silvertongue, Skull, Zui), models imported 2026-11-19 into `assets/characters/<name>/`, with proposed Off The Top Rope storyline hooks. Vain Abel is already canon (Elias Brothers with Cain Elias), logged as a canon match, not a candidate.

### 2.26 `HANDOFF.md` — IDENTICAL on both branches

**The main handoff.** Updated 2026-11-22, main tip `e3f2d4b` 2026-11-19. Read in full.

- *"Bannon — the wrestling game based on my life and book."* What the repo is; DONE list (2K26 integration PR #347 merged 2026-11-22; 158 inverted 2K skeletons repaired; Locomotive wave 3h; STICK-UP HQ PR #78 merged 2026-11-19 despite do-not-merge exclusion — stay-or-revert still the owner's call; Stick-Up entrance themes releases; 2K26 ring kit loads + Rapier freeze fixed PR #351; native 2K26 animation on 2K bodies BANNON_K26; torso balloon was BANNON_SCULPT; live VM build missing runtime-loaded 2K assets fixed; decode-every-2K26-strike-and-grapple selection file, 932 verified moves); IN PROGRESS (open PR queue #116, #118, #120, #121, #123, #130, #140, #144, #147, #148; owed after wave 3; owner asks queued); BLOCKED (#309/#310/#311 merge conflicts; #78 owner call).
- **Goal + bar:** real-source-only, wired fully to industry standard, proof is work playing in the game verified by own eyes.
- **Standing rules:** branch→PR→merge always, never push to main directly, add-only zero-conflict, no force; checkpoint-and-save law; no-temp-storage law; no-gaps/solve-it law; real-source-only; correct models only from Brutal Fist Grok v10 / Drive folders, never bannon-repair copies; archive.org first; never kill in-progress work; sign-in standing approval Google/Gmail `fmmg.mars@gmail.com` and GitHub `mhvnsnt` blanket-approved forever.
- **Open decisions:** PR #78 stays/reverted; merge order for #116–#148.
- **⚠️ Contradiction (flagged, unresolved — do not pick a side):** `HANDOFF.md` (updated 2026-11-22) says PRs #309/#310/#311 are dirty/conflicted and cannot merge, while the web `CHECKPOINT.md`'s 2K26 section says all three merged 2026-11-22. One of the two is stale; the record does not decide which.

### 2.27 `MUSE_AGENT_HANDOFF.md` — IDENTICAL on both branches

**Muse/Meta/Facebook agents' persistent handoff for character-video / GLB / animation / gameplay-verification work.** Updated 2026-10-05. Owner rule: NO GUESSWORK. Read in full.

- Mission: observe the real game, repair measured defects, produce canon-accurate video packages. Production order Bannon → Brutal Fist → AshLane; separate package per game, never relabel footage.
- **Hard gates:** real GLB, verified rig/skin/textures/runtime loading, must appear/play correctly in the current build, no procedural placeholder bodies, do not invent content, UNKNOWN stays UNKNOWN, no external publishing without owner approval.
- Real Playwright recorder `tools/harness/play_and_record.cjs`; workflow `.github/workflows/character-videos.yml` (first batch: BANNON_rigged.glb, VIPER.glb, KOBRA.glb, AARON_RUBEN.glb; fail closed).
- Historical findings: 12-s freeze was synchronous roster portrait rendering ~11.3 s; meshopt good, position quantization on skinned meshes destroys geometry — never use; GLB_NATIVE_POSE; procedural body demoted to LAST "Retro (Procedural)" attire; FINXSSE real GLB + grounding corrected.
- Model-repair track (candidates non-destructive only). 10-step Muse job loop. Definition of done for a character video: real GLB + real runtime gameplay + clean deformation + valid animation + no blocking errors + correct identity + provenance/report + encoded deliverables.

### 2.28 `docs/HANDOFF_TO_CLAUDE_MERGE.md` — IDENTICAL on both branches

**From Mars, 2026-11-20: "merge your copy in… Don't hold work in your container — push it so it's in the repo where everyone can reach it."** Read in full.

- A Claude session hit its 5-hour limit with integration work unpushed (src/dist reconcile, roster repair, gate corrections, streamed-characters declaration, web-upgrade merge, pass 3). Instructions for resume: push everything first, merge the copy in, fold the two together (better evidence wins, merge commit says which and why), don't hold work hostage again.
- Reference numbers: roster repair — keep 75,421 real entries, upgrade 2,934 phantom slots, drop 820 phantom refs + 382 single slots; pin IDs are NOT phantoms (gate 68 → 30); streaming — 31 wired character folders neither bundled nor declared streamed, 1,300 MB across 69 GLBs — too big for GitHub Pages/APK, list `assets/characters` as streamed for now.

### 2.29 `BANNON_FULL_SYSTEM_REALITY_MATRIX.md` — IDENTICAL on both branches

**Whole-repo reality matrix.** Generated 2026-09-01 from whole-repo inspection. Read in full.

- Corrects a too-narrow audit: the Unreal C++ port is far more advanced than implied; every named wrestling system has Unreal presence. What is missing is the Unreal content/asset layer + engine glue (PlayerController, Enhanced Input usage, GAS), downstream of an unregistered `BannonEngine` module (31 source files, no Build.cs, no uproject entry — fixed this pass, IMPLEMENTED_UNVERIFIED, never compiled).
- Repo scale then: 3.8 GB total, assets 2.2 GB, unreal 46 MB / 706 .h/.cpp / 354 UCLASS, native 15 header-only laws, web runtime `BANNON_v150.html` 60,064 lines + 180 .ts/.tsx, 9 remote branches. 20 systems cross-layer inventory (all web+Unreal, none web-only).
- Genuinely absent: 0 APlayerController subclasses, 0 EnhancedInput refs, 0 GAS refs, 0 .uasset/.umap. 8 unaudited branches; one confirmed holding 11 unmerged files. Lyra plan already exists in `docs/LYRA_BASE.md` — build on it, don't rewrite.
- Next steps: submodules, UE 5.3 worker probe/build, fix Build.cs from compiler, author first content, then Lyra, audit remaining branches.

### 2.30 `hyperscaler_roadmap.md` — IDENTICAL on both branches

**Hyperscaler architecture & persistent autonomous evolution.** Read in full.

- Mem0/Zep persistent vector memory, unkillable deployment (Supabase + Railway + GitHub), LangGraph/AutoGen multi-agent swarm; immediate directive to write `hyperscale_deploy.cjs` and research the mem0 npm package.
- **Plain words:** aspirational infrastructure doc, not game direction. It says how the agent system should keep running forever; it says nothing about what Bannon the game should be.

### 2.31 `WORKING-METHOD.md` — IDENTICAL on both branches (3 lines)

**The working method, in full:** source material is used only as a construction kit — tools, pipelines, resources, materials, environments, props, rig systems, conventions — and anything proprietary (characters, names, logos, branding) is replaced with the owner's own original material. Short, binding, and consistent with the IP guardrails in §1.1/§1.3.

---

## 3. Branch sameness summary

| File / group | main | muse/web-upgrade |
|---|---|---|
| All `docs/northstars/` files (§1.1–§1.15) | identical | identical |
| `docs/verify-program/lanes/w5-northstars/` W5_PLAN, W5_NORTHSTARS; `docs/verify-program/grok-lanes/lane-northstars/WORKLOG.md`; `docs/lane-records/grok-declined/lane-northstars/` | identical | identical |
| `README.md`, `000_BANNON_PRIME_DIRECTIVE.md`, `MUSE_MISSION_BRIEF.md`, `HEY_CLAUDE_READ_ME_FIRST.md`, `AAA_ARCHITECTURE_TARGET.md`, `BANNON_CONTEXT.md`, `UNIFY.md`, `docs/GAME_SOUL_TOP100.md`, `docs/SURROUNDING_GAME.md`, `docs/AI_WORKING_CONTRACT.md`, `docs/FORGE_blueprint.md`, `docs/BANNON_SHOWS.md`, `docs/CREATION_SUITE.md`, `docs/GRAPPLING-SYSTEM.md`, `docs/controls_and_mechanics_spec.md`, `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`, `docs/HANDOFF_TO_CLAUDE_MERGE.md`, `BANNON_FULL_SYSTEM_REALITY_MATRIX.md`, `hyperscaler_roadmap.md`, `WORKING-METHOD.md`, `MUSE_AGENT_HANDOFF.md`, `HANDOFF.md`, `docs/design/THE-BASTARD-GOD-WITHIN-MODE-INTEGRATION.md`, all 3 `docs/production-bible/` files, `roadmap/Evolution_Tracker.md`, `docs/canon/NEW_ROSTER_CANDIDATES.md` | identical | identical |
| `docs/HANDOFF_CURRENT_WORK.md` | 101,414 B / 476 lines | 115,919 B / 550 lines — web adds 2 arena sections (PR #266 crowd factory, 2K26 lighting + seated crowd + ring-surface physics), both NO MERGE |
| `CHECKPOINT.md` (root) | 3,692 B / 37 lines — "land-all" pack checkpoint | 9,475 B / 64 lines — "Bannon" save point; different document, same name |
| `INDEX.md` (root) | 4,911 B, exists | does not exist |
| Web `docs/` root has many extra files main lacks (e.g. `2K26-ARENA-ASSEMBLY.md`, `2K26-MODEL-AUDIT.md`, `docs/CHECKPOINT.md`, `HANDOFF_2K26_100_PERCENT.md`, `WAVE3D/E/F/J_CANON.md`, `K26-COMBAT.md`); main `docs/` has `bannon-*.md` files web lacks. Root web extras include `BANNON_v150.animlive.html`, `2k26-raw/`, `lanes/`, `data/`. | | |

---

## 4. Contradictions flagged (do not resolve silently)

1. **Sourcing gate — old vs new (same day, 2026-11-19).** `docs/northstars/VERIFICATION_2026-11-19.md` §3 still says the old gate ("download ONLY if he owns it… Do NOT buy it without his say-so") while `docs/northstars/STEAM-NECKBREAKER-ADDENDUM.md` (same day, W5 update) says it is superseded by "get every game's files from wherever they can be gotten… Don't ask, don't wait, never purchase-gated as the fallback." The verification log was not updated to match. The addendum + system map are the newer statement; the log still carries the old one.
2. **North Star statuses — standing doc vs system map.** `docs/NORTH_STARS.md` (2026-07-25) says Shot Caller NOT BUILT, Flow PARTIAL, etc. `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` (2026-11-19) says all P1–P9 BUILT + WIRED. The standing doc was not updated after the W5 wiring.
3. **README "Unreal primary / Three.js legacy" vs the played game.** `README.md` says Unreal 5 is the primary actively developed version and the Three.js build is legacy/retro mode. The handoff and the live phone build say the web build is what is actually played; the Unreal project has never compiled (see §2.5).
4. **Repo public vs private.** `README.md` says public; web `CHECKPOINT.md` says PRIVATE; the handoff records the owner deciding 2026-11-21 to make the repo public. Three different statements.
5. **Two different CHECKPOINT.md documents.** Main's "land-all" checkpoint and web's "Bannon" save point share a filename and are not versions of one another (§2.2).
6. **PRs #309/#310/#311 — conflicted or merged?** `HANDOFF.md` (updated 2026-11-22) says dirty/conflicted, cannot merge. Web `CHECKPOINT.md`'s 2K26 section says all three merged 2026-11-22. Unresolved — do not pick a side without checking.
7. **Engine line counts.** `000_BANNON_PRIME_DIRECTIVE.md`: ~36k lines (header) vs ~50,000-line native C++ (body); `BANNON_v150.html` ~36k lines vs `BANNON_FULL_SYSTEM_REALITY_MATRIX.md` (2026-09-01): 60,064 lines. Three different counts.
8. **Evolution_Tracker version.** `roadmap/Evolution_Tracker.md` header says v1.0.4; latest entry is v1.1.12.
9. **"CONCRETE DRAGON" in GAME_SOUL_TOP100.** A different project name leaks into `docs/GAME_SOUL_TOP100.md` — not Bannon.
10. **controls_and_mechanics_spec is a transcript, not a spec.** `docs/controls_and_mechanics_spec.md` is a pasted "Sovereign Strike" AI-Studio chat transcript (alternate project name, Gemini session logs); its claims are unverified against the repo.
11. **Dive tiers deliberately off the damage curve.** `NORTHSTAR_SYSTEM_MAP.md` records dive tiers NOT on the existing damage curve — a deviation from `BANNON_GAP_PLAN.md`, recorded in the map, not an error, but it contradicts the plan.
12. **W5 PRs open vs "done".** `W5_NORTHSTARS.md` / `W5_PLAN.md` say PRs #117/#118 open, no merges, Mars reviews first — consistent with `HANDOFF.md` listing #118 in the open queue. No contradiction, but the "BUILT + WIRED" language in the system map means "built in a branch, verified in sandbox", not "in main, in the game". Worth stating plainly: **nothing in the North Star wiring is in the live game yet.**
13. **Manuscripts on main.** `MUSE_HANDOFF_COMMERCIAL_GRADE.md` §2.7b: CLAUDE.md says never commit the Off The Top Rope manuscripts, yet 19 files (3.7 MB, Books 1–7, cast bible, world-builder notes) are tracked on main. The owner, told explicitly on 2026-11-21, decided they may become public with the repo. The rule stands for agents (don't add more); the existing files are an owner-approved exception, not an oversight to fix silently.

---

## 5. What the North Stars demand, in one paragraph each

- **From UVPW:** deathmatch logistics as systems, not set dressing — Shot Caller (both players call 3 spots pre-match, shared bar, promoter bonus), combo/rhythm flow, high spots with real falling velocities and aim assist, Create-A-Weapon (glue templates, weapon sockets), Create-A-Deathmatch (shareable presets), Create-A-Ring (per-side ropes), light-tube ropes, table scaffolds, Ghoul meter, persistent debris ("leave a trail"), crowd fighting, portals between areas, 1v1 depth over roster breadth at launch.
- **From Neckbreaker:** physics decides outcomes — active ragdoll on every grapple, slam and strike ("no two impacts the same"), lift as a strength-vs-exhaustion struggle with overexertion, environment as weapon, crowd momentum feeding performance, and the Spike impalement idea (a weapon that lodges in a body and stays there).
- **From both, stacked on the 2K26 base:** the AKI / 2K / VPW2 / King of Colosseum 2 moves and systems, driven by Bannon's physics (momentum, weight, collision — not canned clips), with the Ultra Violence + Neckbreaker mechanics on top. Shot Caller + Flow ARE that top layer. The 2K26 animation is the base layer and is never replaced by a stand-in.
- **What is ruled out:** copying code, art or text from either game; real wrestler names/likenesses; real promotions; trademarked terms; partnership claims; buying anything without the owner's say-so (old gate) — versus the new rule, get reference files from anywhere but keep commercial files out of the shipping build and author our own (see contradiction #1 and §2.5 §3.6 for the reconciliation the commercial handoff proposes).

---

## 6. Gaps in this record (what was NOT read)

- `docs/northstars/sources/uvpw/` raw evidence (21 transcripts, 3 tweets, 28 video-metadata files, `critical_rss.xml`) — listed, not read in full; they are source material for `UVPW_RESEARCH.md`, not direction documents.
- `docs/lane-records/grok-declined/lane-northstars/` staging copies — listed, not read in full (declined-lane records).
- `docs/verify-program/lanes/w5-northstars/` PR bodies and scripts (`pr-a-body.md`, `pr-b-body.md`, `verify_w5_p5p9.py`, `verify_w5_structural.py`, `mktree_w5.py`, `msgs/`) — not read (PR bodies/scripts, not direction).
- `docs/game-soul/<game-slug>.md` (200 per-game files) — listed, not read.
- Web-only `docs/` extras (`2K26-ARENA-ASSEMBLY.md`, `2K26-MODEL-AUDIT.md`, `docs/CHECKPOINT.md`, `HANDOFF_2K26_100_PERCENT.md`, `WAVE3D/E/F/J_CANON.md`, `K26-COMBAT.md`, etc.) — listed, not read; they are 2K26/arena work, not North Star files.
- `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` §§1–10 were read in full (lines 1–409). `docs/production-bible/ENTRANCE_VIDEO_METHOD.md` §§1–10 were skimmed (headings + structure), §§0, 11–14 read in full.

---

*Record written 2026-11-23 by the North Star docs research lane. Read-only lane; no repo writes, no pushes.*
