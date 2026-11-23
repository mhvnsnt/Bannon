# Paid-tools teardown → MPersona wiring plan (free equivalents)

**Date:** 2026-11-18. **Method:** read-only analysis. Sources: the agent teardown
(`teardown-muse-replit-emergent-2026-11-18`), the Forge3D evaluation, the
complete-character report, the digital-human/avatar sweep, MPersona
`docs/CAPABILITIES.md`, and code greps of `~/workspace/mpersona-scaffold/src/`.
X/Tripo/Meshy pricing re-verified by web search 2026-11-18. Nothing was edited,
pushed, or spent.

**The brief:** wire the paid tools' capabilities into MPersona by teardown and
reverse-engineering — build original equivalents free — not by buying them.
Paid services are listed only, never started or spent.

## Already in MPersona — do not rebuild

Hermes learning loop (skills), OpenClaw memory files + heartbeat, checkpoints,
plan-before-build + approval gate, permission system, own posting engine
(Bluesky, Mastodon, LinkedIn, Facebook, Instagram), real tool use, visible
profile + growth log, nightly consolidation, outcome feedback, eval harness,
LangMem extraction, research-first answering, per-user separation, login +
OAuth (coded), connectors (GitHub, Gmail, Calendar, Drive), MCP GitHub (46
tools) + filesystem (16 tools), Stripe subscription billing (test mode),
workflows builder, scheduler, cost ledger (monthly cap), Forge3D client
(faces only — dead code, see Batch 5), Mixpost client (kept as a plug-in; Pro
skipped by decision), voice clients (off by default), Chatwoot client.

**In flight (parallel task — do not duplicate):** 8 more MCP servers — godot,
blender, playwright, forge3d, fetch, git, huggingface, time. Verify their
state at build time; several items below plug into them.

## Batch 1 — Trust core (build first; makes the agent shippable)

### 1. Real-world verification (Replit self-test / Emergent PM gate / Cursor verify-by-running)
Now: `verify_node` (`agent/nodes.py`) is structural only — it checks the reply,
not the world. Build: a checker pass that re-runs deterministic checks on work
claims — for each tool call the act node made, verify the claimed effect exists
(file exists, note saved, reminder listed, post URL returns 200, repo state
matches). New `agent/verify.py` with check functions per tool kind; the verify
node calls them and reports honestly: "verified live" vs "verified in preview"
vs "not verified". Tests: scripted scenarios in `evals/`.

### 2. Loop detection + circuit breaker (Emergent)
Now: the act loop caps at 3 rounds; `docs/TEARDOWNS.md` says a fuller detector
is a later build. Build: track (tool, args-hash) repeats + consecutive failures
in `AgentState`; on 2 identical calls or 3 failed attempts, stop, say plainly
why, offer a clean restart that keeps what was learned. New `agent/loops.py`,
wired into the act loop in `agent/nodes.py`. MPersona has no credit meter, so
the "rebate" is never burning the user's time or attention; log the stop in
the growth log.

### 3. Live activity panel (Emergent / Replit)
Now: no endpoint, no UI — a bare spinner. Build: an in-memory per-user
activity stream (the agent emits events: plan / act / verify / tool-call /
approval-needed), exposed at `GET /api/activity/{user_id}` (polling first, SSE
later); a strip in `chat/web/index.html` showing current step, done, next,
needs-user. New `agent/activity.py` (event bus), endpoint in `chat/api.py`.

### 4. Draft cards + egress gate (Grok Bot / Muse Sentinel)
Now: the approval gate exists for tools, but there is no draft UI and no
second check. Build: outbound actions (post, message, email) create a Draft
record (`data/drafts/<user>.json`) shown in the UI as Send/Discard cards; a
lightweight egress check runs before the card is shown — deterministic rules
(no secrets, no personal data to strangers, no spend over cap) plus a
cheap-model tone/leak scan. The gate is a separate function, never the same
pass that wrote the draft. New `content/drafts.py`, endpoints in `chat/api.py`,
draft section in `index.html`, draft-gated tools in `tools/permissions.py`.

