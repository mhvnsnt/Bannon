# Cursor — Teardown Notes (for MPersona)

**Researched:** 2026-11-18 · **Sources:** public only — cursor.com docs/pricing (fetched live 2026-11-18), Anysphere's public GitHub org (fetched live 2026-11-18), public reviews (G2, Trustpilot), forums, news, independent reviews. No sign-ups, no accounts, no decoding anything.

**One-line verdict:** Cursor is the best *agent interface* in the business — plan first, show your work, verify by running things, let the user steer mid-task — wrapped in a pricing model users increasingly distrust. The editor is **closed source**; only small infra templates on GitHub are open. MPersona should **rebuild the agent-loop patterns, not pull in Cursor code** — there is almost nothing to pull in.

---

## 0. Who owns Cursor now (context that changes everything)

- Cursor is built by **Anysphere, Inc.**, founded 2022 by four MIT students (Michael Truell, Sualeh Asif, Arvid Lunnemark, Aman Sanger), HQ San Francisco. Launched March 2023.
- **April 21, 2026:** SpaceX announced a deal giving it the right to acquire Anysphere for $60B later in the year (or pay $10B for joint work).
- **June 16, 2026:** SpaceX announced it was exercising the option — all-stock acquisition of Anysphere at an implied $60B equity value, to sit under a SpaceXAI subsidiary. Reported as the largest startup acquisition on record. Prior valuation: $29.3B (Nov 2025 Series D). Reported ARR ~$2–3B by early 2026 (unaudited, figures vary by source).
- **Oct 12, 2026:** Cursor was repackaged into **The X Subscription** — one bundle with Grok and X Premium. The old Pro $20/mo plan no longer exists for new customers (legacy subscribers reportedly still on it).
- ⚠️ **Conflict — closing date:** subscriptionplaybook and aitestguide say the deal **closed Aug 14, 2026** (per SEC filing coverage); mergersight (published Nov 3, 2026) still lists it as "not yet closed; expected Q3 2026"; Wikipedia (last crawled ~Aug 2026) says "pending". The live cursor.com/pricing page (fetched 2026-11-18) is fully X-Subscription branded, which strongly suggests the deal is operationally complete, but I could not verify a formal closing announcement from a primary source.
- ⚠️ **OpenAI cutoff (reported, not independently verified):** theinference.org (Nov 11, 2026) and agentdex report OpenAI gave notice Oct 30 that its models would go dark inside Cursor on **Nov 12, 2026**, after the change of ownership, and would not supply new models. The inference piece claims Reuters confirmed the notice; my Reuters search did not surface that article, so treat as **reported, not confirmed**. If true, it means Cursor lost OpenAI models ~6 days ago and is now Grok/Composer + Claude/Gemini (billed at API price).

Sources: https://en.wikipedia.org/wiki/Anysphere_(company) · https://www.taskade.com/blog/anysphere-cursor-history · https://www.mergersight.com/post/spacex-s-60bn-acquisition-of-anysphere-cursor · https://theinference.org/article/openai-says-its-models-go-dark-in-cursor-on-nov-12-and-spacex-s-7-56-billion-segment-shows-no-split · https://agentdex.app/blog/what-ai-does-cursor-use/

---

## 1. What Cursor does best (capabilities users actually love)

### Tab — the quiet killer feature
- Multi-line, next-*action* prediction, not next-token autocomplete. Proposes edits across lines and files, follows a refactor through the places it ripples into, adds missing imports.
- Reads in-session context: current task, recent changes, open files, linter errors — so the same code draws different suggestions an hour later.
- Runs on Cursor's own proprietary completion model (trained with online RL). Cursor claims the current Tab model makes **21% fewer suggestions with a 28% higher accept rate** — a quieter autocomplete is a better one, because a wrong-moment suggestion costs attention even when rejected.
- G2 reviewers and every hands-on review call Tab best-in-class; one 24-day test scored it 9/10.

### Agent mode — the autonomous loop
- Agent is the default mode in the side panel. Given a goal it: searches the codebase → reads files → writes multi-file edits → creates files → runs terminal commands (tests, builds, lint, installs, migrations) → **reads the error output and iterates** until it passes.
- **No limit on the number of tool calls per task** (per current docs; older guides cited a 25-call standard cap / 200 in Max Mode — the docs now say unlimited, so treat the old caps as superseded).
- Tools include: file search/read/edit, codebase semantic search, web search, terminal execution, browser control (screenshots, visual verification), image generation, and asking the user clarifying questions *while continuing to work* (the answer is incorporated when it arrives).
- **Subagents** and **skills** (packaged instructions for specific jobs) can split work; Projects (beta, Sept 2026) put a coordinator agent over a fleet of agents with shared context.

