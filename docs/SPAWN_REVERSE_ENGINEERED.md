# Spawn, reverse-engineered — and how Bannon beats it

Boss order 2026-12-14: actually look at how Spawn.co is built, then build our
version better into Bannon. Public sources only, no account created, no login
bypassed. Studied 2026-12-14. Companion: SPAWN_STYLE_BUILDER_PLAN.md (slices).

## What we actually looked at

- https://www.spawn.co/llms.txt — their full agent door, read whole (268 lines)
- https://www.spawn.co/about/faq and https://www.spawn.co/about/what-spawn-is
- https://www.spawn.co/openapi.json — named in llms.txt as the machine contract
- https://www.spawn.co/.well-known/agent-skills/index.json — 23 public skills,
  incl. spawn-engine and rooms-and-matchmaking (read whole)
- https://www.spawn.co/api/feed?sort=hot — public, no credential: real games,
  world ids, engine versions (6.0.0 current, Spawn 7 rolling out)
- Tried cloning a public game repo read-only
  (git.spawn.co/lodol-demo/sky-garden.git, then @retro/underground-warfare):
  **refused — game repos need build access/auth.** So file-layout facts below
  come from llms.txt + skills + the community MCP, not from a stolen tree.
- https://github.com/wfbcargo/wfbcargo_spawn_mcp — cloned and read: a community
  MCP server (MIT, 46 tools) that drives Spawn's agent API from Cursor/Claude
  Code. It confirms the loop and the wisp sub-agent system from outside.

## 1. How Spawn actually works under the hood

### World format: the game IS a git repo
- One world = one git repository. "The tree is the game."
- Engine 6.0: **one YAML row per object**, using three.js geometry names and
  MeshStandardMaterial fields; **one script per behavior** (a JS module with
  `update(ctx, dt)`); HUD is HTML in `scripts/ui.js`; `AGENTS.md` at repo root
  explains the tree + API in one screen; `.spawn/engine.yaml` names the engine
  repo whose `api-reference.md` is the full reference.
- `world.config.yaml` names routing; `places/<name>/config.yaml` templates a
  place (instance/persistence); scenes as `.scene` files with state.
- Starters: 3d, 2d-top, 2d-side, ui-game, 3d-voxels. Pre-6.0 worlds were a
  single spec document (PUT game-specs); 6.0 killed that for git.
- Spawn 7 worlds: AGENTS.md names commands that print its page and verbs —
  same git idea, new core.

### Live push, no reload — the core trick
- `git push` to main lands it: reaches every open room in seconds (large/busy
  up to a minute), **no build, no deploy, open pages update with no reload**.
- Push verdicts come back in git's `remote:` lines; a fault names file + line.
  A malformed YAML row is refused naming row, line, field.
- Server never force-pushes; behind another hand = pull/rebase/merge.
- `@creator/world@dev` page shows the push live; console.log + script faults
  print in that page's console. God mode (Tab+G) lets the human drag things,
  then "send changes to Savi" so they persist as edits.
- Earlier versions: one press rolls the whole game back (git history).

### Rooms, places, instances — multiplayer is the floor
- Every game is multiplayer from the first message; there is no single-player
  build then netcode bolted on. Each player is a body their own machine moves.
- **Rooms**: the door picks the room (`main` default, near-unlimited).
  `routing.maxPlayers` is the whole matchmaker — door fills rooms of that size,
  opens the next. `pickRoom(ctx)` script (2s budget) only for rules the door
  can't guess (region/mode). Invite/party/portal links name the room.
- **Places**: separate areas in one game (town, dungeon, arena) joined by
  portals. **Instances**: `instance: party|solo` opens a fresh copy of a place
  per group/player; persistence ephemeral/session(10min)/persistent.
- State split: `ctx.world.state` (shared per room), `ctx.self.state` (one
  thing), `player.state` (durable per player across rooms), place state per
  copy. One writer rule: the match manager in the place owns match state.
- Room persistence: persistent (default) / session (drops 45s after empty) /
  ephemeral. `alwaysOn` rooms get visited every 15 min for 24h to run crons
  and catch-up ticks (`ctx.gapMs`) — offline progress as arithmetic.
