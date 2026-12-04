# MPersona connections audit — what should be connected, and the wiring plan

Date: 2026-11-18. Read-only audit. Nothing changed, nothing pushed, nothing spent,
no Oracle credits touched, no paid service started.

## Sources checked

- Existing repo mapping: `research_notes/oracle-300-credit-uses-20261118-1527/notes/05-repo-mapping.md`
  (166 repos, categorized 2026-11-18) — used as the base, not redone.
- GitHub connector spot-checks (read-only): money-machine-hq README, ConcreteDragon
  README, code search for `itch.io` across mhvnsnt (29 matches, mostly mentions).
- MPersona scaffold: `docs/CONNECTORS.md`, `docs/MCP.md`, `docs/STACK.md`,
  `docs/CAPABILITIES.md`, `src/mpersona/tools/mcp_servers.py`,
  `src/mpersona/connectors/registry.py`, `src/mpersona/visuals/forge3d.py`,
  `.env.example`, `config.py`, `tools/permissions.py`.
- Web verification 2026-11-18 of MCP servers: Stripe, BlenderMCP, Godot
  (Coding-Solo, yanhuifair, zigenzoog, GDAI), Playwright, Hugging Face,
  reference servers (git/fetch/memory/time/sqlite), itch.io/Ko-fi.

## 1. Already connected (free, working now)

- **GitHub MCP server** — official binary v2.2.0, 46 tools, read AND write all
  166 repos, issues, pull requests. PAT created 2026-11-18 (name MPersona, repo
  scope only, expires Nov 18, 2027), stored in `.env` + GitHub Secrets (as
  `GH_PERSONAL_ACCESS_TOKEN` — GitHub rejects names starting with `GITHUB_`),
  verified as mhvnsnt. Per-user sessions.
- **Filesystem MCP server** — 16 tools, per-user workspace `data/workspace/<user>/`.
- **Connectors (read-only, coded, not yet live for users):** GitHub, Gmail,
  Google Calendar, Google Drive. They need OAuth apps + a stable public URL to
  activate (blocked on the Render/Oracle address, not on code).
- **Stripe billing (test mode):** Checkout + webhook, built in. Not MCP.
- **Own posting engine:** Bluesky, Mastodon, LinkedIn, Facebook, Instagram.
  X is paid-only, no client.
- **Voice clients:** Retell / Vapi / Twilio — built in, off by default.
- **Chatwoot client:** built in; needs a self-hosted instance (free on the
  Always Free VM — no credits).
- **Forge3D client:** built, but dead code — nothing calls it yet.
- **Web search:** DuckDuckGo lite, built in, no key.
- Push landed: f7da7cb9 (154 files). Servers enabled:
  `MPERSONA_MCP_BUILTINS=github,filesystem`.

**The key point: every repo is already reachable through the GitHub MCP tools.**
The wiring below adds the workshop tools those repos need (game engine, Blender,
3D generation, a browser), not more repo access.

## 2. What should be connected free — by area, in plain terms

### Games — ConcreteDragon, ConcreteDragon2, Bannon, pokemon-arena-3d
- GitHub MCP (done): MPersona can read the game code, open issues for bugs,
  draft fixes as pull requests (Mars approves first), and keep the
  monetization plan in view.
- **Godot MCP (new, free):** ConcreteDragon and CD2 are Godot 4 games. With it,
  MPersona can run the game, read the errors itself, and fix them — instead of
  Mars pasting errors back and forth. It can also build scenes and edit scripts.
- **Blender MCP (new, free):** Bannon's wrestler models and the shared animation
  pipeline live in Blender. With it, MPersona can open a model, fix a rig,
  retarget an animation, and export a game-ready file.
- **Playwright MCP (new, free):** pokemon-arena-3d and physics-playground-pwa
  are web games on GitHub Pages. With it, MPersona can open the live game in a
  real browser and check it actually works, instead of guessing from the code.
- Bannon's UE5 side: Unreal Engine 5.9 ships its own built-in MCP server.
  Wiring it is a later step (needs Bannon on UE 5.9, the editor running, and an
  HTTP bridge — see §4 deferred).

