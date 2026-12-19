/* fcntl_demo.c - critical section with fcntl()           (lecture 02 + 08)
   Same idea as the lock file, but the KERNEL locks the data file itself.
   A waiting process is BLOCKED until the lock is free (no polling).
   Build: gcc -Wall -o fcntl_demo fcntl_demo.c                              */
#include <stdio.h>
#include <string.h>
#include <fcntl.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>

int main(void)
{
    pid_t npid;
    char name;
    int fd, i;
    struct flock fl;

    npid = fork();
    if (npid < 0) {
        perror("fork");
        return 1;
    }
    name = (npid > 0) ? 'A' : 'B';

    /* each process opens the data file itself */
    fd = open("db.txt", O_RDWR | O_CREAT, 0644);
    if (fd == -1) {
        perror("open");
        return 1;
    }

    /* describe the lock: the whole file */
    memset(&fl, 0, sizeof fl);
    fl.l_whence = SEEK_SET;             /* count from the start   */
    fl.l_start  = 0;                    /* from byte 0            */
    fl.l_len    = 0;                    /* 0 = up to the end      */

    for (i = 0; i < 3; i++) {
        fl.l_type = F_WRLCK;            /* ENTER: exclusive lock  */
        fcntl(fd, F_SETLKW, &fl);       /* W = wait if it's taken */

        printf("%c: lock taken, using the database\n", name);
        fflush(stdout);
        sleep(1);
        printf("%c: done\n", name);
        fflush(stdout);

        fl.l_type = F_UNLCK;            /* LEAVE: release the lock */
        fcntl(fd, F_SETLK, &fl);
        usleep(10000);
    }

    close(fd);
    if (npid > 0)
        wait(NULL);
    return 0;
}
