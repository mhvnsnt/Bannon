# Pre-made-parts-first rollout

Mars (2026-11-20): "Don't hand-build what already exists and works well.
Before decoding, decrypting, reverse-engineering, or building anything from
scratch, go get the pre-made part from wherever it already exists and work
FROM it. ... Like building a machine: you don't build a battery or a cog
from scratch, you order the pre-made part and keep building."

This is the EXPANDED form of the pre-decoded-first rule, ordered the same
morning. Nothing had been pushed yet when the expansion arrived, so no
retroactive updates were needed.

## Files

- `write_predone_rule.py` — the script that wrote the rule into each repo's
  `AGENTS.md` (branch `docs/premade-parts-first`, PRs only, no direct main
  pushes).
- `results-all.json` — per-repo results with branch, commit, and PR link.
  Bannon: [PR #164](https://github.com/mhvnsnt/Bannon/pull/164).
- `results0–3.json` / `results0–3.jsonl` — per-chunk results (4 chunks).
- `targets.json`, `chunk0–3.json` — the repo target lists.
- `test-results.json`, `test-results.jsonl`, `test-targets.json` — the dry
  run before the real rollout.

Source workdir: `~/workspace/predone-rule-repos/`.