### Money tracks — money-machine-hq, Code Doctor, playable ads
- GitHub MCP (done): MPersona can read the listings, the client-source lists,
  the case study, and the plan; track what is blocked (leaked Bannon tokens);
  draft client replies and update the plan.
- **Stripe read tools (new, free, test mode):** MPersona can answer "how much
  did we make" from Stripe. Simplest path is built-in connector-style read
  tools using the existing test key — not the Stripe MCP server (its local
  package is deprecated; see §4).
- Playable ads: GitHub MCP + Playwright (preview the "Street Brawl Demo" sample
  in a browser) + Godot MCP (the sample is a game).
- itch.io, Ko-fi: no usable MCP server exists for either of them
  (§5). Those steps stay manual/browser for now. CORRECTION 2026-11-18 (Mars caught it): Fiverr DOES have an official MCP (hosted, https://mcp.fiverr.com/mcp, 7 tools, free, no account needed to search) — buyer-side, read-only (search/compare/scope with Mira; no hiring, paying, or seller gig management). Upwork also has one. Gig publishing still stays manual.

### Forge3D
- GitHub MCP (done): the repo, the providers, the pipeline code.
- **Forge3D MCP server (new, free, custom — see §3):** wraps the Forge3D web
  backend MPersona already has a client for. Lets Mars ask MPersona for a 3D
  face or a full character from chat, and get the finished model file back.
  Runs on CPU for free; good-quality output needs the GPU burst (§4 paid).
- **Hugging Face MCP (new, free):** Forge3D's models (TRELLIS.2, Pixal3D,
  TripoSR, and the next ones) come from Hugging Face. With it, MPersona can
  search the Hub for models and pull in the right one. Mars already has a
  Hugging Face Read token.
- **Blender MCP (new, free):** finish Forge3D models — rig, retarget, export.

### MPersona itself
- GitHub MCP (done): MPersona can read and work on its own repo — open issues
  on itself, draft its own fixes as pull requests (Mars approves first).
- **Playwright MCP (new, free):** check the deployed site is actually up and
  the chat page works — real checking instead of assuming.
- **Forge3D MCP (new, free):** MPersona's own 3D face, generated from its
  persona, and later full bodies as the persona grows.
- **Stripe read tools (new, free, test mode):** its own subscriptions and
  revenue, once Stripe goes live (his manual step, later).
- **Chatwoot (free, self-hosted):** the support inbox, on the Always Free VM.
  No credits, no MCP needed — the client is already built.

### Animation / show repos — TRIPPEDD, Grok-Animation-Project, finish-gate, dream-girl, BlairWitch, blend-physics-playground
- GitHub MCP (done): shot specs, scripts, project files.
- **Blender MCP (new, free):** the big one here. These repos are Blender
  pipelines (headless renders, mocap retargeting, finishing chains). MPersona
  driving Blender directly is the difference between reading about a shot and
  actually rendering it.
- Voice (wizard-gang-voice-pipe) runs Chatterbox on GitHub Actions free runners
  today (slow, 15–30 min a line). No MCP involved; the GPU burst (§4 paid)
  is what makes it fast.

### Storage / archive repos (~15) and teardowns / study archives (~45)
- GitHub MCP (done) covers them: read and search. Nothing new to wire — they
  are reference material, and the GitHub tools already reach all of it.
- Free extra, no MCP needed: MPersona's LlamaIndex knowledge base can ingest
  the key docs (money plan, game design docs, Forge3D docs) into `data/docs`
  so answers are grounded in his own material.

## 3. Wiring plan — free servers, ready to implement after the push lands

How the catalog works (already in the code): each server is one entry in
`SERVER_NAMES` + one spec function in `SPECS` in
`src/mpersona/tools/mcp_servers.py`. A spec is
`(settings, user_id, connector_manager) -> (command, args, env)`.
`UserScopedMCP` opens one session per (server, user), lazily. Tools register
once into the shared registry with an `mcp_` prefix and dispatch to the turn's
user's session. A server that fails to start is reported and skipped.
No changes needed to `UserScopedMCP`, `main.py`, or `chat/api.py`.
Every new server also needs: permission defaults in `tools/permissions.py`
(reads ALLOW, writes ASK), a row in `.env.example`, a section in `docs/MCP.md`,
and tests in `tests/test_mcp_servers.py` (spec command, per-user roots/env,
permission defaults, mocked discovery).

