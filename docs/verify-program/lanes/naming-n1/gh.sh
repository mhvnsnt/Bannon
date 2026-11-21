#!/bin/bash
export GH_TOKEN=$(python3 -c "
with open('/home/hatch/workspace/mpersona-scaffold/.env') as f:
    for line in f:
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            print(line.strip().split('=',1)[1].strip().strip('\"').strip(chr(39)))
")
exec gh "$@"
