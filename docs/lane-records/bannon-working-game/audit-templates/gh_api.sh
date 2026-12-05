#!/bin/bash
# Minimal GitHub API helper: loads token from .env, never prints it.
# Usage: gh_api.sh <METHOD> <path> [extra gh api args...]
set -euo pipefail
TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '\r\n"')
export GH_TOKEN="$TOKEN"
METHOD="${1:-GET}"; PATH="$2"; shift 2
/usr/bin/gh api -X "$METHOD" "$PATH" "$@"