### 5. Audit trail view (Muse; Grok Bot's gap)
Now: tool call history + growth log exist, no unified view. Build:
`GET /api/audit/{user_id}` merging tool call history, checkpoints, drafts
sent/discarded, approvals, and costs; a UI section. New `agent/audit.py`
(read-only aggregation over existing stores), endpoint in `chat/api.py`.

### 6. Approval resurfacing (anti-pattern: expired approvals vanishing)
Now: pending plans expire after 24h and vanish (`agent/plans.py`). Build:
expired plans move to a "missed approvals" list surfaced at the top of the
next chat turn + a `GET /api/approvals/missed` endpoint; the user can
re-approve or dismiss. Touch `agent/plans.py` (expire → missed list) and
`agent/nodes.py` (surface in prompt context).

### 7. Data export (Emergent "user owns their data")
Now: no export endpoint. Build: `GET /api/export/{user_id}` returning a zip
of memory files, profile, growth log, skills, notes, reminders, checkpoints
(JSON + markdown). New `users/export.py`, endpoint in `chat/api.py`.
Per-user scoped, session-gated.

### 8. "Forget this" command (Muse's forget)
Now: no user-facing forget (only a comment and an MCP session method). Build:
a forget tool + API (`DELETE /api/memory/{user_id}/forget?q=...` or by memory
id) that removes matching memories from the store + memory files + growth
log, takes a checkpoint first, and confirms what was removed. Touch
`memory/store.py` (delete-by-query), `tools/builtin.py` (forget tool),
`chat/api.py`, `memory/checkpoints.py` (auto-checkpoint).

## Batch 2 — Agent power (the Replit / Emergent / Cursor bar: work on repos smart)

### 9. Sandboxed code execution — CodeAct / REPL (OpenHands CodeAct, Replit REPL verification, Codex sandbox)
Now: no shell or code tool at all — MPersona cannot run tests or verify its
own repo work. Build: a `run_code` tool executing Python in a restricted
subprocess (no network, time-boxed, workspace-rooted, allowlisted imports) +
a `run_shell` tool with an allowlist of safe commands (`git status/log/diff`,
`ls`, `pytest`, …). Both ASK by default; output capped. New
`tools/sandbox.py`, registration in `tools/registry.py`, defaults in
`tools/permissions.py`.

### 10. Repo-map context (Aider)
Now: LlamaIndex ingest only. Build: a repo-map builder (tree-sitter via PyPI,
regex fallback) ranking symbols by PageRank over the import/call graph,
producing a compact map injected into the prompt when working on a repo;
cached per repo+commit in `data/repomaps/`. New `knowledge/repomap.py`,
injection in `agent/nodes.py` when a repo tool is used. Pure Python, no new
service.

### 11. Conversation search + transcript store (Cursor)
Now: no transcript storage (only profile facts + daily notes). Build: append
every turn (user + assistant + tool calls) to
`data/transcripts/<user>.jsonl`; index with the existing LlamaIndex setup;
add a `search_conversations` tool + `GET /api/search/conversations`. New
`memory/transcripts.py`, index wiring in `knowledge/ingest.py`.

### 12. Rules mechanics (Cursor Rules / AGENTS.md)
Now: memory files inject every turn (always-apply only). Build: three file
classes under `files/<user>/` — `always.md` (every turn), `rules/*.md` with
front-matter triggers (keyword / regex / path scope, loaded when relevant),
and scoped per-project files; plus a "save that as a rule" flow (agent drafts
the rule, user approves). Touch `memory/files.py` (loader with triggers),
`agent/nodes.py` (prompt assembly), `agent/plans.py` (approval for rule
writes).

