# DISK WARNING (from parent lane, 2026-11-22 ~07:30 — subagent.send is down, backend DB pool timeouts)

Headroom is much tighter than briefed: workspace measured ~141G logical vs the
~143G quota = only ~2G headroom left (not ~8G).

- Check the size of ANYTHING before you download it (especially the Nakamura
  2K23 port mod — if it is large, skip it and use the 2K22 .mdl from the repo).
- Stage minimal, delete intermediates as you go.
- If you hit EDQUOT (disk quota) errors, stop downloading and report it —
  do NOT delete other lanes' work to make room.
