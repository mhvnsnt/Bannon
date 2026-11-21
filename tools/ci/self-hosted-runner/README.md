# Bannon self-hosted CI runner

**Status 2026-11-21:** kit ready, no runner registered yet (registration needs a token from the repo's
Settings page; this agent's session proxy blocks the Actions-admin API, so it cannot mint one itself).

## Why — measured, not guessed
Every GitHub-hosted job on `mhvnsnt/Bannon` fails before its first step. GitHub's own annotation on the failed
check (`GET /repos/mhvnsnt/Bannon/check-runs/136665034040/annotations`):

> The job was not started because recent account payments have failed or your spending limit needs to be
> increased. Please check the 'Billing & plans' section in your settings

Signature: `runner_id: 0`, no steps, a 22-byte empty log archive, 2–4 s from start to "failure". It hits every
workflow — the shipping gate, the deletion guards, the scheduled keepalive, **the GitHub Pages deploy (last
success: run #213, 2026-10-14)** and **the Android APK / OTA build**. Nothing has deployed since Oct 14.

## The three ways out, in order of certainty
1. **Fix billing** — GitHub → Settings → Billing and plans: fix the payment method and/or raise the Actions
   spending limit above $0 (or remove "stop usage" from a budget). Restores everything at once. Community
   reports note the change can take a while to apply or need re-confirming:
   [#151956](https://github.com/orgs/community/discussions/151956),
   [#163967](https://github.com/orgs/community/discussions/163967),
   [#208495](https://github.com/orgs/community/discussions/208495).
2. **Make the repo public** — standard GitHub-hosted runners are free for public repositories. (Owner decided
   this on 2026-11-21, knowing the book manuscripts in the repo become public too.) It also makes the OTA
   updater and model streaming work again: both read `https://raw.githubusercontent.com/mhvnsnt/Bannon/main/`,
   which does not serve a private repo to an unauthenticated phone.
3. **Self-hosted runner (this kit)** — the durable free path for when the repo goes back to private.
   GitHub's docs: self-hosted runners are free and don't consume the included minutes
   ([Actions billing](https://docs.github.com/billing/managing-billing-for-github-actions/about-billing-for-github-actions),
   [Self-hosted runners](https://docs.github.com/en/actions/concepts/runners/self-hosted-runners)).
   **Caveat:** community reports conflict on whether a *failed-payment* lock also blocks self-hosted jobs — one
   reports them running while hosted jobs fail, another reports the block gating job creation itself
   ([#205214](https://github.com/orgs/community/discussions/205214),
   [#209221](https://github.com/orgs/community/discussions/209221)). There is no official statement; if a
   self-hosted job also dies with the billing annotation, option 1 is the only way out.

## Where to run it
| Host | Fit | Notes |
|---|---|---|
| **Oracle Cloud Always Free, Ampere A1 (arm64)** | ✅ gates, native ctest, Pages deploy, automerge | Oracle may **reclaim idle Always Free instances** — idle = over 7 days the 95th-percentile CPU, network and memory are all under 20% ([Always Free Resources](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm), [FAQ](https://www.oracle.com/cloud/free/faq/)). A CI runner is mostly idle; a reclaimed (stopped) instance can be restarted. Check your tenancy's A1 limit on that page (it currently states 2 OCPU / 12 GB; older guides say 4 / 24). |
| **Any x86_64 Linux box** (an old PC, a paid micro VM) | ✅ everything **including the APK** | Google ships Android `aapt2` for Linux **x86_64 only**; Linux arm64 hosts are unsupported ([Gradle forum](https://discuss.gradle.org/t/error-tyying-to-build-a-project/52127), [Kotlin Slack citing Google issue 227219818](https://slack-chats.kotlinlang.org/t/26915103/hello-has-anyone-successfully-able-to-run-android-build-in-a)). The installer labels an x86_64 machine `bannon-x64`. |
| Kaggle / Google Colab | ❌ not as a runner | Notebook sessions with time limits; a runner must stay connected. Fine for one-off batch jobs (e.g. GPU model generation), not CI. |
| GitHub Codespaces | ❌ for this problem | Bills through the same GitHub account, so the same billing block applies. |

## Install (one command on the VM)
```bash
git clone https://github.com/mhvnsnt/Bannon.git && cd Bannon/tools/ci/self-hosted-runner
RUNNER_TOKEN=<token from Settings -> Actions -> Runners -> New self-hosted runner> bash install.sh
```
It installs what the workflows need (git, Node 20, Python 3 + PyYAML, build-essential, cmake, jq, the GitHub CLI),
downloads the **latest** `actions/runner` release for the machine's architecture (resolved from GitHub's API on
the machine — no hard-coded version), verifies its SHA-256 digest when the API provides one, registers it with
`config.sh`, and installs it as a systemd service with `svc.sh` (GitHub's documented method).
(If the repo is private when you clone, use the GitHub CLI or a token to clone; the runner itself only needs
the registration token.)

## Route the workflows to it — one variable, no YAML edits
Every workflow's `runs-on` reads a repository variable and falls back to GitHub-hosted:
```yaml
runs-on: ${{ vars.BANNON_RUNNER || 'ubuntu-latest' }}        # all gates, tests, Pages, automerge ...
runs-on: ${{ vars.BANNON_RUNNER_X64 || 'ubuntu-latest' }}    # android.yml (APK needs x86_64)
```
Set `BANNON_RUNNER=bannon` (and `BANNON_RUNNER_X64=bannon-x64` once an x86_64 runner exists) under
Settings → Secrets and variables → Actions → Variables. Unset to go back. `build.yml`'s Unreal job keeps its
own `[self-hosted, unreal]` target.

## Security
Workflows triggered by pull requests run their code on this machine. Use a dedicated VM that holds nothing
but the runner; don't reuse a personal machine. Keep the repo's "Fork pull request workflows" approval
setting on if the repo is public.
