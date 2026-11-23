# Open-Source Sweep for MPersona — 2026-11-18

**Scope:** top-level open-source agent and coding tools that fit MPersona — a personal AI
companion for the general public (core audience adults 25–44) that must actually learn and
grow with each user. Public sources only: public GitHub repos, docs, public reviews, news.
No sign-ups, no accounts, no credentials, nothing decoded or decrypted.

**Method:** every license below was read directly from the project's own LICENSE file on
GitHub on 2026-11-18 (links included), except where flagged. Star counts are dated
snapshots from the cited sources, not live figures — they move daily.

**Already in MPersona's stack (not re-recommended):** LangGraph (MIT), Mem0 (Apache-2.0),
LlamaIndex (MIT), Langfuse (MIT core), LiteLLM (MIT core), MCP (open standard),
Letta (Apache-2.0), Graphiti (Apache-2.0).

## Verdict key

- **PULL IN** — license allows reuse in a closed commercial product, and the code is worth
  taking directly (fork, adapt, make it MPersona's own).
- **STUDY** — take the design patterns only; do not copy the code (license, fit, or
  maintenance reasons).
- **SKIP** — not worth taking or studying for MPersona (dead, closed, or wrong fit).

---

## 1. OpenClaw — ★ PULL IN (top priority)

- **Repo:** https://github.com/openclaw/openclaw
- **License file:** https://github.com/openclaw/openclaw/blob/main/LICENSE
- **License: MIT** — verified from the repo's LICENSE file. No trap. Stewarded by the
  independent OpenClaw Foundation (non-profit); creator Peter Steinberger joined OpenAI
  in Feb 2026 and the project stayed independent.
- **Scale:** ~393k stars, ~83k forks (Oct 30, 2026). The most-starred personal-agent
  runtime in this sweep. First published Nov 24, 2025 (as Warelay).
- **What it does best (plain terms):** a personal AI agent that lives on your own machine
  and talks to you through the chat apps you already use — WhatsApp, Telegram, Discord,
  Slack, iMessage, 20+ channels. It remembers things, runs on a schedule (heartbeat/cron),
  installs skills, and uses tools. You pick the model. This is the closest thing in the
  open-source world to MPersona's shape.
- **Why pull it in:** MIT, massive adoption, foundation-governed, and it is a *personal
  companion runtime*, not a coding tool — the only one in this sweep built for exactly
  MPersona's job. Muse's own memory-file design (SOUL.md / USER.md / MEMORY.md) was
  modeled on this lineage.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Channel gateway** (src/channels/) → posting + reaching users where they are
    (WhatsApp/Telegram/Discord adapters); MPersona is phone-first and this is how a
    companion meets people in chat apps.
  - **Memory-file system** (SOUL.md / USER.md / MEMORY.md) → memory that grows; human-
    readable memory the user can see and edit — the visible-growth story.
  - **SKILL.md skill system + plugin hooks** (src/plugins/, skills/) → real tool use
    that grows over time; skills as plain files the agent can load.
  - **Heartbeat / scheduled work** → the agent doing things on its own (reminders,
    check-ins, overnight work) — feeds nightly consolidation and outcome feedback.
  - **Approval / permission model** → real tool use done safely (ask before risky acts).
- **Cautions:** security record is real — CVE-2026-25253 (patched v2026.1.29), and
  Bitdefender flagged ~17% of ClawHub community skills as malicious (Feb 2026). Pull the
  runtime, not the unvetted skill marketplace. OpenClaw Enterprise (control plane,
  multi-tenancy, Sep 2026) is pre-1.0 and aimed at internal pilots.
- **Unverified / single-source:** one source says Microsoft Autopilot is built on
  OpenClaw — treat as unconfirmed.

## 2. Hermes Agent (Nous Research) — ★ PULL IN (top priority)

- **Repo:** https://github.com/NousResearch/hermes-agent
- **License file:** https://github.com/NousResearch/hermes-agent/blob/main/LICENSE
- **License: MIT** — verified from the repo's LICENSE file ("Copyright (c) 2025 Nous
  Research"). No trap. Written in Python — same language as MPersona's stack.
- **Scale:** ~259k stars, ~57k forks (Oct 30, 2026). Public launch Feb 2026; v0.22.5
  (Oct 23, 2026); very fast release pace (44 releases Mar–Oct 2026).
- **What it does best (plain terms):** a personal agent that *learns from its own work*.
  It keeps memory across sessions, and when it solves something new it writes itself a
  reusable "skill" (a plain Markdown file) so it does it better next time. It also runs
  scheduled jobs, talks through 20+ chat apps, and has 60+ built-in tools including web
  search, browser automation, and text-to-speech. This is the closest open-source match
  to MPersona's core promise: "actually gets smarter every day."
- **Why pull it in:** MIT, huge adoption, Python, and its *learning loop* is the single
  most on-point mechanism in this whole sweep for MPersona's anti-default principle.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **The learning loop (skills-from-experience)** → memory that grows + visible growth:
    the agent writes its own skills from completed tasks and refines them with use.
    This is the "gets smarter every day" engine, in the open, MIT-licensed.
  - **MEMORY.md / USER.md two-store design** → memory that grows (facts/conventions vs.
    who the user is and how they like to be spoken to).
  - **Web research toolset** (web_search / web_extract / web_crawl through one
    configurable backend) → research-first answering.
  - **Scheduled jobs (cron, monitor mode)** → nightly consolidation + proactive work.
  - **Text-to-speech tooling** → voice (a starting point, not a full voice stack).
- **Cautions:** "self-improving" means it edits text files and a database — it does
  *not* retrain any model. Two CVEs published Sep 2026 (CVE-2026-71963,
  CVE-2026-85105). Its docs say profiles do not sandbox the agent and the dashboard is
  not for the public internet; built-in memory is reportedly capped (2,200 / 1,375
  characters — single source). Pull the loop design, keep MPersona's own memory
  backends (Mem0/Letta/Graphiti) as the store.

## 3. OpenCode — ★ PULL IN

- **Repo:** https://github.com/anomalyco/opencode
- **License file:** https://github.com/anomalyco/opencode/blob/dev/LICENSE
- **License: MIT** — verified from the repo's LICENSE file. Note: the default branch is
  `dev` — the LICENSE file 404s on `main`, which is why the link above points at `dev`.
  No trap. Made by Anomaly (formerly SST); org renamed from `sst` to `anomalyco`.
- **Scale:** ~226k stars, ~30k forks (Nov 11, 2026). v2.2.7 (Nov 10, 2026). The biggest
  open-source coding agent by stars.
- **What it does best (plain terms):** a coding agent that works with *any* model — 200+
  providers plus local models — in the terminal, as a desktop app, in the editor, on
  iPhone, and as an SDK. Two agents you flip between: build (full access) and plan
  (read-only, asks before running anything). Fine-grained permissions, MCP tools, and
  it can run several agents in parallel. Free models included with no account needed.
- **Why pull it in:** MIT, the largest and most active coding-agent community, and its
  permission system + MCP wiring + provider-agnostic routing are exactly the machinery
  MPersona needs for real tool use. TypeScript, runs on Bun.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Permission system** (build vs. plan agents, per-action approvals) → real tool use
    done safely — the model for "ask before doing anything that matters."
  - **Agent loop + MCP client wiring** → real tool use (MPersona already speaks MCP;
    OpenCode shows the loop done at scale).
  - **Provider-agnostic model routing** (200+ providers, swap mid-session) → complements
    LiteLLM; shows how to keep the user off any single vendor.
  - **SDK** → embedding the agent loop in other surfaces.
- **Cautions:** OpenCode Zen / OpenCode Go ($10/mo) are the company's paid model gateway
  — optional, the agent works the same with your own keys. Don't confuse the paid
  gateway with the MIT agent.

## 4. Cline — PULL IN (pieces)

- **Repo:** https://github.com/cline/cline
- **License file:** https://github.com/cline/cline/blob/main/LICENSE
- **License: Apache-2.0** — verified from the repo's LICENSE file (copyright Cline Bot
  Inc.). No trap on the main repo. One flag: a single source says the JetBrains plugin
  is closed source — unverified, treat as unconfirmed.