### Tier 1 — wire first

#### 1. `godot` — Coding-Solo godot-mcp (MIT)
- What: drives Godot 4 — run the project, read errors, create scenes/nodes,
  edit scripts. 14 tools. Works with Godot closed (CLI + project files).
- Package: `npx -y @coding-solo/godot-mcp` (Node 18+). ~4,000 GitHub stars,
  recommended as the best free option in October 2026 roundups.
- Catalog: name `godot`; spec returns
  `("npx", ["-y", "@coding-solo/godot-mcp"], {"GODOT_PATH": <godot binary>})`.
  Verify at wiring time whether the project path is a per-tool-call argument
  (expected) or a server argument, and pin the npm version.
- Config/env: `MPERSONA_MCP_GODOT_PATH` (default `godot`); new `mcp_godot_path`
  field in `config.py`. Project path convention: the user's Godot project
  under their workspace, e.g. `data/workspace/<user>/godot/<project>/`.
- Per-user: one server session per user (existing pattern); the project path
  must resolve inside the turn's user's workspace so one user cannot point the
  tools at another user's project. Godot binary is shared (read-only binary,
  no user state).
- Permissions: read tools (get project info, read scene/script, list)
  ALLOW; run/edit/create tools ASK until Mars allows them (they change
  project files and launch processes).
- Host prerequisites: Godot 4.x binary installed on the host (free download
  from godotengine.org); Node.js 18+. Oracle VM: install both. Not expected
  to work on Render's Python runtime.
- Serves: ConcreteDragon, ConcreteDragon2, playable-ad samples.

#### 2. `blender` — BlenderMCP (MIT)
- What: drives Blender — model, rig, retarget, render, export GLB/FBX.
  31 tools. Two pieces: a Blender addon (opens a socket on 127.0.0.1:9876)
  and the MCP server that relays into it.
- Package: `uvx blender-mcp` (PyPI `blender-mcp`, Python 3.10+). Needs
  Blender 3.0+ running with the addon enabled and connected. Note: the
  upstream repo moved in 2026 (PyPI package is current; verify the addon
  source at wiring time — blendermcp.org or the current repo).
- Catalog: name `blender`; spec returns
  `("uvx", ["blender-mcp"], {"DISABLE_TELEMETRY": "true",
  "BLENDER_HOST": "127.0.0.1", "BLENDER_PORT": "9876"})`.
  Discovery lists tools even with Blender closed; tool calls fail plainly
  until Blender is connected (same plain-message pattern as Forge3D).
- Config/env: `MPERSONA_MCP_BLENDER_HOST` / `MPERSONA_MCP_BLENDER_PORT`
  (defaults 127.0.0.1 / 9876); new fields in `config.py`. Telemetry off
  by default in the spec env.
- Per-user caveat: one Blender per machine, one shared socket — per-user
  separation is weak here (all users share the one Blender). Fine for
  Mars-as-dev testing; for multi-user, Blender output goes to the turn's
  user's workspace dir and the limitation is documented. Do not present
  it as per-user isolated.
- Permissions: read/inspect tools ALLOW; create/edit/render/export tools
  ASK (they change files and burn CPU).
- Host prerequisites: Blender 3.0+ installed (free); `uv` installed;
  headless-VM setup step — Blender must run with the addon loaded
  (headless `blender --background --python` startup that starts the
  socket, or a persistent Blender process). Document the startup order:
  Blender first, then MPersona. Not for Render.
- Serves: TRIPPEDD, Grok-Animation-Project, finish-gate,
  blend-physics-playground, Bannon asset prep, Forge3D finishing.

#### 3. `playwright` — Microsoft official (Apache-2.0)
- What: a real browser MPersona can drive — open pages, click, fill forms,
  read content, screenshots, console/network. Verifies deployed sites and
  live games instead of guessing.
- Package: `npx -y @playwright/mcp@latest` (Node 18+). Microsoft-maintained,
  ~35,900+ GitHub stars. Chromium auto-downloads on first run (free).
