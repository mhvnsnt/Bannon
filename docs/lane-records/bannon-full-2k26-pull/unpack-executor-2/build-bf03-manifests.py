#!/usr/bin/env python3
"""build-bf03-manifests.py — prepare the bf03 remainder push (lane k5).

Runs ON the Oracle VM after pull-bf03-remainder.sh + decode-bf03-jsfb.py
complete. Builds (following lane (k)'s build-bf01-manifests.py pattern):
  - bf03 .mcd handoff doc (227 paths) + bf03 .clips handoff doc (290 paths)
    from the pull script's .txt handoffs
  - bf03-jsfb README (counts, sizes, file_id breakdown, scope notes)
  - ONE TSV manifest for api_push_vm.py (same dest paths in both repos):
      2,796 raw .jsfb -> assets/reference/wwe2k26/bf03-jsfb/raw/<rel>
      decoded JSONs  -> assets/reference/wwe2k26/bf03-jsfb/decoded/<rel>.dump.json
      (decoded files over --max-blob-mb are EXCLUDED — blob API 422s above
      ~99 MB, brief caps pieces at 25 MB — and listed as staged-on-VM only)
  - PR body file

Landing scope (bf01 precedent): .jsfb raw+decoded + handoff docs land in the
repos. .clips (1.39 GB), .mcd (96 MB), .dds (861 MB) and rest stay STAGED on
the VM for their owner lanes (clips program (c), models (b), textures) —
the handoff docs point at them. Two-repo order: the same files land in
Bannon (muse/web-upgrade) AND WWE-2k-repo (main).

Usage: python3 build-bf03-manifests.py [--max-decoded-gb 0] [--max-blob-mb 25]
         [--cak-sha <hex>]
Writes: /data/2k/extracted/bf03-{mcd,clips}-handoff.md,
        /data/2k/extracted/bf03-jsfb-README.md,
        /data/2k/extracted/bf03-manifest.tsv,
        /data/2k/extracted/pr-k5-bf03.md
"""
import argparse, json, os
from collections import Counter

EXTRACTED = "/data/2k/extracted"
SUBSETS = "/data/2k/extracted/2k26-subsets/bakedfile03"
DECODED = "/data/2k/extracted/2k26-subsets/bakedfile03-jsfb-decoded"
MCD_TXT = os.path.join(EXTRACTED, "k4-bf03-mcd-handoff.txt")
CLIPS_TXT = os.path.join(EXTRACTED, "k4-bf03-clips-handoff.txt")
SEL_MCD = os.path.join(EXTRACTED, "sel-bf03-mcds.json")
SEL_CLIPS = os.path.join(EXTRACTED, "sel-bf03-clips.json")
SEL_JSFB = os.path.join(EXTRACTED, "sel-bf03-jsfb.json")
MANIFEST_JSON = os.path.join(DECODED, "manifest.json")

def load_sel(path):
    return json.load(open(path))["files"]

def handoff_paths(txt):
    lines = open(txt).read().splitlines()
    return [l for l in lines if not l.startswith("#") and l.strip()]