- **Scale:** ~71k stars, ~5.8M VS Code Marketplace installs (Nov 1, 2026). Extension
  v4.1.26, CLI 3.0.74, Desktop 0.0.49. Very active (904 commits in 90 days to Nov 1).
  $32M raised (seed + Series A, Jul 2025).
- **What it does best (plain terms):** the most polished open-source coding agent inside
  the editor. You describe a task, it plans, edits files, runs commands, browses with a
  real browser — and asks your approval at each step. Plan/Act split, checkpoints that
  let you undo anything, a rules system, an MCP marketplace, and an SDK for embedding.
- **Why pull it in (pieces, not the whole extension):** Apache-2.0, huge real usage, and
  its approval/checkpoint UX is the best "human stays in control" design in the field —
  directly relevant to a companion that acts on a user's behalf.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Plan/Act split** → real tool use: plan first, show the plan, act only on approval.
  - **Checkpoints (shadow git repo, undo anything)** → real tool use safety net; the
    "undo" idea generalizes to any agent action.
  - **Approval UX (auto-approve tiers per action type)** → real tool use + onboarding
    (sensible defaults, user stays in control).
  - **MCP marketplace design** → how users discover and add capabilities.
  - **SDK** → embedding the agent in other surfaces.
- **Cautions:** Feb 2026 a compromised publish token pushed a tampered `cline@2.3.0`
  (per Cline's own advisory). Vet any code pulled in; pin versions.

## 5. Codex CLI (OpenAI) — PULL IN (pieces)

- **Repo:** https://github.com/openai/codex
- **License file:** https://github.com/openai/codex/blob/main/LICENSE
- **License: Apache-2.0** — verified from the repo's LICENSE file. Trap to note: only
  the *CLI + SDK + App Server* are open; the models, the Codex cloud service, and the
  editor extension stay closed. OpenAI accepts no external pull requests.
- **Scale:** ~135k stars, ~21k forks (Nov 9, 2026). v0.167.0 (Nov 6, 2026). Rust.
  Released Apr 16, 2025; Codex GA Sep 23, 2026.
- **What it does best (plain terms):** OpenAI's own terminal coding agent — reads your
  repo, edits, runs commands, asks approval per your limits. The strongest sandbox in
  the field, and the cleanest "agent as an embeddable server" design (App Server).
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Sandbox + approval model** → real tool use safety (the best reference design for
    letting an agent run commands without letting it run wild).
  - **SDK / App Server embedding pattern** → how to run the agent as a service MPersona
    can drive programmatically, not just as a CLI.
  - **AGENTS.md convention** (project instructions file, now donated to the Agentic AI
    Foundation) → a standard way for the agent to pick up per-user/per-project
    instructions.
- **Cautions:** built around OpenAI's models; the open code is the harness, not the
  brains. Running it needs a ChatGPT plan or API key — but MPersona pulls the *design*,
  not the model dependency.

## 6. Agent Client Protocol (ACP) — PULL IN (adopt the protocol)

- **Repo:** https://github.com/agentclientprotocol/agent-client-protocol
- **License file:** https://github.com/agentclientprotocol/agent-client-protocol/blob/main/LICENSE
- **License: Apache-2.0** — verified from the repo's LICENSE file. No trap. Created by
  Zed (Aug 2025), co-developed with JetBrains; not donated to a foundation, governance
  sits with maintainers.
- **What it does best (plain terms):** one standard way for any app to drive any AI
  coding agent — like LSP was for language servers. Sessions, prompts, streamed
  progress, permission requests, all over plain JSON-RPC 2.0. 30+ agents speak it
  (Claude Code, Codex, OpenCode, Goose, Cline, Cursor, Copilot…); Zed and JetBrains
  IDEs speak it natively; registry launched Jan 2026.
- **Why pull it in:** Apache-2.0, cheap to adopt (Python SDK on PyPI), and it makes
  MPersona able to *drive* outside agents instead of rebuilding every capability —
  future-proofing real tool use.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **The protocol + Python SDK** → real tool use / extensibility: MPersona as an ACP
    client can run best-in-class agents behind one interface.
  - **Permission-request message pattern** → the approval UX shape for agent actions.

## 7. Goose (Agentic AI Foundation) — PULL IN (pieces)

- **Repo:** https://github.com/aaif-goose/goose
- **License file:** https://github.com/aaif-goose/goose/blob/main/LICENSE
- **License: Apache-2.0** — verified from the repo's LICENSE file. No trap. Built by
  Block, donated Dec 2025 / moved Apr 7, 2026 to the Agentic AI Foundation at the
  Linux Foundation (alongside MCP and AGENTS.md). Old `block/goose` URL redirects.
- **Scale:** ~55k stars, ~6.4k forks (Oct 2026). v1.59.2 (Nov 16, 2026). Rust. Desktop
  app, CLI, and API.
- **What it does best (plain terms):** a general-purpose agent for everyday work, not
  just code — desktop app, CLI, or embeddable server. Works with 15+ model providers,
  local models, and can reuse Claude/ChatGPT/Gemini subscriptions through ACP. The
  only major agent in this sweep with neutral foundation governance — nobody can take
  it closed.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **General-purpose agent loop** (not code-only) → real tool use for everyday tasks —
    the closest coding-adjacent loop to a companion's job.
  - **MCP extension system** → real tool use extensibility.
  - **Desktop app + API surfaces** → how one agent engine serves several front ends.
- **Cautions:** acts autonomously by default; its docs say it works best with Claude
  models. Pull the loop, keep MPersona's own approval defaults.

## 8. OpenHands — PULL IN (pieces)

- **Repo:** https://github.com/OpenHands/OpenHands (moved from All-Hands-AI/OpenHands)
- **License file:** https://github.com/OpenHands/OpenHands/blob/main/LICENSE
- **License: MIT (core)** — verified from the repo's LICENSE file. **Trap: enterprise
  components are proprietary** (dual-licensed `enterprise/` directory; Wikipedia lists
  "MIT License (core), proprietary license (enterprise components)"). Pull from the
  MIT core only.
- **Scale:** ~91k stars (Oct 18, 2026). v1.27.1–v1.32.0 (Oct 2026). Python + TypeScript.
  Now ships "Agent Canvas," a self-hosted control center that can run OpenHands,
  Claude Code, Codex, Gemini CLI, and any ACP agent.
- **What it does best (plain terms):** an autonomous software engineer in a sandboxed
  Docker box — plans a task, writes code, runs tests, opens pull requests. Its CodeAct
  idea is elegant: instead of 20 bespoke tools, give the agent bash, Python, and a
  browser and let it express any action as code. Uses LiteLLM under the hood (100+
  providers).
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **CodeAct "tools as code" pattern** → real tool use: fewer, more powerful tools
    instead of a sprawling tool catalog.
  - **Docker sandbox runtime design** → real tool use safety.
  - **Agent Canvas orchestration pattern** → running and supervising multiple agents
    from one dashboard (the shape MPersona's "named teammates" idea could take).
- **Cautions:** a high-severity command-injection advisory in the Git diff handler was
  published Mar 2026. Teams plan is $499/mo — that's the hosted/enterprise side, not
  the MIT core.

## 9. Continue — PULL IN (pieces; fork and own it)

- **Repo:** https://github.com/continuedev/continue
- **License file:** https://github.com/continuedev/continue/blob/main/LICENSE
- **License: Apache-2.0** — verified from the repo's LICENSE file (copyright 2023–2026
  Continue Dev, Inc.). No trap.
- **Scale:** ~36k stars, 2.4M+ Marketplace installs (Mar 2026). **Status change in
  2026: acquired by Cursor; the repo is now read-only and no longer actively
  maintained.** Final release v2.0.0 (Jun 19, 2026) removed anonymous telemetry and
  auth. Docs at docs.continue.dev remain up.
- **What it does best (plain terms):** the pioneer open-source AI coding assistant —
  chat, edit, agent, and autocomplete modes across VS Code, JetBrains, and a CLI, all
  running off one shared TypeScript core engine with your own model or API key,
  including fully local models.
- **Why pull it in (pieces):** Apache-2.0, stable and *finished* — the final release is
  a clean, telemetry-free snapshot. Good bones for an agent core, but there will be no
  future security patches, so anything pulled in becomes MPersona's to maintain.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Core engine design** (model providers, tools, config loading) → real tool use
    architecture reference.
  - **config.yaml system** → onboarding: human-readable config users can actually edit.
  - **CLI package** (@continuedev/cli) → a reference for a clean agent CLI.
- **Cautions:** read-only repo, no new features or security patches, hosted Continue
  Hub and Mission Control cloud agents are gone. Pull pieces; don't build on it as a
  live dependency.

## 10. OpenMuse — now OpenFUSE (CopilotKit) — PULL IN (pieces, with a trap to dodge)

- **Repo:** https://github.com/CopilotKit/openfuse (renamed from OpenMuse;
  the old `CopilotKit/openmuse` URL redirects — verified 2026-11-18)