### 13. Parallel agents, review-before-merge (Replit Agent 4)
Now: single agent. Build: a fan-out helper running N agent turns (same user
context, isolated working copies under `data/parallel/<run>/<branch>/`) and a
merge step that diffs results and asks the user which to keep — for
research+draft+schedule style jobs. New `agent/parallel.py`; merge asks via
the permission system. Cost is N× model calls — fine on free-tier models, and
the per-task cap (Batch 4, item 29) bounds it.

### 14. PR-review agent — Bugbot equivalent (Cursor)
Now: GitHub MCP tools exist; no review flow. Build: a review workflow — agent
reads a PR diff via GitHub MCP, checks tests/build via the sandbox (item 9),
posts review comments as DRAFTS first (Batch 1, item 4). Triggered manually
or by GitHub webhook (needs event triggers, Batch 3 item 18). New
`workflows/review.py` (or a Playbook, item 16).

### 15. ACP client (Agent Client Protocol, Apache-2.0)
Now: documented, not built. Build: a thin ACP JSON-RPC client (ACP Python
SDK) so MPersona can drive outside ACP agents as a tool. New
`tools/acp_client.py`, registration in `tools/registry.py`. Cheap; unlocks
the "drive other agents" lane.

### 16. Integration Playbooks (Emergent)
Now: none. Build: a playbooks library of pre-tested named recipes — "publish
a post", "triage my Gmail", "review a PR", "morning briefing" — each a
workflow (`workflows/builder.py`) + a checklist the eval harness runs. New
`content/playbooks.py` (loader + runner), templates, checks in
`evals/scenarios.py`. The user picks a playbook by name in chat.

### 17. Build-and-verify loop (Replit one-place loop / Emergent PM gate)
Now: the pieces exist (plan, GitHub tools, Playwright MCP in flight, sandbox
in item 9). Build: a `build_app` workflow — plan → write code (GitHub MCP) →
run tests (sandbox) → browser-test (Playwright MCP) → fix loop (max 3) →
deploy (push → Render auto-deploy; status check via fetch) → report with the
live URL. New `workflows/build.py`, orchestrating existing tools. This is the
"zero-to-working-app" equivalent on free hosting.

## Batch 3 — Companion layer

### 18. Event-triggered routines (Grok Bot routines / Replit Routines)
Now: scheduled heartbeats exist; no event triggers. Build: a webhook receiver
(`POST /api/hooks/{user_id}/{routine}`) + a Gmail polling trigger (new mail
matching a filter, via the Gmail connector) + a calendar-event trigger;
routines defined as scheduler jobs with a trigger field; per-routine run caps
+ a visible run log. Deterministic-first: handlers run code first, agent only
for judgement (the Replit Routines pattern). Touch `content/scheduler.py`
(trigger field + handlers), `chat/api.py` (webhook endpoint),
`connectors/tools.py` (Gmail poll).

### 19. Goals tab + background work + proactive nudges (Muse)
Now: the scheduler exists; no user-facing goals. Build: a goals store
(`data/goals/<user>.json`: title, target, steps, progress), API (CRUD +
progress), a UI Goals section, heartbeat-driven progress updates + nudges in
chat. New `goals/` package (or `memory/goals.py`), endpoints in `chat/api.py`,
UI in `index.html`. Ties into the Mission Contract (item 22).

### 20. Feed + Ideas tab (Muse)
Now: none. Build: a daily briefing generator (scheduled job: memory + goals +
research → short briefing, stored as `data/feed/<user>/YYYY-MM-DD.md`) + an
Ideas generator (suggested builds/tasks from goals + skills + repos); API +
UI sections. New `content/feed.py`, `content/ideas.py`, scheduler kinds
"briefing"/"ideas", endpoints in `chat/api.py`. Cheap-model generation.

### 21. Artifacts / Spaces / Library (Muse)
Now: none. Build: an artifacts store (`data/artifacts/<user>/<id>/` with
content + metadata JSON; types: doc, code, page, plan), API
(list/get/create/update), a UI Library section; Spaces-style: "build me a
tool" → the agent writes a single-file HTML/JS app saved as an artifact and
served at `/artifacts/<id>`. New `content/artifacts.py`, endpoints in
`chat/api.py`, UI in `index.html`. Start with Artifacts/Library; Spaces as
the headline follow-up.

