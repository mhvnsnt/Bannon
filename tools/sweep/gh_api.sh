#!/bin/bash
# gh_api.sh — GitHub API via curl using the PAT from mpersona-scaffold/.env.
# The token is read at runtime and NEVER printed. Usage:
#   ./gh_api.sh GET /repos/mhvnsnt/Bannon/pulls/129
#   ./gh_api.sh GET /repos/mhvnsnt/Bannon/contents/docs/FILE?ref=BRANCH
#   ./gh_api.sh POST /repos/mhvnsnt/Bannon/pulls @body.json
set -euo pipefail
TOKEN=$(grep -m1 '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '\r\n"'"'"' ')
[ -n "$TOKEN" ] || { echo "no token in .env" >&2; exit 1; }
METHOD="$1"; PATH_Q="$2"; BODY="${3:-}"
ARGS=(-sS -H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28")
if [ -n "$BODY" ]; then
  if [[ "$BODY" == @* ]]; then ARGS+=(-d @"${BODY#@}"); else ARGS+=(-d "$BODY"); fi
fi
curl "${ARGS[@]}" -X "$METHOD" "https://api.github.com${PATH_Q}"
