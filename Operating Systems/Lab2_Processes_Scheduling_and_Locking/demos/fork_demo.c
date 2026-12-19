/* fork_demo.c - create a child process with fork()      (lecture 07)
   Build: gcc -Wall -o fork_demo fork_demo.c                          */
#include <stdio.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <errno.h>

int main(void)
{
    pid_t npid;

    npid = fork();                      /* from here on: 2 processes */

    if (npid > 0) {                     /* parent: npid = PID of child */
        printf("Parent %d: my child is %d\n", getpid(), npid);
        wait(NULL);                     /* wait until the child ends */
        printf("Parent %d: child has finished\n", getpid());
    } else if (npid == 0) {             /* child: npid = 0 */
        printf("Child %d: my parent is %d\n", getpid(), getppid());
    } else {                            /* error: npid < 0 */
        fprintf(stderr, "Error No. %d in fork()!\n", errno);
        return 1;
    }
    return 0;
}