### 22. Mission Contract (Replit Missions)
Now: plans exist (single approval); no contract + judge. Build: extend
`PendingPlan` into a Mission (goal, success criteria, approval rules, update
cadence, budget cap) + an independent judge pass (a separate model call with
the criteria, not the worker pass) that scores done/not-done; hard-stop at
the cap. Touch `agent/plans.py` (Mission type), new `agent/judge.py`,
`agent/nodes.py` (judge step), endpoints in `chat/api.py`.

### 23. Forking with editable condensed summary (Emergent)
Now: nightly consolidation writes a summary into memory files; no
fork-on-long-context. Build: when a conversation passes a token threshold,
offer/perform a fork — condense history into a summary the user can read +
edit (UI), start a fresh context carrying the summary + a checkpoint. Touch
`memory/consolidate.py` (fork variant), `chat/api.py` (fork endpoint +
summary edit), `index.html`. This is "condensing said out loud"
(`docs/TEARDOWNS.md` #15).

### 24. Named modes (Grok Bot Bots, done right)
Now: one persona. Build: modes as named profiles
(`data/modes/<user>/<mode>.md`: name, job, memory slice, routines) sharing
the one workspace; each mode's memory viewable and editable; switch by name
in chat ("Planner mode"). New `persona/modes.py`, mode-scoped files in
`memory/files.py`, mode in the prompt in `agent/nodes.py`, endpoints in
`chat/api.py`.

### 25. "Teach a task" by demonstration (Grok Bot)
Now: the skill library exists; no capture. Build (phone-first): the user
narrates/describes the steps once in chat; the agent drafts a SKILL.md for
review; on approval it saves to `skills/<user>/`. Touch `skills/learn.py`
(draft-from-narration), `tools/builtin.py` (teach_skill tool), `agent/plans.py`
(approval). A browser-watch version needs the Playwright MCP (in flight) —
later.

### 26. Show options side by side (Replit Design Canvas)
Now: the agent picks silently. Build: an options response type (chat returns
up to 3 options with pros/cons; the UI renders them as selectable cards; the
user picks, the agent proceeds). Touch `chat/api.py` (response model),
`index.html` (option cards), `agent/nodes.py` (prompt: offer options when a
real choice exists).

### 27. Pre-publish safety scan (Replit Security Agent)
Now: none. Build: a scan pass before any outbound post/message — deterministic
checks (secrets/keys, personal data, broken links, tone flags) + a cheap-model
review; blocks + explains on fail. New `content/safety.py`, wired into
`content/platforms.py` (scan before post) and `content/drafts.py` (scan before
the card is shown).

### 28. Persistent workspace browser (Grok Bot workspace, done right)
Now: the filesystem MCP per-user workspace exists; no UI. Build: a file
browser UI over `data/workspace/<user>/` (list/read/download) + the same for
artifacts. Endpoints in `chat/api.py`, path-scoped to the user's dir (never
escape), UI in `index.html`.

## Batch 4 — Money, transparency, growth

### 29. Per-task budget caps + explicit stop reasons (Emergent / Replit)
Now: monthly cap only (`CostTracker.over_cap`). Build: a per-task cap setting
(default generous, user-settable), checked in the act loop; on hitting it,
pause + ask; every stop states why in plain language (cap / time limit /
provider degraded) and what to do next. Touch `routing/costs.py` (per-task
accounting), `agent/nodes.py` (cap check + stop reasons), `config.py`
(defaults).

### 30. Visible per-step cost + "which model answered" (Cursor Auto, done transparently)
Now: the ledger records the model per call; no user-facing line
(`docs/TEARDOWNS.md` calls it a later build). Build: a cost line in the chat
UI per reply ("used the fast model, $0.00") + a cost meter section
(today / this month, per user). Touch `chat/api.py` (cost in `ChatResponse`),
`index.html`, `routing/costs.py` (the data already exists).

