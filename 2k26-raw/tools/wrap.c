#include <windows.h>
#include <stdio.h>
#include <string.h>
int main() {
    char modpath[MAX_PATH], realpath[MAX_PATH], logpath[MAX_PATH], cmdline[8192];
    char *dot, *slash;
    GetModuleFileNameA(NULL, modpath, MAX_PATH);
    strcpy(realpath, modpath);
    dot = strrchr(realpath, '.');
    if (dot) *dot = 0;
    strcat(realpath, "-real.exe");
    strcpy(logpath, modpath);
    dot = strrchr(logpath, '.');
    if (dot) *dot = 0;
    strcat(logpath, ".wrap.log");
    /* rebuild command line from args (skip argv[0]) */
    cmdline[0] = 0;
    strcat(cmdline, "\"");
    strcat(cmdline, realpath);
    strcat(cmdline, "\"");
    {
        LPSTR full = GetCommandLineA();
        /* skip first token (quoted or not) */
        char *p = full;
        if (*p == '"') { p++; while (*p && *p != '"') p++; if (*p) p++; }
        else { while (*p && *p != ' ' && *p != '\t') p++; }
        strcat(cmdline, p);
    }
    {
        FILE *f = fopen(logpath, "a");
        if (f) { fprintf(f, "SPAWN: %s\n", cmdline); fclose(f); }
    }
    {
        STARTUPINFOA si; PROCESS_INFORMATION pi;
        memset(&si, 0, sizeof(si)); si.cb = sizeof(si);
        memset(&pi, 0, sizeof(pi));
        if (!CreateProcessA(NULL, cmdline, NULL, NULL, TRUE, 0, NULL, NULL, &si, &pi)) {
            FILE *f = fopen(logpath, "a");
            if (f) { fprintf(f, "CREATEPROCESS FAILED: %lu\n", GetLastError()); fclose(f); }
            return 127;
        }
        WaitForSingleObject(pi.hProcess, INFINITE);
        DWORD code = 0;
        GetExitCodeProcess(pi.hProcess, &code);
        CloseHandle(pi.hProcess); CloseHandle(pi.hThread);
        {
            FILE *f = fopen(logpath, "a");
            if (f) { fprintf(f, "EXIT: %lu\n", code); fclose(f); }
        }
        return (int)code;
    }
}
