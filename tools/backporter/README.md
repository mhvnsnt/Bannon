# WWE2K26 Backporter — 2K26 → 2K25 converter (detourneme)

Windows desktop app (Python + Tkinter) that converts a WWE 2K26 custom
character mod folder into a WWE 2K25 folder — real skeleton rebinding via
headless Blender + the WWE2K_MDL addon, working hair grafting, and materials
rebuilt from known-good templates. Confirmed working in-game by the author
across multiple real characters.

For Bannon, the value is twofold: (1) the converter pipeline itself, and
(2) the bundled **generic WWE 2K25 `baseModel.mcd`** — a genuine, valid
`.mcd` + `.mtls` + `.hpl` reference set, the only real `.mcd` found anywhere
on GitHub by the hunt.

- **Version:** repo snapshot 2026-11-22 (single release `latest`,
  15.46 MB exe).
- **Source:** https://github.com/detourneme/WWE2k26-Backporter
- **Upstream docs:** `UPSTREAM-README.md` (v2, hair-graft pipeline) and
  `README-backporter.md` (v2.0 no-hair / male scope) in this folder —
  read them; they document the skeleton-rebind problem, the `CTG!` chunk
  layout on newer BaseModels, and the known limitations honestly.

## What's in this folder

| File | What it is |
|---|---|
| `WWE2K_Backporter.exe.part00` / `.part01` | The release exe (16,212,808 bytes), split into 2 pieces. Reassemble with `cat WWE2K_Backporter.exe.part* > WWE2K_Backporter.exe`, then verify against the `.sha256` sidecar. |
| `WWE2K_Backporter.exe.sha256` | SHA-256 of the reassembled exe. |
| `converter.py` (182,217 B) | Main conversion pipeline (Tkinter app + byte-level fixes). |
| `mcd_fix.py` (5,770 B) | `.mcd` byte-level fixes. |
| `blender_headless_convert.py` (161,454 B) | Headless Blender driver (skeleton rebind via WWE2K_MDL addon). |
| `templates/default_attire.hpl` | Placeholder `.hpl` mask (header `HPL!LOD!…`). |
| `templates/generic_2k25_attire_defaults/gear_default.mtl_chunk`, `hair_default.mtl_chunk` | Known-good attire material templates. |
| `templates/generic_2k25_basemodel/baseModel.mcd` (6,614,636 B) | **Generic WWE 2K25 base model — a format reference, NOT a 2K26 stock wrestler.** Header-verified: `MCD!` at offset 0, `MDL!` at offset 12, version `0x29` = MDL v2.9 (2K25), `BONE` chunk present. |
| `templates/generic_2k25_basemodel/baseModel.mtls` (11,432 B) | Matching materials (`MTLs` header; `body`, `eye_caruncle`, …). |

**Verified hashes:**
- exe: `951eba774070a079d9abd1d0118eef991209e983cdb04208fa4676f46943d80e`
- baseModel.mcd: `b8ce513ab4cff249410b1cff75456683ffc96ef1da084920d95052271e5fc252`

## Requirements / use

- Python 3.9+ on Windows (Tkinter, standard library only — no `pip install`).
- Blender + the WWE2K_MDL addon enabled (for the skeleton rebind). The
  addon itself is **not** on GitHub — it ships via PWM (Patreon/Discord).
- Manual finishing steps need MaterialEditor.exe and a `.ycl` editor
  (third-party tools, not bundled; MaterialEditor ships inside CakeView —
  see `../cakeview/`).
- Run: `python app.py` (the repo's app entry; the exe is the packaged
  equivalent). The GUI asks for the 2K26 character folder, output folder,
  and roster slot ID/name.

## Verification (this project, 2026-11-22)

- All files SHA-256 verified against the hunt manifest.
- `baseModel.mcd` header re-verified here (`MCD!` / `MDL!` / v2.9).
- All three `.py` files pass `python3 -m py_compile` on Linux.
- The exe is PE32+ GUI x86-64 (Windows-only) — **not executed** on this
  Linux VM; hash + format verified only. Run it on Windows before trusting
  it for a conversion.