### 31. Tiered effort modes (Replit Free / Power / Max)
Now: the router picks a cheap default + fallback; no modes. Build: three
effort modes (Quick / Standard / Deep) mapping to model choice + tool-round
budget + verification depth; the user picks per turn or sets a default. Touch
`routing/router.py` (mode → model/rounds), `config.py`, `chat/api.py` (mode
in the request).

### 32. BYO API key (Emergent Universal Key)
Now: keys are operator-level in `.env`. Build: per-user model keys stored
Fernet-encrypted (reuse the `connectors/store.py` pattern), selectable in the
Connectors UI; the router prefers the user's key when set. New
`routing/userkeys.py` (or extend `connectors/store.py`), `routing/router.py`,
endpoints in `chat/api.py`, UI in `index.html`.

### 33. Referral engine (Muse)
Now: none. Build: invite codes (`data/referrals/`: code → inviter, uses),
signup attribution, a bonus ledger (bonus = extra usage allowance, tracked in
`costs.py` as a credit balance). New `users/referrals.py`,
`users/registry.py` (referral field), `chat/api.py`. The bonus costs compute,
not cash.

### 34. Stripe Link-style checkout (Muse)
Now: Stripe subscriptions only. Build: a one-time-payment checkout flow using
Stripe Payment Links / Checkout Sessions (test mode first) for in-chat
purchases (e.g. buying a thing the agent found); the agent never sees the
card. Touch `billing/checkout.py` (extend), a buy tool (ASK + draft card).
Cost: Stripe's standard per-transaction fee only when a purchase happens
(see Part B).

### 35. X client (X API)
Now: no client; docs say paid-only. Build: an `XClient` in
`content/platforms.py` (OAuth, post text + media) behind the same scheduler +
draft + safety flow as the other platforms; it works when Mars funds X
credits. Usage cost: $0.015/post, $0.20/post with a URL (pay-per-use, verified
Nov 2026; up to $70 one-time new-payer credits). The code is free; the usage
is paid — the usage is listed in Part B.

### 36. Email as an interface — Gmail-forward pattern (Grok Bot mail)
Now: the Gmail connector reads/searches. Build: a documented "forward to
MPersona" flow — the user forwards mail to their own Gmail with a label; a
routine (Batch 3, item 18) polls the label and acts (receipts → notes,
confirmations → calendar, verification codes → draft replies). No new address
needed. Touch `connectors/tools.py` (label filter), `content/scheduler.py`
(mail routine), docs. A dedicated MPersona address (own domain + inbound
mail) is the later step — Part B.

### 37. Telegram channel gateway (OpenClaw channel gateway)
Now: web UI only. Build: a Telegram bot gateway (python-telegram-bot)
bridging Telegram chats to `run_agent`, per-user linked by a code. New
`channels/telegram.py`, a gateway command in `main.py`. The Telegram Bot API
is free. WhatsApp Business API is the paid equivalent — Part B.

## Batch 5 — 3D: MPersona-side (the Forge3D bridge)

### 38. Wire the Forge3D client into the agent (Forge3D eval §8)
Now: dead code — faces only, nothing calls it. Build: an agent tool
`generate_avatar` + a chat endpoint + a 3D viewer in the UI; the client calls
with `rig=True`; per-user storage under `data/visuals/<user>/`; regeneration
from the growth log (persona evolves → new prompt → new model). Touch
`visuals/forge3d.py` (extend: full-body prompt, animation request, rig flag),
`tools/` (avatar tool), `chat/api.py` (endpoint + viewer route), `index.html`
(three.js viewer — vendor three.js locally, MIT, rather than depending on a
CDN). Note: the Forge3D MCP server (in-flight wiring) is the parallel bridge
— the agent tool and the MCP server should share the client, not duplicate it.