### Plan Mode — agree before building
- Shift+Tab rotates into Plan Mode: the agent asks clarifying questions, researches the codebase, and writes an **editable plan** (which files, what order) before touching anything. Reviewers call it the highest-leverage habit in the product.
- Modes: **Agent** (edits + commands), **Ask** (read-only investigation/planning), **Plan** (research + editable plan), **Debug** (runtime-evidence debugging), plus user-defined **Custom Modes** (e.g., a Review mode that can inspect a diff but not edit). "Plan in Chat, implement in Agent, polish in Edit" is the community mantra.

### Showing work & keeping the user in the loop
- **Checkpoints:** automatic snapshots of all modified files before significant changes. Click any checkpoint in the chat timeline to preview files at that point and restore (reverts files only, not messages). Safe rollback for exploratory work.
- **Diff review:** Agent opens a reviewable diff instead of silently overwriting code.
- **Steering mid-task:** queue messages (Enter) to be processed after the current step, drag to reorder the queue; send-now (Cmd+Enter) steers the active turn at the next tool call without cutting off in-flight work; `/side` or `/btw` opens a side chat (durable conversation, parent thread as hidden reference context) for tangents without interrupting the main thread.
- **Command approval gates:** destructive operations (`DROP TABLE`, `git push --force`, `kubectl delete`) trigger an approval gate; trusted commands (test/lint scripts) can be allowlisted to auto-run. "YOLO mode" disables every confirmation (exists, is dangerous, users asked for it).
- **Task lists** for longer work; **`/goal`** gives the agent a long-lived objective it works toward until complete; **`/loop`** skill runs a prompt/skill on a recurring interval (agent picks the interval if unspecified).
- **Conversation search:** past agent transcripts are locally indexed and searchable (3.11+); `@Past Chats` pulls a previous session into context instead of re-pasting.

### Context handling
- **Codebase index:** Cursor indexes the whole repo (embeddings for semantic search); `@codebase` runs semantic vector search; `@files` pins exact paths; `@Past Chats`, `@Docs`, `@PR`/`@issue`/`@commit` fetchers. PR indexing summarizes PRs like files.
- **Context is the user's job too:** docs and guides stress that Cursor is only as good as the context given; the `@`-mention system is how you control context without dumping the codebase into the prompt.
- **Context window:** ~200K tokens (vendor-reported); independent audits report usable context often falls well short of the advertised window on large repos. Max Mode unlocks the full context window.
- **Context compaction:** hooks include `preCompact` (Cursor also loads Claude Code-style hooks: `sessionStart`, `beforeSubmitPrompt`, `preCompact`, `stop`, `sessionEnd`).

### Rules — project memory as files (the big one for MPersona)
- **"Large language models don't retain memory between completions. Rules provide persistent, reusable context at the prompt level."** — Cursor docs, verbatim premise.
- **Project Rules:** `.mdc` files in `.cursor/rules/`, version-controlled, shared via git. Frontmatter controls application:
  - `Always Apply` — every chat session
  - `Apply Intelligently` — agent reads the description and pulls it in when relevant
  - `Apply to Specific Files` — glob patterns (e.g. `**/*.ts`, `src/**`)
  - `Apply Manually` — only when `@`-mentioned in chat
  - Rule content is injected **at the start of the model context**. Referenced files (`@template.ts`) are *not* inlined — the agent reads them with tools when needed, so rules stay short and don't go stale.
- **User Rules:** global preferences (Customize → Rules), apply across all projects, synced to the account. `~/.cursor/rules` files stay on one machine.
- **Team Rules:** Team/Enterprise plans; admins create and enforce org-wide rules from the dashboard. Precedence: **Team Rules → Project Rules → User Rules**, merged, earlier wins on conflict.
- **AGENTS.md:** plain markdown in project root (or nested in subdirectories, combined with parents, more specific wins) — the simple alternative to `.cursor/rules`. Cursor also reads `CLAUDE.md`, and loads skills from `.claude/skills/` and `.codex/skills/`. AGENTS.md is the one file all major coding agents read.
- **`/create-rule`:** ask the agent in chat to write a rule for you; it generates the file with proper frontmatter.
- **Best practices from docs:** keep rules under 500 lines; split large rules into composable ones; reference files instead of copying contents; when the agent makes a mistake, update the rule.
- The old single `.cursorrules` file is **legacy, slated for deprecation** (still works for now).

