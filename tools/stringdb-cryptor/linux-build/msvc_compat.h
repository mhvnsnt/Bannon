/* Linux build shim for MSVC intrinsics used by StringDB_Cryptor.
   No shipped source file is modified; this header is force-included
   with g++ -include. */
#pragma once
#include <cstdint>
static inline uint64_t _byteswap_uint64(uint64_t x) { return __builtin_bswap64(x); }
static inline uint64_t _rotl64(uint64_t v, int r) {
  unsigned int s = (unsigned int)r & 63u;
  return s ? ((v << s) | (v >> (64 - s))) : v;
}
