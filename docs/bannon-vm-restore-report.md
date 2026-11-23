# Bannon Oracle VM — Restore / Verify Report

**Checked:** Sun 2026-11-22, 22:15 UTC (17:15 EST), from this sandbox
**Owner go-ahead:** restore Oracle VM access if it costs nothing; may use some of the $300 credit if needed, not all of it.
**Money spent by this check: $0. Nothing was started, stopped, restarted, or bought.**

## 1. VM status: UP and reachable — no restore was needed

| Check | Result |
|---|---|
| `http://132.145.194.139/` | **200**, 0.16 s |
| `http://132.145.194.139/bannon/` (landing) | **200** |
| `http://132.145.194.139/bannon/BANNON_v150.html` | **200**, 2.65 s, 5,614,597 bytes |
| `http://132.145.194.139/bannon/BANNON_v150.src.html` | 404 (only the built file is served) |
| TCP port 22 (SSH) | OPEN (connect test only — no login attempted) |
| TCP port 443 (HTTPS) | OPEN |
| ICMP ping | Blocked in this sandbox (raw socket not permitted) — not a VM signal |

Earlier lanes reported curl timing out (000, 15 s). That is **not** reproducing now: the VM answers promptly. The earlier outage appears to have been transient, or the VM was restarted since.

**Server:** `nginx/1.24.0 (Ubuntu)`, `Cross-Origin-Embedder-Policy: require-corp`.

## 2. Is the served build current?

- HTTP `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT` — **today**, ~5.5 hours before this check. ETag `6b031d2a-55ac05`.
- The file is the **v150** build: `BANNON_v150` appears 17×, and the deploy comment names `BANNON_v150.html` as the live game.
- The file contains dated content through **2026-11-22** (7 mentions) and 2026-11-19/20/21 material.
- Caveat: the file's internal orientation header block still says "Current Version: v116" — that is stale boilerplate inside the file, not the served version. The URL, filename references, and Last-Modified date all say v150, current as of today.

## 3. Oracle Cloud access: NOT available from this sandbox

Checked (read-only, no credential values printed or copied):

- `oci` CLI: **not installed** (`which oci` → nothing).
- `~/.oci/` config directory: **does not exist**.
- No Oracle credential/config file found anywhere in `~/workspace` (searched for `oracle`/`oci` — only project docs mention the VM by IP; no tenancy OCID, API key, or console login recorded).
- No SSH known-host entry for `132.145.194.139`; `~/.ssh/` holds only the sandbox's default `id_ed25519` pair, which is not known to be authorized on the VM.

**Therefore Oracle access was NOT restored from here — it did not need to be, because the VM is already up.** Nothing in this sandbox can sign in to the Oracle Cloud console or run OCI commands.

### What would be needed if the VM goes down

- **Who holds the login:** the user (Oracle Cloud account; sign-in previously unresolved — see §4).
- **Where:** Oracle Cloud console (cloud.oracle.com) → Compute → Instances, in the tenancy/region hosting 132.145.194.139; or OCI CLI with an API key for that tenancy.
- **Free restart:** starting/stopping an Always Free instance costs nothing; if the instance is a paid shape, starting it would draw on the $300 credit. Do not start a paid shape without confirming its shape and the remaining balance first.
- **Balance check:** console → Billing → Cost Analysis / "Free trial credits" — only visible after console sign-in.

## 4. The $300 credit

- Recorded in memory (2026-11-22): **"Oracle Cloud $300 trial with sign-in unresolved (revival would need a fresh task, not a resume)"** — that was in the Cape Jones GPU context; no separate Bannon credit record exists.
- **Balance could not be verified from here** — no console/CLI access, no tenancy info in the workspace.
- **Nothing was spent from it by this check.** Since the VM is already running, no credit use is needed right now. If a future restart/rebuild needs paid resources, the balance must be checked in the console first, and only the minimum should be used per the owner's instruction.

## 5. A3 append / phone_play census / VM git pushes — can they be done from here?

**No, not from this sandbox:**

- No local Bannon checkout: `~/workspace/bannon-repo` does not exist.
- `gh` is **not logged in** (`gh auth status` → not logged into any GitHub hosts). A browser task to create a fine-grained token ("Muse Bannon VM", mhvnsnt/Bannon) is still waiting on the user's GitHub sign-in (per memory 2026-11-22).
- No `/data/2k` paths here — the 2K26 extracted data (`/data/2k/extracted/2k26-subsets/...`) lives **on the VM**, not in this workspace.
- No SSH credentials for the VM in this sandbox (see §3).

The GitHub connector itself is connected and write-capable via the approval-gated `push_files` path, so repo file writes can go through that route — but the VM-side work (A3 append, phone_play census, git pushes from the VM) needs a machine that can SSH to the VM.

### Exact commands for a git-authed machine that can reach the VM

```bash
# 1. Confirm the VM answers
curl -s -o /dev/null -w "%{http_code}\n" http://132.145.194.139/bannon/BANNON_v150.html

# 2. SSH in (user/key as set up on the instance — replace ubuntu@ with the real login)
ssh ubuntu@132.145.194.139

# 3. On the VM: go to the Bannon checkout (the live tree; exact path is the
#    checkout the deploy script uses — see tools/hosting/deploy.sh)
cd ~/Bannon            # adjust to the real checkout path on the VM
git status && git log --oneline -3

# 4. A3 append: apply the A3 changes, then redeploy per the repo's deploy script
#    (landing page notes deploy.sh publishes /bannon/index.html and BANNON_v150.html)
bash tools/hosting/deploy.sh

# 5. phone_play census (Step 0 gate): needs a real Bannon checkout +
#    Playwright/Chromium against the hosted build
#    e.g. npx playwright test phone_play --reporter=list
#    (exact census script/path is whatever the gate census uses in the repo;
#     it cannot run from this sandbox — it needs the VM checkout + Chromium)

# 6. Verify the deploy landed
curl -sI http://132.145.194.139/bannon/BANNON_v150.html | grep -i "last-modified\|content-length"
```

## 6. What is now possible on the playable build

- **Play/test now:** the hosted build at `http://132.145.194.139/bannon/BANNON_v150.html` is live and current (v150, modified today 16:49 UTC). Anyone with the URL can load it — no restore step stands in the way.
- **Still blocked:** any change that must land on the VM (A3 append, phone_play census, git pushes from the VM) until either (a) the user signs in to GitHub so the pending "Muse Bannon VM" token flow completes and a local clone + SSH route exists, or (b) someone with VM SSH access runs the commands in §5.
- **If the VM later goes down:** the restore step is a console sign-in by the account holder (or OCI CLI with that tenancy's API key) → Compute → Instances → Start. That step is free for an Always Free instance; check the $300 credit balance in the console before starting any paid shape.

## 7. Open items for the owner / parent agent

1. VM is up — no action needed right now.
2. The $300 Oracle trial credit balance is unverified; it can only be checked after an Oracle console sign-in by the account holder.
3. The GitHub token browser task ("Muse Bannon VM") is still waiting on the user's GitHub sign-in — that is the blocker for local clone / VM git-push work, not Oracle.