### ⚠️ Memories — the feature Cursor REMOVED (huge lesson for MPersona)
- Cursor 1.0 (June 2025) shipped **Memories** (beta): facts extracted from conversations, stored per project, user approval required for background-generated memories. Went GA in 1.2 (July 2025).
- **Removed in version 2.1 (November 2025).** A Cursor staff member confirmed on the forum Nov 25, 2025 and pointed users to export old memories into Rules. Multiple independent sources (maximem.ai, supermemory.ai, cursormemory.com, memoryrouter.ai, blockchain-council.org) agree.
- Today: **a new chat starts from Rules and AGENTS.md only. Nothing from a chat survives on its own.** Cursor's own docs index lists no Memories page.
- The gap this left is now filled by third-party plugins (Supermemory, Mem0 MCP, Glen, MemoryRouter, Tenure) — i.e., the market is *paying other companies* for the memory Cursor dropped. Stale memories were a real complaint even when it existed ("we use Jest" surviving a migration to Vitest quietly poisons recommendations).
- **MPersona implication:** this is the opening. The biggest coding agent in the world *gave up* on learned memory and retreated to hand-written rules. MPersona's core promise — actually learning and growing — is exactly the thing Cursor abandoned. But note the caution: stale memory poisons; approval + freshness + visible memory matter.

### Models & routing
- **Own models:** Grok 4.7 / 4.6 / 4.5 (described in Cursor docs as "jointly trained by Cursor and SpaceXAI") + **Composer 2.5**, Cursor's own agentic coding model.
- **Composer 2.5:** built by continuing pretraining on Moonshot AI's open-weight **Kimi K2.5** base model + large-scale RL, per Cursor's technical report. Tuned for long-horizon agentic coding (hundreds of tool calls without losing the thread). Reported benchmarks: 69.3% Terminal-Bench 2.0, 79.8% SWE-Bench Multilingual (level with Opus 4.7, behind GPT-5.5 on Terminal-Bench) — **vendor-reported, not independently audited**. Extra-usage rates: $0.50/$2.50 per M input/output tokens vs $2/$6 for Grok 4.7 — cheapest model Cursor offers. 200K context window.
- **Third-party models:** Claude, GPT, Gemini available in the picker (Premium+), billed at API list price from prepaid credit — never included in the plan pool. (OpenAI models reportedly cut off Nov 12, 2026 — see §0.)
- **Auto mode:** Cursor picks the model for you; unlimited on paid plans under the old pricing; under the new X Subscription, own-model usage draws from the shared weekly pool.
- **Per-model tuning:** Cursor says it tunes instructions and tools specifically for every frontier model it supports, so users don't have to.
- **`/best-of-n`:** runs the same task across multiple models to compare results.
- **BYOK:** own API keys supported in some form (mentioned in third-party guides; not verified on official docs in this pass).

### Cloud Agents, Bugbot, and the wider surface
- **Cloud Agents** (formerly Background Agents): isolated remote agents in VMs that clone a repo (GitHub/GitLab/Azure DevOps/Bitbucket), work on their own branch, push changes back. Self-hosted cloud agents available (run workers in your own infra; Cursor handles orchestration). Manageable from web/mobile dashboard and the Agents Window.
- **Agents Window** (Cursor 3, April 2026): single workspace for many agents in parallel — local, cloud, remote SSH — each task isolated in its own git worktree; Agent Tabs side by side; move tasks cloud ↔ local. **Projects** (Sept 2026, multiplayer Nov 2026): coordinator agent + fleet.
- **Bugbot:** AI code-review product (PR review); was billed separately at $40/user/mo under old pricing; now included Premium+ in the X bundle.
- **Origin:** code hosting (bundled Premium+). **Automations:** `/automate` skill, GitHub/Slack triggers, computer use, per-automation notes. **Design Mode:** select a UI element in the built-in browser and pass markup/styles/position straight to the agent. **CLI:** terminal agent. **SDK:** mentioned in company profiles as part of the platform (no public SDK repo found on the Anysphere org — see §6).
- **MCP:** full support, `.cursor/mcp.json` (project) and `~/.cursor/mcp.json` (global), remote servers with OAuth. Plugins/skills/hooks/team marketplace under one Customize page (June 2026).