- Catalog: name `playwright`; spec returns
  `("npx", ["-y", "@playwright/mcp@latest", "--user-data-dir",
  str(<per-user profile dir>)], None)`.
  Per-user profile dir: `data/browser/<user>/` (new dir; add a
  `browser_dir` setting next to `workspace_dir`). Pin the version at
  wiring time instead of `@latest` for reproducible runs.
- Config/env: `MPERSONA_MCP_PLAYWRIGHT_COMMAND`
  (default `npx -y @playwright/mcp@latest`); new `mcp_playwright_command`
  field in `config.py`.
- Per-user: the profile dir is the isolation — cookies/logins stay in the
  turn's user's own profile. Never share one profile across users.
- Permissions: navigate/snapshot/screenshot/console ALLOW; click/type/
  fill/submit ASK; `browser_evaluate` (arbitrary JavaScript) ASK. Verify
  exact tool names at wiring time (they changed across 0.0.8x releases).
  Never auto-sign-in anywhere; logins are Mars's own step.
- Host prerequisites: Node.js 18+; Chromium download on first run (disk
  space ~150 MB); headless mode on the VM. Not for Render.
- Serves: MPersona's own deployed site, ConcreteDragon / pokemon-arena-3d /
  physics-playground-pwa live pages, playable-ad previews, itch.io page
  checks (read-only).

#### 4. `forge3d` — custom server (new code, in-repo)
- What: wraps the Forge3D web backend MPersona already has a client for
  (`src/mpersona/visuals/forge3d.py`). Tools: `generate_face` (persona
  prompt → GLB), `generate_model` (free prompt → GLB, full body),
  `job_status`, `list_providers`, `download_model`.
- Package: none to install — a new small stdio server file in the repo,
  e.g. `src/mpersona/tools/forge3d_server.py`, built on the MCP Python SDK
  (already a dependency) and the existing `Forge3DClient`. Run as
  `python -m mpersona.tools.forge3d_server`.
- Catalog: name `forge3d`; spec returns
  `("python", ["-m", "mpersona.tools.forge3d_server"], None)`.
  The server reads `FORGE3D_URL` from its environment (already a setting).
- Config/env: none new — `FORGE3D_URL` already exists
  (default http://127.0.0.1:8765).
- Per-user: generation outputs go to `data/visuals/<user>/` — extend
  `Forge3DClient.generate_face` / the new `generate_model` to take a
  per-user out dir (the server gets the user id from an env var the spec
  sets, e.g. `MPERSONA_MCP_USER`, or from a tool argument). One user's
  models never land in another user's folder.
- Permissions: `list_providers` / `job_status` ALLOW; `generate_*` /
  `download_model` ASK (they burn minutes of compute per run).
- Host prerequisites: the Forge3D web backend running
  (`uvicorn web.backend.app:app --port 8765`) on the same host or reachable
  at `FORGE3D_URL`. Free on CPU (TripoSR CPU output is the flattened
  proof-of-concept quality — good output needs the GPU burst, §4 paid).
- Serves: MPersona's own face/full body, Forge3D repo, all games' characters.
- Note: the simpler alternative is wiring `Forge3DClient` as a plain agent
  tool instead of MCP. MCP is the pick here because Mars asked for MCP tools
  for everything useful; if the MCP wrapper proves awkward, the plain-tool
  version is the fallback and is less code.

### Tier 2 — wire next (free, useful, smaller)

#### 5. `fetch` — reference server (maintained)
- What: read any URL's content into the conversation (docs pages, itch.io
  pages, release notes). MPersona has search but no fetch-a-page tool.
- Package: `uvx mcp-server-fetch` (PyPI; the npm package 404s — it moved
  to PyPI, which is why the earlier pass found no fetch server). No key.
- Catalog: name `fetch`; spec returns `("uvx", ["mcp-server-fetch"], None)`.
- Config/env: none. Per-user: stateless, no user data. Permissions: ALLOW
  (read-only).
- Host prerequisites: `uv` installed.

#### 6. `git` — reference server (maintained)
- What: git operations on a local clone — status, log, diff, branches, show.
  Useful when MPersona clones a repo into the workspace to build or test it
  (Godot builds, Blender scripts) instead of only working through GitHub's API.
- Package: `uvx mcp-server-git` (PyPI `mcp-server-git`, 2026.11.4). No key.
- Catalog: name `git`; spec roots it at the turn's user's workspace dir
  (`data/workspace/<user>/`); verify the exact CLI flag (`--repository`)
  at wiring time.