- **License file:** https://github.com/CopilotKit/openfuse/blob/main/LICENSE
  (the openmuse LICENSE URL redirects here)
- **License: MIT** — verified from the repo's LICENSE file. **Trap: every mode requires
  a CopilotKit Intelligence project key — a separate hosted service explicitly NOT
  covered by the MIT license.** No key ships with the code. Also single-tenant /
  single-owner by design; alpha, self-described as a template, not a product.
- **Scale:** ~6.5k stars (Nov 18, 2026). Repo created Sep 15, 2026; announced Sep 22,
  2026. TypeScript + React Native. Still actively committed.
- **What it does best (plain terms):** a personal agent that comes with its own computer
  — a persistent Chromium browser, an optional sandboxed Linux terminal, files, and
  work that survives a restart. Durable tasks you can pause, review, and take over.
  Gmail and Google Calendar connections, PDF handling, page tracking. One React Native
  codebase ships iOS, Android, and web.
- **Why pull it in (pieces):** MIT, and the "agent with its own computer" pattern is
  exactly the shape MPersona needs for doing real work (browse, run things, keep
  files). But the Intelligence-key dependency must be replaced with MPersona's own
  stack (LangGraph + LiteLLM already do that job), and multi-tenancy must be built.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Agent-computer pattern** (persistent Chromium + sandboxed Linux container + files)
    → real tool use: the agent's own workspace.
  - **Durable task engine** (pause / review / take over) → real tool use + visible
    growth: work the user can watch and interrupt.
  - **Approval UX for risky steps** → real tool use safety.
  - **React Native shell (iOS + Android + web from one codebase)** → phone-first
    onboarding and app shape reference.
  - **Gmail / Calendar OAuth adapters** → posting-adjacent integrations (email/calendar
    are core companion jobs).