### 39. Voice layer — local STT + TTS (Muse voice, Emergent voice mode)
Now: Retell/Vapi/Twilio clients exist (paid, off by default). Build: local
Whisper STT (MIT weights) for voice memos + Piper TTS (MIT, fast local CPU)
for spoken replies; voice modes in the UI (voice-only / avatar-beside /
full-screen). New `voice/local.py` (Whisper + Piper wrappers), voice endpoints
in `chat/api.py`, voice modes in `index.html`. Runs on CPU (slow) or the
A1/GPU (fast). The paid voice services stay as the premium path.

### 40. Outbound calls — code only (Muse)
Now: the Twilio client exists (start a call). Build: the call flow (agent
dials a business, waits, transcribes via Whisper, summarizes) + disclosure
("this is an AI assistant calling for…") + draft-then-dial approval. Minutes
are paid (Twilio trial: $15.50 credit, 75 voice minutes free, then
pay-per-use — per-minute price not verified in these sources). Touch
`voice/twilio.py` (extend), new `voice/calls.py`, a call tool (ASK).

## Batch 6 — 3D: Forge3D-repo side (repo: mhvnsnt/Forge3D; no local checkout — clone at build time)

These implement the Forge3D evaluation's wiring list plus the
complete-character and digital-human pull-ins. Each is code + open weights;
the compute is GPU (Oracle burst or free Kaggle / Colab / HF Spaces).

### 41. Pixal3D provider (MIT)
New provider in `forge3d/providers/` + weights + A10 validation. The #1
quality anchor (best open single-image fidelity + PBR).

### 42. TRELLIS.2 GPU validation
Already wired; run it on a GPU, measure, fix what breaks. Swap RMBG-2.0
(CC BY-NC) for BiRefNet (MIT) in preprocessing. The fallback if Pixal3D fails
on 24 GB.

### 43. SkinTokens / TokenRig rig (MIT)
New rig stage replacing/augmenting Blender auto_skin; skeleton + skinning in
one pass; relabel bones to the Mixamo convention. Supersedes UniRig (whose
released checkpoint does not reproduce its paper numbers).

### 44. Skeleton presets (Tripo's 5)
Original code: a preset remap table in the rig stage mapping the rig to UE5
Mannequin, Mixamo, VRM 1.0, Unity Humanoid, and ActorCore conventions.

### 45. Kimodo text-to-motion (NVIDIA Open Model License) + ARDY (Apache-2.0 code)
New animation stage; BVH export; procedural preset clips (walk/idle) built as
original keyframe data. Mixamo clips can be used as a stage for finished works
but must never be redistributed — do not ship a preset library of Mixamo clips.

### 46. Provider-native multi-view input
Accept front+back images into TRELLIS.2 / Pixal3D (both support multiple
views). Drop the Zero123++ dependency (CC-BY-NC, public Spaces paused).

### 47. Fix quad-remesh on real AI meshes
Root-cause the Quadriflow silent no-op on real TripoSR meshes (the remesh
shootout says it needs watertight input first; verify the pipeline order:
cleanup → watertight → quadriflow). Debugging work, no new model — learned
quad retopology has no production-ready open weights.

### 48. Texture upgrade
TRELLIS.2 native PBR at full res + Real-ESRGAN on GPU (currently 325s + 727s
on CPU) + the already-wired seam-inpaint / speckle stages.

### 49. GNM head (Apache-2.0)
Parametric head with eyes, teeth, and tongue in one statistical space;
replaces/augments FLAME 2023 Open; graft onto the body at the neck (neck skin
belongs to the face side — the MetaHuman lesson).

### 50. Anny (Apache-2.0) / MHR (Apache-2.0) bodies
Parametric body stage; pin the native Anny topology (the `smplx` mode is
non-commercial). FLAG: one audit describes Anny as "Apache-2.0, with a
non-commercial exception" — re-verify before commercial reliance.

### 51. MPFB headless Blender stage (GPL code — stage only, never embedded; CC0 assets)
One-click complete baseline human (body + skin + eyes + teeth + clothes +
rig); automation script driving headless Blender; the reference implementation
for the parametric body generator.