Sources: https://cursor.com/docs/agent · https://cursor.com/docs/rules · https://cursor.com/en-US/tab · https://cursor.com/changelog/page/15 · https://medium.com/@piona_log/ai-tool-review-7-cursor-in-depth-review-features-pros-cons-and-practical-use-cases-df1b57ab93d3 · https://the-ai-future.com/reviews/cursor-review-x-subscription · https://pandromeda.com/software/what-is-cursor-the-ai-code-editor-explained · https://www.maximem.ai/blog/claude-code-memory · https://supermemory.ai/guides/cursor-long-term-memory/ · https://cursormemory.com/ · https://memoryrouter.ai/blog/cursor-persistent-memory · https://past.dev/blog/cursor-memory · https://cadence.withremote.ai/blog/cursor-agent-mode-production · https://developertoolkit.ai/en/cursor-ide/build/agent-modes-deep-dive/ · https://sidbharath.com/blog/coding-with-cursor-beginners-guide/ · https://freeacademy.ai/lessons/agent-mode

---

## 2. How it works in plain terms (architecture, as publicly described)

Think of Cursor as three layers:

1. **The editor (VS Code fork):** the familiar VS Code shell — files, extensions, keybindings — but the AI is baked into the core runtime, not bolted on as an extension. Since June 2025 extensions come via the vendor-neutral **Open VSX** registry through Cursor's own marketplace proxy with automated malware/supply-chain scanning (Microsoft restricted the official Marketplace to its own products).
2. **The agent loop:** every agent run is **Instructions** (system prompt + rules) + **Tools** (read/search/edit files, run terminal, browse the web, control a browser, generate images, ask the user) + **Model** (your pick). The loop is: understand the goal → search/read context → plan (Plan Mode) → edit → **verify by running tests/build/lint** → read failures → fix → repeat. Verification is not an afterthought: the docs and every production guide insist on a verify command (e.g. `npm run verify`) and a run mode that lets the agent run it without asking, while destructive commands still stop for approval.
3. **The context system:** a local **codebase index** (embeddings + semantic search) so the agent can find relevant files without being told where they are; **rules** injected at the start of context as the persistent layer; `@`-mentions for explicit context; conversation search over a local transcript index. Nothing learned carries over between chats except what a human wrote into rules/files.

Cloud Agents move the same loop into isolated VMs with cloned repos, installed dependencies, secrets, and startup commands; the Agents Window orchestrates many such loops in parallel, each in its own git worktree.

**What Cursor does NOT do (gaps):** no learned cross-session memory (removed in 2.1); no outcome feedback loop from real-world results; no visible "growth" of the agent; the agent's knowledge of you is exactly what you wrote in rules.

---

## 3. Pricing (verified live from cursor.com/pricing, 2026-11-18)

**Current plans — The X Subscription (since Oct 12, 2026).** One bundle: Cursor + Grok + X Premium. Usage pool is **shared across Cursor and Grok** (Chat, Imagine, Voice, Bot) and **refreshes weekly**.

| Plan | Price/mo | Usage | Notes |
|---|---|---|---|
| Free | $0 | Limited | Limited agent + chat requests |
| Plus | $8 | Basic pool | **Grok models only**; Grok API access; Premium checkmark, fewer ads |
| Premium | $30 | 4× Plus | Most popular. Latest Grok, cloud agents & automations, code hosting (Origin), Bugbot code reviews, Grok Bot, video generation. Third-party models at API list price |
| Super | $100 | 15× Plus | Priority model access at peak times |
| Ultra | $200 | 50× Plus | Earliest access to all products & models |
| Teams | $30+/user/mo | 4–50× Plus | Central billing, admin, SSO (SAML/OIDC), usage analytics, team-wide privacy, team marketplace for internal rules/skills/plugins, mix-and-match seat types |
| Enterprise | Custom | Pooled | Invoice/PO, SCIM, granular spend controls, audit logs, service accounts, repo/model/MCP access controls, priority support |

Key mechanics (from the pricing page FAQ, fetched live):
- **Every tier's pool is shared across Cursor and Grok.** Within Grok it covers Chat, Imagine, Voice, and Bot. Usage costs vary by product. Allowance refreshes weekly — "one heavy day never wipes out your whole month."
- **Third-party models (Claude, GPT, Gemini) are NEVER included** in any plan's price; billed separately at API list price from prepaid credit, with spending caps available. Plus has no third-party access at all.
- **Grok API access** is included on paid plans but billed separately at standard model rates; it doesn't draw from the pool.
- Annual billing: ~16.7% off (two months free) per one Nov 2026 audit; the live pricing page itself doesn't prominently show annual prices in the fetched text.
- Cancel anytime, at least 24h before renewal. Prices exclude taxes.

