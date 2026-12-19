#include <signal.h>
#include <stdio.h>
#include <unistd.h>
#include "sendline.h"

#define NAME   "Nooshin"            /* GAP 1: your name */
#define SERVER "141.22.13.160"      /* GAP 2: IP of the server (Pi 0) */
#define PORT   2325
#define LOG    "/var/chat/room.log"

int main(void)
{
    char line[1000], msg[1100];
    int child = fork();             /* GAP 3: make a second process */

    if (child == 0) {               /* the child shows the log in telnet */
        /* GAP 4: the child becomes "tail -n 0 -f /var/chat/room.log"
           execlp: l = arguments one by one (a list), p = search tail in PATH */
        execlp("tail", "tail", "-n", "0", "-f", LOG, NULL);
    }

    while (fgets(line, sizeof line, stdin)) {   /* the parent reads what you type */
        snprintf(msg, sizeof msg, "%s: %s", NAME, line);
        /* GAP 5: send msg to the server */
        send_line(SERVER, PORT, msg);
    }

    kill(child, SIGTERM);
    return 0;
}