- **Cautions:** alpha; the project's own VERIFICATION.md says live-model and
  real-Google-account acceptance are "pending." Voice, health/bank/social connectors,
  device push, and autonomous checkout are listed as future work. Do not pull the
  Intelligence dependency.

## 11. Aider — STUDY (pull one technique)

- **Repo:** https://github.com/Aider-AI/aider
- **License file:** https://github.com/Aider-AI/aider/blob/main/LICENSE.txt
- **License: Apache-2.0** — verified from the repo's LICENSE.txt. No trap. Python,
  PyPI package `aider-chat`.
- **Scale:** ~50k stars, 6.8M PyPI installs. **Going quiet: last commit May 22, 2026;
  last PyPI release Feb 2026 (0.86.2); leaderboard last updated Nov 2025.** Docs now
  disagree with each other on models and Python versions; no security policy.
- **What it does best (plain terms):** the original terminal pair programmer — chat with
  it in your repo, it edits files and commits each change to git with a sensible
  message. Its signature trick is the **repo map**: it reads your whole codebase with
  tree-sitter and ranks what's relevant with PageRank, so the model gets the right
  context without you picking files by hand.
- **Why study, not pull in wholesale:** Apache-2.0 allows it, but the project is
  stalling and MPersona is not a coding tool. The repo-map technique is the gem.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Repo-map technique (tree-sitter + PageRank relevance)** → research-first
    answering / context management: how to give a model the right slice of a large
    body of knowledge. Generalizes beyond code.
  - **Git-commit-per-change discipline** → visible growth: every agent action leaves a
    clean, reviewable trail.