**Pricing history (why users are angry):**
- **Original deal:** $20/mo for 500 fast frontier requests + unlimited slow requests. Simple, loved.
- **June 2025:** switched to a dollar-denominated credit pool — effectively cut Pro from ~500 to ~225 requests/mo at the same $20. CEO Michael Truell apologized July 4–7, 2025 ("we didn't handle this pricing rollout well") and offered refunds. Trustpilot never recovered.
- **2025–2026 (old ladder):** Hobby free, Pro $20, Pro+ $60 (3×), Ultra $200 (20×), Teams $40/user, Premium seat $120. Auto mode unlimited; credits only burned on manually selected frontier models. Bugbot separate at $40/user/mo. Business renamed Teams May 2026; June 2026 Teams moved to a two-pool model (Composer/Auto pool + third-party API pool).
- **Oct 12, 2026:** old ladder replaced by the X Subscription ladder above. The $20 Pro plan ceased to exist for new customers; legacy Pro subscribers reportedly still on it (per Medium review, Nov 2026). Users report the change arrived with no warning email.

⚠️ **Unverifiable:** Cursor does not publish the absolute size of the weekly pool (only multiples of Plus), so "how much usage do I actually get" cannot be answered from public sources. One Premium user reported 10% of the weekly pool gone after two prompts (Cursor forum, Oct 29, 2026, via pixis-code).

Sources: https://cursor.com/pricing (fetched live 2026-11-18) · https://pixis-code.ml.ai/blog/cursor-pricing · https://www.enterpret.com/guides/the-6-coding-agents-users-rate-as-better-value-than-cursor-in-2026 · https://altaitools.com/cursor-vs-claude-code/ · https://whatshouldibuildnext.com/review/cursor-pricing-review-2026 · https://www.subscriptionplaybook.com/pricing-teardowns/cursor-anysphere-now-part-of-spacex-spacexai/

---

## 4. What users love and hate

### Ratings snapshot (Nov 2026)
- **G2: 4.6/5** (334 reviews) — product quality loved.
- **Trustpilot: 1.5–1.6/5** (~268 reviews) — almost entirely billing/refund complaints from the June 2025 switch and after. One regional Trustpilot profile showed 3.1/5. The 3-point G2–Trustpilot gap is the story: great product, distrusted billing.
- **Product Hunt (Cursor 3 launch): 4.7/5** (65 reviews).
- Independent 24-day hands-on test (Aug 2026): 7.5/10 overall — Tab 9/10, Agent 7.5/10, pricing transparency 4.5/10, model flexibility 8.5/10, support 5/10.
- Feedback Bench (Aug 31–Oct 25, 2026, public posts): Cursor 7th of 17 agents overall (score 51.2), 5th most discussed — but **11th of 13 on Paying & limits** (691 positive vs 2,369 negative user-weeks), 10th of 12 on plan value, 11th of 12 on burn rate, last (4th of 4) on overage/spend caps.

### Love
- Ease of use + intuitive interface, seamless AI integration (top G2 theme, 24 mentions).
- Context-aware assistance across files (21 mentions) — "tracks context across files better than the tools its author tried" (NxCode review).
- Speed — fast, project-aware Tab completions; fast own models (Grok/Composer).
- Model choice — "one editor where you can use the best models" (the exact thing the Oct 2026 change damaged).
- Agent handles genuine multi-file refactors; opens a reviewable diff.
- Setup in ~2 minutes (VS Code migration is frictionless).
- Weekly usage refresh got *some* praise: "super glad usage is weekly now — if you do not conserve usage you are only penalised for a week and not a month."
- In a 43-report Hacker News sample (Oct 2026): 22 favored Cursor, 10 Claude Code, 12 used both. Most-cited Cursor praise: fast own models and pool.

### Hate
- **Billing is the #1 complaint everywhere.** Unpredictable burn ("a few prompts eat a slice of the month"), on-demand charges appearing while included usage remains, plans changing under users with no warning email ("I've been paying $20 since the beginning and now that plan doesn't even exist but they've not even sent an email" — forum, Oct 13, 2026). Unexpected charges after disabling on-demand usage. Annual plans with no refunds for unused months. AI-first support, no human for billing disputes.
- **Weekly pools punish burst work.** Real engineering happens in sprints; a heavy Mon–Tue can exhaust the week's allowance and throttle the rest of the week. "Two prompts used 10% of the weekly limit" (Premium user, Oct 29, 2026).
- **Shared pool with Grok.** Image generation or Grok Bot work eats coding time: "the $30 plan feels bad, especially since the pool is shared between cursor, grok and bot."
- **Loss of model neutrality.** Third-party models now cost extra on top of the subscription; Grok becoming the default rather than an option. Long-time users leaving for Claude Code / Codex; some run Claude Code *inside* Cursor. "Cursor earned its place next to Codex and Claude Code not because of its own model, but because it was 'one editor where you can use the best models.'" (long-time Ultra subscriber, Oct 13, 2026)
- **Agent quality complaints:** agents going in circles, consuming tokens, identifying correct solutions then abandoning them (Grok models specifically, per a Nov 2026 Reddit thread); occasionally confident about repo facts it hasn't checked; generates lots of code fast so review discipline is on you; parallel agents can produce mutually incompatible code; slowdowns/freezes on large codebases; usable context falls short of the advertised 200K window.
- **UI complexity creep:** "looks cool, but at times can feel a bit too complex."
- **Support-bot incident (2025):** Anysphere's AI support bot reportedly invented a login policy, leading to subscription cancellations (diligence report incident log).

