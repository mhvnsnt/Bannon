/* Threaded byte-counting proxy wrapper: sits between unarc and a real
   external compressor, pumps stdin->child-stdin and child-stdout->stdout
   concurrently, logs byte counts + child exit code. Proves whether pipe
   data actually flows under Wine. Real exe: <name>-real.exe in same dir.
   Log: <name>.wrap2.log in same dir. */
#include <windows.h>
#include <stdio.h>
#include <string.h>

static HANDLE hChildStdinW, hChildStdoutR;
static volatile long long inBytes = 0, outBytes = 0;
static char logpath[MAX_PATH];

static void logline(const char *fmt, ...) {
    FILE *f = fopen(logpath, "a");
    if (f) { va_list ap; va_start(ap, fmt); vfprintf(f, fmt, ap); va_end(ap); fclose(f); }
}

static DWORD WINAPI pumpIn(LPVOID unused) {
    char buf[65536]; DWORD r;
    HANDLE hIn = GetStdHandle(STD_INPUT_HANDLE);
    while (ReadFile(hIn, buf, sizeof(buf), &r, NULL) && r > 0) {
        DWORD w; WriteFile(hChildStdinW, buf, r, &w, NULL);
        inBytes += r;
    }
    CloseHandle(hChildStdinW); /* EOF to child */
    return 0;
}

int main() {
    char modpath[MAX_PATH], realpath[MAX_PATH], cmdline[8192];
    char *dot;
    GetModuleFileNameA(NULL, modpath, MAX_PATH);
    strcpy(realpath, modpath);
    dot = strrchr(realpath, '.'); if (dot) *dot = 0;
    strcat(realpath, "-real.exe");
    strcpy(logpath, modpath);
    dot = strrchr(logpath, '.'); if (dot) *dot = 0;
    strcat(logpath, ".wrap2.log");

    cmdline[0] = 0;
    strcat(cmdline, "\""); strcat(cmdline, realpath); strcat(cmdline, "\"");
    {
        LPSTR full = GetCommandLineA();
        char *p = full;
        if (*p == '"') { p++; while (*p && *p != '"') p++; if (*p) p++; }
        else { while (*p && *p != ' ' && *p != '\t') p++; }
        strcat(cmdline, p);
    }
    logline("SPAWN: %s\n", cmdline);

    SECURITY_ATTRIBUTES sa; sa.nLength = sizeof(sa); sa.bInheritHandle = TRUE; sa.lpSecurityDescriptor = NULL;
    HANDLE hInR, hOutW;
    if (!CreatePipe(&hInR, &hChildStdinW, &sa, 0)) { logline("PIPE-IN FAILED\n"); return 127; }
    if (!CreatePipe(&hChildStdoutR, &hOutW, &sa, 0)) { logline("PIPE-OUT FAILED\n"); return 127; }
    SetHandleInformation(hChildStdinW, HANDLE_FLAG_INHERIT, 0);
    SetHandleInformation(hChildStdoutR, HANDLE_FLAG_INHERIT, 0);

    STARTUPINFOA si; PROCESS_INFORMATION pi;
    memset(&si, 0, sizeof(si)); si.cb = sizeof(si);
    si.dwFlags = STARTF_USESTDHANDLES;
    si.hStdInput = hInR; si.hStdOutput = hOutW; si.hStdError = GetStdHandle(STD_ERROR_HANDLE);
    memset(&pi, 0, sizeof(pi));
    if (!CreateProcessA(NULL, cmdline, NULL, NULL, TRUE, 0, NULL, NULL, &si, &pi)) {
        logline("CREATEPROCESS FAILED: %lu\n", GetLastError());
        return 127;
    }
    CloseHandle(hInR); CloseHandle(hOutW);
    HANDLE hT = CreateThread(NULL, 0, pumpIn, NULL, 0, NULL);
    /* main thread: child stdout -> our stdout */
    {
        char buf[65536]; DWORD r;
        HANDLE hOut = GetStdHandle(STD_OUTPUT_HANDLE);
        while (ReadFile(hChildStdoutR, buf, sizeof(buf), &r, NULL) && r > 0) {
            DWORD w; WriteFile(hOut, buf, r, &w, NULL);
            outBytes += r;
        }
    }
    WaitForSingleObject(hT, INFINITE);
    WaitForSingleObject(pi.hProcess, INFINITE);
    DWORD code = 0; GetExitCodeProcess(pi.hProcess, &code);
    CloseHandle(pi.hProcess); CloseHandle(pi.hThread);
    logline("DONE: stdin_bytes=%lld stdout_bytes=%lld exit=%lu\n", inBytes, outBytes, code);
    return (int)code;
}