def top_folder(vm_path):
    rel = vm_path.split("/2k26-subsets/bakedfile03/")[1]
    return rel.split("/")[0], rel

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--max-decoded-gb", type=float, default=0,
                    help="cap on total decoded bytes landed (0 = no cap)")
    ap.add_argument("--max-blob-mb", type=float, default=25)
    ap.add_argument("--cak-sha", default="")
    args = ap.parse_args()
    max_blob = int(args.max_blob_mb * 1_000_000)
    max_decoded = int(args.max_decoded_gb * 1e9) if args.max_decoded_gb else 0

    # ---------- .mcd handoff ----------
    mcd_paths = handoff_paths(MCD_TXT)
    assert len(mcd_paths) == 227, f"expected 227 .mcd paths, got {len(mcd_paths)}"
    mcd_pulled = set(load_sel(SEL_MCD))
    assert len(mcd_pulled) == 107
    mcd_by_top = Counter(); mcd_pulled_n = 0
    for p in mcd_paths:
        top, rel = top_folder(p)
        mcd_by_top[top] += 1
        if rel in mcd_pulled:
            mcd_pulled_n += 1
    assert mcd_pulled_n == 107, f"pulled .mcd mismatch: {mcd_pulled_n} != 107"
    sha_note = (f"CAK sha256 {args.cak_sha[:8]}... verified, then deleted (streaming)"
                if args.cak_sha else
                "CAK size + FDIR verified by the pull script, then deleted (streaming)")
    mcd_md = os.path.join(EXTRACTED, "bf03-mcd-handoff.md")
    with open(mcd_md, "w") as f:
        f.write("# bf03 .mcd handoff — lane (k5), 2026-11-22\n\n")
        f.write("Source: bakedfile03.cak re-extracted from fg-01.bin (WWE 2K26 "
                "[FitGirl HV Repack] v1.06) on bannon-oracle-vm; " + sha_note + ".\n\n")
        f.write("Staged on the VM under `/data/2k/extracted/2k26-subsets/bakedfile03/`.\n\n")
        f.write("**Owners:** models lane (b) for `Characters/*` (96, already "
                "converted, PR #320); belts (87) have NO owner yet — 29 belts x "
                "Cutscene/Default/Ladder; Props (20 new + 21 already staged) go "
                "to the weapons lane. This lane does NOT convert .mcds.\n\n")
        f.write(f"**Counts:** 227 total = 120 already staged + 107 pulled by "
                f"lane (k5) (Belts 87, Props 20).\n\n")
        f.write("By top folder: " + ", ".join(f"{k} {v}" for k, v in sorted(mcd_by_top.items())) + ".\n\n")
        f.write("## Staged paths (VM)\n\n```\n" + "\n".join(mcd_paths) + "\n```\n")
    print(f"mcd handoff md: {len(mcd_paths)} paths, pulled {mcd_pulled_n}")

    # ---------- .clips handoff ----------
    clips_paths = handoff_paths(CLIPS_TXT)
    assert len(clips_paths) == 290, f"expected 290 .clips paths, got {len(clips_paths)}"
    clips_pulled = set(load_sel(SEL_CLIPS))
    assert len(clips_pulled) == 228
    clips_by_top = Counter(); clips_pulled_n = 0
    for p in clips_paths:
        top, rel = top_folder(p)
        clips_by_top[top] += 1
        if rel in clips_pulled:
            clips_pulled_n += 1
    assert clips_pulled_n == 228, f"pulled .clips mismatch: {clips_pulled_n} != 228"
    clips_md = os.path.join(EXTRACTED, "bf03-clips-handoff.md")
    with open(clips_md, "w") as f:
        f.write("# bf03 .clips handoff — lane (k5), 2026-11-22\n\n")
        f.write("Source: bakedfile03.cak re-extracted from fg-01.bin (WWE 2K26 "
                "[FitGirl HV Repack] v1.06) on bannon-oracle-vm; " + sha_note + ".\n\n")
        f.write("Staged on the VM under `/data/2k/extracted/2k26-subsets/bakedfile03/`.\n\n")
        f.write("**Owners:** clips program lane (c) — AnimIT conversion input "
                "(branch `muse/full-2k26-clips-bank` holds the 5,263 converted "
                "skeleton clips). This lane does NOT convert .clips.\n\n")
        f.write(f"**Counts:** 290 total = 62 already staged (in the clip-map) + "
                f"228 pulled by lane (k5) (~190 MotionArea + ~38 animbanks). "
                f"3,310 clips were blocked on 'bank not extracted' — unblocked "
                f"by this pull.\n\n")
        f.write("By top folder: " + ", ".join(f"{k} {v}" for k, v in sorted(clips_by_top.items())) + ".\n\n")
        f.write("## Staged paths (VM)\n\n```\n" + "\n".join(clips_paths) + "\n```\n")
    print(f"clips handoff md: {len(clips_paths)} paths, pulled {clips_pulled_n}")

    # ---------- .jsfb raw + decoded ----------
    jsfb_rels = load_sel(SEL_JSFB)
    assert len(jsfb_rels) == 2796, f"expected 2796 jsfb, got {len(jsfb_rels)}"
    dec_manifest = {m["rel"]: m for m in json.load(open(MANIFEST_JSON))}
    files = []  # (local, repo)
    raw_bytes = 0
    for rel in jsfb_rels:
        raw = os.path.join(SUBSETS, rel)
        assert os.path.exists(raw), f"missing raw {raw}"
        raw_bytes += os.path.getsize(raw)
        files.append((raw, f"assets/reference/wwe2k26/bf03-jsfb/raw/{rel}"))
    dec_bytes = 0; dec_n = 0; excluded = []
    dec_errs = []; over_cap = []
    for rel in jsfb_rels:
        m = dec_manifest.get(rel)
        dec = os.path.join(DECODED, rel + ".dump.json")
        if not m:
            dec_errs.append(rel)
            continue
        if m.get("over_cap"):
            over_cap.append(rel)
            continue
        if m.get("error") or not os.path.exists(dec):
            dec_errs.append(rel)
            continue
        sz = os.path.getsize(dec)
        if sz > max_blob:
            excluded.append((rel, sz, "over-25MB-blob-cap"))
            continue
        if max_decoded and dec_bytes + sz > max_decoded:
            excluded.append((rel, sz, "over-decoded-budget"))
            continue
        dec_bytes += sz; dec_n += 1
        files.append((dec, f"assets/reference/wwe2k26/bf03-jsfb/decoded/{rel}.dump.json"))
    print(f"jsfb: {len(jsfb_rels)} raw ({raw_bytes/1e9:.2f} GB), "
          f"{dec_n} decoded landed ({dec_bytes/1e9:.2f} GB), "
          f"{len(excluded)} decoded excluded, {len(over_cap)} over-cap "
          f"(survey only), {len(dec_errs)} decode errors")

    # README
    fid_counts = Counter(m.get("file_id") for m in dec_manifest.values() if not m.get("error"))
    readme = os.path.join(EXTRACTED, "bf03-jsfb-README.md")
    with open(readme, "w") as f:
        f.write("# 2K26 bf03 remainder .jsfb files\n\n")
        f.write("The 2,796 `.jsfb` files pulled from `bakedfile03.cak` in the "
                "bf03 remainder pull (FitGirl v1.06 re-extract, lane (k5), "
                "2026-11-22). Together with the 2,670 already staged, bf03 now "
                "holds 5,466 .jsfb on the VM (2 catalog entries are external "
                "refs, unpullable).\n\n")
        f.write(f"- `raw/` — the 2,796 original .jsfb files ({raw_bytes/1e9:.2f} GB).\n")
        f.write(f"- `decoded/` — FlatBuffers dumps via `tools/jsfb_dump.py` "
                f"(lane (f)'s decoder, PR #325): {dec_n} files "
                f"({dec_bytes/1e9:.2f} GB).\n\n")
        f.write("file_id breakdown (decoded set): " +
                ", ".join(f"{k or '?'} {v}" for k, v in fid_counts.most_common(12)) + ".\n\n")
        if excluded:
            f.write(f"**Staged-only decoded files ({len(excluded)}):** decoded "
                    f"JSONs too large for the GitHub blob API (25 MB cap) or "
                    f"over the landing budget — decoded on the VM at "
                    f"`/data/2k/extracted/2k26-subsets/bakedfile03-jsfb-decoded/`, "
                    f"not in this PR:\n\n")
            for rel, sz, why in sorted(excluded, key=lambda x: -x[1])[:50]:
                f.write(f"- `{rel}` ({sz/1e6:.1f} MB, {why})\n")
            f.write("\n")
        if over_cap:
            f.write(f"**Over-cap decoded files ({len(over_cap)}):** their full "
                    f"dumps exceed the 25 MB blob cap (the largest project to "
                    f"~1.7 GB decoded) — no dump file is kept on the VM; a "
                    f"structural survey for each is in the full decode "
                    f"manifest (`manifest.json` in `bakedfile03-jsfb-decoded/` "
                    f"on the VM; the landed `decode-manifest.json` flags "
                    f"`has_survey` per file). "
                    f"Raw files land in `raw/` as usual:\n\n")
            for rel in sorted(over_cap)[:50]:
                f.write(f"- `{rel}`\n")
            f.write("\n")
        if dec_errs:
            f.write(f"**Decode errors ({len(dec_errs)}):** raw files land; "
                    f"their dumps failed in `jsfb_dump.py` (schema-less "
                    f"FlatBuffers walk — these files don't conform to its "
                    f"assumptions: behavior-tree binaries, CaeAdvanced "
                    f"cutscenes, and some UI screen files whose root vector "
                    f"overruns the buffer). No data is lost — the raw files "
                    f"are all in `raw/` for a future decoder pass. "
                    f"Per-file errors are in `decode-manifest.json` (this "
                    f"dir); full structural surveys are in `manifest.json` "
                    f"on the VM. Breakdown by top folder: " +
                    ", ".join(f"{k} {v}" for k, v in
                              Counter(r.split("/")[0] for r in dec_errs).most_common(12)) +
                    ".\n\n")
            for rel in dec_errs[:20]:
                f.write(f"- `{rel}`\n")
            f.write("\n")
    files.append((readme, "assets/reference/wwe2k26/bf03-jsfb/README.md"))
    files.append((mcd_md, "assets/reference/wwe2k26/bf03-mcd-handoff.md"))
    files.append((clips_md, "assets/reference/wwe2k26/bf03-clips-handoff.md"))
    # Decode manifest (per-file record: sizes, file_id, errors, surveys for
    # over-cap/error files). The FULL manifest is 404 MB (survey bodies) —
    # it stays on the VM; land a SLIM manifest (survey bodies stripped,
    # has_survey flag kept) that fits the 25 MB blob cap.
    slim = []
    n_survey = 0
    for rel in jsfb_rels:
        m = dec_manifest.get(rel, {})
        slim.append({
            "rel": rel,
            "raw_bytes": m.get("raw_bytes"),
            "decoded_bytes": m.get("decoded_bytes"),
            "records": m.get("records"),
            "file_id": m.get("file_id"),
            "error": m.get("error"),
            "over_cap": bool(m.get("over_cap")),
            "survey_error": m.get("survey_error"),
            "has_survey": "survey" in m,
        })
        n_survey += 1 if "survey" in m else 0
    slim_path = os.path.join(EXTRACTED, "bf03-decode-manifest-slim.json")
    json.dump(slim, open(slim_path, "w"), indent=1)
    manifest_size = os.path.getsize(slim_path)
    print(f"decode manifest (slim): {manifest_size/1e6:.1f} MB, "
          f"{n_survey} files with full surveys on the VM")
    assert manifest_size <= max_blob, (
        f"slim decode manifest {manifest_size} B exceeds the {max_blob} B blob cap")
    files.append((slim_path, "assets/reference/wwe2k26/bf03-jsfb/decode-manifest.json"))

    # TSV manifest (api_push_vm.py format: src TAB dest TAB size)
    tsv = os.path.join(EXTRACTED, "bf03-manifest.tsv")
    total = 0
    with open(tsv, "w") as f:
        for local, repo in files:
            sz = os.path.getsize(local)
            total += sz
            f.write(f"{local}\t{repo}\t{sz}\n")
    print(f"TSV manifest: {len(files)} files, {total/1e9:.2f} GB -> {tsv}")
    print(f"API estimate per repo: ~{len(files)} blob POSTs + ~"
          f"{len(set(os.path.dirname(r) for _, r in files))} tree POSTs + commit/ref/PR")

    pr_body = f"""2K26 bf03 remainder: .jsfb raw + decoded + .mcd/.clips handoffs (lane k5)

bakedfile03.cak re-extracted from fg-01.bin (FitGirl v1.06) on
bannon-oracle-vm; the 4,260-file remainder pulled + size-verified
(clips 228, mcds 107, jsfb 2,796, dds 788, rest 341). bf03 is now
7,781/7,800 on the VM (19 catalog entries are external refs, unpullable).

- assets/reference/wwe2k26/bf03-jsfb/ — the 2,796 remainder .jsfb files:
  raw/ ({raw_bytes/1e9:.2f} GB) + decoded/ FlatBuffers dumps via
  tools/jsfb_dump.py ({dec_n} files, {dec_bytes/1e9:.2f} GB).
  {len(excluded)} oversized decoded JSONs stay staged on the VM only
  (blob-API 25 MB cap; listed in the README).
- bf03-mcd-handoff.md — 227 staged .mcds (120 already + 107 pulled:
  Belts 87, Props 20). Belts have NO owner yet.
- bf03-clips-handoff.md — 290 staged .clips (62 already + 228 pulled),
  AnimIT conversion input for the clips program (lane c). This lane
  does NOT convert .clips or .mcds.

.clips (1.39 GB), .mcd, .dds (861 MB) and rest stay staged on the VM
for their owner lanes (bf01 precedent) — the handoff docs point at them.

Part of Mars's 100% unpack order (2026-11-22). Same files land in
WWE-2k-repo under the same paths (two-repo order).
"""
    open(os.path.join(EXTRACTED, "pr-k5-bf03.md"), "w").write(pr_body)
    print("PR body written: pr-k5-bf03.md")

if __name__ == "__main__":
    main()
