# StringDB_Cryptor — 2K26 SDB encrypt/decrypt (PWMods)

Encrypts/decrypts WWE 2K26 string-database (`.sdb`) files. The tool flips a
database between mangled (encrypted) and unmangled (plain) form — the 2026
mangle is a self-inverse transform (`demangle_string_2026`, prime-mixed
seeded XOR keyed by string address), so the same operation encodes and
decodes.

**Why this matters to Bannon:** lane (h)'s animap work found 1,375 TBD
motions + 2,211 reversals blocked on SDB outer-encryption. This tool may
unblock that decode work — see `../HANDOFF-2K26-TOOLING.md`.

- **Version:** 1.01 (release 2026-03-14).
- **Source:** https://github.com/PWMods/StringDB_Cryptor
- **License:** see the upstream repo.

## What's in this folder

| File | What it is |
|---|---|
| `StringDB_Cryptor-1.01.exe` (47,616 B) | Upstream Windows release binary (PE32+ console x86-64). |
| `main.cpp`, `stringdatabase.cpp`, `stringdatabase.h`, `BinaryIO.cpp`, `BinaryIO.h` | Full source (706 lines). |
| `StringDB_Cryptor-linux` (58,368 B) | **Linux binary built by this project from the source in this folder** (see below). Verified working. |
| `StringDB_Cryptor-linux.sha256` | SHA-256 of the Linux binary. |
| `linux-build/` | Compatibility shims + `BUILD-LINUX.md` — everything needed to rebuild the Linux binary without touching the shipped source. |

**Verified hashes:**
- Windows exe: `581cace650e772ef72f8d9054588f21c4d20693c2dc80a811228de7167e61451`
- Linux binary: `6c768a56b1febd344122ae7a6f7bbae6e70549e0aa17a80a91a1c92182310c9d`

## Use

```
StringDB_Cryptor-linux <SDB_FILE_PATH>
```

The tool loads the database, flips its mangled state, and **saves in
place** (same path). It prints `Saved file is encrypted: true/false`.
No arguments prints `Usage: <prog> <SDB_FILE_PATH>` and exits 1.
**Always work on a copy** — the save overwrites the input file.

SDB format (from the source): 4-byte header tag (`0x000` = unmangled,
`0x100` = mangled) + 4-byte string count, then one 12-byte entry per string
(address, size, guid), then the NUL-terminated string blob. Entries are
sorted by guid on save; duplicate strings are de-duplicated.

## Linux build (verified 2026-11-22, this project)

The source is Windows-first (`windows.h`, `winsock.h`, MSVC intrinsics
`_byteswap_uint64` / `_rotl64`), but the only Windows dependencies are
byte-order helpers — the crypto itself is portable. The Linux binary in
this folder was built with **zero changes to the shipped source**: three
small shim headers in `linux-build/` (`windows.h`, `winsock.h`,
`msvc_compat.h`) + one `g++` command. See `linux-build/BUILD-LINUX.md`
for the exact command and the shim rationale.

## Verification (this project, 2026-11-22)

- All files SHA-256 verified against the hunt manifest.
- Windows exe: PE32+ confirmed; **not executed** (Windows-only, no Wine
  on the VM).
- Linux binary: built clean from this source (one harmless
  `system("pause")` warning); usage message + exit code confirmed.
- **Round-trip test passed:** a synthetic 3-string SDB was mangled and
  then demangled with the Linux binary — the output was **byte-identical**
  to the original (SHA-256 match). The 2026 mangle/demangle path works.
- Caveat: the round-trip used a synthetic SDB built from the format the
  source itself documents. It has **not** yet been run against a real 2K26
  game `.sdb` — that is the animap/SDB lane's first job with this tool.
