#!/usr/bin/env python3
"""TeraBox password login -> ndus session cookie -> rclone.conf.

Prepared for the 2K upload (~/workspace/terabox-2k-move/). Runs ON the
Oracle VM, where the files and the staged rclone-extra binary live.

What it does:
  1. Logs into TeraBox with email + password via aioterabox
     (devbis/aioterabox 0.3.0, Apache-2.0 — pure-Python port of the
     terabox-api passport flow: prelogin -> RSA-encrypted password ->
     POST /passport/login -> session cookies).
  2. Prints proof it is the right account (display name, quota, VIP).
  3. Writes the ndus cookie into rclone.conf (chmod 600) for the staged
     rclone-extra Terabox backend, plus the full session to session.json
     (chmod 600) as a spare.
  4. Prints NOTHING secret: no password, no cookie values — only a
     fingerprint (ndus starts with "Y-", length).

Credentials arrive via environment (TB_EMAIL / TB_PASSWORD) or, if
TB_PASSWORD is unset, as the first line of stdin. NEVER pass them as
command-line arguments (visible in ps) and NEVER write them to a file.
The intended call passes the password through the Secure Vault flow
into the SSH command's stdin.

Exit codes:
  0  logged in, rclone.conf written
  2  usage error (no email/password supplied)
  3  login challenge not passable (TeraBox demanded an interactive
     captcha/"need verify" the library could not clear automatically)
  4  auth rejected (wrong password, or the account has no password —
     e.g. a Google-created account that never set one)
  5  network / unexpected error
"""

import asyncio
import json
import os
import stat
import sys

import aiohttp

from aioterabox.api import TeraboxClient
from aioterabox.exceptions import (
    TeraboxLoginChallengeRequired,
    TeraboxUnauthorizedError,
)

TBTOOLS = os.environ.get("TBTOOLS_DIR", "/dev/shm/tbtools")
RCLONE_CONF = os.environ.get(
    "RCLONE_CONF", os.path.join(TBTOOLS, "rclone.conf"))
SESSION_JSON = os.environ.get(
    "SESSION_JSON", os.path.join(TBTOOLS, "session.json"))


def get_password() -> str:
    pw = os.environ.get("TB_PASSWORD")
    if pw:
        return pw
    # Fall back to the first line of stdin (the Secure Vault path feeds
    # the password into the SSH command's stdin, never the command line).
    try:
        line = sys.stdin.readline()
    except Exception:
        line = ""
    return line.strip()


def write_private(path: str, content: str) -> None:
    fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
    try:
        os.write(fd, content.encode())
    finally:
        os.close(fd)
    os.chmod(path, 0o600)


async def main() -> int:
    email = os.environ.get("TB_EMAIL", "").strip()
    password = get_password()
    if not email or not password:
        print("usage: TB_EMAIL=<email> TB_PASSWORD=<password> "
              "python3 tb_login.py  (or feed the password on stdin)",
              file=sys.stderr)
        return 2

    async with aiohttp.ClientSession() as session:
        tb = TeraboxClient(session=session, email=email, password=password)
        try:
            cookies = await tb.login()
        except TeraboxLoginChallengeRequired:
            print("LOGIN BLOCKED: TeraBox demanded an interactive "
                  "verification ('need verify') that the library could "
                  "not clear automatically (8 simple-verify attempts). "
                  "Likely causes: datacenter IP flagged, or the account "
                  "needs a puzzle captcha. Fallback: tb-login-qr "
                  "(QR scan with the TeraBox app) — see "
                  "PASSWORD-LOGIN-PLAN.md §5.", file=sys.stderr)
            return 3
        except TeraboxUnauthorizedError as exc:
            print(f"LOGIN REJECTED: {exc}. Either the password is wrong "
                  f"or this account has no password set (a Google-created "
                  f"TeraBox account has no password until one is set via "
                  f"the Forgot Password flow). Do NOT retry blindly — "
                  f"repeated failures can temporarily lock the account.",
                  file=sys.stderr)
            return 4
        except Exception as exc:  # network / unexpected
            print(f"LOGIN ERROR: {type(exc).__name__}: {exc}",
                  file=sys.stderr)
            return 5

    if not cookies or not cookies.get("ndus"):
        print("LOGIN ERROR: login returned no ndus cookie.",
              file=sys.stderr)
        return 5

    ndus = cookies["ndus"]
    if not ndus.startswith("Y-"):
        print("WARNING: ndus does not start with 'Y-' — unexpected "
              "format, refusing to write config.", file=sys.stderr)
        return 5

    # Proof it is the right account (no secrets printed).
    display_name = tb.account.get("display_name", "?")
    try:
        async with aiohttp.ClientSession() as session2:
            tb2 = TeraboxClient(session=session2, email=email,
                                password=password)
            tb2._update_session(cookies)
            quota = await tb2.get_storage_quota()
            is_vip = await tb2.check_vip_status()
        total_gb = quota.get("total", 0) / (1024 ** 3)
        used_gb = quota.get("used", 0) / (1024 ** 3)
        print(f"logged in as: {display_name}")
        print(f"quota: {used_gb:.1f} GB used of {total_gb:.0f} GB "
              f"total | VIP: {is_vip}")
    except Exception as exc:  # quota check is nice-to-have, not fatal
        print(f"logged in as: {display_name} "
              f"(quota check skipped: {type(exc).__name__})")

    # Write the rclone config the staged rclone-extra backend consumes.
    os.makedirs(TBTOOLS, exist_ok=True)
    conf = ("[terabox]\n"
            "type = terabox\n"
            f"cookie = {ndus}\n"
            "upload_threads = 5\n")
    write_private(RCLONE_CONF, conf)
    # Full session as a spare (lets aioterabox resume without re-login;
    # useful if rclone-extra ever needs more than the bare ndus).
    write_private(SESSION_JSON, json.dumps(cookies, indent=2))

    print(f"ndus fingerprint: starts with 'Y-', length {len(ndus)}")
    print(f"wrote {RCLONE_CONF} (mode 600)")
    print(f"wrote {SESSION_JSON} (mode 600)")
    print("next: verify with rclone, then run run_all.sh "
          "(see PASSWORD-LOGIN-PLAN.md §8)")
    return 0


if __name__ == "__main__":
    sys.exit(asyncio.run(main()))
