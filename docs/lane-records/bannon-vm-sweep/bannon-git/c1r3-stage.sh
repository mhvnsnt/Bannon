#!/bin/bash
# Stage the C1 landing set into /home/ubuntu/c1r3-stage (repo-path layout) + gitleaks scan.
# NO commit, NO push — review output first.
exec > /home/ubuntu/sweep-work/c1r3-stage.txt 2>&1
STAGE=/home/ubuntu/c1r3-stage
rm -rf "$STAGE"; mkdir -p "$STAGE"
: > /home/ubuntu/sweep-work/c1r3-manifest.tsv
add() { # add <src> <repo-path>
  src="$1"; rp="$2"
  mkdir -p "$STAGE/$(dirname "$rp")"
  cp "$src" "$STAGE/$rp"
  printf '%s\t%s\t%s\n' "$rp" "$src" "$(stat -c %s "$src")" >> /home/ubuntu/sweep-work/c1r3-manifest.tsv
}
# A. easymoves handoff doc
add /home/ubuntu/bannon-easymoves/docs/handoff/web-upgrade-easymoves.md docs/handoff/web-upgrade-easymoves.md
# B. gamefeel dist evidence (dedupe; all 9)
sort -u /home/ubuntu/sweep-work/c1r3-gamefeel-dist.unlanded | while IFS= read -r f; do
  rel="${f#/home/ubuntu/gamefeel/dist/playtest/}"
  add "$f" "docs/evidence/vm-sweep-c1-2026-11-21/gamefeel/$rel"
done
# C. playtest logs + tools (dedupe; skip package.json/lock)
sort -u /home/ubuntu/sweep-work/c1r3-playtest-logs.unlanded | while IFS= read -r f; do
  base=$(basename "$f")
  case "$base" in package.json|package-lock.json) echo "SKIP trivial: $f";; *) 
    case "$f" in
      /home/ubuntu/bannon-playtest/tools/harness/*) add "$f" "tools/harness/$base";;
      *) add "$f" "docs/evidence/vm-sweep-c1-2026-11-21/playtest-ropefix/logs/$base";;
    esac;;
  esac
done
# D. playtest-dist PNGs + JSONs only (skip webm)
grep -v '\.webm$' /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded | while IFS= read -r f; do
  rel="${f#/home/ubuntu/bannon-playtest/dist/playtest/}"
  add "$f" "docs/evidence/vm-sweep-c1-2026-11-21/playtest-hosting/$rel"
done
# README
cat > "$STAGE/docs/evidence/vm-sweep-c1-2026-11-21/README.md" << 'RMEOF'
# VM sweep C1 evidence — 2026-11-21

Landed by VM sweep Lane C1 (round 3) from Oracle VM dirs before deletion.
All files below were verified NOT on origin (blob-level promisor check) before landing.

- `gamefeel/` — game-feel gate + diag playtest reports and frames from `/home/ubuntu/gamefeel/dist/playtest/` (Nov 20 runs).
- `playtest-ropefix/logs/` — rope/rapier probe logs + JSONs from `/home/ubuntu/bannon-playtest/` (gore-ropefix verification runs).
- `playtest-hosting/` — hosting playtest screenshots (PNG) + run JSONs from `/home/ubuntu/bannon-playtest/dist/playtest/` (9 runs, Nov 20).
- `tools/harness/probe_*.cjs` (repo root `tools/harness/`) — the 8 rope/rapier probe scripts from `/home/ubuntu/bannon-playtest/tools/harness/`.
- `docs/handoff/web-upgrade-easymoves.md` (repo root `docs/handoff/`) — easy-moves v2 handoff from `/home/ubuntu/bannon-easymoves/`.

NOT landed (intentional):
- 23 `.webm` Playwright video captures from the hosting playtest runs (~326 MB) — same runs as the PNGs/JSONs above; regenerable by re-running the harness. Deleted with the VM dir.
- `package.json` / `package-lock.json` scaffolding from the VM workdirs (trivial, regenerable).
- `node_modules/`, `dist/` build output, `__pycache__` bytecode (deleted, regenerable).
RMEOF
printf '%s\t%s\t%s\n' "docs/evidence/vm-sweep-c1-2026-11-21/README.md" "(generated)" "$(stat -c %s "$STAGE/docs/evidence/vm-sweep-c1-2026-11-21/README.md")" >> /home/ubuntu/sweep-work/c1r3-manifest.tsv
echo "== manifest lines: $(wc -l < /home/ubuntu/sweep-work/c1r3-manifest.tsv)"
echo "== stage size:"; du -sh "$STAGE"
echo "== largest 10 staged files:"; find "$STAGE" -type f -exec ls -la {} \; | sort -k5 -n -r | head -10 | awk '{print $5, $9}'
echo "== any file >99MB?:"; find "$STAGE" -type f -size +99000000c | wc -l
echo "== gitleaks version:"; /home/ubuntu/bin/gitleaks version 2>&1 | head -2
echo "== gitleaks scan (staging dir, no-git):"
/home/ubuntu/bin/gitleaks detect --source "$STAGE" --no-git --exit-code 0 --report-format json --report-path /home/ubuntu/sweep-work/c1r3-gitleaks.json 2>&1 | tail -15
echo "== gitleaks findings count:"; python3 -c "import json; d=json.load(open('/home/ubuntu/sweep-work/c1r3-gitleaks.json')); print(len(d)); [print(x.get('RuleID'), x.get('File'), x.get('StartLine')) for x in d[:20]]" 2>&1
echo "== done"