### 52. Face-rig generator (the piece nobody ships)
Build ARKit-52 blendshape targets from the GNM expression basis + MakeHuman
CC0 visemes (`visemes02`, `faceunits01`) + jaw/eye bones. Original code in
`forge3d/body/`. This is the gap Tripo/Meshy leave open and the core of
"arrives complete".

### 53. Audio2Face-3D talking (MIT SDK) + lip-sync
Audio → blendshape weights; procedural blink (blink blendshape on a
randomized timer + gaze saccades); uLipSync (MIT) / OpenFaceFX (MIT) for
engine-side lip-sync; MuseTalk 1.5 (MIT) for 2D video lip-sync (flag: HF tag
says OpenRAIL, README says commercial OK — reconcile in legal review).

### 54. Hair pipeline (separate groom)
A mesh-conditioning stage (separate fused hair + fused fingers at
generation/cleanup — fused fingers/hair are mesh problems, not rig problems);
Blender hair curves (GPL tool) + GroomLab (Apache-2.0 — site claim, repo not
opened, verify) for authoring; a Strands2Cards reimplementation from the
paper for card LODs; Alembic groom export. Never ship hair fused to the body.

### 55. Fingers by default
Separated-finger geometry + full 15-joint chains + a natural-curl rest pose +
a pose library (fist / point / open / pinch / grasp); SOMA-X hand
(Apache-2.0) as the MANO replacement; MediaPipe Hand Landmarker (Apache-2.0)
for tracking.

### 56. Garments
Seamly2D (GPL tool) for pattern drafting as a stage. GarmentCode /
ChatGarment / GarmentDiffusion — VERIFY licenses first (unverified in these
sources).

### 57. Materials
Poly Haven + ambientCG (CC0) PBR library stage; procedural skin (MPFB-style).

### 58. VRM 1.0 export (MIT spec)
Humanoid rig + 18 expressions + spring bones + license metadata; plus glTF
2.0 (skinning + morph targets) for engines.

### 59. Mocap
MediaPipe Pose / Hands (Apache-2.0) + RTMPose (Apache-2.0) video mocap stage;
retarget from SMPL space onto the character's own rig (the real work — the
motion is SMPL-space, the character is not SMPL).

### 60. "Alive" test + default-output spec
A one-frame checklist before export (blink + breath + finger flex must pass);
everything fully articulated by default — blink, moving mouth, moving fingers
— unless the user opts a feature out. Mars's product principle, enforced as a
gate.

## Part B — Needs a paid service, no free equivalent (list only, never start or spend)

