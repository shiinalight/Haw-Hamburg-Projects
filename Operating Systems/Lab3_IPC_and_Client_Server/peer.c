/*
 * peer.c - OS Lab 3.3: server program started by xinetd
 * Reads lines from stdin (= the network connection, thanks to xinetd)
 * and appends every line to /var/chat/room.log.
 *
 * Build:  gcc -Wall -o peer peer.c
 *         sudo cp peer /usr/local/bin/
 */
#include <stdio.h>

#define LOG "/var/chat/room.log"

int main(void)
{
    char line[1000];
    FILE *fp = fopen(LOG, "a");         /* "a" = append at the end */
    if (fp == NULL)
        return 1;

    while (fgets(line, sizeof line, stdin) != NULL) {   /* until the end */
        fputs(line, fp);                /* add the line to the log */
        fflush(fp);                     /* write it into the file NOW */
    }

    fclose(fp);
    return 0;
}
