#include <windows.h>
#include <stdio.h>
#include <string.h>
static int __stdcall cbExtract(char* what, int int1, int int2, char* str)
{
    if (strcmp(what, "read") == 0 || strcmp(what, "write") == 0)
        return 0;
    printf("\"%s\", %d, %d, \"%s\"\n", what, int1, int2, str);
    fflush(stdout);
    return 0;
}
typedef int __stdcall cbtype(char* what, int int1, int int2, char* str);
typedef int __cdecl pFreeArcExtract(cbtype* callback, ...);
static char* arg(int argc, char* argv[], int i) { return i < argc ? argv[i] : ""; }
int main(int argc, char* argv[])
{
    HMODULE hMod = LoadLibraryA("unarc.dll");
    if (!hMod) { puts("Failed to load DLL: unarc.dll!"); return 1; }
    pFreeArcExtract* FreeArcExtract = (pFreeArcExtract*)GetProcAddress(hMod, "FreeArcExtract");
    if (!FreeArcExtract) { puts("Failed to find export: FreeArcExtract"); return 1; }
    return FreeArcExtract(cbExtract, arg(argc,argv,1), arg(argc,argv,2), arg(argc,argv,3),
        arg(argc,argv,4), arg(argc,argv,5), arg(argc,argv,6), arg(argc,argv,7), arg(argc,argv,8),
        arg(argc,argv,9), arg(argc,argv,10), arg(argc,argv,11), arg(argc,argv,12), NULL);
}
