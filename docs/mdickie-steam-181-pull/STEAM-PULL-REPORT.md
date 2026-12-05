# Steam Pull Report — Wrestling Empire current build (app 1620340, depot 1620341)

**Date:** 2026-12-04 15:02–15:05 CST
**Workdir:** `~/workspace/mdickie-steam-181-pull/`
**Verdict: VERSION UNKNOWN — the pull is blocked twice over (auth + disk). The file was NOT obtained.**

**Re-run 2026-12-04 15:48+ CST (auth authorized by Mars — see §Re-run below): the tmux session holds no login, and the saved vault login cannot be applied to DepotDownloader from here. File still NOT obtained; version still unknown.**

## Version found

**Unknown.** The current Steam build could not be read, because the depot cannot be downloaded anonymously and the VM disk is full. The prior claim "Steam still 1.8.0" is still unverified against this build — do not repeat it.

- SteamDB (per the task brief, checked live 2026-12-04 15:00): public branch **build ID 26073516, built 20 October 2026**.
- Mobile timeline (AppBrain): 1.8.0 on Oct 15, 2026; 1.8.1 on Oct 23, 2026; iOS 1.8.1 Oct 26, 2026.
- The Oct 20 Steam build sits **between** mobile 1.8.0 and mobile 1.8.1 — it could be either version. Only the files will tell, and the files are behind the two blockers below.

## Blocker 1 — AUTH (hit first, exact error)

DepotDownloader v3.4.0 (`/home/ubuntu/depotdownloader/DepotDownloader` on the Oracle VM) with an **anonymous** login:

```
No username given. Using anonymous account with dedicated server subscription.
Connecting to Steam3... Done!
Logging anonymously into Steam3... Done!
Using Steam3 suggested CellID: 63
Got AppInfo for 1620340
Using app branch: 'public'.
Depot 1620341 is not available from this account.

Total downloaded: 0 bytes (0 bytes uncompressed) from 0 depots
```

- Anonymous login itself **succeeds**; the AppInfo fetch works. The failure is specific: **depot 1620341 (the paid Windows content depot) is not available to the anonymous account.**
- What auth it needs: a Steam account that **owns Wrestling Empire** ($19.99). DepotDownloader login would be `-username <user> -password <pass>` (or `-qr` / `-remember-password`).
- Per the task brief, I did **not** ask Mars for his Steam password, did **not** try any vault credential, and did **not** try another account. A `steam-login` tmux session exists on the VM (created Nov 19 19:58) — I did not touch it. Whether that session (or any cached login) can authorize the depot is a call for the parent, not this lane.
- Note: the 1.8.0 pull (2026-10-23, full depot 517 MB, per `~/workspace/godwithin-we-devilwithin/sources/we-decompile/PULL.md`) must have used a logged-in account — PULL.md does not record which one or how. The route is DepotDownloader on the Oracle VM; the auth step is the missing piece.

## Blocker 2 — DISK (verified live, would block even with auth)

Oracle VM `bannon-oracle-vm` (132.145.194.139), verified by hostname + tmux sessions (`cawtpl`, `qb2k`, `steam-login`):

```
Filesystem      Size  Used Avail Use% Mounted on
/dev/sda1       193G  193G  4.3M  100% /
```

- **4.3 MB free.** At Dec 4 02:45 CST it was 14 GB free (180G used). **~13 GB was consumed in ~12 hours.**
- The depot needs 226 MB download / 493 MB on disk. It does not fit. The full pull was **not attempted**.
- What ate the space (measured live Dec 4 15:02 CST):
  - `/data/2k` — **128G** (the game files; must stay — Drive is backup-only).
  - `/var/www` — **24G** (`bannon-v3` 13G, `bannon-v2` 4.2G, `bannon` 4.2G, `arcade` 3.5G — live/old deploys).
  - `/home/ubuntu/actions-runner-bannon` — **15G**, of which `_work/Bannon` is 14G and its `.git` is **7.6G**. The git pack `pack-26d457a7d49426323346185968d00363110f2df3.pack` (7.6G) was written **Dec 4 20:15 UTC (14:15 CST)** — a fresh pack of the Bannon repo checkout, i.e. the runner re-fetched/re-packed the repo today. That single pack accounts for most of the ~13G growth since 02:45.
  - Runner services are **alive** (Runner.Listener processes since Nov 19/Nov 20; `_work` touched 20:01 UTC today) — per Mars's disk orders, never clear under a running job.
