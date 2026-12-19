/*
 * sched.c - OS Lab 2.1 "Scheduling"
 * Two competing processes: A (parent) and B (child) print their letter forever.
 *
 * Build:  gcc -Wall -o sched sched.c
 * Run:    ./sched                 a) stream output (putchar, buffered)
 *         ./sched write           a) system call output (write, unbuffered)
 *         ./sched write 1000      c) write + wait 1000 us = 1 ms after each letter
 *         ./sched stream 1000     c) putchar + 1 ms wait
 * Stop:   Ctrl+C (stops both processes)
 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/types.h>

/* endless loop of one process */
static void run(char letter, int use_write, int sleep_us)
{
    /* print my PID first (with newline + fflush) so I can renice this process */
    printf("Process %c: PID %d\n", letter, getpid());
    fflush(stdout);

    while (1) {
        if (use_write) {
            /* system call: goes straight to the kernel, no buffer */
            if (write(STDOUT_FILENO, &letter, 1) < 0) {
                perror("write");
                exit(1);
            }
        } else {
            /* stream function: collected in the stdio buffer first */
            putchar(letter);
        }
        if (sleep_us > 0)
            usleep(sleep_us);       /* process goes to state "blocked" */
    }
}

int main(int argc, char *argv[])
{
    int use_write = (argc > 1 && strcmp(argv[1], "write") == 0);
    int sleep_us  = (argc > 2) ? atoi(argv[2]) : 0;

    printf("Output: %s, wait after each letter: %d us\n",
           use_write ? "write()" : "putchar()", sleep_us);
    fflush(stdout);                 /* empty buffer BEFORE fork, else it is copied */

    pid_t pid = fork();
    if (pid < 0) {
        perror("fork");
        return 1;
    }
    if (pid == 0)
        run('B', use_write, sleep_us);   /* child  */
    else
        run('A', use_write, sleep_us);   /* parent */

    return 0;                       /* never reached */
}
