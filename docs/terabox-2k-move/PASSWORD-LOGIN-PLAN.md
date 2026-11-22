# TeraBox 2K move — PASSWORD LOGIN PLAN

**Status 2026-11-20 ~13:35:** researched + prepared. The tool is picked,
its source was read, the login script + one-step wrapper are written and
ready in this dir. **Nothing has been run against a real account yet** —
no credential exists in this lane. One open question gates the whole
route: whether Mars's Google-created TeraBox account can have a password
at all (§4 — currently UNVERIFIED, official docs lean NO).

## 0. TL;DR

- **Tool:** `aioterabox` 0.3.0 (devbis/aioterabox, Apache-2.0, PyPI) —
  pure Python, logs in with email + password and hands back the session
  cookies, including `ndus`. Source-read in this lane (§1).
- **Run (one SSH call, once the password is in hand):** copy
  `tb_login.py` + `run_login.sh` to `/dev/shm/tbtools/` on the VM, then
  run `run_login.sh` with `TB_EMAIL` set and the password on stdin.
  It installs aioterabox, logs in, writes `rclone.conf`, and verifies
  with `rclone ls`. Full commands in §2, runbook in §8.
- **Plug-in:** the `ndus` it yields goes straight into the staged
  rclone-extra setup — `rclone.conf.template` already exists, and
  `phase1_copy.sh` / `split_upload.sh` / `run_all.sh` run unchanged (§3).
- **Gate:** Mars's account was created via Google sign-in. TeraBox's own
  docs say such accounts have NO password and email+password login
  "won't work". Whether the Forgot Password flow can ADD one is
  unverified — test in §4 (parent can run it, no Mars involvement
  needed until the reset-email step). **If it can't, use the QR route
  (§5) — no password needed at all.**

## 1. The tool: aioterabox (source-verified)

**Repo:** https://github.com/devbis/aioterabox — Python 3.10+, deps
`aiohttp`, `aiofiles`, `cryptography`. PyPI 0.3.0 (Sep 13, 2026).
Credits seiya-npm/terabox-api for the reverse-engineered API.

**What `TeraboxClient(email, password).login()` does** (read from
`aioterabox/api.py` in this lane — not from the README alone):

1. `GET https://www.terabox.com/wap/outlogin/login` — fetches the login
   page, harvesting `pcftoken` + the initial cookies (incl. `browserid`).
2. `POST /passport/prelogin` (`client=web`, `pass_version=2.8`,
   `clientfrom=h5`, `pcftoken`, `email`) — returns `seval`, `random`,
   `timestamp` (server challenge data).
3. `GET /passport/getpubkey` — RSA public key; the password is
   RSA-encrypted client-side (`cryptography` lib), base64-adjusted.
4. `POST /passport/login` — `email`, RSA `pwd`, `seval`, `random`,
   `timestamp`, plus `prand` (a hash over client/seval/encpwd/email/
   browserid/random). On success the response cookies are the session.
5. `GET /main` — scrapes the shorter authorized `jstoken` from the
   logged-in page.
6. `login()` returns the cookie dict: `jstoken`, `csrfToken`,
   `browserid`, `ndus` (+ `TSID`, `shareUpdateRandom`, `lang`).

**"Need verify" handling:** if `/passport/login` answers `need verify`,
the library raises `TeraboxLoginChallengeRequired`; `login()` catches
it and runs `complete_login_challenge()`, which GETs
`/simple-verify` (primes the verification cookies) and retries the
login, up to 8 attempts. This is AUTOMATIC — no puzzle solving in the
code. If TeraBox demands an interactive puzzle captcha (possible from
a datacenter IP), the challenge exhausts and login fails with exit
code 3 from `tb_login.py` (see §7).

**Why this one over the Node route:** pure Python (the VM is Ubuntu
24.04, python3.12 — no Node/pnpm install needed), non-interactive
(scriptable over SSH — no PTY, no typed prompts), and it returns the
whole session dict in-process so the script can write `rclone.conf`
directly. The Node equivalent (`tb-login`, §5) prints the cookie to
the console and needs interactive prompts.

