#!/bin/bash
# Git credential helper for the Bannon repo: reads the PAT from the
# MPersona scaffold .env at runtime. Never prints or stores the token.
TOKEN=$(python3 -c "print([l.split('=',1)[1].strip().strip(chr(34)).strip(chr(39)) for l in open('/home/hatch/workspace/mpersona-scaffold/.env') if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0])")
echo "username=x-access-token"
echo "password=$TOKEN"
