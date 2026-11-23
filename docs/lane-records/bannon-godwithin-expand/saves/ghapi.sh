#!/bin/bash
# usage: ghapi.sh <api-path> [output-file]
set -e
TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '\r\n"'"'")
curl -sS -H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" "https://api.github.com$1" ${2:+-o "$2"}
