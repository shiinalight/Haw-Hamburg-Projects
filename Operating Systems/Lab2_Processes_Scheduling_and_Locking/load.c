/*
 * load.c - fully load all CPU threads with fork()
 * Creates one busy child process per CPU thread (or the number given).
 *
 * Build:  gcc -Wall -o load load.c
 * Run:    ./load        -> one child per CPU thread (nproc)
 *         ./load 4      -> exactly 4 children
 * Stop:   Ctrl+C (stops parent and all children)
 */
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/wait.h>

int main(int argc, char *argv[])
{
    /* how many processes? argument, or number of CPU threads */
    long n = (argc > 1) ? atol(argv[1]) : sysconf(_SC_NPROCESSORS_ONLN);

    printf("Parent %d: starting %ld busy child processes\n", getpid(), n);
    fflush(stdout);                     /* empty buffer before fork */

    for (long i = 0; i < n; i++) {
        pid_t pid = fork();
        if (pid < 0) {                  /* error */
            perror("fork");
            return 1;
        }
        if (pid == 0) {                 /* child: endless busy loop */
            volatile unsigned long x = 0;
            while (1)
                x++;                    /* pure calculation, always "running" */
        }
        /* parent: continues the for loop and creates the next child */
        printf("  child %ld: PID %d\n", i + 1, pid);
        fflush(stdout);                 /* empty buffer before the next fork */
    }

    /* parent waits for its children (forever, until Ctrl+C) */
    while (wait(NULL) > 0)
        ;
    return 0;
}