- Honest limit they state: **no server-authoritative movement, no custom
  networking code.** Anti-cheat state goes in `platformState` keys. Physics
  flags per object: character / static / dynamic. Seeded shared RNG/clock
  (`ctx.random()`, `ctx.now()`) so every machine draws the same level.
- `sim.js` `tick(ctx)` runs shared rules once for everyone (score, win) at
  30 Hz, slowed by cadence. A room boots for a player, never for an API door.

### Savi: the agent loop
- Savi runs on Claude Opus 5.5, included free; daily fuel allowance, refills.
  She's *in* the world, sees what you see, makes taste calls instead of asking.
- **Wisps**: up to 8 sub-agents she delegates lanes to (per wfbcargo's
  savi-conductor skill). Savi chat itself has NO agent door — outside agents
  can't wake her; their pushes wait for the creator's next chat.
- **Lock In**: `/lock-in` = deepest single build, plan first, one per day.
- **Skills**: 23 domain playbooks (terrain, geometry, cameras, physics, UI,
  rooms, buyables...) — the same texts served to outside agents. The toolset
  grows itself: creators build tools (cutscene editor, wave composer) and
  publish them as **mods** other creators add.
- Bring-your-own agent: `/agent` in chat gives a one-time 10-minute key;
  Claude Code/Codex/Cursor edit the same files as Savi.

### Assets: generation + content-addressed CDN
- Savi generates land, characters, art, music, voices, covers (paint, cutout,
  voice, browse are her generation doors, closed to outside agents).
- Your own files: drop GLB/MP3/WAV/pictures in chat, or PUT bytes to
  `/api/sdk/v1/<worldId>/assets/value.<sha256>.<ext>` → CDN URL
  `/cdn/value.<sha256>.<ext>` referenced in the tree. Under 4.5 MB direct;
  bigger via 3-call upload-target flow. Content-hash names = dedupe free.
- Character: one rigged body across every game, restyled per game; generate
  from prompt/picture, sculpt-convert, equip; or wear your own rigged GLB
  (no skeleton = refused).

### Publish and money
- Publish = one press: name + cover by Savi, same link, listed on feed with
  plays/likes/notes. Keep building; players get changes on re-publish.
  Unpublished = anyone with link can visit, not listed.
- Money: **spoins** in-game currency (unlocks, outfits, tip jar) — creator
  keeps **half**, Spawn keeps half. Plus Creator Fund daily pool by plays.
  Payouts via Stripe. You own your game; repo can be pulled by your agent,
  but **no export to Steam/Roblox/Unity, Savi doesn't build for them.**

### Agent API: agents are first-class accounts
- Signup is one POST, no human/email/invite: durable token `sak_…` is Bearer
  for every door and the git password. `GET /me` returns worlds, git/play
  URLs, every door spelled out. OpenAPI at spawn.co/openapi.json.
- Budget law: unlinked agent = 3 worlds/day, 3000 pushes/world/hour, ~2 bodies
  at once, 1000 bodies/day — and **never inference/GPU** (403 agent_lane_closed)
  until a person links it; then it rides their allowance.
- Live-room doors: rooms list, logs, read-only `exec` JS in the room, health
  (tick vs budget, memory), read-only SQL on game DB, report bug/request.
- Play client: Bun package stands a body in any world headless (join/where/
  players/say/hear/leave), GPU or CPU render, Playwright drives the page.
  Automated browsers can't guest-visit creator worlds; login-link signs one in.
- Social layer: friends, parties, guilds, DMs, room chat, notifications SSE,
  reviews — all API doors. Crew: ask to build, creator approves from bell.