| Paid thing | Cost (verified Nov 2026 unless noted) | What it unlocks |
|---|---|---|
| X API credits | Pay-per-use: $0.015/post, $0.20/post with a URL; up to $70 one-time new-payer credits (expire 3 months). Free tier closed to new developers Feb 6, 2026. | Posting to X from the own engine (client code is Batch 4, item 35) |
| Tripo Pro / Max | Pro $20/mo (3,000 credits, commercial); Max $90/mo (25,000). Free: 200 credits/mo, non-commercial, public. API pay-as-you-go 1 credit = $0.01. | Commercial hosted generation + rig/animation. Free tier usable for quality benchmarking only. |
| Meshy Pro / Premium / Ultra | Pro $20/mo (1,000 credits); Premium $40; Ultra $100. Free: 100 credits/mo, CC BY 4.0, downloads restricted. | Hosted generation + 600 presets + DCC bridges |
| GPU compute | Oracle A10 ~$2/hr (~$100 for 50h, from the $300 trial credits — currently blocked, quota 0, limit increase pending). Free alternatives: Kaggle ~30 GPU-h/week (dual T4 16 GB), Colab free T4, HF Spaces keyless providers (queued). | Fast quality generation. The code wiring is free; the speed is rented. |
| Voice minutes | Twilio pay-per-use (trial: $15.50 credit + 75 voice minutes free; per-minute price not verified in these sources); Retell/Vapi paid plans (trials: Retell $10, Vapi 5 free credits). | Real phone calls. Free alternative: local Whisper + Piper (Batch 5, item 39) for in-app voice, not phone calls. |
| Stripe transaction fees | Standard ~2.9% + 30¢ per transaction (not verified in these sources — confirm on Stripe's pricing page). Only when a purchase happens. | Taking payments |
| Mixpost Pro | $299 one-time. NOT needed — the own engine replaces it (decision recorded in `docs/CAPABILITIES.md`). Listed only so it is not re-bought. | — |
| Character Creator 5 | $299 one-time. Closed hand-authored alternative; teardown only. | — |
| HeyGen / Synthesia / D-ID | $29–149/mo / $19–89/mo / $5.90–196/mo. Avatar-video SaaS. | Free equivalent: MuseTalk + local TTS (Batch 6, item 53) |
| Faceit / Auto-Rig Pro / GroomForge PRO / Cascadeur / Rokoko / Plask | ~$78 / $50–$25 / $25 / $8–33/mo / $10–50/mo / $18–50/mo. | Each has a free equivalent in Batch 6 (face-rig generator, SkinTokens, Blender curves, MediaPipe mocap) |
| WhatsApp Business API | Per-conversation pricing (not verified in these sources). | Telegram is the free channel (Batch 4, item 37) |
| Dedicated MPersona email address | Needs a domain + inbound mail service (self-hosted on the Always Free VM is the free path, later; or a paid mail service). | Gmail-forward pattern (Batch 4, item 36) is the free now |
| MetaHuman | Free under $1M revenue (UE EULA) but UE-bound + no AI training ever. | Teardown/benchmark only, not a component |
| ChatAvatar Business | $120/mo. The face-rig bar. | Free equivalent: Batch 6, item 52 |
| Daz / Genesis | NOT available at any price for a shipped product — the EULA forbids redistribution/derivatives of the 3D models; games need per-asset Interactive Licenses. | Teardown/reference only. (Mars's own 2D renders are fine.) |

## Do not build (license walls)

- Anything on SMPL / SMPL-X / MANO (non-commercial + patent US10395411B2).
- Hunyuan3D-2.1 (territory exclusion on outputs: EU/UK/South Korea).
- UniRig (superseded by SkinTokens; released checkpoint caveat).
- Daz derivatives (EULA hard wall). MB-Lab (AGPL outputs).
- Ultralytics YOLO (AGPL-3.0). Anything embedding GPL code in the closed
  product — MPFB, Blender, Seamly2D stay as external stages, never imports.

## Could not verify (flag for the build step)

- Anny license flag ("Apache-2.0, with a non-commercial exception" in one
  audit vs Apache-2.0 in the repo).
- GNM weights checksum (two conflicting SHA-256 values in mirrors).
- LHM weights license conflict (Apache-2.0 vs CC BY-NC vs unstated).
- GarmentCode / ChatGarment / GarmentDiffusion / Garment3DGen licenses.
- GroomLab repo (site claims Apache-2.0; repo not opened).
- MuseTalk OpenRAIL tag vs "commercial OK" prose.
- Whether SkinTokens covers full finger chains + facial rigging.
- Zapier MCP free-tier coverage (aggregator option for Batch 2/3 connectors).
- Twilio per-minute voice pricing; Stripe's standard fee (not in these
  sources).
- Tripo free-tier terms conflict (one blog says CC BY 4.0; a quote-checked
  comparison says non-commercial with Tripo keeping rights — the restrictive
  reading is used here).
- Current state of the in-flight 8-server MCP wiring (another task is editing
  the scaffold now — verify at build time).
- Products in `docs/TEARDOWNS.md` outside the four reports (ChatGPT Work,
  Claude Code, Manus, Lindy, Sierra, Chatbase/Fin/Zendesk) — not covered in
  this pass.
