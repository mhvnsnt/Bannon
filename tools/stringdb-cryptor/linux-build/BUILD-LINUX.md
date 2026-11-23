# Building StringDB_Cryptor on Linux

The shipped source is Windows-first, but only in three small ways. This
build changes **no shipped source file** — it supplies compatibility
headers and force-includes one of them.

## What the source needs from Windows

| Windows thing | Where it's used | Linux equivalent (in this folder) |
|---|---|---|
| `windows.h` | `BinaryIO.cpp` — only for `_byteswap_uint64` + the `<cstring>` it pulls in transitively | `windows.h` shim: includes `<cstring>` + `<cstdint>`, nothing else |
| `winsock.h` | `BinaryIO.cpp`, `stringdatabase.cpp` — only `ntohl` / `ntohs` | `winsock.h` shim: includes `<arpa/inet.h>` |
| `_byteswap_uint64` | `BinaryIO.cpp` (`swapLongEndian`) | `msvc_compat.h`: `__builtin_bswap64` |
| `_rotl64` | `stringdatabase.cpp` (`demangle_string_2026`) | `msvc_compat.h`: portable 64-bit rotate-left |
| `system("pause")` | `main.cpp` — prints `Saved file is encrypted: …` then pauses | Runs harmlessly on Linux (`sh: pause: not found` on stderr, ignored); exit code unaffected |
| `#pragma comment(lib, "Ws2_32.lib")` | `BinaryIO.h` | Ignored by GCC (warning-free on this build) |

## Build command

From the `stringdb-cryptor/` folder (source files + `linux-build/` beside
each other):

```sh
g++ -O2 -Ilinux-build -I. -include msvc_compat.h \
  main.cpp stringdatabase.cpp BinaryIO.cpp \
  -o StringDB_Cryptor-linux
```

Requirements: `g++` only (tested with the system GCC on Ubuntu 24.04).
Build time ~40 s. Output is a ~58 KB dynamically linked binary.

## Smoke test

```sh
./StringDB_Cryptor-linux            # prints Usage, exits 1
```

Round-trip test (as run 2026-11-22): build a minimal SDB (tag `0x0`,
count, 12-byte entries, NUL-terminated strings), run the tool twice on a
copy — the second run must reproduce the original file byte-for-byte
(SHA-256 match). The tool saves **in place**, so always test on a copy.
