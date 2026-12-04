# GPU / Cloud Compute Inventory — Mars

Compiled 2026-11-19 ~17:20 EST. Sources: GitHub API (183 repos, mhvnsnt),
memory (MEMORY.md + daily logs), agent workdirs under ~/workspace/, and a
live SSH check of the Oracle VM. No secret values were read or recorded —
only service names and configuration status.

Mars's words (2026-11-19 ~17:16): "we have a bunch of GPU machines and
cloud machines... if you really look in all my repos and all my
conversations and all my stuff with all my agents you'll see we have a
whole bunch of different things for GPU." He later named Kaggle, Colab,
and Oracle specifically.

**Bottom line up front:** Mars has a LOT of free GPU *notebook/API* options
(Kaggle verified working, Colab, HF, Replicate) — but those are for
renders and AI model runs, NOT for game streaming. For the universal
console (streaming PS2/GameCube/360/PS3 emulators + Steam games to his
phone), the real options are: **(1) his own PC** (GPU model unknown, PC
currently off — most promising, no new cost), **(2) a rented RunPod/Vast.ai
GPU box** (documented, not yet bought), or **(3) an Oracle A10** (quota is
0, request never submitted, trial ends Dec 17). There is NO GPU server
currently running anywhere that can host game streaming today.

---

## 1. Verified working right now (free GPU — renders/AI, NOT game streaming)

These are real, confirmed, usable today — but they are notebook/API
services. They cannot run emulators + stream games to a phone (no
desktop, no persistent server, sessions end).

### Kaggle Notebooks — VERIFIED WORKING
- **What:** Free GPU notebooks. 2x Tesla T4 (16 GB each) or 1x P100 (16 GB).
- **Where:** kaggle.com, signed in as Mars FMMG (Google sign-in).
- **Verified:** 2026-11-04 — 2x T4, torch CUDA True, ~17 h weekly quota
  left at test. Draft notebook: kaggle.com/code/marsfmmg/notebooke94930f508.
- **Limits:** ~30 GPU-hours/week (resets weekly), 12 h sessions, 29 GB
  RAM, 20 GB saved disk in /kaggle/working. Internet OFF by default
  (turn ON). Queued at busy times.
- **Used for:** Blender renders (ppp tools/free-gpu-work/ — Adri 143 job
  notebooks built), ComfyUI (TRIPPEDD ai-body-replace KAGGLE-SETUP.md),
  AI animation (ppp ai-animation comfyui-t4-runbook.md).
- **Source:** mhvnsnt/physics-playground-pwa — tools/free-gpu-work/
  GPU-SOURCES.md, README.md, KAGGLE-JOB1-HANDOFF.md.
- **Game streaming? NO.** Headless notebook, no desktop/GUI, session
  ends after 12 h, cannot host a streaming server.

### Google Colab (free tier) — BACKUP
- **What:** Free GPU notebooks. Usually a T4 (15–16 GB) when available —
  NOT guaranteed; free limits unpublished and vary.
- **Limits:** 12 h sessions max, ~90 min idle disconnect, files vanish
  when the session ends (download before timeout). Background execution
  interrupted when you stop interacting.
- **Used for:** Backup to Kaggle (colab_adri143.ipynb, colab_qhala_back.ipynb
  built in ppp tools/free-gpu-work/). Short renders only.
- **Source:** ppp tools/free-gpu-work/GPU-SOURCES.md + README.md;
  ppp docs/chimera-gpu-routes.md §1; ppp docs/colab-kaggle-gpu-plan.md.
- **Game streaming? NO.** Same notebook limits as Kaggle.

### Hugging Face Inference / ZeroGPU — CONFIGURED
- **What:** HF Inference API + ZeroGPU (shared H200-class GPU, ~5 min/day
  free, Gradio Spaces only, 60-second functions).
- **Where:** HF_TOKEN configured in MPersona .env + GitHub Secrets.
  Owner authenticated as Dmn52 (per Bannon MODEL_GEN_STATUS.md).
- **Verified:** Bannon tools/gen/hf_pipeline.py — text→image WORKS
  anonymously (FLUX.1-schnell, generated 8 concept sheets). Image→3D
  needs HF_TOKEN for ZeroGPU queue priority.
