// oodledec — minimal batch OodleLZ decompressor (my own code).
// Loads oo2core_9_win64.dll (the game's own Oodle library, pulled from the
// owned Steam depot) and calls OodleLZ_Decompress with the same arguments
// the reference tooling uses: fuzz=1, crc=0, verbose=0, threadPhase=3.
// Usage: oodledec.exe <manifest.tsv>
//   manifest lines: <in_path>\t<out_path>\t<expanded_size>
// Built for Windows with mingw-w64, run under wine on Linux.
#include <windows.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef long long (__cdecl *OodleDecompressFn)(
    const void*, long long, void*, long long,
    int, int, int, long long, long long, long long, long long, long long, long long, int);

static unsigned char* read_all(const char* path, long long* size_out) {
    FILE* f = fopen(path, "rb");
    if (!f) return NULL;
    fseek(f, 0, SEEK_END);
    long sz = ftell(f);
    fseek(f, 0, SEEK_SET);
    unsigned char* buf = (unsigned char*)malloc(sz > 0 ? sz : 1);
    if (!buf) { fclose(f); return NULL; }
    if (sz > 0 && fread(buf, 1, sz, f) != (size_t)sz) { free(buf); fclose(f); return NULL; }
    fclose(f);
    *size_out = sz;
    return buf;
}

int main(int argc, char** argv) {
    if (argc != 2) { fprintf(stderr, "usage: oodledec.exe <manifest.tsv>\n"); return 2; }
    HMODULE h = LoadLibraryA("oo2core_9_win64.dll");
    if (!h) { fprintf(stderr, "cannot load oo2core_9_win64.dll (err %lu)\n", GetLastError()); return 3; }
    OodleDecompressFn dec = (OodleDecompressFn)GetProcAddress(h, "OodleLZ_Decompress");
    if (!dec) { fprintf(stderr, "no OodleLZ_Decompress export\n"); return 3; }

    FILE* mf = fopen(argv[1], "r");
    if (!mf) { fprintf(stderr, "cannot open manifest\n"); return 2; }
    char line[4096];
    int ok = 0, fail = 0;
    while (fgets(line, sizeof(line), mf)) {
        line[strcspn(line, "\r\n")] = 0;
        if (!line[0]) continue;
        char* in_path = strtok(line, "\t");
        char* out_path = strtok(NULL, "\t");
        char* size_s = strtok(NULL, "\t");
        if (!in_path || !out_path || !size_s) { fprintf(stderr, "bad manifest line\n"); fail++; continue; }
        long long expanded = atoll(size_s);
        long long in_size = 0;
        unsigned char* in = read_all(in_path, &in_size);
        if (!in) { fprintf(stderr, "FAIL read %s\n", in_path); fail++; continue; }
        unsigned char* out = (unsigned char*)malloc(expanded > 0 ? expanded : 1);
        if (!out) { free(in); fail++; continue; }
        long long got = dec(in, in_size, out, expanded, 1, 0, 0, 0, 0, 0, 0, 0, 0, 3);
        if (got != expanded) {
            fprintf(stderr, "FAIL decompress %s: got %lld want %lld\n", in_path, got, expanded);
            free(in); free(out); fail++; continue;
        }
        FILE* of = fopen(out_path, "wb");
        if (!of) { fprintf(stderr, "FAIL write %s\n", out_path); free(in); free(out); fail++; continue; }
        fwrite(out, 1, expanded, of);
        fclose(of);
        free(in); free(out);
        printf("OK %s -> %s (%lld)\n", in_path, out_path, expanded);
        ok++;
    }
    fclose(mf);
    printf("oodledec: %d ok, %d failed\n", ok, fail);
    return fail ? 1 : 0;
}
