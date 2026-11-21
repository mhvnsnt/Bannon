#!/bin/bash
# Bannon - first Steam login + Wrestling Empire download (the login test, ~200 MB).
# Mars runs this himself in the ttyd web terminal and types his own credentials.
# No username or password is stored anywhere in this script.
set -u

echo "=================================================================="
echo " Bannon Steam login - Wrestling Empire (login test, about 200 MB)"
echo "=================================================================="
echo
echo "You will be asked for:"
echo "  1. Your Steam LOGIN name (not your display name)."
echo "  2. Your Steam password."
echo "     Your password will NOT show on screen as you type. That is normal."
echo "  3. Steam Guard: approve the sign-in in the Steam app on your phone,"
echo "     or type the 5-letter code from the app when asked."
echo
echo "This downloads Wrestling Empire (about 200 MB). It is the login test -"
echo "if the login fails, nothing big is lost. If it fails, wait 30 minutes"
echo "before trying again (too many failed logins can lock the account)."
echo

read -r -p "Steam username: " STEAM_USER
echo
mkdir -p /data/steam/wrestling-empire
cd "$HOME/depotdownloader" || { echo "DepotDownloader folder not found!"; exit 1; }

./DepotDownloader -app 1620340 -os windows -osarch 64 -username "$STEAM_USER" \
  -remember-password -dir /data/steam/wrestling-empire

echo
echo "Done. If it downloaded, the login is saved - later downloads run from"
echo "this same folder will not ask for your password or Steam Guard again."