- **Used for:** 3D generation (Hunyuan3D-2 / InstantMesh / frogleo),
  image generation. Forge3D lists HF Inference as a free-API provider.
- **Game streaming? NO.** API-only, short functions, demos only.

### Replicate — TOKEN CONFIGURED, USABILITY UNVERIFIED
- **What:** Cloud GPU API (pay-per-use model runs).
- **Where:** REPLICATE_API_TOKEN configured in MPersona .env + GitHub
  Secrets (created 2026-11-18). Wired as a Tier 1 MCP server in MPersona.
- **Caveat:** No payment method added, nothing spent (per memory).
  Replicate requires payment for most models — whether the token can
  actually run jobs without a payment method is UNVERIFIED.
- **Game streaming? NO.** API-only model runs.

### Groq — CONFIGURED (LLM inference, not a GPU machine)
- **What:** Fast LLM inference on Groq's LPUs. GROQ_API_KEY configured
  in MPersona .env. Currently the working model backend (Gemini 503s).
- **Game streaming? NO.** LLM API only.

### Google Gemini — CONFIGURED (LLM API)
- **What:** GEMINI_API_KEY configured in MPersona .env. Currently 503ing.
- **Game streaming? NO.** LLM API only.

### OpenRouter — CONFIGURED (LLM routing)
- **What:** OPENROUTER_API_KEY configured in MPersona .env. Routes to
  Claude and other models.
- **Game streaming? NO.** LLM API only.

---

## 2. Oracle Cloud — the A10 is BLOCKED (quota 0, request not submitted)

### Oracle Cloud tenancy fmmgmars — A10 GPU quota 0
- **What:** Oracle Cloud trial account. Tenancy fmmgmars, US East
  (Ashburn). Trial: $300 credits, Nov 18–Dec 17, 2026.
- **GPU status:** A10 GPU quota (gpu-a10-count) is **0 in all 3 Ashburn
  ADs** — verified in the Oracle Console (Limits/quotas, Compute) on
  2026-11-18. A VM.GPU.A10.1 cannot be launched as-is.
- **Limit-increase request:** Mars instructed 2026-11-18 to ask Oracle
  to raise the limit (1 A10, Ashburn). **Still NOT submitted** as of
  2026-11-19 morning (3 attempts stalled on the My Oracle Support
  profile form — needs a PIN Mars picks, a work phone, and his state —
  plus MFA pushes not landing).
- **Can I verify the current state? NO — not from here.** Checking the
  quota or submitting the request needs the Oracle Console in a browser
  + Mars's 6-digit Authenticator code. The parent agent must do this
  with Mars live.
- **If the quota were raised:** A10 at $2.00/GPU-hr → 150 GPU-hours for
  the $300 credits. BUT: GPU availability on a trial account is
  "plausible but unverified" per the research report (GPU shapes are
  not explicitly listed as trial-eligible), and paid resources are
  DELETED at trial end (Dec 17) unless upgraded.
- **Source:** MEMORY.md (Oracle entry); memory/2026-11-18.md (GPU gate
  failed); ~/workspace/research_notes/oracle-300-credit-uses-20261118-1527/report.md.
- **Game streaming? YES, IF the quota is raised** — an A10 VM would be
  a full Linux GPU box (could run emulators + Sunshine streaming). But
  it is time-limited (trial ends Dec 17) and currently blocked.

### Oracle VM bannon-oracle-vm — CPU-ONLY (verified, no GPU)
- **What:** E5 Flex, 2 OCPU/16 GB, 200 GB boot, Ubuntu 24.04, public IP
  132.145.194.139. Running since 2026-11-19 09:33 EST.
- **Verified 2026-11-19 ~17:19 via live SSH:** `lspci` shows only a
  basic QEMU virtual VGA controller (Device 1234:1111) — no NVIDIA/AMD
  GPU. `nvidia-smi` not installed. 4 vCPUs, 15 GB RAM.
- **Runs:** Bannon Arcade (nginx), ttyd terminal, GitHub self-hosted
  runners (oracle-bannon, oracle-ppp), Steam downloads (DepotDownloader).
- **Game streaming? NO.** CPU-only cannot run PS2/GameCube/360/PS3
  emulators at speed and has no GPU for video encoding.

