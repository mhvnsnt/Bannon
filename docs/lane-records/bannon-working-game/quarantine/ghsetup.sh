export GH_TOKEN=$(sed -n "s/^GITHUB_PERSONAL_ACCESS_TOKEN=//p" ~/workspace/mpersona-scaffold/.env | tr -d "\"")
