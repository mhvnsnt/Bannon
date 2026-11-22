# Push records

Receipts from Muse's snapshot-sync pushes into this repo: each
`.muse-github-snapshot-sync.json` records the owner/repo/branch, the source
directory on the agent VM, the commit SHA(s), and the exact file paths each
push landed. The `.paths` files are the plain path lists those pushes were
built from.

These are provenance, not content: they exist so a later sweep can tell what
already landed and where, without guessing. Swept in by the repo sweep
(2026-11-20); the local originals lived at the top of `~/workspace/`.

| File | What it records |
|---|---|
| `bannon-arcade-push.muse-github-snapshot-sync.json` | 6 pushes to `muse/wrestling-arcade` — the `arcade/` site + handoff (14 files). Verified byte-identical 2026-11-20. |
| `bannon-canon-push.muse-github-snapshot-sync.json` | 2 pushes to `main` — `canon/godwithin/numbered_roster.md`. Verified byte-identical 2026-11-20. |
| `bannon-movelib-push.muse-github-snapshot-sync.json` | 1 push to `wwe2k-wireup` — `assets/moves/bannon_move_library.json` at 150 moves (commit `7cb6407e`). NOTE: the repo copy has since moved on to 175 moves (commit `e6bbc72c`, "144 to 175 full-pull") — the local staged copy is superseded, do not re-push it. |
| `bannon-arcade-push.paths` / `bannon-arcade-push2.paths` | Path lists for the arcade pushes. |
| `bannon-retarget-plan-push.paths` | Path list for `docs/AKI-RETARGET-PLAN.md` + `docs/TOKI2-SEMANTICS.md` — both verified byte-identical on `muse/web-upgrade` 2026-11-20 (no sync JSON exists for this push). |

The matching western-heart receipts live in that repo under the same path
(`docs/sweep/push-records/`).