- Config/env: none. Per-user: rooted at the user's workspace dir.
- Permissions: status/log/diff/show ALLOW; commit/push ASK (writes).
- Host prerequisites: `git` + `uv` installed.

#### 7. `huggingface` — Hugging Face MCP (official server, stdio via package)
- What: search the Hub — models, datasets, Spaces, papers — and call
  Gradio Space tools. Finds the next 3D/voice/image model for Forge3D
  and the game pipelines.
- Package: `npx @llmindset/hf-mcp-server` (stdio mode; third-party npm
  package of Hugging Face's open-source implementation — verify the
  package and pin the version at wiring time). The official hosted server
  is https://huggingface.co/mcp (Streamable HTTP) — that route needs HTTP
  transport in MPersona's client, which is stdio-only today, so it is a
  future step, not this one.
- Catalog: name `huggingface`; spec returns
  `("npx", ["@llmindset/hf-mcp-server"], {"HF_TOKEN": <token>})`.
- Config/env: add `hf_token` to `config.py` from `HF_TOKEN` (the key is
  already in `.env` + GitHub Secrets as a Read token; `config.py` does not
  read it today).
- Per-user: the token is the operator's (Mars's) Read token, same fallback
  pattern as GitHub. A per-user HF connector does not exist yet; note it
  as future work, do not build it in this pass.
- Permissions: search/read tools ALLOW; anything that creates repos, runs
  Jobs, or calls paid Spaces ASK — and do not call paid Spaces at all
  (Spaces have their own compute limits; free-tier Hub search is the job).
- Host prerequisites: Node.js 18+.
- Serves: Forge3D model discovery, wizard-gang-voice-pipe, barebody-sheets.

#### 8. `time` — reference server (maintained)
- What: current time + timezone conversion. Small, but MPersona has no
  time tool today and scheduling/heartbeat work needs it.
- Package: `uvx mcp-server-time` (PyPI). No key.
- Catalog: name `time`; spec returns `("uvx", ["mcp-server-time"], None)`.
- Config/env: none. Per-user: stateless. Permissions: ALLOW.
- Host prerequisites: `uv` installed.

### Wiring checklist (applies to every server above)
1. `src/mpersona/tools/mcp_servers.py`: add name to `SERVER_NAMES`, spec
   function, `SPECS` entry.
2. `src/mpersona/config.py`: add the new fields + env reads.
3. `tools/permissions.py`: add `mcp_<tool>` defaults (reads ALLOW, writes ASK).
4. `.env.example`: document the new env vars (placeholders only, no values).
5. `docs/MCP.md`: one section per server (what it does, host prerequisites,
   per-user notes, failure mode).
6. `tests/test_mcp_servers.py`: spec tests (command/env/per-user root),
   permission-default tests, mocked discovery tests. Full suite must stay
   green before any push.
7. Host setup on the Oracle VM (not Render): Node.js 18+, `uv`, Godot 4.x,
   Blender 3.0+ + addon, Chromium (auto), Forge3D backend. Each install is
   free; none of it spends Oracle credits (Always Free VM).
8. Live-verify each server the way the GitHub/filesystem pair was verified:
   real client, real tool call, per-user separation proven where it applies.

## 4. Paid-only — listed for later planning, never started or spent

From the existing Oracle mapping (list prices, Nov 2026). Nothing here has
been started. Mars decides later; the standing rule is no credits and no
paid stuff until he says so.

| Item | ~Cost | What it unlocks |
|---|---|---|
| GPU burst, 50 A10-hrs | ~$100 | Forge3D quality models, Chatterbox voice batch, SDXL image batch. Blocked today anyway: A10 quota is 0 in all Ashburn ADs (limit increase pending). |
| CPU burst VM, ~100 hrs 8 OCPU/64 GB | ~$37 | Blender renders + UE5 compile (Bannon). |
| GenAI / AI-services content | ~$40 | Money-track + show content generation. |
| Object storage staging, 1 TB/mo | ~$26 | Archive reassembly / build staging window. |
| Staging + load-test weekend | ~$9 | Prove MPersona + ConcreteDragon backend under load. |
| **Total** | **~$212** | ~$88 headroom of the $300. Do not aim to spend exactly $300. |
| GDAI MCP (Godot, paid alternative) | $19 once | Not needed — Coding-Solo is free and does the job. |
| Mixpost Pro | $299 once | Already decided: skip; own posting engine built. |
| X API | paid | No client; skip. |
| Claude via OpenRouter | per use | Mars's call to switch models; costs OpenRouter credits. |
| Hugging Face Pro | $9/mo | Not needed — free tier covers Hub search. |

