# Sequencing hazard — read before ANY deploy to /var/www/arcade/moveset/

The live creator app.js is now the **2K26-first switcher version**:
- Deployed 2026-11-21 ~19:35 EST by the switcher lane (workdir ~/workspace/moveset-creator-switcher/)
- md5 `ce047da8a0d8340f504da4f319068d34`, 174,258 B, served as `app.js?v=10`
- Base was the live v9.1 + renders wiring + KoC2 Part B file

**Rule: any app.js you deploy MUST be built on the CURRENT live file.**
Pull `/var/www/arcade/moveset/app.js` from the VM and verify its md5 is
`ce047da8…` before merging your changes onto it. If you push an app.js copied
from ANY pre-switcher file, the switcher gets clobbered.

**Image/data-only deploys are safe** and need no app.js merge — preview JSONs
under `data/previews/` do not touch app.js.

(This note was written 2026-11-21 ~19:40 because the clips lane's agent handle
is stored-only and subagent.send returns "agent not found" — the lane is still
running per subagent.list, so this file is the delivery path.)
