/*
 * mq_send.c - OS Lab 3.2 "Message queues": the SENDER
 * Sends numbered messages into the POSIX message queue /lab3.
 *
 * Build:  gcc -Wall -o mq_send mq_send.c -lrt
 * Run:    ./mq_send [count] [delay_ms] [nb]
 *            count    = number of messages (default 10)
 *            delay_ms = pause between messages (default 0 = as fast as possible)
 *            nb       = non-blocking: don't wait if the queue is full
 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <errno.h>
#include <fcntl.h>
#include <unistd.h>
#include <mqueue.h>

#define QNAME  "/lab3"
#define MSGLEN 80

int main(int argc, char *argv[])
{
    int count    = (argc > 1) ? atoi(argv[1]) : 10;
    int delay_ms = (argc > 2) ? atoi(argv[2]) : 0;
    int flags    = O_WRONLY | O_CREAT;
    char msg[MSGLEN];
    struct mq_attr attr;
    mqd_t mq;

    setvbuf(stdout, NULL, _IOLBF, 0);   /* print every line at once */

    if (argc > 3 && strcmp(argv[3], "nb") == 0)
        flags |= O_NONBLOCK;            /* mq_send returns EAGAIN instead of waiting */

    attr.mq_flags   = 0;
    attr.mq_maxmsg  = 3;                /* small queue: only 3 messages fit */
    attr.mq_msgsize = MSGLEN;
    attr.mq_curmsgs = 0;

    mq = mq_open(QNAME, flags, 0644, &attr);
    if (mq == (mqd_t)-1) {
        perror("mq_open");
        return 1;
    }

    for (int i = 1; i <= count; i++) {
        snprintf(msg, sizeof msg, "message %d from PID %d", i, getpid());
        printf("sender: sending   \"%s\" ...\n", msg);
        if (mq_send(mq, msg, strlen(msg) + 1, 0) == -1) {   /* blocks if full */
            if (errno == EAGAIN)
                printf("sender: queue FULL -> EAGAIN (not sent)\n");
            else
                perror("mq_send");
        } else {
            printf("sender: sent      \"%s\"\n", msg);
        }
        if (delay_ms > 0)
            usleep(delay_ms * 1000);
    }

    mq_close(mq);
    return 0;
}
