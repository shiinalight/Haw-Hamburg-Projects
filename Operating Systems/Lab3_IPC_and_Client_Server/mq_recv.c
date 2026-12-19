/*
 * mq_recv.c - OS Lab 3.2 "Message queues": the RECEIVER
 * Reads messages from the POSIX message queue /lab3.
 *
 * Build:  gcc -Wall -o mq_recv mq_recv.c -lrt
 * Run:    ./mq_recv [delay_ms] [nb]
 *            delay_ms = pause after each message (default 0)
 *            nb       = non-blocking: don't wait if the queue is empty
 * Stop:   Ctrl+C     (remove the queue: ./mq_recv clean)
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
    int delay_ms = 0;
    int flags    = O_RDONLY | O_CREAT;
    char msg[MSGLEN];
    unsigned int prio;
    struct mq_attr attr;
    mqd_t mq;

    setvbuf(stdout, NULL, _IOLBF, 0);   /* print every line at once */

    if (argc > 1 && strcmp(argv[1], "clean") == 0) {    /* delete the queue */
        if (mq_unlink(QNAME) == -1) perror("mq_unlink");
        else printf("queue %s removed\n", QNAME);
        return 0;
    }
    if (argc > 1) delay_ms = atoi(argv[1]);
    if (argc > 2 && strcmp(argv[2], "nb") == 0)
        flags |= O_NONBLOCK;            /* mq_receive returns EAGAIN if empty */

    attr.mq_flags   = 0;
    attr.mq_maxmsg  = 3;
    attr.mq_msgsize = MSGLEN;
    attr.mq_curmsgs = 0;

    mq = mq_open(QNAME, flags, 0644, &attr);
    if (mq == (mqd_t)-1) {
        perror("mq_open");
        return 1;
    }

    printf("receiver: waiting for messages on %s ...\n", QNAME);
    while (1) {
        ssize_t n = mq_receive(mq, msg, sizeof msg, &prio);   /* blocks if empty */
        if (n == -1) {
            if (errno == EAGAIN) {
                printf("receiver: queue EMPTY -> EAGAIN\n");
                sleep(1);
                continue;
            }
            perror("mq_receive");
            return 1;
        }
        printf("receiver: got     \"%s\"\n", msg);
        if (delay_ms > 0)
            usleep(delay_ms * 1000);
    }
}
