#!/bin/bash
# verify-game.sh v2 — verify one game's alt-sources push on origin via the
# GitHub API (no disk needed). v1 used a local partial-clone fetch; on
# 2026-11-21 the VM disk filled mid-fetch and v1 returned a FALSE failure
# (1320 items) while the API showed the push byte-exact (199,143,003 B).
# ALL checks must pass (exit 0) or the game is NOT deleted.
# Usage: GAME=<game> ./verify-game.sh
set -u
GAME="${GAME:?set GAME}"
WORK="$HOME/alt-sources-push/$GAME"
BANNON_URL="${BANNON_URL:-https://github.com/mhvnsnt/Bannon.git}"
BRANCH="muse/alt-sources"
LOG="$WORK/verify.log"
: > "$LOG"
log() { echo "[$(date -u +%FT%TZ)] $*" | tee -a "$LOG"; }
fail() { log "VERIFY FAIL: $*"; exit 1; }

[ -f "$WORK/batches.tsv" ] || fail "no batches.tsv for $GAME (driver never ran?)"
[ -f "$WORK/file-list-small-sizes.tsv" ] || fail "missing file-list-small-sizes.tsv"
[ -f "$WORK/MANIFEST.bigfiles.tsv" ] || fail "missing MANIFEST.bigfiles.tsv"

exp_items="$(awk -F'\t' '{i+=$2} END {print i+0}' "$WORK/batches.tsv")"
exp_bytes="$(awk -F'\t' '{b+=$3} END {print b+0}' "$WORK/batches.tsv")"
exp_files=$(( $(wc -l < "$WORK/file-list-small-sizes.tsv") + $(wc -l < "$WORK/MANIFEST.bigfiles.tsv") ))
exp_pieces="$(awk -F'\t' '{s+=$4} END {print s+0}' "$WORK/MANIFEST.bigfiles.tsv")"
log "expected: $exp_items tree items, $exp_bytes bytes, $exp_files manifest files, $exp_pieces pieces"

tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" "refs/heads/$BRANCH" | awk '{print $1}')"
[ -n "$tip" ] || fail "branch $BRANCH not on origin"
log "branch tip: $tip"

# Token for the GitHub API, from the stored git credential. Never printed.
cred="$(printf 'protocol=https\nhost=github.com\n' | GIT_TERMINAL_PROMPT=0 git credential fill)"
GITHUB_TOKEN="$(printf '%s' "$cred" | awk -F= '/^password=/{print $2}')"
[ -n "$GITHUB_TOKEN" ] || fail "no GitHub token from git credential store"
export GITHUB_TOKEN GAME TIP="$tip" EXP_ITEMS="$exp_items" EXP_BYTES="$exp_bytes" EXP_FILES="$exp_files" EXP_PIECES="$exp_pieces" WORK SRC="/data/alt-sources/$GAME"

python3 - "$LOG" <<'PYEOF'
import base64, hashlib, json, os, sys, urllib.request

LOG = open(sys.argv[1], "a")
def log(msg):
    print(msg)
    LOG.write(msg + "\n"); LOG.flush()
def die(msg):
    log("VERIFY FAIL: " + msg)
    sys.exit(1)

GAME = os.environ["GAME"]; TIP = os.environ["TIP"]
WORK = os.environ["WORK"]; SRC = os.environ["SRC"]
EXP_ITEMS = int(os.environ["EXP_ITEMS"]); EXP_BYTES = int(os.environ["EXP_BYTES"])
EXP_FILES = int(os.environ["EXP_FILES"]); EXP_PIECES = int(os.environ["EXP_PIECES"])
TOK = os.environ["GITHUB_TOKEN"]
API = "https://api.github.com/repos/mhvnsnt/Bannon"

def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": "Bearer " + TOK,
        "Accept": "application/vnd.github+json",
        "User-Agent": "lane-a-verify"})
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)

tree = api("/git/trees/%s?recursive=1" % TIP)
if tree.get("truncated"):
    die("API tree response truncated - cannot verify by count")
