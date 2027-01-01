/* Android has this function only since version 14, and refuses the call behind it to apps on older
   ones. The library copies files another way when it hears that there is no such thing. */
#include <errno.h>
#include <stddef.h>
#include <sys/types.h>
#if defined(__ANDROID__)
ssize_t copy_file_range(int in, off_t *in_at, int out, off_t *out_at, size_t n, unsigned int flags) {
  (void)in; (void)in_at; (void)out; (void)out_at; (void)n; (void)flags;
  errno = ENOSYS;
  return -1;
}
#endif