- What would unblock the disk side (for the parent's call, not done here):
  1. The **+200 GB boot-volume expansion** — authorized on trial credits, still blocked on the Oracle sign-in (stale vault password; retry waits on Mars entering the post-Dec-2 password). This is the real fix.
  2. Or a careful clear: old `/var/www` deploys (24G) and the runner workspace are the candidates — but the runner is live and the deploys are the live game; both need Mars's word, repo-first.
- One route that **does** work for disk: `/dev/shm` (tmpfs) has **5.9G free** (7.9G total, 2.0G used). A single-file pull (just `Assembly-CSharp.dll`, ~10–20 MB) to `/dev/shm` would fit fine — disk is not the blocker for the version check itself, auth is. The filelist for that is ready: `/dev/shm/we181/filelist.txt` contains `regex:Assembly-CSharp\.dll` (left on the VM; 27 bytes, evaporates on reboot).

## Version marker established (for the next attempt)

From the 1.8.0 decompile (`~/workspace/godwithin-we-devilwithin/sources/we-decompile/decompiled/Assembly-CSharp/Characters.cs:10-12`):

```csharp
public static float latestVersion = 1.8f;
public static float currentVersion = latestVersion;
```

- In the compiled DLL this is the float literal in the `Characters` class `.cctor` (IL `ldc.r4`): **1.8f = bytes `66 66 E6 3F`** (little-endian IEEE-754 single).
- **1.8.1 would be 1.81f = bytes `C3 F5 E8 3F`.**
- So the version test on the pulled DLL is: search the binary for those 4-byte patterns (and `strings` grep for `1.8`), ideally by decompiling `Characters.cs` with ilspycmd (v8.2 was used for the 1.8.0 pull). `AssemblyVersion` in `Properties/AssemblyInfo.cs` is `0.0.0.0` — useless as a version source.
- If the pulled build is **1.8.1 + Mono**: extract `Assembly-CSharp.dll`, copy it to this workdir, record SHA256, stop (separate diff lane follows). If **1.8.0**: report with this evidence.

## Steam watch cron — design flaw flagged

The `steam-we-181-watch` cron (daily) was set up to watch for "Steam 1.8.1". **SteamDB and the Steam store page publish build IDs and dates, not the game's version string** — so the watch can detect a *new build ID*, but it cannot read the version number out of Steam's public pages. The version question can only be settled from the depot files (this lane's blocked path). The watch should be understood as a new-build tripwire, not a version check; if a new Steam build appears, this lane's pull has to run again to read the version.

## Files / hashes

- No game files were pulled. Nothing to hash.
- DepotDownloader: v3.4.0+c553ef4d60c00a4f5fd16c9fe017f569001589ff, `/home/ubuntu/depotdownloader/DepotDownloader` (on the Oracle VM). Local copy also at `~/workspace/depotdownloader/DepotDownloader`. `dotnet` is at `/usr/bin/dotnet` on the VM.
- Workdir `~/workspace/mdickie-steam-181-pull/` contains only this report.

## What is owed (next steps, in order)

1. **Auth decision (parent's call):** authorize a Steam login that owns Wrestling Empire for DepotDownloader on the Oracle VM — either the existing `steam-login` session, a fresh `-username` login, or Mars's call on the route. Do not ask Mars for his password in chat; use the Secure Vault flow if a password is needed.
2. **Disk decision:** the +200 GB expansion (blocked on the Oracle password) or a careful clear (runner live — do not clear under it; `/var/www` old deploys need Mars's word).
3. **Re-run this pull:** anonymous will not work; with auth, pull **only** `Assembly-CSharp.dll` to `/dev/shm` first (filelist ready), read the version via the `Characters.latestVersion` float marker above, then decide whether the full depot is needed.
4. If the build is 1.8.1 + Mono: hand the DLL to the diff lane (1.8.1-vs-1.8.0 line-level diff). If 1.8.0: the IL2CPP dump/native routes remain the only path to 1.8.1 numbers, and the Steam watch stays as a new-build tripwire.

No PR, merge, or push. No Steam sign-in from Mars was requested or attempted.

## Re-run 2026-12-04 15:48+ CST — auth authorized, pull STILL blocked

**Mars authorized the Steam login at 15:47** (Bannon side chat): "you can do my steam login" + "you can sign into my Steam too. And the Steam login on the VM and all that." He also said he owns Wrestling Empire on Switch, and that for WE the stuff should come from modding communities/online rather than Steam where possible — but he thinks he owns it on Steam too, and Steam sign-in is explicitly authorized. This re-run followed the authorized order: tmux session first, then the saved vault login.

### Step 1 — the `steam-login` tmux session: NO LOGIN IN IT

Checked live on the VM (hostname verified `bannon-oracle-vm`):

- Session `steam-login` exists (1 window, created Thu Nov 19 19:58:24 2026), but it is an **idle bash shell sitting in `~/depotdownloader/`**. Pane history shows only Nov 19 setup commands (`ls`, `find`, `id`, `hostname`). No Steam login, no steamcmd process, no DepotDownloader invocation, no Guard prompt — nothing to resume.
- **No saved DepotDownloader login exists anywhere on the VM.** Searched: `~/.config/DepotDownloader` (absent), `~/.steam` (absent), `~/.config/Steam` (absent), `~/.local/share/IsolatedStorage` (exists, **empty** — zero files), `/data/steam/` (does not exist — the runbook's planned layout was never created), home-wide + `/data` search for `*depot*` / `login*.json` / `*credentials*` (only the binary dir and git-credential files). The `/dev/shm/we181/out/.DepotDownloader` directory left by the 15:04 anonymous run is **empty**.
- Conclusion: **the first Steam login never happened on this VM.** The runbook (`/home/ubuntu/sweep-land/docs/STEAM-DOWNLOAD-RUNBOOK.md` §1.5) says it outright: the first login needs Mars present ("wait for him for the first login") and `-remember-password` is what persists the session key. That step was never completed. The session cannot authorize the depot — there is nothing in it to use.

### Step 2 — the saved Secure Vault login: HELD, BUT NOT APPLICABLE TO DEPOTDOWNLOADER

- `credentials.list` (metadata only — no value read) confirms the vault holds a **steampowered.com login: username + password, available: true**.
- **But no tool reads a stored vault value back.** The vault is write-only from this side by design: values go in via a secure card and are usable only by the browser's login agent during a browser sign-in. There is no function that hands a saved password to a shell command.
- And a browser sign-in would not authorize DepotDownloader anyway: DepotDownloader is a CLI that needs **its own Steam3 login** (username + password + Steam Guard approval). A website session cookie does not transfer to it.
- So the saved login is real and available, but it cannot be applied to this pull from here. **No password was requested from Mars in chat, and none was pasted or typed anywhere.**

### Disk — unchanged

- `/dev/sda1`: 193G used, **2.6M free, 100%**. `/dev/shm`: 5.9G free. `/dev/shm/we181/filelist.txt` still in place (`regex:Assembly-CSharp\.dll`); the DLL-only pull to `/dev/shm` remains the correct first move once auth exists.

### Verdict of this re-run

**Version still unknown. File still NOT obtained.** Both authorized auth routes are exhausted from this side: the tmux session holds no login, and the vault login cannot be applied to DepotDownloader.

### Exact next step (documented in the runbook, not invented — needs the parent to arrange)

An **interactive first login with Mars present**, per runbook §1.5: run DepotDownloader in the `steam-login` tmux session with `-username <his Steam login name> -remember-password`, password typed at DepotDownloader's **interactive prompt** (never in chat, never in a log or file), then Steam Guard approval on his phone — either the emailed/app 5-character code, or `-qr` and he scans the code with the Steam mobile app. After that first login completes, `-remember-password` persists the session key and all later pulls run unattended (same working directory, same `-username`). That interactive step is the only thing standing between this pull and the DLL — the tool works (anonymous login succeeded at 15:04), the disk route works (`/dev/shm`), and the version test is ready (float marker: 1.8f = `66 66 E6 3F`, 1.81f = `C3 F5 E8 3F`).