Sources: https://www.g2.com/products/cursor/reviews · https://www.g2.com/products/cursor/reviews?qs=pros-and-cons · https://whatshouldibuildnext.com/review/cursor-ai-review · https://whatshouldibuildnext.com/review/cursor-pricing-review-2026 · https://www.enterpret.com/guides/the-6-coding-agents-users-rate-as-better-value-than-cursor-in-2026 · https://medium.com/@kiwibrw0/why-developers-are-leaving-cursor-for-claude-code-and-codex-7ab5777fd92a · https://altaitools.com/cursor-vs-claude-code/ · https://aitestguide.com/cursor-ai-reviews/

---

## 5. What MPersona should pull in or rebuild (ranked)

MPersona's gaps: real tool use, memory that grows, visible growth, research-first answering, voice, posting, billing, onboarding, pricing. Cursor is a *developer* tool, but its agent patterns translate directly to a consumer companion.

### Tier 1 — Rebuild these, they're the core of the agent
1. **Plan-then-build loop with verification (→ tool use, research-first).** Cursor's highest-leverage pattern: Plan Mode (research → ask questions → editable plan → user approves) → Agent executes → **verify by running something real** (tests/build) → read the failure → fix → repeat. MPersona equivalent: for any multi-step task, research first, show a short plan, get a nod, then do it and *check the result* (e.g., actually open the link, re-read the calendar, confirm the message sent) before claiming success. Never silently claim done.
2. **Rules / memory files as the persistent layer (→ memory that grows).** Cursor's `.cursor/rules` + `AGENTS.md` design is the best production example of "memory as files the user can see and edit": always-apply vs. relevance-triggered vs. scoped-by-topic, injected at the start of context, referenced files read on demand instead of inlined. MPersona should have a user-visible profile/rules file with the same mechanics — plus the learned layer Cursor *dropped* (auto-extracted facts, user-approved). Cursor proves the file-based layer works; MPersona's edge is adding the learning back, with approval and freshness (stale-memory poisoning is a documented failure mode).
3. **Show your work: checkpoints, diffs, steering (→ visible growth, trust).** Checkpoints (auto-snapshots + one-click restore), reviewable diffs before anything is final, queue + send-now steering while the agent works, side chats for tangents. MPersona equivalent: show what it's doing step by step, keep an undoable history, let the user interrupt/redirect mid-task without losing in-flight work. This is the anti-"two steps forward, twenty back" pattern in UI form.
4. **Approval gates by risk, not by everything (→ tool use, trust).** Destructive/external-state actions stop for approval; safe, trusted, repeatable actions auto-run on an allowlist. MPersona needs the same ladder: read/search freely, act on the user's stuff with a visible record, ask before anything irreversible or money-moving.

### Tier 2 — Strong patterns worth copying
5. **Multi-model routing with a cheap default (→ model routing, cost).** Auto mode picks the model; cheap in-house model (Composer) for routine work, frontier models for hard planning/debugging; per-model tuning so the user never thinks about it. MPersona already has LiteLLM routing — the Cursor lesson is the *product* shape: a fast cheap default, the good model spent on important turns, and never making the user pick.
6. **Context management: index + explicit mentions + compaction (→ context management).** Semantic index over the user's stuff, `@`-style explicit context pinning, past-conversation search, and compaction hooks (`preCompact`) so long tasks don't silently lose the thread. MPersona's version: index the user's memories/docs, let them point at things, compact with a summary the user can see.
7. **Long-task machinery: goals, loops, task lists (→ tool use, growth).** `/goal` (long-lived objective until complete), `/loop` (recurring skill runs, agent-chosen interval), visible task lists for multi-step work. Directly maps to MPersona doing ongoing things for the user (check this weekly, keep working on that plan) instead of only answering single turns.
8. **Subagents + skills as packaged playbooks (→ tool use).** Skills are reusable instruction packs; subagents split parallel work. MPersona's skill library (planned for v0.3) should follow this shape: small, named, user-visible playbooks.