## 5. Gaps — no MCP server exists, stays manual/browser

- **itch.io** — no official MCP server (verified: a siliconfriendliness check
  lists "Provides an MCP server: FAIL"). A community package exists but was
  never published to npm (install from source only, unproven). itch.io has
  an API with write support, so a custom MCP wrapper is possible later —
  not a pull-in now. Publishing ConcreteDragon stays a browser task.
- **Ko-fi** — no MCP server, no creator management API. Tips page setup and
  checking stay manual/browser.
- **Fiverr / Upwork** — CORRECTION 2026-11-18 (Mars caught it): Fiverr HAS an official MCP (hosted, https://mcp.fiverr.com/mcp, 7 tools, free) — buyer-side, read-only search/compare/scope with Mira; no hiring, paying, or seller gig management. Upwork also has an official MCP. Fiverr has no public gig-management API, so gig publishing stays manual.
- **TeraBox** — no public API, no MCP server. The 58 GB of animation projects
  (Boochie rigs, Tammy, DBZ) are unreachable to MPersona until the files are
  downloaded into the workspace or Google Drive. Worth knowing: the animation
  files MPersona would work on are not in GitHub, they are on TeraBox.
- **Oracle Cloud / Render** — no MCP servers for either. Deployment and
  Console work stay manual/browser.
- **DataAnnotation / Outlier** — no MCP. Manual.
- **YouTube** — no channel found in the repos, so no YouTube wiring is
  proposed. If Mars has or wants a channel for the shows, community YouTube
  MCP servers exist and can be evaluated then.
- **Unreal Engine (Bannon)** — UE 5.9 ships a built-in MCP server (HTTP).
  Deferred: needs Bannon on UE 5.9 (verify the engine version), the editor
  running, and an HTTP transport or stdio bridge in MPersona's client.
- **Stripe MCP** — deferred, not dead. The local `@stripe/mcp` package is
  deprecated (no more updates, including security fixes) and Stripe's
  migration means non-agent API keys stop working Nov 30, 2026. The hosted
  server (https://mcp.stripe.com) needs HTTP transport in MPersona's client.
  The simpler free path now is built-in Stripe read tools using the existing
  test key. Revisit the MCP route when the client speaks HTTP.

## 6. Do not wire (redundant, archived, or deprecated)

- `memory` (reference server) — MPersona already has Mem0 + memory files.
- `sequential-thinking` — MPersona already has plan-before-build.
- `sqlite` / `postgres` — reference servers archived (sqlite last release
  April 2025); no user database to query (the cost ledger is internal).
- `server-github` (old reference package) — archived/unmaintained; the
  official `github-mcp-server` binary is already wired.
- `fetch` from npm — 404; the PyPI package is the live one (§3.5).
- Brave Search MCP — MPersona already has DuckDuckGo web search.
- Notion / Slack / Linear / Discord MCP servers — no evidence Mars uses
  those services; nothing in the repos points at them.

## 7. Deployment note — where these servers run

- The Oracle Always Free A1 VM is where the full set lives: it can have
  Node, uv, Godot, Blender, Chromium, and the Forge3D backend installed.
  All of that is free software on a free-forever VM — no credits.
- Render free (the testing link) runs a Python runtime with an ephemeral
  disk; the Node/uv/Blender/Godot servers are not expected to work there.
  Render keeps the GitHub + filesystem pair; the workshop servers wait for
  the Oracle VM.
- The push in flight when this audit started has landed (f7da7cb9), and the
  GitHub PAT is created and verified, so wiring can start from a clean
  main. Wiring still needs Mars's go-ahead on the plan, and each wiring
  batch gets its own tests-green check and push approval, same as before.