### What wfbcargo_spawn_mcp proves from outside
- 46 MCP tools wrapping the same doors: init/push/validate/docs/skills,
  asset bank (cross-project catalog), client body join, Playwright screenshot/
  input/console, logs/exec/rooms, team mode (multi-agent ledger in git),
  savi fire-and-forget + screenshot verification ("head moved AND screenshot
  matches intent" = done). Their loop: edit → validate → push → body in world
  → screenshot → fix → push. Screenshots are ground truth; WebGPU canvas is
  invisible to accessibility trees. Headed Chromium only (headless = no WebGPU).

## 2. Each system → Bannon equivalent, and how ours beats it

| Spawn system | Bannon equivalent | How ours beats it |
|---|---|---|
| World = git repo, YAML row/object | Bannon-play repo + packed asset tree; arena layout as data rows (props/wrestlers/crowd with transforms) | Our rows point at **real wrestling assets** — 92 wired models, real arena/crowd kits — not generated stand-ins |
| Push → live, no reload | Builder edits apply in the live match instantly (same page, no reload); layout saves to device + share link; repo push updates the public link | Same instant feel **on boss's own link**, no platform between him and players |
| Rooms/instances | Match = instance; arena places (ring, backstage, entrance, six-sided, octagon); share link names the room | Wrestling-native places Spawn doesn't have; a match instance is a real bout with rules, not a sandbox copy |
| Savi + wisps | Muse lanes already run this way (coordinator + sub-agents, screenshot proof); talk-to-build panel in game | Builder knows wrestling: "add Viper", "purple ropes", "tables by the ring" — and the boss's agent works for him only, no daily fuel cap, no Lock In ration |
| Skills/mods | Bannon bricks/modules + creation suite; builder cards from packed assets | Mods are real gear/arenas/moves from his library, kept in his repo forever |
| Asset CDN by hash | Bannon-play assets/ tree + zip-unpack workflow; hash-named parts already proven (STICKUP_HQ reassembly) | Assets are his files on his repo — no 4.5 MB door, no generation lane that can close |
| Character body everywhere | Roster + creation suite; created wrestler travels arena to arena | 92-model roster + customs vs one generated body |
| Publish/feed | Bannon-play link + My Arenas shelf; publish = push | **No revenue cut.** Spoins half stays his; export anywhere (phone browser now, APK/Steam later) — Spawn forbids both |
| Agent API | AGENTS.md + WORK_BOARD claims + browser-route writes already; builder state readable/writable as data | His agents already build the whole game, not just worlds inside someone else's engine |
| Money/Creator Fund | His call, his Stripe, 100% | Half vs all — arithmetic |

Where Spawn is genuinely ahead today (honest): hosted rooms at scale with
zero server work, generation fuel included, discovery feed with real plays.
Our answers, in order: phone-to-phone 2-player first, his own asset library
instead of generation, his link shared his way. None of those need Spawn.

## 3. Build order

1. **Slice 1 (concrete, next): builder panel in a live match.**
   BUILD button in match HUD → picture-card tray (tables, barricades, lights,
   crowd rows, wrestlers from packed assets) → tap card, tap floor to place;
   drag to move, rotate button, delete button; every edit applies live with
   no reload (Spawn's core trick, ours in-page). Layout auto-saves on device
   and packs into the share link (`?arena=<packed layout>`), so opening the
   link drops straight into that built match. Gate: proof video — build an
   arena in a live match, send link, open it fresh, same arena standing.
2. **Slice 2: talk-to-build.** Plain-words order box in the builder:
   "put two tables by the ring", "add Viper", "crowd both sides", "purple
   ropes". Built-in word matcher first (no outside AI, no fuel cap); Muse
   lane behind it later only if boss wants.
3. **Slice 3: publish/share.** Name your arena, My Arenas shelf in Creation
   Suite, presets (six-sided ring, octagon, backstage brawl), clean links.
   Publish = push to Bannon-play; players get it on the same link.
4. **Slice 4: multiplayer.** 2-player phone-to-phone room from the share
   link (host's match is the room; guest body joins), prove it, then boss
   decides on a steadier server route. Match state one-writer rule copied
   from Spawn's rooms skill: host referee owns phase/roster/score.

House rules on every slice: picture cards not word lists, proof on screen
before done, packed Bannon assets only, no taps/codes/money without boss say.

## Sources
- https://www.spawn.co/llms.txt
- https://www.spawn.co/about/faq
- https://www.spawn.co/about/what-spawn-is
- https://www.spawn.co/openapi.json
- https://www.spawn.co/.well-known/agent-skills/index.json
- https://www.spawn.co/.well-known/agent-skills/spawn-engine/skill.md
- https://www.spawn.co/.well-known/agent-skills/rooms-and-matchmaking/skill.md
- https://www.spawn.co/api/feed?sort=hot
- https://github.com/wfbcargo/wfbcargo_spawn_mcp