### Tier 3 — Learn from the mistakes (do the opposite)
9. **Pricing: one clear flat price, no credit meters (→ pricing).** Cursor is the cautionary tale: every billing change (June 2025 credits, Oct 2026 X bundle + weekly shared pool + third-party models billed extra) cost trust and users, even while the product got better. Trustpilot 1.5/5 vs G2 4.6/5. MPersona already decided this (one flat price, no meters) — Cursor is the evidence for why. Also: never change a plan without warning the user first.
10. **Don't remove memory (→ memory that grows).** Cursor shipped Memories, then killed it in 2.1 and told users to hand-write rules. Third parties now sell the memory Cursor dropped. MPersona's whole pitch is the opposite — but note Cursor's reason is plausibly cost/quality (stale memories poison); MPersona must solve freshness + approval, not just storage.
11. **Onboarding: first value in under 2 minutes (→ onboarding).** Cursor's VS Code migration + 2-minute setup is repeatedly praised. MPersona's first chat should be personal and useful before any paywall or setup wall.

### Not applicable / skip
- Tab autocomplete mechanics (code-specific), git worktrees, Bugbot PR review, Design Mode, extension marketplace — developer-surface features with no consumer-companion equivalent. The *patterns* (predict next action, review before applying) transfer; the features don't.
- Cloud Agents infra (VMs, k8s workers) — MPersona's background work is lighter-weight; the *idea* (agents working while the user is away, reporting back) transfers, the infra doesn't.

---

## 6. License verdict: what is open vs closed

| Piece | Verdict | Evidence |
|---|---|---|
| **Cursor editor itself** | **CLOSED source (proprietary)** | No editor source on the Anysphere GitHub org (checked live 2026-11-18 — org lists only small infra templates, see below). Described as "proprietary" in company profiles; AgentRoster (verified 2026-11-17) lists Open source: No. No public statement from Anysphere open-sourcing the editor was found. |
| **VS Code base** | **OPEN (MIT)** | Cursor is a fork of VS Code / Code-OSS (MIT license). Forking is legal; the MIT license permits building a closed product on top. This is the "open-source strip-mining" criticism leveled at Cursor — legal, but resented. |
| **Composer 2 / 2.5 model** | **CLOSED weights, built on an OPEN-WEIGHT base** | Per Cursor's technical report (via the-ai-future.com review): continued pretraining on Moonshot AI's open-weight **Kimi K2.5** + large-scale RL. The base is open-weight; Cursor's fine-tuned Composer weights are not published. The initial launch did not disclose the Kimi base, drawing criticism for opacity. |
| **Anysphere public GitHub repos** | **OPEN (Apache-2.0 / MIT / BSD-3-Clause)** — but these are small infra templates, not the product | Fetched https://github.com/anysphere live 2026-11-18. Visible public repos include: `k8s-workers` (Apache-2.0, self-hosted agent worker controller samples), `cloudflare-workers` (Apache-2.0, self-hosted daemon template), `aws-lambda-workers` (Apache-2.0, self-hosted pool workers template), `origin-cli-asdf` (Apache-2.0, mise plugin for the Origin CLI), plus several unnamed-in-the-fetch repos licensed MIT / BSD-3-Clause (Python, C++, TypeScript, Rust, JS). Also the older `anysphere/coauthor` (collaboration tool) and a fork of Hugging Face `optimum` appear in repo indexes. **None of these is the Cursor editor, the agent, Tab, or any model.** |
| **Cursor CLI / SDK** | **CLOSED (no public repo found)** | Company profiles list a CLI and SDK as part of the platform, but no CLI/SDK source appears on the public Anysphere org. Treat as closed unless a repo is found. |
| **Extensions ecosystem** | **OPEN (Open VSX registry)** | Since June 2025 Cursor sources extensions through the vendor-neutral Open VSX registry via its own proxy. Extensions themselves carry their own licenses. |
| **MCP support** | **OPEN standard** | Model Context Protocol is an open standard; Cursor's *implementation* is closed, but the protocol and the ecosystem of MCP servers are open. MPersona already uses MCP. |
| **Rules/AGENTS.md formats** | **OPEN by design (plain markdown)** | `.mdc` rules and `AGENTS.md` are user-authored markdown files; the format is documented publicly. Nothing to license — MPersona can adopt the same file conventions freely. |