### Oracle Always Free tier — CPU-ONLY
- **What:** Ampere A1 2 OCPU/12 GB + 2 AMD micro VMs + 200 GB disk +
  10 TB traffic/month. Permanent, free forever.
- **Game streaming? NO.** No GPU in the Always Free tier.

---

## 3. His PC — the most promising game-streaming option (GPU UNKNOWN)

### Mars's PC — GPU model UNVERIFIED, currently OFF
- **What:** His personal PC. Plays Steam games (Fire Pro Wrestling
  World 133.5 hrs, WWE 2K20 57.3 hrs, 2K22 49.2 hrs, Skyrim SE 77.4 hrs,
  Witcher 3, Dragon's Dogma, etc. — from his 88-game Steam library).
  His Steam games are installed on this PC.
- **GPU:** Model UNKNOWN — no record in memory, repos, or conversations
  states the graphics card model. It runs modern games, so it has a
  real GPU, but the model/specs are UNVERIFIED.
- **Status:** Currently OFF — Steam's remote download page says
  "Unable to reach your PC" (2026-11-19).
- **Game streaming? YES — POTENTIALLY THE BEST OPTION.** If the GPU is
  decent, this PC can run Steam games + emulators (PCSX2, Dolphin,
  Xenia, RPCS3) and stream them to his phone via Steam Link or
  Sunshine/Moonlight. No new spending, hardware he already owns.
- **Needed to use it:** (1) Turn the PC on. (2) Confirm the GPU model.
  (3) Install streaming software (Sunshine on the PC + Moonlight on
  the phone — neither is installed anywhere yet). (4) Network access
  from the phone (home Wi-Fi, or Tailscale/Cloudflare for remote).

---

## 4. Grok Bot's box — hardware UNKNOWN

### Grok Bot's persistent cloud computer (xAI)
- **What:** Grok Bot ("BannonBot") is xAI's always-on agent app — named
  AI teammates doing multi-step work on a persistent cloud computer
  (browser, filesystem, terminal). Mars has a paid Grok Bot subscription
  (sign-in yhgc521@gmail.com).
- **Hardware:** UNKNOWN. The box has local paths (/workspace/wwe2k19,
  /workspace/gre-fp). The box-storage repo is "Grok Bot box disk
  offload: old renders, frames, playtest captures" — so the box
  produces renders and game captures, implying SOME rendering capability
  (CPU or GPU). The GPU model, if any, is UNVERIFIED.
- **Game streaming? UNKNOWN / UNLIKELY.** It's xAI's managed computer,
  not Mars's to install emulators or streaming software on. No evidence
  it can host game streaming.
- **Source:** memory/2026-11-18.md (Grok Bot identification);
  mhvnsnt/box-storage (repo description).

---

## 5. Documented options (researched, NOT active — need signup/payment/setup)

These are in the repos as researched routes. None is currently running
or paid for. Listed here so Mars can see the full menu.

| Option | GPU | Cost | Status | Game streaming? |
|---|---|---|---|---|
| **RunPod / Vast.ai** | RTX 3090/4090 (24 GB), A100 80 GB | ~$0.20–0.47/hr (3090/4090); ~$0.71–1.39/hr (A100) | Documented, NOT bought. Mars signs up + funds it himself. | **YES — best rental option.** Full Linux box, root access, desktop via remote desktop/VNC, can run emulators + Sunshine streaming. A 5-hr 4090 session ≈ $2–4. 24/7 ≈ $250/mo. |
| **Lightning AI Studios** | T4/L4/A100/H200 | Free: 15 credits/mo (~22 T4 hrs); paid from ~$0.55/hr (T4) | Documented as backup #3. Not verified as used. 4-h restarts, persistent disk. | NO (notebook, 4-h restarts, no desktop). |
| **Saturn Cloud** | T4 | ~30 hrs/mo free (conflicting reports: some say 10 hrs) | Backup #4. Quota unverified. | NO (notebook). |
| **Paperspace Gradient** | M4000 (8 GB, 2015 card) | Free, 6-h sessions, 5 GB storage | On HOLD — privacy unverified (free notebooks may be public). | NO (weak GPU, notebook). |
| **Modal** | T4–H100, per-second | $30/mo credit | BLOCKED — needs a payment method on file. Serverless functions, not a desktop. | NO (functions, scales to zero). |
| **Lambda 1-hr trial** | A10 (24 GB) | 1 hour, one-time | Unverified (card + privacy unchecked). | MAYBE for a 1-hour test only. |
| **OVHcloud trial** | GPU-capable | $200 one-time credit | Unverified. | UNKNOWN. |
| **Intel Tiber AI Cloud** | Gaudi / Data Center GPU Max | Free, batch/queued | Low value — NOT CUDA, so Blender/emulators can't use it. | NO. |
| **Windows 365 / cloud Windows PC** | Varies by tier (low tiers may have no real GPU) | ~$25–28/mo | NOT paid, needs Mars's approval. The GUI route for Unreal Editor. | POSSIBLY — it's a Windows PC in the cloud (could run Steam + emulators + stream), but the GPU on low tiers is weak/unverified. |
| **AWS SageMaker Studio Lab** | T4 | Was free | **DEAD — closed to new signups 2026-07-30.** | NO. |
| **Beam** | RTX 4090–H100 | $30/mo credit | **DEAD — withdrawn Sept 2026.** | NO. |
| **Thunder Compute** | A6000 / L40 | $20 student grant | US students only — not applicable. | NO. |
| **SheepIt Render Farm** | Community Blender farm | Free, points-based | BLOCKED by privacy rule (public by design). | NO. |
| **Commercial farm trials** | RTX-class | ~$25 one-time credits | DO NOT USE without per-file OK (privacy). | NO. |

- **Source:** ppp tools/free-gpu-work/GPU-SOURCES.md (verified 2026-11-05);
  ppp docs/chimera-gpu-routes.md §§3–6; ppp docs/colab-kaggle-gpu-plan.md.

---

## 6. Code / plans (NOT live resources — don't mistake these for machines)

These have GPU-related code or docs but are NOT running GPU resources.

- **Bannon forge_server/** — GPU service code (TRELLIS/Hunyuan + UniRig)
  for in-game character generation. **NOT deployed to any GPU host.**
  Needs: deploy to HF Space / Modal / RunPod + set OWN_GEN_URL.
  (Source: Bannon forge_server/README.md, docs/MODEL_GEN_STATUS.md.)
- **Forge3D** (public repo) — 3D generation pipeline. Phase 1, no models
  generated yet. Local providers need a GPU; free-API providers (Meshy,
  Tripo3D, HF Inference) work from CPU. The CPU venv + TripoSR weights
  documented at ~/workspace/forge3d-venv/ are **NOT present on this VM**
  (likely wiped by a VM replacement — would need re-install).
- **TRIPPEDD-Animation-Studio** — Blender render pipeline (headless
  Cycles, YAML shot specs, ffmpeg finishing). Runs on whatever machine
  executes it (Kaggle GPU via the free-gpu-work pipeline, or CPU).
  Not a GPU host itself.
- **ppp tools/qwengpu** — experimental research: a SIMT GPU compiled
  INTO a Qwen model's weights (the model simulates a tiny GPU). NOT a
  usable GPU resource — a research artifact. (Listed here to avoid
  confusion: it has "GPU" in the name but it's a model, not a machine.)
- **ComfyUI** — runs on Kaggle/Colab free GPU via runbooks (ppp
  ai-animation comfyui-t4-runbook.md, TRIPPEDD ai-body-replace
  KAGGLE-SETUP.md). No dedicated ComfyUI server exists. MPersona has
  the ComfyUI MCP client wired (needs a local ComfyUI install on the
  host to drive — none is running).
- **Tripo3D / Meshy** — paid 3D generation APIs, not GPU machines.
  Tripo account has **0 credits** (verified in MODEL_GEN_STATUS.md).
- **Render (mpersona.onrender.com)** — free tier, CPU-only, sleeps
  after 15 min idle. Not a GPU resource.
- **GitHub Actions runners** — free runners are CPU-only. Self-hosted
  runners (oracle-bannon, oracle-ppp) run on the CPU-only Oracle VM.
- **Muse VM (this VM)** — CPU-only (7.7 GB RAM, no GPU, no KVM). Can
  run TripoSR on CPU (slow, 2–10 min/image).
- **CloudDog daemon** — disk-hygiene daemon (24/7 refers to disk
  cleanup, not GPU compute). Not a GPU resource.
- **UnrealEngine repo** — a fork of Epic's Unreal Engine source code.
  The engine needs a GPU machine to run the editor, but the repo itself
  isn't a GPU resource. (Note: the repo list shows "UnrealEngine" twice
  — likely a pagination artifact; count unique repos as 182.)

---

## 7. Networking / streaming pieces (needed for game streaming, not GPU)

These aren't GPU resources, but the universal console needs them to
stream games from a GPU machine to Mars's phone. None is verified live.

- **Sunshine / Moonlight** (game streaming software) — **NO references
  in any repo.** (Code search hits for "sunshine" were the game
  "Koikatsu Sunshine", not the streaming software. "Moonlight": 0 hits.)
  Not installed anywhere. This is the software the console would need —
  a NEW install on his PC or a GPU VM.
- **Tailscale** — referenced in Bannon (network layer, BannonAPIBridge).
  No live Tailscale network verified.
- **Cloudflare Tunnel** — setup script exists (Bannon
  godmode/scripts/setup-cloudflare-tunnel.sh) but only prints manual
  steps. No live tunnel verified.
- **Steam Link** — Steam's own streaming (PC → phone). His PC is off,
  so it's down. No setup verified.

---

## 8. Gaps (what's missing)

1. **No GPU on the Oracle VM** (verified via live SSH — only a virtual VGA).
2. **Oracle A10 quota still 0; limit request never submitted.** Needs
   browser + Mars's Authenticator code to verify/submit. Trial ends
   Dec 17, 2026 — even if approved, the GPU VM is time-limited.
3. **His PC's GPU model is unknown; PC is currently off.** The most
   promising streaming host, but unverified.
4. **No dedicated GPU server running anywhere** — no RunPod/Vast.ai pod,
   no ComfyUI server, no forge_server deployment, no Lightning/Saturn
   workspace confirmed active.
5. **No game streaming software installed anywhere** (no Sunshine,
   Moonlight, or Steam Link setup verified).
6. **No live Cloudflare Tunnel or Tailscale network** to reach a
   streaming host from the phone.
7. **Replicate token exists but no payment method** — usability unverified.
8. **Forge3D CPU venv/weights wiped from this VM** (VM replacement).
9. **Grok Bot's box hardware unknown** — can't count it as a GPU resource.

---

## 9. Best options for game streaming (universal console)

Ranked for Mars's goal: play PS2/GameCube/360/PS3 emulators + Steam
games from his phone.

1. **His PC + Sunshine/Moonlight (BEST — no new cost).** Hardware he
   already owns. Needs: PC on, GPU model confirmed, Sunshine installed
   on the PC + Moonlight on the phone, network access (home Wi-Fi or
   Tailscale for remote).
2. **RunPod / Vast.ai rented GPU box (~$0.34–0.47/hr for a 4090).**
   Full control, desktop + emulators + streaming. Needs: Mars signs up
   + funds it. ~$2–4 for an evening session; ~$250/mo if left on 24/7.
3. **Oracle A10 (if quota raised).** $2/hr from trial credits. Needs:
   limit request submitted + approved, and the trial ends Dec 17 —
   time-limited. Verify GPU availability on trial in the Console first.
4. **Windows 365 cloud PC (~$25–28/mo).** Only if the tier has a real
   GPU (unverified on low tiers). Needs Mars's purchase approval.

**NOT suitable for game streaming:** Kaggle, Colab, Lightning, Saturn,
Paperspace, Modal, HF ZeroGPU, Replicate, Groq, Gemini, OpenRouter,
Render, GitHub Actions, the Oracle VM, the Muse VM, Grok Bot's box.

---

## Notes

- **"Jay" in ppp docs:** the physics-playground-pwa GPU docs
  (GPU-SOURCES.md, chimera-gpu-routes.md, KAGGLE-JOB1-HANDOFF.md)
  address the owner as "Jay" throughout, but the verified Kaggle
  sign-in is Mars FMMG (Google account) and the repo owner is mhvnsnt.
  Noted as-is; no conclusion drawn.
- **Repo count:** the GitHub API returned 183 entries; "UnrealEngine"
  appears twice (likely a pagination artifact). Unique repos ≈ 182.
- **Verification standard:** "VERIFIED" means confirmed by a live check
  (API read, SSH, or a dated doc recording a live test). Everything
  else is marked UNVERIFIED or "documented, not active."
