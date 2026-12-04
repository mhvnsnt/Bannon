#!/bin/sh
# Git credential helper: username mhvnsnt, password = PAT from mpersona .env
case "$1" in
  *Username*) echo "mhvnsnt" ;;
  *) grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' /home/hatch/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '\r\n"' ;;
esac
