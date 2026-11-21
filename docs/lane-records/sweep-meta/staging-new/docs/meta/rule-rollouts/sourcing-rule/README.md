# Sourcing-rule rollout

Rule: if a game isn't on Steam, get it from anywhere else. Rolled out
2026-11-19 as `AGENTS.md` updates + PRs across the game repos.

## Files

- `write_sourcing_rule.py` — the script that wrote the rule into each
  repo's `AGENTS.md` (PRs only, no direct main pushes).
- `results-all.json` — per-repo results with PR links. Bannon:
  [PR #113](https://github.com/mhvnsnt/Bannon/pull/113) (western-heart's
  copy went into existing PR #1768).
- `results0–3.json` / `results0–3.jsonl` — per-chunk results (4 chunks).
- `targets.json`, `chunk0–3.json` — the repo target lists.
- `test-results.json`, `test-targets.json` — the dry run.

Source workdir: `~/workspace/sourcing-rule-repos/`.
