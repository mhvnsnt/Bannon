#!/bin/bash
# GitHub API helper — token extracted from .env by key only, never printed.
set -e
TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '\r\n"')
[ -n "$TOKEN" ] || { echo "TOKEN MISSING" >&2; exit 1; }
AUTH="Authorization: Bearer $TOKEN"
API="https://api.github.com"
gh_get() { curl -s -H "$AUTH" -H "Accept: application/vnd.github+json" "$API$1"; }
gh_post() { curl -s -X POST -H "$AUTH" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" --data-binary "@$2" "$API$1"; }
gh_patch() { curl -s -X PATCH -H "$AUTH" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" --data-binary "@$2" "$API$1"; }
