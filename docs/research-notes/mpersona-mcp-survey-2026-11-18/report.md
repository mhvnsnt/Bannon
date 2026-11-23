# MPersona MCP Survey — What OTHER MCP servers would work and help

**Date:** 2026-11-18 · **Survey type:** read-only (no scaffold edits, no pushes, no spending, no sign-ups)
**Scope:** servers beyond the audit's 10 (github, filesystem, godot, blender, playwright, forge3d, fetch, git, huggingface, time) and its rejected list (memory, sequential-thinking, sqlite/postgres, old server-github, Brave Search, Notion/Slack/Linear/Discord). The audit's confirmed gaps (itch.io, Ko-fi, TeraBox, Oracle/Render, DataAnnotation, YouTube, UE 5.9, Stripe MCP) were not re-verified, with ONE correction below.

## ⚠️ Correction: Fiverr DOES have an official MCP

The connections audit said Fiverr has no MCP. **That was wrong.** Mars found Fiverr's own page on 2026-11-18: "Official Fiverr MCP — You can now use Fiverr from your AI agent" (Connect to ChatGPT / Connect to Claude buttons). Per the correction recorded the same day: hosted at `https://mcp.fiverr.com/mcp`, 7 tools, free, no account needed to search; buyer-side and read-only (search/compare/scope with Mira; no hiring, paying, or seller gig management). Upwork also has one. Wiring needs HTTP transport (MPersona's client is stdio-only). **The parent agent is verifying the Fiverr MCP directly; this survey does not duplicate that work.** Fiverr appears in the HTTP-only future list below, not as a gap.

## How verification was done

Every candidate was checked 2026-11-18 against the npm registry API and/or the PyPI JSON API (exact package name, latest version, publish/modified date, license) plus web search for maintenance status, transport, and auth. Versions and dates below are what the registries returned on 2026-11-18. Anything marked "verify at wiring" means the registry check passed but the exact repo/config needs a live look before wiring.

## Tier 1 — Wire now (stdio, free or free-tier, direct fit)

Ranked by usefulness to Mars's actual projects.

### 1. Context7 — up-to-date library docs for the coding agent
- **Package:** `@upstash/context7-mcp` · **v4.7.3** · modified **2026-11-17** · **MIT**
- **Transport:** stdio · **Auth:** none for basic use (free API key optional for higher limits)
- **What it does (plain terms):** gives the agent the CURRENT docs for whatever library it's coding against, instead of what the model remembers from training. Godot, Three.js, Blender Python, UE5, FastAPI — the agent asks Context7 and gets today's docs.
- **Helps:** every coding repo (166 of them); directly raises agent quality on Godot/Three.js/UE5 work. The single highest-leverage server in this survey — it makes all the other coding work better.
- **Per-user caveat:** none — read-only docs, safe to share across users.

