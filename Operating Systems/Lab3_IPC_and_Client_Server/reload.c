/*
 * reload.c - OS Lab 3.1 "Reconfiguring of a program via signal"
 * Reads a text from a file and prints it continuously (once per second).
 * The file is read again ONLY when a signal arrives:
 *     kill -USR1 <PID>      from another terminal
 *     Ctrl+\                from the keyboard (= SIGQUIT)
 * Ctrl+C (SIGINT) still ends the program as usual.
 *
 * Build:  gcc -Wall -o reload reload.c
 * Run:    ./reload text.txt
 */
#include <stdio.h>
#include <string.h>
#include <signal.h>
#include <unistd.h>

volatile sig_atomic_t reload = 0;      /* set by the handler, read by main */

void sigh(int signum)                   /* signal handler: keep it tiny */
{
    (void)signum;
    reload = 1;                         /* only set a flag */
}

/* read the whole file into buf */
int read_file(const char *name, char *buf, int size)
{
    FILE *fp = fopen(name, "r");
    if (fp == NULL) {
        perror(name);
        return -1;
    }
    int n = fread(buf, 1, size - 1, fp);
    buf[n] = '\0';
    fclose(fp);
    return 0;
}

int main(int argc, char *argv[])
{
    char text[1000];
    struct sigaction act;

    if (argc != 2) {
        printf("usage: %s file\n", argv[0]);
        return 1;
    }

    /* install the handler for SIGUSR1 and SIGQUIT (lecture 10: sigaction) */
    memset(&act, 0, sizeof act);
    act.sa_handler = sigh;
    sigemptyset(&act.sa_mask);
    act.sa_flags = 0;
    sigaction(SIGUSR1, &act, NULL);
    sigaction(SIGQUIT, &act, NULL);     /* Ctrl+\ on the keyboard */

    printf("PID %d. Reload with: kill -USR1 %d  or  Ctrl+\\\n",
           getpid(), getpid());

    if (read_file(argv[1], text, sizeof text) < 0)
        return 1;

    while (1) {
        if (reload) {                   /* a signal came in */
            reload = 0;
            printf("\n--- signal received: reading %s again ---\n", argv[1]);
            read_file(argv[1], text, sizeof text);
        }
        printf("%s", text);             /* continuous output */
        if (text[0] && text[strlen(text) - 1] != '\n')
            printf("\n");
        fflush(stdout);
        sleep(1);                       /* a signal also wakes up sleep() */
    }
}
