# Rule rollouts

Mars's standing rules, pushed as `AGENTS.md` updates + PRs across all his
repos so every agent knows them. Each rollout directory holds the script
that did the writing, the worklog, and the per-repo results (with PR links).

| Rollout | Rule (short) | Mars ordered | Bannon PR |
|---|---|---|---|
| `pre-decoded-first/` | Before decoding anything from scratch, get the pre-decoded / already-done version first. | 2026-11-20 ~08:38 | Game-side rollout is a separate lane (61 PRs); this dir is the non-game rollout record. |
| `pre-made-parts-first/` | Don't hand-build what already exists and works well; work FROM the pre-made part. (Expanded form of pre-decoded-first, same morning.) | 2026-11-20 | [#164](https://github.com/mhvnsnt/Bannon/pull/164) |
| `sourcing-rule/` | If it isn't on Steam, get it from anywhere else. | 2026-11-19 | [#113](https://github.com/mhvnsnt/Bannon/pull/113) |

Rule text is verbatim from Mars, authorized for repo files. No other rules
were added by these rollouts.
