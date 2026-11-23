/* Linux build shim: StringDB_Cryptor only needs windows.h for _byteswap_uint64
   (provided by msvc_compat.h) plus the <cstring> it pulls in transitively
   on MSVC. Nothing else from windows.h is used. */
#pragma once
#include <cstring>
#include <cstdint>
