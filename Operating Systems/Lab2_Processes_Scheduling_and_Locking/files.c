/*
 * files.c - OS Lab 2.2 "Concurrent access to a file"
 * Two processes A and B take turns: one writes a short text into data.txt,
 * the other reads it and then writes its own text, and so on (roles change).
 *
 * Build:  gcc -Wall -o files files.c
 * Run:    ./files lockfile    a) own lock file data.lock (open with O_EXCL, unlink)
 *         ./files flock       b) flock()
 *         ./files fcntl       b) fcntl() record lock on the whole file
 * Stop:   Ctrl+C
 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <errno.h>
#include <fcntl.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/file.h>       /* flock */

#define DATA_FILE "data.txt"
#define LOCK_FILE "data.lock"

enum { M_LOCKFILE, M_FLOCK, M_FCNTL };

/* ---------- a) own lock file ---------- */
static void lockfile_get(void)
{
    int lfd;
    /* O_CREAT | O_EXCL: create the file ONLY if it does not exist yet.
       The kernel does this in one atomic step -> only one process can win. */
    while ((lfd = open(LOCK_FILE, O_CREAT | O_EXCL | O_WRONLY, 0644)) == -1) {
        if (errno != EEXIST) {          /* real error, not just "busy" */
            perror("open " LOCK_FILE);
            exit(1);
        }
        usleep(1000);                   /* lock is taken: wait 1 ms, try again */
    }
    close(lfd);                         /* I own the lock now */
}

static void lockfile_release(void)
{
    if (unlink(LOCK_FILE) == -1)        /* delete the lock file */
        perror("unlink " LOCK_FILE);
}

/* ---------- b) fcntl ---------- */
static void fcntl_lock(int fd, short type)   /* type: F_WRLCK or F_UNLCK */
{
    struct flock fl;
    memset(&fl, 0, sizeof fl);
    fl.l_type   = type;
    fl.l_whence = SEEK_SET;
    fl.l_start  = 0;
    fl.l_len    = 0;                    /* 0 = whole file */
    if (fcntl(fd, F_SETLKW, &fl) == -1) { /* W = wait until the lock is free */
        perror("fcntl");
        exit(1);
    }
}

/* ---------- one process ---------- */
static void run(char me, int mode)
{
    /* open AFTER fork: each process has its own open file
       (important for flock, the lock belongs to the open file) */
    int fd = open(DATA_FILE, O_RDWR | O_CREAT, 0644);
    if (fd == -1) {
        perror("open " DATA_FILE);
        exit(1);
    }

    char buf[100];
    int round = 0;

    while (1) {
        /* ----- get the lock ----- */
        if (mode == M_LOCKFILE)      lockfile_get();
        else if (mode == M_FLOCK)    flock(fd, LOCK_EX);   /* blocks until free */
        else                         fcntl_lock(fd, F_WRLCK);

        /* ----- critical section: read, then maybe write ----- */
        lseek(fd, 0, SEEK_SET);
        ssize_t n = read(fd, buf, sizeof buf - 1);
        if (n < 0) { perror("read"); exit(1); }
        buf[n] = '\0';

        /* the first character of the text tells who wrote it.
           my turn = the other process wrote last (or file empty and I am A) */
        int my_turn = (n == 0) ? (me == 'A') : (buf[0] != me);

        if (my_turn) {
            if (n > 0)
                printf("%c read : \"%s\"\n", me, buf);

            round++;
            int len = snprintf(buf, sizeof buf, "%c: message %d", me, round);
            if (ftruncate(fd, 0) == -1) { perror("ftruncate"); exit(1); }
            lseek(fd, 0, SEEK_SET);
            if (write(fd, buf, len) != len) { perror("write"); exit(1); }
            printf("%c wrote: \"%s\"\n", me, buf);
        }

        /* ----- release the lock ----- */
        if (mode == M_LOCKFILE)      lockfile_release();
        else if (mode == M_FLOCK)    flock(fd, LOCK_UN);
        else                         fcntl_lock(fd, F_UNLCK);

        usleep(100000);             /* 100 ms pause, gives the other a chance */
    }
}

int main(int argc, char *argv[])
{
    int mode;
    if (argc > 1 && strcmp(argv[1], "lockfile") == 0)   mode = M_LOCKFILE;
    else if (argc > 1 && strcmp(argv[1], "flock") == 0) mode = M_FLOCK;
    else if (argc > 1 && strcmp(argv[1], "fcntl") == 0) mode = M_FCNTL;
    else {
        printf("usage: %s lockfile | flock | fcntl\n", argv[0]);
        return 1;
    }

    /* a lock file left over from an earlier run = stale lock */
    if (mode == M_LOCKFILE && access(LOCK_FILE, F_OK) == 0) {
        printf("%s still exists (stale lock from an earlier run?).\n"
               "Delete it with:  rm %s\n", LOCK_FILE, LOCK_FILE);
        return 1;
    }

    /* start with an empty data file */
    int fd = open(DATA_FILE, O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (fd == -1) { perror("open " DATA_FILE); return 1; }
    close(fd);

    setvbuf(stdout, NULL, _IOLBF, 0);   /* line buffered, also when piped */

    pid_t pid = fork();
    if (pid < 0) { perror("fork"); return 1; }
    if (pid == 0) run('B', mode);       /* child  */
    else          run('A', mode);       /* parent */
    return 0;
}
