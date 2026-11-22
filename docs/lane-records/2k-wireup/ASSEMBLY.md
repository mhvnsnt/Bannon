# Bannon 2K Wire-up — Assembly Checklist

## Status (2026-11-19 ~03:00 UTC)
- ALL 5 SUBAGENTS DONE. A handoff message never arrived as a separate delivery, but A's files are on disk and fully verified (tsc + screenshots).
- E (arena) verified: ArenaCustomizer + arena_reskin tsc-clean; GameClient has ZERO new errors vs the original (the 12 strict-tsc errors in both are pre-existing repo breakage: undeclared isMediaPipeActive + loose federationManager params — the repo doesn't run strict tsc). Arena screenshot verified (templates, schematic preview, counters, prompts). E's finding: NO repo evidence maps any Bannon arena to a specific WWE arena — all 6 mapping rows are UNCONFIRMED, need Mars's call. E's handoff item: index.html/BANNON_v150.html (3.8–4.1 MB, over the connector cap) hold the real forefront switch + procedural builders — needs a full checkout (Oracle VM / local clone).
- FULL tsc --noEmit on A+B+C+D+E together: ZERO new errors (12 pre-existing ones in orig GameClient/federationManager only).
- Harness screenshots verified: upper/lower body, body parts, attire, personas, all 10 creators, HUD, moveset, CAW main menu, arena creator — all match the 2K references.
- STAGE BUILT: ~/workspace/bannon-2k-wireup/stage/ — 54 files, 996,272 bytes, all UTF-8. Manifest: stage-paths.txt (NUL-delimited, 54 paths). All assembly fixes verified present in stage/.
- SYNC BASE VERIFIED: all 13 modified paths match current main head byte-for-byte; 6 sampled new paths confirmed absent remotely.
- MAIN HEAD: 682cf771cfaebd34c6e4747d384d6261f8206f77 (canon commit, 2026-11-19T02:36:26Z). Only 2 commits since baseline c1fba777, both canon docs.
- BRANCH: list_commits on wwe2k-wireup now returns main's head (earlier it 404'd — the branch may have been created since, or the tool falls back to default). create_branch from main started ~03:00 UTC (session proc_dbef0187cb26) — PENDING Mars's approval card. If it fails as "already exists", the branch head is 682cf771 (correct starting point) — proceed to push.
- PUSH (next): `github push-files --owner mhvnsnt --repo Bannon --branch wwe2k-wireup --message <msg> --source-dir ~/workspace/bannon-2k-wireup/stage --paths-file ~/workspace/bannon-2k-wireup/stage-paths.txt` (approval card #2). Then record the confirmed commit SHA in stage.muse-github-snapshot-sync.json (adjacent record, array of {owner, repo, branch, source_dir, commit_sha, paths}). DO NOT merge to main.

## Fixes already applied in work/ copies (carry into stage/)
1. K2Shell: added optional `panelWidth` prop (default 440). All 10 creators pass 760.
2. K2CategoryList: added optional `dense` prop (32px rows) for long lists.
3. PersonasScreen: card image aspect 3/4 → square (3×2 grid fits one screen).
4. numbered_roster.ts: added `slotId` to all 20 sig/fin moves, mapped to A's MOVESET_SLOTS ids; all targets verified to exist in moveset2k.ts. Interface + header comment updated.
5. MovesetBrowser: fixed kit import paths (`../wwe2k/` → `./wwe2k/` — was a real bug, tsc caught it); both K2Shell usages now `fullWidth` (the 3-column layout was crushed into the 440px panel); category rows dense with inline fill counts ("STANDING · 27/27"); SAVE/SHARE DNA moved from big buttons under the list to prompt-bar entries (RT SAVE, LT SHARE DNA); RESET button removed (already an X prompt); added optional `onBack` prop (BACK clears the move preview, else calls onBack).
6. CreationSuite: moveset view is now `standalone` (MovesetBrowser brings its own shell — nesting it in the preview area was a double-shell bug); ShellView gained `standalone?`; main render bypasses the outer shell for standalone views; bio + personas moved from localStorage state onto profile.bio / profile.personas (with one-time migration from the old keys); attire-slot routing — Upper/Lower/Headwear/Accessories screens see `viewProfile` (active slot's outfit) and patches route via `handleAttireChange` (ring1 → profile.clothing/accessories, else profile.extraAttires[slot]); attire counters use viewProfile; PersonasScreen uses effectivePersonaId fallback.
7. AttireScreen: all 4 slots live — each card reads its slot's outfit (ring1 → profile.clothing, others → profile.extraAttires); all cards clickable; note text shows the active slot's parts/layers or "empty — pick it to build this look".
8. Harness notes: vite server restarted ~02:53 UTC (config alias needs a fresh server — the watcher did not restart it); vite.config.ts aliases 'firebase/firestore' to src/bannon/firebase-firestore-stub.ts (recreate the stub after re-copying src/bannon from typecheck/src); move-library JSON must exist at harness/src/assets/moves/ for the import to resolve.

## Assembly tasks (when E lands)
- [ ] Copy all work/*/ outputs into stage/ mirroring repo paths.
- [ ] Patch B's AttireScreen.tsx: read slots 2–4 from profile.extraAttires (A added the fields + serializer round-trip; slot 1 stays profile.clothing).
- [ ] Patch B's CreationSuite.tsx: bio + personas from profile.bio / profile.personas instead of localStorage (customSuperstarBio / bannonPersonas) — only if the patch is contained; else leave localStorage + note it.
- [ ] Root roster.json: fetch via connector (NOT in orig/), add the same 4 Numbered entries in the same shape as D's src/data/roster.json entries.
- [ ] RosterService.ts (orig/src/services/): add 'numbered' category to getFilteredRoster type + case with the 4 ids.
- [ ] E's assembly-handoff items (files it doesn't own) — read E's handoff.
- [ ] Full tsc --noEmit on stage tree with stubs (supabase, firebase, ThreePreview, AgentBehaviorRepository, ArenaCustomizer needs motion/react, MovesetBrowser deps).
- [ ] Harness: add MovesetBrowser + CreationSuite routes (with stubs), screenshot, compare vs moveset-menu.jpg + caw-main.jpg.
- [ ] Re-check Bannon main head (was c1fba777, then 985e8b99 canon commit — verify current).
- [ ] Create branch wwe2k-wireup from current main head (approval card #1).
- [ ] Snapshot-push stage/ to the branch (approval card #2). Record sync in stage.muse-github-snapshot-sync.json. DO NOT merge.
- [ ] Final report to parent (plain language): what was built per piece, branch, what still needs game-file downloads (2K content, WWE arenas, 4 GLB binary copies), decisions needed (C's invented JUKEBOX ids, E's unconfirmed arena mappings, D's model attach wiring).

## Known open items for the report
- C's 3 invented JUKEBOX track ids (hero_rise, monster_stomp, showman_funk) need real tracks or renaming.
- B's pose/mask IDs are guesses (pose_idle/taunt/flex/entrance, mask_luchador/skull/hood) — no engine list to check against.
- Personas store movesetId; per-persona moveset editing not wired yet.
- HUD2K built; wiring into GameClient is a documented follow-up.
- The 4 GLB binaries (~547 KB) cannot go through the connector — parent handles the copy from wrestling-game/models/wwf-no-mercy/ to Bannon assets/models/dropins/ (UPPERCASE names: PERK_SPANGLED.glb, STONE_CORE.glb, O_GODD_DAMME.glb, WILDEBEEST.glb), then auto-rig via batch_rerig.py --dropins.
- Unreal .cpp/.h pair pattern-matched, not compiled (no UE toolchain in sandbox).