**Bottom line for MPersona:** Cursor is **teardown-only**. There is no Cursor code to pull in — the editor, agent, Tab model, and Composer weights are all closed. What MPersona can take: (a) the *patterns* in §5 (rebuild from scratch, they're design ideas, not code); (b) the open pieces around it — VS Code itself (MIT), Open VSX, MCP, the Kimi K2.5 open-weight base model class (not the Composer fine-tune), and Anysphere's small Apache-2.0/MIT infra templates if the self-hosted-worker pattern is ever needed (low value for MPersona). Note the separate open-source sweep (VS Code, Continue, Cline, Zed) covers the pull-in candidates; Cursor's value to MPersona is entirely as a design teardown.

---

## 7. Flags — unverified or conflicting

1. **SpaceX acquisition closing:** sources conflict (closed Aug 14, 2026 per SEC-filing coverage vs. "not yet closed" as of Nov 3, 2026). The X-Subscription pricing page is live, so operationally it has happened; formal close unconfirmed from a primary source.
2. **OpenAI models cutoff (Nov 12, 2026):** reported by theinference.org (claiming Reuters confirmation) and agentdex; I could not independently verify via Reuters. If true it is very recent (6 days ago) and materially changes the model picker.
3. **ARR / valuation figures** ($2–3B ARR, $29.3B Series D, $60B deal): unaudited, vary across sources; one diligence report applies a ±30% skepticism band.
4. **Composer 2.5 benchmarks** (69.3% Terminal-Bench 2.0, 79.8% SWE-Bench Multilingual): vendor-reported, not independently audited.
5. **Weekly pool size:** Cursor publishes only multiples of Plus, never absolute units — actual usage per plan cannot be verified from public sources.
6. **Tool-call caps:** older guides cite 25 (standard) / 200 (Max Mode); current docs say "no limit." Treating the docs as current.
7. **Legacy Pro $20 plan:** reported as still working for existing subscribers (Medium, Nov 2026); not verified on Cursor's site in this pass.
8. **Trustpilot score varies by profile** (1.5–1.6/5 on the main profile, 3.1/5 on a regional cursor.ai profile).

---

## Sources (all public, no sign-up)

- https://cursor.com/pricing (fetched live 2026-11-18)
- https://cursor.com/docs/agent (fetched live 2026-11-18)
- https://cursor.com/docs/rules (fetched live 2026-11-18)
- https://cursor.com/en-US/tab
- https://github.com/anysphere (fetched live 2026-11-18)
- https://cursor.com/changelog/page/15
- https://en.wikipedia.org/wiki/Anysphere_(company)
- https://www.taskade.com/blog/anysphere-cursor-history
- https://www.mergersight.com/post/spacex-s-60bn-acquisition-of-anysphere-cursor
- https://www.g2.com/products/cursor/reviews
- https://whatshouldibuildnext.com/review/cursor-ai-review
- https://whatshouldibuildnext.com/review/cursor-pricing-review-2026
- https://www.enterpret.com/guides/the-6-coding-agents-users-rate-as-better-value-than-cursor-in-2026
- https://pixis-code.ml.ai/blog/cursor-pricing
- https://altaitools.com/cursor-vs-claude-code/
- https://medium.com/@kiwibrw0/why-developers-are-leaving-cursor-for-claude-code-and-codex-7ab5777fd92a
- https://medium.com/@piona_log/ai-tool-review-7-cursor-in-depth-review-features-pros-cons-and-practical-use-cases-df1b57ab93d3
- https://the-ai-future.com/reviews/cursor-review-x-subscription
- https://pandromeda.com/software/what-is-cursor-the-ai-code-editor-explained
- https://agentdex.app/blog/what-ai-does-cursor-use/
- https://www.maximem.ai/blog/claude-code-memory
- https://supermemory.ai/guides/cursor-long-term-memory/
- https://cursormemory.com/
- https://memoryrouter.ai/blog/cursor-persistent-memory
- https://past.dev/blog/cursor-memory
- https://cadence.withremote.ai/blog/cursor-agent-mode-production
- https://developertoolkit.ai/en/cursor-ide/build/agent-modes-deep-dive/
- https://sidbharath.com/blog/coding-with-cursor-beginners-guide/
- https://freeacademy.ai/lessons/agent-mode
- https://aitestguide.com/cursor-ai-reviews/
- https://www.subscriptionplaybook.com/pricing-teardowns/cursor-anysphere-now-part-of-spacex-spacexai/
- https://theinference.org/article/openai-says-its-models-go-dark-in-cursor-on-nov-12-and-spacex-s-7-56-billion-segment-shows-no-split
