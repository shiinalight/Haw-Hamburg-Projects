/*
 * load_threads.c - fully load all CPU threads with pthread_create()
 * ONE process, with one busy thread per CPU thread (or the number given).
 *
 * Build:  gcc -Wall -o load_threads load_threads.c -pthread
 * Run:    ./load_threads        -> one thread per CPU thread (nproc)
 *         ./load_threads 4      -> exactly 4 threads
 * Stop:   Ctrl+C
 */
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <pthread.h>

/* thread function: endless busy loop */
void *busy(void *arg)
{
    volatile unsigned long x = 0;
    (void)arg;                          /* not used */
    while (1)
        x++;                            /* pure calculation, always "running" */
    return NULL;                        /* never reached */
}

int main(int argc, char *argv[])
{
    /* how many threads? argument, or number of CPU threads */
    long n = (argc > 1) ? atol(argv[1]) : sysconf(_SC_NPROCESSORS_ONLN);
    pthread_t tid[256];

    if (n > 256)
        n = 256;

    printf("Process %d: starting %ld busy threads\n", getpid(), n);

    for (long i = 0; i < n; i++) {
        /* pthread_create(thread ID, attributes, thread function, argument) */
        if (pthread_create(&tid[i], NULL, busy, NULL) != 0) {
            fprintf(stderr, "Error in pthread_create()\n");
            return 1;
        }
        printf("  thread %ld started\n", i + 1);
    }

    /* main thread waits for the threads (forever, until Ctrl+C) */
    for (long i = 0; i < n; i++)
        pthread_join(tid[i], NULL);

    return 0;
}
