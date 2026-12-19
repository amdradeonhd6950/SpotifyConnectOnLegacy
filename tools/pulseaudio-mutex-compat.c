// Normalize unsupported priority inheritance for PulseAudio 17 on Linux 2.6.
#define _GNU_SOURCE
#include <dlfcn.h>
#include <errno.h>
#include <pthread.h>
#include <stddef.h>

int pthread_mutexattr_setprotocol(pthread_mutexattr_t *attr, int protocol) {
    typedef int (*setprotocol_fn)(pthread_mutexattr_t *, int);
    setprotocol_fn setprotocol =
        (setprotocol_fn)dlsym(RTLD_NEXT, "pthread_mutexattr_setprotocol");
    int result = setprotocol == NULL ? ENOSYS : setprotocol(attr, protocol);

    // Old futex implementations can return another errno for a valid PI request.
    // PulseAudio treats ENOTSUP as a request to use a normal mutex.
    return protocol == PTHREAD_PRIO_INHERIT && result != 0 ? ENOTSUP : result;
}
