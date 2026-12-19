/* lockfile_demo.c - critical section with a lock file     (lecture 02)
   Two processes want the same "database". Whoever creates db.lock first
   may use it; the other one waits. Works like a semaphore:
       create db.lock  = sem_wait()      unlink db.lock = sem_post()
   Build: gcc -Wall -o lockfile_demo lockfile_demo.c                     */
#include <stdio.h>
#include <fcntl.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>

int main(void)
{
    pid_t npid;
    char name;
    int fd, i;

    unlink("db.lock");                  /* remove an old lock file */

    npid = fork();
    if (npid < 0) {
        perror("fork");
        return 1;
    }
    name = (npid > 0) ? 'A' : 'B';      /* parent = A, child = B */

    for (i = 0; i < 3; i++) {
        /* ENTER: create db.lock, but only if it does not exist (O_EXCL).
           If it exists, the other process has the lock: wait 1 ms, retry. */
        while ((fd = open("db.lock", O_CREAT | O_EXCL | O_WRONLY, 0644)) == -1)
            usleep(1000);
        close(fd);

        /* CRITICAL SECTION: only one process can be here */
        printf("%c: lock taken, using the database\n", name);
        fflush(stdout);
        sleep(1);
        printf("%c: done\n", name);
        fflush(stdout);

        /* LEAVE: delete db.lock, now the other process can enter */
        unlink("db.lock");
        usleep(10000);
    }

    if (npid > 0)
        wait(NULL);                     /* parent waits for the child */
    return 0;
}