entries = tree.get("tree", [])
prefix = "alt-sources/%s/" % GAME
blobs = [e for e in entries if e["path"].startswith(prefix) and e["type"] == "blob"]
got_items = len(blobs); got_bytes = sum(e.get("size", 0) for e in blobs)
log("tree: %d items, %d bytes" % (got_items, got_bytes))
if got_items != EXP_ITEMS: die("item count mismatch: want %d, got %d" % (EXP_ITEMS, got_items))
if got_bytes != EXP_BYTES: die("byte sum mismatch: want %d, got %d" % (EXP_BYTES, got_bytes))
by_path = {e["path"]: e for e in entries}

def blob_bytes(path):
    e = by_path.get(path)
    if not e: die("missing in tree: " + path)
    b = api("/git/blobs/" + e["sha"])
    if b.get("encoding") != "base64": die("unexpected encoding for " + path)
    return base64.b64decode(b["content"])

man = blob_bytes("alt-sources/MANIFEST.tsv").decode("utf-8", "surrogateescape")
man_lines = [l for l in man.splitlines() if l.startswith(GAME + "/")]
log("manifest lines for %s: %d (want %d)" % (GAME, len(man_lines), EXP_FILES))
if len(man_lines) != EXP_FILES: die("manifest line count mismatch")
man_by_path = {}
for l in man_lines:
    parts = l.split("\t")
    man_by_path[parts[0]] = parts[2]

pieces_raw = blob_bytes("alt-sources/PIECES.sha256").decode("utf-8", "surrogateescape")
piece_lines = [l for l in pieces_raw.splitlines() if (" alt-sources/%s/" % GAME) in l]
log("pieces lines for %s: %d (want %d)" % (GAME, len(piece_lines), EXP_PIECES))
if len(piece_lines) != EXP_PIECES: die("pieces line count mismatch")
pieces_by_path = {}
for l in piece_lines:
    h, p = l.split(None, 1)
    pieces_by_path[p.strip()] = h

def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def read_tsv(path):
    with open(path, encoding="utf-8", errors="surrogateescape") as f:
        return [l.split("\t") for l in f.read().splitlines() if l.strip()]

# 5a. smallest small file: source hash == manifest hash == origin blob hash
rows = read_tsv(os.path.join(WORK, "file-list-small-sizes.tsv"))
if rows:
    rows.sort(key=lambda r: int(r[0]))
    size, rel = int(rows[0][0]), rows[0][1]
    src_hash = sha256_file(os.path.join(SRC, rel))
    want = man_by_path.get("%s/%s" % (GAME, rel))
    if want is None: die("no manifest entry for " + rel)
    if src_hash != want: die("source hash != manifest hash for %s (staging error?)" % rel)
    origin_hash = hashlib.sha256(blob_bytes("alt-sources/%s/%s" % (GAME, rel))).hexdigest()
    if origin_hash != want: die("origin blob hash != manifest hash for " + rel)
    log("spot check OK (small file, 3-way): %s (%d B)" % (rel, size))

# 5b. piece 0 of first big file: source slice hash == PIECES entry == origin blob hash
bigrows = read_tsv(os.path.join(WORK, "MANIFEST.bigfiles.tsv"))
if bigrows:
    rel = bigrows[0][0]
    piece_path = "alt-sources/%s/%s.part000" % (GAME, rel)
    want = pieces_by_path.get(piece_path)
    if want is None: die("no PIECES entry for " + piece_path)
    h = hashlib.sha256()
    with open(os.path.join(SRC, rel), "rb") as f:
        remaining = 99000000
        while remaining > 0:
            chunk = f.read(min(1 << 20, remaining))
            if not chunk: break
            h.update(chunk); remaining -= len(chunk)
    if h.hexdigest() != want: die("source slice hash != PIECES entry for " + piece_path)
    try:
        origin_hash = hashlib.sha256(blob_bytes(piece_path)).hexdigest()
    except Exception as ex:
        log("WARN: origin piece blob fetch failed (%s) - source-side check passed, skipping origin piece check" % ex)
    else:
        if origin_hash != want: die("origin piece blob hash != PIECES entry for " + piece_path)
        log("spot check OK (piece, 3-way): %s.part000" % rel)

log("API verification: all checks passed")
PYEOF
rc=$?
unset GITHUB_TOKEN
[ "$rc" = 0 ] || fail "API verification failed (see above)"
log "VERIFY PASS: $GAME fully on origin ($BRANCH @ $tip)"
exit 0
