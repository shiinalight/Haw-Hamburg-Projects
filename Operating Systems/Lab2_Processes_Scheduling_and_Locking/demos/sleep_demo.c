/* sleep_demo.c - let a process wait; it is BLOCKED meanwhile   (lecture 05)
   Build: gcc -Wall -o sleep_demo sleep_demo.c                              */
#include <stdio.h>
#include <unistd.h>

int main(void)
{
    printf("waiting 1 s ...\n");
    sleep(1);                   /* seconds */

    printf("waiting 1 ms ...\n");
    usleep(1000);               /* microseconds: 1000 us = 1 ms */

    printf("done\n");
    return 0;
}