### 2. ComfyUI (official) — the image/3D pipeline, agent-driven
- **Package:** `comfy-mcp` (PyPI) · **v0.11.0** · uploaded **2026-11-16** · author **Comfy Org** (first-party) · open source
- **Transport:** stdio · **Auth:** none locally · **Needs:** local ComfyUI + comfy-cli 1.14+
- **What it does:** lets the agent run ComfyUI workflows — generate images, run 3D models, chain nodes — from chat. 40 tools.
- **Helps:** the whole image pipeline. barebody-sheets currently queues on AI Horde; SDXL is planned on the GPU burst; Pixal3D (the #1 Forge3D wire-in, best open 3D fidelity) is the most-downloaded open 3D model in ComfyUI. This is how MPersona drives that pipeline instead of Mars clicking nodes by hand.
- **Per-user caveat:** runs against one local ComfyUI instance — outputs must be stored per-user (same pattern as the Forge3D client).
- **Note:** the community alternative `comfyui-mcp` (npm, artokun, v0.52.206, MIT, 181 tools) is very active but exposes 4× the tools; the official 40-tool server is the cleaner pick. The old PyPI `comfyui-mcp` 0.0.5 (Feb 2026) is superseded — do not use.

### 3. Vapi — voice calls the agent can run
- **Package:** `@vapi-ai/mcp-server` · **v0.2.0** · modified **2026-11-17** · no license field on npm
- **Transport:** stdio + hosted (`mcp.vapi.ai/mcp`) · **Auth:** VAPI_TOKEN (Mars has a Vapi key + org; free, 5 credits)
- **What it does:** manage voice assistants, phone numbers, and calls — create an assistant, start a call, check call history — from the agent.
- **Helps:** MPersona's voice side; the voice module already built for Twilio. 13–21 tools.
- **Per-user caveat:** calls cost credits and use Mars's org — per-user separation + approval gate for starting calls. Voice minutes are a paid resource; nothing spent until he says go.

### 4. Replicate — cheap image/video/voice runs without owning a GPU
- **Package:** `replicate-mcp` · **v0.9.0** · modified **2025-12-18** · **Apache-2.0** (official)
- **Transport:** stdio + hosted (`mcp.replicate.com`) · **Auth:** Replicate API token (Mars has no Replicate account yet — free signup, pay-per-run)
- **What it does:** run any model on Replicate's cloud — SDXL/Flux images (single-digit cents), video (per-second), Chatterbox-style voice — and get the file back. Tools: models.search/list/get, predictions.create/get.
- **Helps:** Forge3D image stage, Mochiichao voice/images, playable-ad art — without waiting for the Oracle GPU gate. This is the cheapest way to get GPU-class output today.
- **Caveats:** outputs auto-delete after 1 hour (download immediately into a repo, per the standing rule). The npm package was last published Dec 2025; the hosted server is the current path — verify at wiring. Pay-per-run: nothing spent until Mars says go.

### 5. Twilio (official Alpha) — SMS + voice from the agent
- **Package:** `@twilio-alpha/mcp` · **v0.7.0** · modified **2026-07-22** · **MIT** (official)
- **Transport:** stdio · **Auth:** Twilio Account SID + API Key/Secret (Mars has a trial: $15.50 credit, expires early Dec 2026, can only text the verified number +1 229-417-7840)
- **What it does:** the full Twilio API as agent tools — send SMS, make calls, manage numbers.
- **Helps:** MPersona's voice module (already built, off by default) and any SMS feature. Twilio's own guidance: do not run community Twilio MCP servers alongside the official one.
- **Caveats:** slow-moving (last release July 2026). Trial limits apply — texts only to the one verified number. Per-user + approval gate for sends.
- **Note:** a separate hosted docs-only server exists at `mcp.twilio.com/docs` (HTTP, read-only, no auth) — reference only, not for sending.

### 6. Semgrep — find security bugs in code (Code Doctor's scanner)
- **Package:** none — the MCP server is now built into the `semgrep` binary as **`semgrep mcp`** (since v1.141.0, Oct 2025). The standalone PyPI package `semgrep-mcp` 0.9.0 (Sept 2025) is deprecated; the standalone repo is archived.
- **Transport:** stdio · **Auth:** none for Community Edition · **License:** LGPL 2.1 · **Install:** `pip install semgrep`
- **What it does:** scans code for security vulnerabilities and bad patterns. Tools: security_check, semgrep_scan, semgrep_scan_with_custom_rule, get_abstract_syntax_tree, semgrep_findings.
- **Helps:** AI Code Doctor directly — scanning a client's code for real vulnerabilities is a sellable feature, not just style feedback.
- **Caveats:** free Community Edition analyzes one file/function at a time; cross-file analysis and dependency scanning need login/paid. Still useful at the free tier.

### 7. OSV — check dependencies against Google's vulnerability database
- **Package:** `osv-mcp` (npm) · **v1.0.2** · modified **2026-10-18** · **MIT**
- **Transport:** stdio · **Auth:** none (OSV.dev is free, no key)
- **What it does:** "is this package version known-vulnerable?" — checks npm/PyPI/etc. dependencies against Google's Open Source Vulnerability database.
- **Helps:** Code Doctor (dependency audit for clients) and Mars's own 166 repos (find known-vulnerable deps before they bite). Small, focused, keyless.
- **Per-user caveat:** none — public data, read-only.

### 8. Langfuse (community) — MPersona reads its OWN traces
- **Package:** `langfuse-mcp` (PyPI) · **v0.14.0** · uploaded **2026-10-25** · **MIT** · ~12.5k downloads/mo
- **Transport:** stdio via `uvx langfuse-mcp` · **Auth:** Langfuse keys (Mars has them, Hobby plan)
- **What it does:** query Langfuse traces, sessions, exceptions, and metrics from the agent. 48 tools.
- **Helps:** MPersona itself — this directly addresses the still-unverified trace delivery (0 traces after the passing smoke test). The agent could check its own traces instead of Mars eyeballing a dashboard.
- **Caveats:** community package (avivsinai et al.); several forks exist under similar names — verify the exact repo at wiring. The official native Langfuse MCP is hosted Streamable HTTP (`/api/public/mcp`), prompt-management focused (2–4 tools), and one source says its repo has had no push in 12+ months — the community stdio server is the live path.

## Tier 2 — Strong, with a setup step (account, DB, or install)

### 9. Sentry — error tracking for his web games and apps
- **Package:** `@sentry/mcp-server` · **v0.50.0** · modified **2026-11-18** · **FSL-1.1-ALv2**
- **Transport:** stdio · **Auth:** Sentry token (free tier account needed)
- **What it does:** the agent can see crashes and errors from his live apps — "what broke in ConcreteDragon today?" — with stack traces.
- **Helps:** ConcreteDragon (live), physics-playground-pwa, MPersona itself. Turns "something's broken" into a specific file and line.
- **Caveat:** FSL license is source-available, not OSI open source — fine for a server tool (not pulled into MPersona's code), flagged for the record.

### 10. Exa (or Tavily) — better web search than built-in DuckDuckGo
- **Package:** `exa-mcp-server` · **v3.4.3** · modified **2026-11-03** · **MIT** · alt: `tavily-mcp` **v0.2.22** · modified 2026-08-05 · MIT
- **Transport:** stdio · **Auth:** API key (both have free tiers)
- **What it does:** real web search with clean results, built for AI agents — better than the DuckDuckGo fallback MPersona uses now.
- **Helps:** research-first answering (a core MPersona promise). Pick ONE — Exa is the fresher package.
- **Per-user caveat:** shared key is fine for search; per-user keys only if usage needs billing separation.

### 11. Neo4j (official) — query the knowledge graph directly
- **Package:** `neo4j-mcp-server` (PyPI) · **v2.1.1** · uploaded **2026-11-11** · official (neo4j/mcp, repo last push 2026-11-16, ~309 stars)
- **Transport:** stdio + HTTP · **Auth:** Neo4j connection (URI/user/password) · **Needs:** a Neo4j instance + APOC plugin; NEO4J_READ_ONLY option available
- **What it does:** lets the agent run Cypher queries against a Neo4j graph database — read the knowledge graph, write to it, explore connections.
- **Helps:** MPersona's Graphiti memory store already has Neo4j connection fields (`GRAPHITI_NEO4J_URI/USER/PASSWORD` in .env.example) — the graph backend is designed in, just not running. Also fits Mars's through-line: ontology-mixer and the atlas are identity systems that live naturally in a graph.
- **Caveats:** needs a Neo4j instance first (self-host free on the Oracle VM, or Aura free tier). License inconsistency to flag: repo says Apache-2.0, PyPI metadata says GPL-3.0-only — check before wiring. The Labs bundle (`mcp-neo4j-memory`, 989 stars, MIT) is experimental — use the official server, not Labs.

### 12. Retell — voice agents (official, but an unusual shape)
- **Package:** `@retell-ai/mcp-server` · **v6.2.22** · modified **2026-11-18** · **Apache-2.0** (official)
- **Transport:** stdio · **Auth:** Retell API key (Mars has a key + workspace, $10 trial)
- **What it does:** manage Retell voice agents, calls, phone numbers. BUT the official server is "Code Mode": the agent writes TypeScript against the Retell SDK, executed in a Deno sandbox — **needs Deno installed**.
- **Helps:** MPersona voice agents on Retell (the other voice platform he already has, alongside Vapi).
- **Alternatives:** hosted server at `mcp.retellai.com` (HTTP, 3 tools — needs HTTP transport); third-party stdio `@mindstone/mcp-server-retell-ai` (32 tools, FSL-1.1-MIT). Vapi (Tier 1) is the simpler voice MCP; Retell is the second voice platform if he wants both.

### 13. MongoDB — the database MPersona will eventually need
- **Package:** `mongodb-mcp-server` · **v3.3.0** · modified **2026-11-09** · **Apache-2.0** (official)
- **Transport:** stdio · **Auth:** MongoDB connection string · **Needs:** a MongoDB instance (Atlas free tier or self-host)
- **What it does:** the agent can read/write a MongoDB database directly.
- **Helps:** the day MPersona's data moves off flat files (Render's disk is ephemeral; a real DB is the fix). Also a future ConcreteDragon backend store.
- **Caveat:** no MongoDB instance exists yet — this is a "when the DB lands" server, not a today server.

### 14. Google Maps — places for MPersona's users
- **Package:** `@modelcontextprotocol/server-google-maps` · **v0.6.2** · modified **2026-09-17** · **MIT** (reference server)
- **Transport:** stdio · **Auth:** Google Maps API key (free tier credits)
- **What it does:** place search, directions, place details.
- **Helps:** MPersona as a companion — "find a tire shop near me" is the kind of practical ask his audience has. More of a user-facing feature than a builder tool. Low-mid priority.

## Tier 3 — Niche / optional

### 15. PayPal — take payments (via the agent toolkit, not the frozen MCP package)
- **Package:** `@paypal/agent-toolkit` · **v1.11.0** · modified **2026-11-05** · **ISC** (actively maintained path)
- **Transport:** stdio · **Auth:** PayPal client ID/secret · **Sandbox-first**
- **What it does:** invoices, payments, subscriptions, refunds through PayPal.
- **Helps:** Code Doctor / playable ads / FAQ bots need a way to get paid; PayPal is also how DataAnnotation pays out. Stripe is the main cash register; PayPal is the second till.
- **Caveats:** the `@paypal/mcp` 1.8.1 package is frozen (version unchanged since Oct 2025; a 2026-10-26 review reports no commits since Oct 2025 and hosted OAuth broken since July 2026 with HTTP 500s) — do NOT wire `@paypal/mcp`; use the agent toolkit. Access tokens expire in ~8 hours. ALL money-moving tools need ASK + per-user separation.

### 16. Gumroad (community) — sell digital downloads
- **Package:** `gumroad-publish-mcp` (dalai2, MIT) — can upload files + create products, measured on a real account 2026-10-31. Preferred over `@thenavidm/gumroad-mcp-cli` 3.0.0 (Oct 2026, **AGPL-3.0** — study-only per Mars's build rule) and `gumroad-mcp` (rmarescu, MIT, stale Apr 2025, cannot create products or upload files).
- **Transport:** stdio · **Auth:** Gumroad access token (Mars has no Gumroad account yet)
- **What it does:** create products, upload files, manage sales for digital downloads.
- **Helps:** the day he sells asset packs, entrance kits, or a Code Doctor toolkit as downloads. Not today — no account, no products yet.
- **Note:** the official Gumroad MCP is hosted-only (`https://gumroad.com/claude/v1/mcp`, OAuth) — HTTP future list.

### 17. Sketchfab — search/download 3D models (props, environments, reference)
- **Package:** gregkop/sketchfab-mcp-server (GitHub, **ISC**) — repo updated 2026-10-16. Wire from git: the npm package `sketchfab-mcp` 1.0.7 is stale (March 2025).
- **Transport:** stdio · **Auth:** free Sketchfab API token · **Tools:** 3 (search, model details, download — glTF/GLB/USDZ/source)
- **What it does:** search Sketchfab's 1M+ free CC-licensed models and download them.
- **Helps:** props and environments for Godot games; reference models for Forge3D. NOT for characters — Mars generates those complete and articulated.
- **Caveat:** per-model Creative Commons licenses; downloads need an authenticated user; no bulk downloading.

### 18. Tailscale (community) — manage the tailnet from the agent
- **Package:** `@yawlabs/tailscale-mcp` v0.19.1 (Sept 2026, 97–103 tools, full v2 API) — or the smaller `@tmhs/tailscale-mcp` (local daemon only, never handles credentials, listed in the official MCP Registry; Funnel off by default)
- **Transport:** stdio · **Auth:** Tailscale OAuth client (yawlabs) or none (tmhs — uses the already-logged-in local daemon)
- **What it does:** list devices, manage routes/DNS/keys, run commands over Tailscale SSH.
- **Helps:** once MPersona lives on the Oracle VM, the VM + his devices form a tailnet; the agent managing it saves terminal work.
- **Caveat:** no official general-purpose Tailscale MCP server exists (no `@tailscale/mcp-server` on npm — 404). The official surface is 3 tools inside the Aperture AI gateway (GA Aug 2026). 97–103 tools is heavy; the tmhs local-daemon server is the safer pick.

### 19. OBS — control streams/recordings (show production)
- **Package:** `obs-mcp` (PyPI) · **v0.2.0** · uploaded **2026-07-25** · no license stated · community, via obs-websocket v5
- **Transport:** stdio · **Auth:** OBS websocket password · **Needs:** OBS Studio running
- **What it does:** start/stop recording and streaming, switch scenes, from the agent.
- **Helps:** Mochiichao show production. Low-mid value; only when he's actively producing.

### 20. S3 — move files to/from object storage
- **Package:** `s3-mcp-server` (npm) · **v1.0.1** · modified **2025-12-19** · **ISC**
- **Transport:** stdio · **Auth:** S3-compatible credentials (Oracle Object Storage is S3-compatible)
- **What it does:** upload/download/list objects in S3-compatible storage.
- **Helps:** GPU-burst staging and backups on Oracle Object Storage. Package is a year old; verify at wiring. Optional — the staging plan is small.

### 21. Deepgram — account admin only (checked, low value)
- **Package:** `deepgram-mcp` · **v1.0.7** · modified **2026-10-27** · **MIT**
- **What it does:** query Deepgram projects and balances — admin, NOT transcription. The STT capability isn't exposed here. Not recommended as-is; if voice transcription via Deepgram is wanted, that's a direct API integration, not this server.

## No new server needed — already covered

### GitHub Actions — already inside the wired GitHub MCP server
The official github-mcp-server (already wired, 46 tools) includes an **Actions toolset**: list_workflows, list_workflow_runs, get_workflow_run, get_job_logs, run_workflow, rerun_workflow, cancel_workflow_run, list_workflow_jobs, artifacts — ~15 tools (or 4 consolidated). Verified via DeepWiki (2026-08-18), HolmesGPT docs, and the auto.sh catalog. Some community pages claiming the official server "doesn't touch Actions" are outdated.
**This matters:** GitHub build failures are the dominant theme in Mars's Gmail inbox, and wizard-gang-voice-pipe runs on GitHub Actions. **Action item, not a new server:** verify the actions toolset is enabled in MPersona's deployed GitHub server config; if not, it's a config flag, not new wiring.

## HTTP-only / paid — future list (needs HTTP transport in MPersona's stdio-only client, or a paid plan)

| Server | Endpoint / status | Why it's future |
|---|---|---|
| **Fiverr (official)** | `https://mcp.fiverr.com/mcp`, 7 tools, free, buyer-side read-only | HTTP transport needed. **Parent verifying directly.** Audit's "no MCP" claim was wrong — see correction at top. |
| **Upwork (official)** | hosted | Same category as Fiverr; HTTP transport needed. |
| **ElevenLabs** | hosted only: `https://api.elevenlabs.io/v1/mcp` (OAuth, Streamable HTTP) | Local package `elevenlabs-mcp` 0.12.2 archived Aug–Sep 2026. No account. HTTP + paid plan. |
| **Runway** | hosted: `https://mcp.runwayml.com/mcp` (OAuth, Pro $35/mo required, generations spend credits) | Local repo archived 2026-09-30. HTTP + paid. |
| **fal (official)** | hosted: `https://mcp.fal.ai/mcp-relay` (OAuth) | Community stdio exists but is stale (`fal-mcp-server` 1.18.0, Dec 2025) or AGPL (`@thenavidm/fal-ai-mcp-cli` 3.0.1). Pricier than Replicate for video. No account. |
| **Gumroad (official)** | hosted: `https://gumroad.com/claude/v1/mcp` (OAuth) | HTTP transport needed. Community stdio alternative in Tier 3. |
| **Twilio docs-only** | hosted: `mcp.twilio.com/docs` (read-only, no auth) | Reference only; the stdio Alpha server (Tier 1) is the working one. |
| **Retell hosted** | `mcp.retellai.com` (HTTP, 3 tools) | HTTP alternative to the stdio Code Mode server (Tier 2). |
| **Zapier / Composio** | hosted bridges (HTTP) | Could bridge services with no MCP of their own (Ko-fi, Reddit OAuth, etc.). Composio has a free Hobby plan (100k tool calls/mo). HTTP-only for MPersona; revisit after HTTP transport lands. |

## Checked and NOT recommended

- **Reddit — live access is closing; dead end for a new user.** Reddit stopped accepting new public API access requests **Oct 31, 2026**; RSS feeds ended **Nov 13, 2026** (already dead); remaining public API access closes **March 2027**; unregistered apps cut **Jan 12, 2027**. Mars has no Reddit API app and cannot get one. The best community server (reddit-mcp-buddy, 874 stars, v1.2.0, updated Nov 2, 2026, MIT) needs keys he can't obtain, and its keyless mode was RSS-based. Archive-mode servers (jordanburke/reddit-mcp-server, `reddit-mcp-ai` 0.5.0 with Arctic Shift + DuckDuckGo fallback) still work for HISTORICAL data only. **Consequence:** the human-voices research path via live Reddit cannot be automated this way; historical archive reads are the only option.
- **1Password — no fit.** Official servers exist but deliberately NEVER return secret values (1Password's stated position: "will not use MCP to expose raw credentials"). The Environments MCP server (8 tools, stdio) runs inside the desktop app — MPersona is a server app, not a desktop. The SaaS Manager server is for SaaS governance. No evidence Mars has a 1Password account; his secrets live in GitHub Secrets + .env. Community servers that DO return vault values are unofficial and run against 1Password's stated pattern.
- **Chrome DevTools** (`chrome-devtools-mcp` 1.13.0, Nov 2026, Apache-2.0) — overlaps the Playwright server already being wired. Skip.
- **luma-mcp** 1.7.1 (Aug 2026, MIT) — NAME COLLISION: it's a multi-model vision-understanding server, NOT Luma AI (Dream Machine/Genie). No verified Luma AI MCP found.
- **Stale packages (do not wire):** `arxiv-mcp-server` 0.1.5 (Jul 2025), `kaggle-mcp` 0.1.0 (Mar 2025), `ffmpeg-mcp` 0.1.2 (Apr 2025), `elevenlabs-mcp` 0.12.2 (repo archived), `gumroad-mcp` rmarescu (Apr 2025), `comfyui-mcp` PyPI 0.0.5 (Feb 2026, superseded by official `comfy-mcp`), `semgrep-mcp` PyPI (deprecated — use `semgrep mcp`), `sketchfab-mcp` npm (Mar 2025 — use git), `reddit-mcp` PyPI 0.1.2 (Mar 2025), `mcp-neo4j-cypher` 0.6.0 (Apr 2026 — use official `neo4j-mcp-server`).
- **404 on npm (no such package):** `@langfuse/mcp-server`, `@neo4j/mcp-server`, `kaggle-mcp`, `@semgrep/mcp-server`, `@spotify/mcp-server`, `@runwayml/mcp-server`, `@tailscale/mcp-server`, `@1password/mcp-server`, `@zapier/mcp-server`, `@modelcontextprotocol/server-reddit`.
- **AGPL packages (study-only per Mars's build rule — not wired as dependencies):** `@thenavidm/gumroad-mcp-cli` 3.0.0 and `@thenavidm/fal-ai-mcp-cli` 3.0.1 (both AGPL-3.0, Oct 2026). They run as external processes rather than linked code, but the standing rule flags AGPL as study-only for a closed product; MIT alternatives exist for Gumroad (dalai2) and Replicate covers the fal use case.

## Infrastructure note — Docker MCP Gateway (not a server, a way to run them all)

`docker/mcp-gateway` is an open-source proxy that runs MCP servers as isolated Docker containers: 300+ signed servers in the catalog, stdio via `docker mcp gateway run --profile <name>`, per-server CPU/memory caps, secrets from the keychain. Relevant to hosting the growing server set on the Oracle VM with isolation instead of bare processes. Caveats: 15–25s cold start per server; Docker's docs note the Gateway as part of Docker AI Governance is invite-only (commercial), though the open-source implementation remains on GitHub. Worth considering when the server count grows past a handful — not a Tier 1 action.

## Fleet hygiene — audit the servers themselves

`mcp-vulnerabilities` (PyPI 1.7.5, Oct 2026) is an OSV-compliant advisory database + CLI that audits installed MCP servers for known CVEs (`mcp-vuln audit --all-clients`) and can auto-remediate configs. As MPersona's server fleet grows (10 audit servers + the 8 above + more), this is the cheap way to keep a vulnerable server out of the stack. It's a CLI tool, not an MCP server — run it in CI or on the host, not as a wired server.

## Per-user rules for wiring (applies to all of the above)

1. **Most MCP servers are single-tenant by design** (one API key = one account). MPersona is multi-user: per-user API keys need per-user server instances or per-user env injection — the same pattern as the GitHub/filesystem wiring.
2. **Money + messaging servers MUST be per-user + approval-gated (ASK) for writes:** PayPal, Gumroad, Twilio, Vapi, Retell, Replicate (spends per run). A turn must only ever see its own user's keys and history.
3. **Read-only/search servers are safe to share:** Context7, OSV, Exa, Sketchfab search, Langfuse (Mars's own traces — dev/overseer only).
4. **Tool-count bloat is real:** ComfyUI community 181 tools, Tailscale yawlabs 97–103, Langfuse 48, Gumroad navidm 57, fal navidm 66. Prefer the smaller official servers and enable toolsets selectively — every tool costs context on every turn.
5. **Nothing spends until Mars says go:** Replicate, Vapi, Retell, Twilio (past trial), Exa (past free tier), PayPal (live mode) all have a paid edge. Wire them ready; spend $0.

## Bottom line — the short list

If only five get wired next: **Context7** (makes the agent smarter on every repo), **ComfyUI official** (drives the image/3D pipeline), **Vapi** (voice, key already in hand), **Replicate** (GPU-class output without the GPU gate), **OSV + Semgrep** (Code Doctor's two scanners — count as one job). Then Langfuse-community (MPersona reads its own traces) and Twilio Alpha (SMS/voice, trial in hand). Everything else waits on an account, a database, or HTTP transport.