## 2. Exact commands (run on the Oracle VM)

Prereqs: `/dev/shm/tbtools/` exists (it does — rclone staged there);
VM has direct internet (it does). Everything below runs in `/dev/shm`
(RAM) — nothing credential-bearing touches the VM disk.

```bash
# 0. Copy the two prepared files to the VM (from this workspace):
scp -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" \
  -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519 \
  ~/workspace/terabox-2k-move/tb_login.py \
  ~/workspace/terabox-2k-move/run_login.sh \
  ubuntu@132.145.194.139:/dev/shm/tbtools/

# 1. One SSH call does install + login + config + verify.
#    The password goes on the SSH command's STDIN — never in the
#    command line, never in a file. TB_EMAIL is not secret.
ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" \
  -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519 \
  ubuntu@132.145.194.139 \
  'TB_EMAIL=fmmg.mars@gmail.com bash /dev/shm/tbtools/run_login.sh'
# ...with the password supplied as that command's stdin (single line).
```

What `run_login.sh` does, in order:
1. Checks python3 >= 3.10.
2. Creates `/dev/shm/tbtools/venv` and `pip install aioterabox==0.3.0`
   (pinned — the reviewed version). If `python3 -m venv` is unavailable
   (minimal Ubuntu lacks `python3-venv`), falls back to
   `pip install --target /dev/shm/tbtools/site-packages` + PYTHONPATH.
3. Re-stages rclone-extra if a reboot wiped `/dev/shm` (curl + SHA-256
   check against `8bf3fe3b…d80a0`, unzip, chmod +x).
4. Runs `tb_login.py` (stdin carries the password through).
5. Verifies with `rclone about` (non-fatal if unsupported) and
   `rclone ls terabox: --max-depth 1` (the hard check).

`tb_login.py` on success prints: display name, quota (used/total GB),
VIP status, the ndus fingerprint (`starts with 'Y-', length N` — never
the value), and the two files written:
- `/dev/shm/tbtools/rclone.conf` (mode 600) — the rclone-extra config
- `/dev/shm/tbtools/session.json` (mode 600) — full session spare

## 3. How it plugs into the staged rclone-extra setup

No changes to the upload plan. The staged setup already expects
exactly one secret — the bare `ndus` value:

- `rclone.conf.template` in this dir is `[terabox] type=terabox,
  cookie=<NDUS>, upload_threads=5`. `tb_login.py` writes that file
  filled in.
- `phase1_copy.sh`, `split_upload.sh`, `run_all.sh` consume
  `rclone.conf` as-is. After login, the upload starts with the
  existing command: `nohup ./run_all.sh > run.log 2>&1 &`
  (from `/dev/shm/tbtools/` with the three scripts copied in).
- The `ndus` from an API login is the same cookie the browser sets —
  same backend, same session semantics (long-lived; only an explicit
  Sign Out kills it, per the session-keeper docs quoted in
  UPLOAD-PLAN.md §6). If it ever expires mid-run, re-run §2 to get a
  fresh one; the upload resumes at manifest boundaries.
- Note: aioterabox can ALSO upload by itself (`upload_file`, chunked),
  so it could replace rclone-extra if the fork ever breaks on big
  files — but there is no reason to switch: rclone-extra is staged,
  smoke-tested, and the scripts are written for it.

## 4. THE GATE — can a Google-created TeraBox account get a password?

**Verdict: UNVERIFIED. Official TeraBox docs lean NO; the only "yes"
found is weak and ambiguous. Test before promising anything.**

Evidence:

| Source | Says |
|---|---|
| TeraBox blog, "How To Change My Password" (blog.terabox.com, updated ~Oct 2026) | "If you log in using your Google account, Facebook account, or Apple ID, no password is required, so you do not have to change your password." Forgot-password guidance is scoped to email-registered accounts only. |
| TeraBox blog, "How Do I Log Into A TeraBox Account?" | "This can happen with users who register with email… If you are logging in with third-party accounts, try to find your password on the corresponding platform." |
| TeraBox blog, "How Do I Register On TeraBox?" | "You cannot directly login with your third-party accounts; please login through their corresponding portals." |
| linkplay.in, "TeraBox Login Problems" (2026) | "If you first signed up with Google, signing in with the same email and a password won't work — use Continue with Google again." |
| TeraGrab FAQ (teragrab.com — a THIRD-PARTY tool, unaffiliated with TeraBox) | "I signed up with Google - can I also set a password? Yes. Go to your account settings and use the 'Forgot Password' flow to set a password." — BUT this FAQ is about TeraGrab accounts (its own service), not TeraBox accounts; the question sits among TeraGrab-service questions. Weak/ambiguous evidence about TeraBox itself. |

**The test (parent agent can run this; no Mars involvement until the
reset-email step):**
1. Cloud browser → https://www.terabox.com login page → "Forgot
   password?" → enter `fmmg.mars@gmail.com` → submit.
2. If TeraBox sends a reset email (check Mars's Gmail via the Gmail
   connector), a password CAN be set: open the reset link, set a new
   TeraBox password (via the Secure Vault capture — never in chat),
   then run §2 with it.
