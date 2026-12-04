#!/bin/bash
# verify-origin-only.sh — re-verify a game whose VM source dir is already
# deleted: same API checks as verify-game.sh (tree counts, manifest lines,
# pieces lines) plus origin-blob-vs-manifest hash spot check, but NO source
# reads. Use only when a full 3-way VERIFY PASS already exists in verify.log.
# Usage: GAME=<game> ./verify-origin-only.sh
set -u
GAME="${GAME:?set GAME}"
WORK="$HOME/alt-sources-push/$GAME"
BANNON_URL="https://github.com/mhvnsnt/Bannon.git"
BRANCH="muse/alt-sources"
LOG="$WORK/verify-rerun.log"
: > "$LOG"
log() { echo "[$(date -u +%FT%TZ)] $*" | tee -a "$LOG"; }
fail() { log "VERIFY FAIL: $*"; exit 1; }
[ -f "$WORK/batches.tsv" ] || fail "no batches.tsv"
[ -f "$WORK/file-list-small-sizes.tsv" ] || fail "missing file-list-small-sizes.tsv"
[ -f "$WORK/MANIFEST.bigfiles.tsv" ] || fail "missing MANIFEST.bigfiles.tsv"
exp_items="$(awk -F"\t" "{i+=\$2} END {print i+0}" "$WORK/batches.tsv")"
exp_bytes="$(awk -F"\t" "{b+=\$3} END {print b+0}" "$WORK/batches.tsv")"
exp_files=$(( $(wc -l < "$WORK/file-list-small-sizes.tsv") + $(wc -l < "$WORK/MANIFEST.bigfiles.tsv") ))
exp_pieces="$(awk -F"\t" "{s+=\$4} END {print s+0}" "$WORK/MANIFEST.bigfiles.tsv")"
log "expected: $exp_items tree items, $exp_bytes bytes, $exp_files manifest files, $exp_pieces pieces"
tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" "refs/heads/$BRANCH" | awk "{print \$1}")"
[ -n "$tip" ] || fail "branch $BRANCH not on origin"
log "branch tip: $tip"
cred="$(printf "protocol=https\nhost=github.com\n" | GIT_TERMINAL_PROMPT=0 git credential fill)"
GITHUB_TOKEN="$(printf "%s" "$cred" | awk -F= "/^password=/{print \$2}")"
[ -n "$GITHUB_TOKEN" ] || fail "no GitHub token from git credential store"
export GITHUB_TOKEN GAME TIP="$tip" EXP_ITEMS="$exp_items" EXP_BYTES="$exp_bytes" EXP_FILES="$exp_files" EXP_PIECES="$exp_pieces" WORK
python3 - "$LOG" << "PYEOF"
import base64, hashlib, json, os, sys, urllib.request
LOG = open(sys.argv[1], "a")
def log(msg):
    print(msg); LOG.write(msg + "\n"); LOG.flush()
def die(msg):
    log("VERIFY FAIL: " + msg); sys.exit(1)
GAME = os.environ["GAME"]; TIP = os.environ["TIP"]; WORK = os.environ["WORK"]
EXP_ITEMS = int(os.environ["EXP_ITEMS"]); EXP_BYTES = int(os.environ["EXP_BYTES"])
EXP_FILES = int(os.environ["EXP_FILES"]); EXP_PIECES = int(os.environ["EXP_PIECES"])
TOK = os.environ["GITHUB_TOKEN"]
API = "https://api.github.com/repos/mhvnsnt/Bannon"
def api(path):
    req = urllib.request.Request(API + path, headers={"Authorization": "Bearer " + TOK, "Accept": "application/vnd.github+json", "User-Agent": "lane-a-verify"})
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)
tree = api("/git/trees/%s?recursive=1" % TIP)
if tree.get("truncated"): die("API tree response truncated")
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
rows = []
with open(os.path.join(WORK, "file-list-small-sizes.tsv"), encoding="utf-8", errors="surrogateescape") as f:
    for l in f.read().splitlines():
        if l.strip(): rows.append(l.split("\t"))
if rows:
    rows.sort(key=lambda r: int(r[0]))
    rel = rows[0][1]
    want = man_by_path.get("%s/%s" % (GAME, rel))
    if want is None: die("no manifest entry for " + rel)
    origin_hash = hashlib.sha256(blob_bytes("alt-sources/%s/%s" % (GAME, rel))).hexdigest()
    if origin_hash != want: die("origin blob hash != manifest hash for " + rel)
    log("spot check OK (origin blob vs manifest): %s" % rel)
log("API verification (origin-only): all checks passed")
PYEOF
rc=$?
unset GITHUB_TOKEN
[ "$rc" = 0 ] || fail "API verification failed (see above)"
log "VERIFY PASS (origin-only): $GAME fully on origin ($BRANCH @ $tip)"
exit 0
