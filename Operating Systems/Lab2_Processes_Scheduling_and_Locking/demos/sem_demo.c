/* sem_demo.c - critical section with a POSIX semaphore    (lecture 02)
   The semaphore is a counter, starting at 1:
       sem_wait(): 1 -> 0 (enter), or wait while it is 0
       sem_post(): 0 -> 1 (leave), wakes the waiting process
   Build: gcc -Wall -o sem_demo sem_demo.c -pthread                      */
#include <stdio.h>
#include <fcntl.h>
#include <unistd.h>
#include <semaphore.h>
#include <sys/types.h>
#include <sys/wait.h>

int main(void)
{
    pid_t npid;
    char name;
    int i;
    sem_t *sem;

    /* named semaphore: both processes can use it, start value 1 */
    sem_unlink("/db_sem");
    sem = sem_open("/db_sem", O_CREAT, 0644, 1);
    if (sem == SEM_FAILED) {
        perror("sem_open");
        return 1;
    }

    npid = fork();
    if (npid < 0) {
        perror("fork");
        return 1;
    }
    name = (npid > 0) ? 'A' : 'B';

    for (i = 0; i < 3; i++) {
        sem_wait(sem);                  /* ENTER */

        printf("%c: in the critical section\n", name);
        fflush(stdout);
        sleep(1);
        printf("%c: done\n", name);
        fflush(stdout);

        sem_post(sem);                  /* LEAVE */
        usleep(10000);
    }

    if (npid > 0) {
        wait(NULL);
        sem_close(sem);
        sem_unlink("/db_sem");          /* remove the semaphore */
    }
    return 0;
}