## 12. Kilo Code — STUDY (mostly duplicates OpenCode)

- **Repo:** https://github.com/Kilo-Org/kilocode
- **License file:** https://github.com/Kilo-Org/kilocode/blob/main/LICENSE
- **License: MIT** (current) — verified from the repo's LICENSE file. Legacy Roo-based
  extensions were Apache-2.0 (EOL Jul 31, 2026). Trap: the gateway and cloud backend
  are proprietary (source published). Acquired by Anaconda Jul 2026.
- **Scale:** ~27.7k stars. v7.8.17 (Oct 23, 2026). Rebuilt Apr 2026 on OpenCode —
  Kilo CLI is a fork of OpenCode; v7 extensions run on the OpenCode server.
- **What it does best (plain terms):** one agent across VS Code, JetBrains, terminal,
  cloud, Slack, and mobile, with specialized agents, parallel runs across git
  worktrees (Agent Manager), and a "Memory Bank" for persistent context. The
  maintained successor to Roo Code's multi-mode workflow.
- **Why study, not pull in:** MIT and active, but it *is* OpenCode underneath now — pull
  from OpenCode directly and you get the same engine without the extra layer. Two
  ideas are worth studying:
  - **Memory Bank** (persistent context across sessions) → memory that grows.
  - **Agent Manager / parallel agents across worktrees** → real tool use at scale.

## 13. VS Code (Code - OSS) — STUDY (the split matters)