3. If TeraBox refuses ("this account uses Google sign-in", "account
   does not exist", or no email arrives), a password CANNOT be set —
   go to the QR route (§5), which needs no password at all.

Also unconfirmable from docs: the TeraBox mobile app (Profile →
Settings → Account & Security) may offer a "set password" entry for
OAuth accounts. Mars could check on his phone in ~30 seconds — a
question for the parent to ask, not this lane.

**Do NOT confuse the passwords:** the password §2 needs is the
TERABOX account password (set via the reset flow above) — never
Mars's Google password.

## 5. Fallbacks (no new research needed — verified in this lane)

### 5a. terabox-node `tb-login` (password route, Node)
- Repo: https://github.com/seiya-dev/terabox-node (MIT). Uses
  `terabox-api` (seiya-npm/terabox-api): same passport endpoints
  (`/passport/prelogin`, `/passport/login`) as aioterabox.
- Install: Node.js v20+ + pnpm + git; `git clone --depth 1
  https://github.com/seiya-dev/terabox-node && cd terabox-node &&
  pnpm i && pnpm link --global`. (VM already has a node20 dir.)
- Run: `tb-login` → interactive prompts for email + password →
  prints `[AUTH] {displayName}: {ndus}`. Copy the ndus into
  `rclone.conf` by hand (same template).
- Downsides vs aioterabox: interactive prompts need a PTY over SSH,
  and the cookie passes through console output. Use only if
  aioterabox fails for a library reason (not a wrong-password or
  captcha reason — those fail identically here).

### 5b. terabox-node `tb-login-qr` (NO password needed — the fallback if §4 answers NO)
- Same install as 5a. Run: `tb-login-qr` → prints a QR code in the
  terminal (qrcode-terminal) → Mars scans it with the TeraBox mobile
  app → the command polls `/passport/qrcode/login` and prints
  `[AUTH] {uname}: {ndus}`.
- Mars-facing part: he needs to SEE the QR. Render it as an image
  (e.g. `qrencode` the login URL, or screenshot the terminal) and
  show it in chat. He has two phones: display on one, scan with the
  other. (Or screenshot the QR and use the app's scan-from-gallery,
  if the TeraBox app offers it — unverified.)
- Yields the same `ndus` → same `rclone.conf` → same upload.

## 6. Ruled out (checked in this lane or the prior lane)

- **TeraboxUploaderCLI** (dnigamer): cookie-only — needs jsToken +
  csrfToken, browserid, lang, ndus, ndut_fmt from DevTools. Same dead
  end as the browser route. (README read in this lane.)
- **terabox-downloader / terabox-gateway** (PyPI): cookie-only.
- **Alist Terabox driver**: cookie auth (jsToken+sign) per UPLOAD-PLAN
  §2 — no password login in the driver.
- **BaiduPCS-Go / Baidu passport login**: different account system
  (pan.baidu.com, BDUSS cookie). TeraBox has its OWN passport
  endpoints (`terabox.com/passport/*`) — that is what aioterabox and
  terabox-api use. Baidu tools do not yield a TeraBox `ndus`.
- **terabox-complete-api**: needs a Cloudflare Worker token proxy —
  overkill, and still needs a session to begin with.
- **TeraBox official integrations API**: needs developer
  registration/app approval — not a quick path (UPLOAD-PLAN §2).

## 7. Risks & failure modes

1. **Password not settable (§4)** — the gate. Test first; QR (§5b) is
   the escape hatch.
2. **Interactive captcha ("need verify")**: aioterabox auto-retries
   via simple-verify (8 attempts). From an Oracle datacenter IP,
   TeraBox may demand a puzzle captcha the library cannot solve →
   `tb_login.py` exits 3. Mitigations: retry later (risk flags decay),
   or use the QR route (human scan satisfies the check).
3. **Account lockout**: TeraBox temporarily locks accounts after many
   failed logins. ONE careful attempt with the confirmed password; do
   not re-run §2 with a guessed/wrong password. If exit code 4, stop
   and re-check the password / the §4 question.
4. **Password confusion**: only the TeraBox password works here, not
   the Google password. If Mars sets the TeraBox password via the
   reset flow, that is the Vault value.
5. **Session expiry mid-upload**: `ndus` is long-lived, but if uploads
   start failing with auth errors, re-run §2 for a fresh cookie; the
   upload resumes at manifest boundaries (UPLOAD-PLAN §6).
6. **Library drift**: aioterabox 0.3.0 is pinned in `run_login.sh`.
   If TeraBox changes its passport flow, the login fails loudly
   (exit 4/5) — it cannot silently corrupt anything; no upload runs
   until `rclone ls` verifies the session.

## 8. Runbook — the moment the password arrives

1. Confirm the password is the TERABOX password (set via §4's reset
   flow), and that it arrived via the Secure Vault — never in chat.
2. `scp` `tb_login.py` + `run_login.sh` to `/dev/shm/tbtools/` (§2.0).
   (If the VM rebooted since the rclone staging, `run_login.sh`
   re-stages rclone itself.)
3. Run the §2.1 SSH call with the password on stdin. Watch for:
   - exit 0 + "LOGIN + VERIFY OK" → go to step 4.
   - exit 3 → captcha wall: wait + retry once later, else QR (§5b).
   - exit 4 → wrong password or no password set: stop, re-check §4.
   - exit 5 → network/library error: read the message, retry once.
4. Copy `phase1_copy.sh`, `split_upload.sh`, `run_all.sh` to
   `/dev/shm/tbtools/` and start the upload per UPLOAD-PLAN §4:
   `nohup ./run_all.sh > run.log 2>&1 &`
5. After the upload verifies, report to Mars (folder + counts +
   hashes) and ask for the `/data/2k` delete — the delete is his call
   (UPLOAD-PLAN §7).

## Sources (all read in this lane)

- aioterabox source: `aioterabox/api.py` (login flow, lines 882–1130),
  `exceptions.py`, `pyproject.toml` — via GitHub connector, 2026-11-20.
- aioterabox PyPI page (0.3.0, Sep 13, 2026): usage + challenge docs.
- terabox-node: DeepWiki auth-commands page; `docs/CONFIGURATION.md`
  + `docs/USAGE.md` via GitHub connector.
- terabox-api: `passportLogin` confirmed in `api.js` via code search;
  no forgot-password/email-code login in the library.
- TeraboxUploaderCLI README (cookie-only).
- TeraBox official blog: "How To Change My Password", "How Do I Log
  Into A TeraBox Account?", "How Do I Register On TeraBox?";
  linkplay.in "TeraBox Login Problems" (2026); TeraGrab FAQ.
