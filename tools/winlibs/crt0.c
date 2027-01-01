// The few symbols a Windows program expects from Visual C++'s start-up library.
// Used only when linking from Linux without Microsoft's SDK.
#include <stdarg.h>
#include <stddef.h>
#include <stdint.h>
typedef void (__cdecl *PVFV)(void);
extern int main(int, char **, char **);
__declspec(dllimport) int _configure_narrow_argv(int);
__declspec(dllimport) int _initialize_narrow_environment(void);
__declspec(dllimport) int *__p___argc(void);
__declspec(dllimport) char ***__p___argv(void);
__declspec(dllimport) char **_get_initial_narrow_environment(void);
__declspec(dllimport) void __cdecl exit(int);
int _fltused = 0x9875;
// ucrtbase.dll has no snprintf or printf; in Microsoft's SDK they are inline functions around these.
__declspec(dllimport) int __cdecl __stdio_common_vsprintf(unsigned __int64 options, char *to, size_t room, const char *format, void *locale, va_list args);
__declspec(dllimport) int __cdecl __stdio_common_vfprintf(unsigned __int64 options, void *file, const char *format, void *locale, va_list args);
__declspec(dllimport) void *__cdecl __acrt_iob_func(unsigned);
int __cdecl snprintf(char *to, size_t room, const char *format, ...) {
    va_list args;
    va_start(args, format);
    int n = __stdio_common_vsprintf(2 /* standard snprintf: always ends with 0, answers the full length */, to, room, format, 0, args);
    va_end(args);
    return n < 0 ? -1 : n;
}
int __cdecl printf(const char *format, ...) {
    va_list args;
    va_start(args, format);
    int n = __stdio_common_vfprintf(0, __acrt_iob_func(1), format, 0, args);
    va_end(args);
    return n;
}
size_t __cdecl strnlen(const char *s, size_t most) { size_t n = 0; while (n < most && s[n]) n++; return n; }
#pragma section(".CRT$XCA", long, read)
#pragma section(".CRT$XCZ", long, read)
#pragma section(".CRT$XIA", long, read)
#pragma section(".CRT$XIZ", long, read)
#pragma section(".CRT$XLA", long, read)
#pragma section(".CRT$XLZ", long, read)
__declspec(allocate(".CRT$XCA")) PVFV __xc_a[] = {0};
__declspec(allocate(".CRT$XCZ")) PVFV __xc_z[] = {0};
__declspec(allocate(".CRT$XIA")) PVFV __xi_a[] = {0};
__declspec(allocate(".CRT$XIZ")) PVFV __xi_z[] = {0};
#pragma comment(linker, "/merge:.CRT=.rdata")
// Thread-local storage: the loader reads this directory and gives every thread its block.
typedef void (__stdcall *TLSCB)(void *, unsigned long, void *);
unsigned long _tls_index = 0;
#pragma data_seg(".tls")
char _tls_start = 0;
#pragma data_seg(".tls$ZZZ")
char _tls_end = 0;
#pragma data_seg()
__declspec(allocate(".CRT$XLA")) TLSCB __xl_a = 0;
__declspec(allocate(".CRT$XLZ")) TLSCB __xl_z = 0;
typedef struct { uint64_t a, b, c, d; uint32_t e, f; } TLSDIR;
extern const TLSDIR _tls_used;
const TLSDIR _tls_used = {(uint64_t)&_tls_start, (uint64_t)&_tls_end, (uint64_t)&_tls_index, (uint64_t)(&__xl_a + 1), 0, 0};
static void run(PVFV *a, PVFV *z) { for (; a < z; a++) if (*a) (*a)(); }
int mainCRTStartup(void) {
    run(__xi_a, __xi_z);
    _configure_narrow_argv(1);
    _initialize_narrow_environment();
    run(__xc_a, __xc_z);
    exit(main(*__p___argc(), *__p___argv(), _get_initial_narrow_environment()));
}
int WinMainCRTStartup(void) { return mainCRTStartup(); }