- **Repo:** https://github.com/microsoft/vscode
- **License file:** https://github.com/microsoft/vscode/blob/main/LICENSE.txt
- **License: MIT (the source repo)** — verified from the repo's LICENSE.txt. **But the
  split is the whole story:**
  - **Code - OSS** (the `microsoft/vscode` source): MIT. You can build it, fork it,
    ship it (that's what VSCodium does).
  - **Branded Visual Studio Code** (the download from Microsoft): proprietary
    Microsoft product license, with telemetry and Microsoft customizations. Not open
    source.
  - **Extension Marketplace:** terms restrict it to Visual Studio family products —
    forks and other products may not use it. Community builds use Open VSX instead.
  - **Remote Development extensions and other Microsoft extensions:** proprietary
    license; not licensed for use outside the VS Code family.
  - **GitHub Copilot:** separate, closed, billed separately.
- **Scale:** ~196k stars. Latest release 1.146.0 (Nov 2026).
- **What it does best (plain terms):** the editor everything else is built on — Cursor,
  Windsurf, and half the tools in this sweep are VS Code underneath. The extension
  API and marketplace model are the industry standard for "users add capabilities."
- **Why study, not pull in:** MPersona is a companion, not an editor — there is no
  editor to pull in. The value is the *design*: the extension-host model and the
  marketplace are the pattern for how users add skills to an agent.
- **Pieces worth pulling in (mapped to MPersona gaps):**
  - **Extension API / marketplace design (as a pattern)** → onboarding + real tool use:
    how capabilities get discovered, installed, and permissioned.
  - **Monaco editor** (microsoft/monaco-editor, MIT — the editor component, separate
    repo) → only if MPersona ever needs an in-app code/text editor. Not a priority.
  - **Open VSX registry model** → an open alternative to a vendor-locked marketplace.

## 14. Zed — STUDY ONLY (GPL trap)

- **Repo:** https://github.com/zed-industries/zed
- **License file:** https://github.com/zed-industries/zed/blob/main/LICENSE-GPL
- **License: GPL-3.0-or-later** — verified from the repo's LICENSE-GPL file, with
  Apache-2.0 components where marked. **This is a license trap for a closed product:
  GPL-3.0 is copyleft — pulling Zed's editor code into MPersona would require
  publishing MPersona's source. Do not pull the editor in.** Exception: the GPUI UI
  framework is Apache-2.0 and *could* be pulled in on its own.
- **Scale:** ~92k stars. v1.0 Apr 29, 2026; latest stable 1.24.4 (Oct 20, 2026). Rust.
  Pro $10/mo; Business $30/seat.
- **What it does best (plain terms):** a blazing-fast editor written from scratch in
  Rust, with real-time collaboration, an Agent Panel that runs its own agent or
  outside agents (Claude, Codex, OpenCode, Copilot…) over the Agent Client Protocol,
  and edit predictions from Zeta, its open-source model.
- **Why study only:** the GPL-3.0 license rules out code reuse in a closed product.
  Study the Agent Panel UX and the ACP design (ACP itself is Apache-2.0 — see #6).
- **Pieces worth pulling in:** **GPUI only** (Apache-2.0, Zed's GPU-first Rust UI
  framework) — and only if MPersona ever needs a native Rust UI. Not a priority.

## 15. Gemini CLI (Google) — STUDY

- **Repo:** https://github.com/google-gemini/gemini-cli
- **License file:** https://github.com/google-gemini/gemini-cli/blob/main/LICENSE
- **License: Apache-2.0** — verified from the repo's LICENSE file (stock Apache 2.0,
  no usage-volume or network-use clauses). No trap on the code. But: the *models* are
  closed, and Google moved free individual / Pro / Ultra users to Antigravity CLI on
  Jun 18, 2026 — Gemini CLI now serves Code Assist Standard/Enterprise licenses and
  paid API keys, and its own README says it is "not optimized for the latest Gemini
  models."
- **Scale:** ~108k stars. v0.65.0 (Oct 20, 2026). TypeScript. Weekly releases.
- **What it does best (plain terms):** Google's terminal agent — reads and edits code,
  runs commands, searches the web, connects to MCP servers, takes project instructions
  from GEMINI.md. Strong recent work on security hardening (fail-closed workspace
  trust, sandbox isolation, prompt-injection fixes).
- **Why study, not pull in:** Apache-2.0 allows it, but Google is steering consumers
  away from it and it only calls Gemini models. Its sandbox + MCP + GEMINI.md patterns
  are worth studying; OpenCode/Codex cover the same ground with more momentum.
- **Pieces worth studying:** sandbox isolation, fail-closed workspace trust,
  prompt-injection defenses, GEMINI.md instruction-file pattern.

## 16. Roo Code — SKIP (dead)

- **Repo:** https://github.com/RooCodeInc/Roo-Code (archived)
- **License file:** https://github.com/RooCodeInc/Roo-Code/blob/main/LICENSE
- **License: Apache-2.0** — verified from the repo's LICENSE file. No trap, but the
  project is dead.
- **Scale:** ~24.3k stars. **Shut down May 15, 2026; repo archived; final release
  v3.54.0.** Team pivoted to a cloud product called Roomote. Community fork ZooCode
  (~2k stars) continues it.
- **What it did best (plain terms):** Cline's most popular fork — custom modes
  (Architect / Code / Ask / Debug) and an Orchestrator mode that split big tasks and
  routed them to the right mode.
- **Why skip:** archived, no fixes, no new model integrations, cloud services offline.
  The one idea worth keeping — specialized modes/personas for different kinds of work
  — lives on in Kilo Code and in the mode/agent pattern generally. Study the *idea*,
  don't touch the code.

## 17. Claude Code — SKIP (closed source) — verdict confirmed

- **Repo:** https://github.com/anthropics/claude-code (public, but docs/issues only)
- **License file:** https://github.com/anthropics/claude-code/blob/main/LICENSE.md
- **License: CLOSED — NOT open source.** Verified directly from the repo's LICENSE.md,
  which contains exactly one sentence: *"© Anthropic PBC. All rights reserved. Use is
  subject to Anthropic's Commercial Terms of Service."* There is no MIT, Apache, or
  GPL license. Public visibility of the repo is not open source — you can read the
  README and file issues; you cannot fork, modify, or redistribute the code. The
  Claude Agent SDK follows the same proprietary terms. (Anthropic's *SDK* packages
  for Python/TypeScript are MIT — that's the API client, not the agent.)
- **Do not use the March 2026 source-map leak.** A 59.8 MB source map accidentally
  shipped in @anthropic-ai/claude-code v2.1.88 (Mar 31, 2026) exposed ~512,000 lines
  of TypeScript. That code is still Anthropic's property — using it would be exactly
  the kind of thing that gets a product killed. It is not a source.
- **What it does best (plain terms):** Anthropic's terminal-first coding agent —
  subagents, hooks, skills, a persistent CLAUDE.md, and the richest extension system
  of any agent. Closed, Claude-models-only, from $20/mo (Pro).
- **Verdict: SKIP as a pull-in; STUDY via public docs only.** Its *patterns* —
  CLAUDE.md persistent instructions, skills, hooks, subagents, permission modes —
  are the gold standard to learn from and are already being mirrored by the MIT tools
  above (OpenClaw, Hermes, OpenCode). This belongs on the teardown track (public
  docs, pricing, reviews), not the pull-in track.

---

## Also found (not individually license-verified — flag for a follow-up pass)

- **Qwen Code** (Alibaba) — Apache-2.0 per comparison tables; terminal agent, Qwen
  models. Lower priority.
- **Open Interpreter** — Apache-2.0 per comparison tables; natural-language computer
  control. Conceptually close to a companion; worth a look in a second pass.
- **ZeroClaw** — dual MIT/Apache-2.0, ~33k stars; single Rust binary personal agent.
- **NanoClaw / PicoClaw** — ~31k / ~30k stars; lightweight OpenClaw-style runtimes.
- **nanobot** (HKU) — lightweight Python self-hosted personal agent with WebUI, memory,
  scheduled tasks, Telegram-to-email channels. Small but directly on-point for a
  companion; worth verifying in a second pass.
- **Pi, Crush, Factory Droid, Amp** — newer terminal agents mentioned in 2026 roundups;
  not verified here.

---

## Ranked pull-in list for MPersona (v0.3)

Ranked by fit to MPersona's core promise (a companion that learns and grows) × license
safety × adoption. All of these are MIT or Apache-2.0, verified from their own repos.

| Rank | Source | License | What to pull in | Fills MPersona gap |
|---|---|---|---|---|
| 1 | **OpenClaw** | MIT | Channel gateway, memory files (SOUL/USER/MEMORY.md), SKILL.md skills, heartbeat/scheduled work, approval model | Real tool use, memory that grows, posting (channels), onboarding |
| 2 | **Hermes Agent** | MIT | Self-improving learning loop (skills-from-experience), MEMORY.md/USER.md stores, web research tools, scheduled jobs | Memory that grows, visible growth, research-first answering |
| 3 | **OpenCode** | MIT | Permission system (build/plan), agent loop, MCP wiring, provider-agnostic routing, SDK | Real tool use |
| 4 | **Agent Client Protocol** | Apache-2.0 | Protocol + Python SDK; permission-request pattern | Real tool use / extensibility |
| 5 | **Cline** | Apache-2.0 | Plan/Act split, checkpoints/undo, approval UX tiers, MCP marketplace design | Real tool use, onboarding |
| 6 | **Codex CLI** | Apache-2.0 | Sandbox + approval model, SDK/App Server embedding, AGENTS.md | Real tool use (safety) |
| 7 | **Goose** | Apache-2.0 | General-purpose (non-code) agent loop, MCP extensions, multi-surface engine | Real tool use |
| 8 | **OpenHands** (MIT core only) | MIT core | CodeAct tools-as-code, Docker sandbox, Agent Canvas orchestration | Real tool use |
| 9 | **Continue** | Apache-2.0 | Finished core engine, config.yaml system (fork and own — no more patches) | Real tool use, onboarding |
| 10 | **OpenMuse/OpenFUSE** | MIT | Agent-computer pattern, durable tasks + approvals, React Native shell, Gmail/Calendar adapters — *replace the CopilotKit Intelligence key dependency* | Real tool use, onboarding |
| 11 | **Aider** | Apache-2.0 | Repo-map technique (tree-sitter + PageRank) | Research-first answering / context |
| 12 | **Kilo Code** | MIT | Memory Bank, multi-agent orchestration (duplicates OpenCode — take ideas, not code) | Memory that grows |
| 13 | **Zed — GPUI only** | Apache-2.0 | GPU-first Rust UI framework, only if a native UI is ever needed | — (not a priority) |

**Gaps this sweep does NOT fill** (no strong open-source pull-in found): **voice** (only
fragments — Hermes has TTS tooling; Retell/Vapi/Twilio already in MPersona's stack
cover this), **billing** (Stripe already wired; no open billing engine surfaced that
beats it), and **pricing** (a business decision, not a code pull-in — though the
field's pattern is clear: one flat price, no credit meters; see the companion
teardown's lesson 3).

## License traps — the short list

- **Claude Code: closed.** All rights reserved. Do not use, including the leaked source.
- **Zed: GPL-3.0 copyleft.** Study only. (GPUI alone is Apache-2.0.)
- **VS Code: split.** Source MIT; branded binary proprietary; Marketplace restricted
  to the VS Code family; Remote/Microsoft extensions proprietary.
- **OpenMuse/OpenFUSE: CopilotKit Intelligence key required**, not covered by MIT.
- **OpenHands: enterprise components proprietary** (MIT core only).
- **Kilo Code: gateway/cloud backend proprietary.**
- **Cline: JetBrains plugin reportedly closed source** (single source, unconfirmed).
- **Codex / Gemini CLI: models, cloud, and (Codex) IDE extension closed** — the open
  part is the client/harness only.
- **No AGPL/SSPL/Elastic traps found in this sweep's main list.** (Postiz, LLM Gateway,
  Typebot remain study-only from the earlier stack work.)

## Conflicts and things I could not verify

- Star counts vary by check date (e.g., OpenCode 210k–226k across Sep–Nov 2026;
  Continue 32k–36k). All figures above are dated snapshots from the cited sources.
- "Microsoft Autopilot is built on OpenClaw" — one source only (kanerika.com);
  unconfirmed.
- "Cline's JetBrains plugin is closed source" — one source only (agentscamp.com);
  unconfirmed.
- Hermes Agent's built-in memory caps (2,200 / 1,375 chars) — one source (squad.so).
- OpenCode's LICENSE file 404s on `main` (default branch is `dev`) — verified on
  `dev` instead. Worth re-checking at pull-in time.
- OpenMuse was renamed to OpenFUSE (verified via GitHub redirect on 2026-11-18);
  older articles still call it OpenMuse.
- The "also found" section was not individually license-verified — each needs its own
  repo check before any pull-in.

## Sources

Repo LICENSE files (all read directly 2026-11-18 — see links in each section above).
Secondary sources used for status, scale, and features: promptquorum.com, squad.so,
developersdigest.tech, kanerika.com, ayautomate.com, software-lifecycle.com,
theagentsindex.com, ithub.directory, freeinsteadof.com, tryfridaywork.com,
ssojet.com, x-cmd.com, innfactory.ai, mrtechking.com, swanbase.co, ofox.ai,
clockedcode.com, toolsrevis.com, exploreai.directory, fast.io, better-design.com,
ai.dosa.dev, techunbloated.com, hysenlabs.com, frontiernow.dev, andrew.ooo,
scriptbyai.com, toolian.metacog.co.kr, agentgid.com, alphasignal.ai,
standardcompute.com, deployhq.com, developertoolkit.ai, agentdex.app,
bestfreewebresources.com, forkalt.com, agentscamp.com, cloudparts.dev,
morphllm.com, taku.ai, okaneland.com, tailkits.com, enjoy.dev, openapps.pro,
getorchestra.io, kipt.me, pasqualepillitteri.it, sitepoint.com, aifoss.dev,
agentvera.dev, everydev.ai, rerun.build, aitoolanalysis.com, aiagentslist.io,
blog.tomrochette.com, safeguard.sh, rpabotsworld.com, tavily.com,
truefoundry.com, infragap.com, pipper.dev, contenox.com,
agentic-ai.readthedocs.io, shafnir.com, dev.to, theaidirectory.com.au,
beri.net, reviewramble.com, en.wikipedia.org (OpenHands), tech-insider.org,
makeuseof.com, archwiki, diggithub.com, cloudsoftzone.com, ghuntley.com.
