# Lab 2 – Processes, Scheduling and Concurrent File Access

**Goal:** watch the Linux scheduler share the CPU between two competing processes, change their priorities, load the machine to 100 %, and then let two processes share one file safely – first with a hand-made lock file, then with kernel locks.

All experiments ran on the lab PC (Ubuntu, **12 CPU threads**, `nproc` = 12).

| Part | Program | What it shows |
|---|---|---|
| 2.1 Scheduling | [`sched.c`](sched.c) | output functions, `renice`, sleeping processes, full load |
| 2.1 d) Full load | [`load.c`](load.c), [`load_threads.c`](load_threads.c) | 12 busy processes (`fork`) or 12 busy threads (`pthread_create`) |
| 2.2 File access | [`files.c`](files.c) | critical section with a lock file, `flock()` and `fcntl()` |
| Building blocks | [`demos/`](demos) | `fork`, `sleep`, lock file, POSIX semaphore, `fcntl` – one concept per file |

---

## 2.1 Scheduling

### The program

[`sched.c`](sched.c) calls `fork()`: the parent becomes **A**, the child becomes **B**, and both print their letter in an endless loop. The output function and an optional pause come from the command line:

| Command | Output function | Used for |
|---|---|---|
| `./sched` | `putchar()` – stream function, **buffered** in the process | a) |
| `./sched write` | `write()` – **system call**, unbuffered | a), b), d) |
| `./sched write 1000` | `write()` + `usleep(1000)` after every letter | c) |

Both PIDs are printed first, so the processes can be reniced. `fflush(stdout)` before `fork()` matters: otherwise text still in the buffer would be copied into the child and printed twice.

### a) Output functions

| Run | Observation |
|---|---|
| `./sched` (putchar) on the terminal | long blocks: about a thousand `A`, then about a thousand `B` |
| `./sched write` on the terminal | almost perfect `ABABAB…`, with rare `AA` or `AAAAB` hiccups |
| `timeout 2 ./sched write > out.txt` | **A = 479 669, B = 467 586** letters – an almost even 50/50 |

**Why:**

- `putchar` collects the letters in the stdio buffer **inside the process** (about 1 KB on a terminal). The kernel only sees one big `write` when the buffer is full – so the screen shows whole blocks.
- `write` hands every letter to the kernel. A and B run **at the same time on different cores**, and both write into the **same terminal**. The terminal is the shared resource; the kernel lets only one write in at a time, so the two processes take turns: `ABAB`.
- The terminal is slow (it has to draw every character), so both processes spend most of their time **blocked** waiting for it. Written to a file, both run freely and get nearly the same amount done.

### b) `renice`

```console
$ ps ax -o pid,ni,cmd | grep sched
   6921   0 ./sched write
   6922   0 ./sched write
$ renice 19 -p 6922
6922 (process ID) old priority 0, new priority 19
```

| Situation | Result |
|---|---|
| 12 free CPU threads, B at nice 19 | **no visible change** – still `ABAB` |
| both forced onto core 0 (`taskset -c 0`), both nice 0 | A = 1 115 834, B = 1 113 759 letters in 3 s; CPU 49.9 % / 49.9 % |
| both on core 0, B at nice 19 | terminal shows almost only `A`; `top`: **A 98.7 %, B 1.7 %** (PR 20 vs. 39) |

```console
    PID USER      PR  NI ... S  %CPU  COMMAND
   7241 student   20   0 ... R  98.7  sched
   7243 student   39  19 ... R   1.7  sched
```

**Why:** the nice value (−20 = highest priority … 19 = lowest) decides how the scheduler **divides** the CPU between processes that **compete** for it. With 12 free threads, A and B each get their own core – there is nothing to divide, so the nice value has nothing to decide. On a single shared core the scheduler gives almost all of the time to the higher priority. `PR` in `top` is the kernel priority, 20 + nice.

### c) 1 ms wait after each output

```console
$ timeout 2 ./sched write 1000 > sleep.txt
$ grep -o A sleep.txt | wc -l   →  1812
$ grep -o B sleep.txt | wc -l   →  1812
```

| | A | B |
|---|---|---|
| letters in 2 s (two runs) | 1 812 / 1 809 | 1 812 / 1 809 |
| `top` | 2.7 % CPU, state **S** (sleeping) | 2.7 % CPU, state **S** |

**Why:** `usleep()` moves the process from **Running → Blocked** (five-state model, lecture 05); when the time is up it becomes **Ready** again. Both processes need almost no CPU, so whenever one wakes up a core is free – no competition, exactly equal turns, perfect `ABAB`. About 905 letters per second means each loop takes **~1.1 ms**: 1 ms of sleep plus the time to wake up and be scheduled.

### d) Full CPU load

The machine was loaded in two ways, both confirmed in `top`:

| Load | How | `top` |
|---|---|---|
| bash | `for i in $(seq $(nproc)); do yes > /dev/null & done` | 12 × `yes`, state R, 5.9 % idle |
| [`load.c`](load.c) – asked for by the professor | parent calls `fork()` 12 times; every child runs `while (1) x++;`, the parent `wait()`s | 12 × `load` at ~100 %, state R, **0.0 % idle**, 99.1 % user |
| [`load_threads.c`](load_threads.c) | the same with `pthread_create()`: **one** process with 12 busy threads | thread alternative; not used for the measurements below |

Experiments a) and b) repeated under load, **without** `taskset`:

| Test | No load | Load (`yes`) | Load (`fork`) |
|---|---|---|---|
| a) letters in 2 s, A / B | 479 669 / 467 586 | 251 287 / 380 472 | 229 472 / 412 556 |
| b) CPU with B at nice 19, A / B | no difference | **91.7 % / 2.0 %** | **77.4 % / 1.3 %** |

![CPU share](fig1_cpu_share.svg)

![Letters under load](fig2_letters_under_load.svg)

**Why:** 12 load processes + A + B are 14 busy processes on 12 hardware threads – more work than cores. Every process now waits in the **Ready** queue for its time slice; the **timer interrupt** lets the kernel take the CPU away (**preemption**) and the scheduler picks the next process by priority. So:

- a) both get less CPU time (about a third fewer letters), and the split is no longer even – it depends on how the scheduler places 14 processes on 12 threads;
- b) the nice value finally matters **even without `taskset`**: B at nice 19 almost stops.

**Conclusion of 2.1:** priorities only matter when processes compete for the CPU – on one shared core or under full load. With free cores (b) or sleeping processes (c), the nice value has no effect.

### fork vs. threads for the load

| | `load.c` – `fork()` | `load_threads.c` – `pthread_create()` |
|---|---|---|
| Creates | 12 processes | 1 process with 12 threads |
| Memory | each child has its own (copied) address space | all threads share one address space |
| In `top` | 12 lines, ~100 % each (measured) | 1 line with up to 1200 % (12 threads × 100 %) |
| Parent waits with | `wait()` | `pthread_join()` |

Why exactly 12 children and not 2¹²: each child enters `while (1)` immediately and never returns to the `for` loop, so only the parent keeps forking.

---

## 2.2 Concurrent access to a file

### The task

Two processes A and B run continuously and take turns: A writes a short text into `data.txt`, B reads it, then they swap roles. Reading and writing the shared file is a **critical section** (lecture 02): without protection one process could read while the other is half-way through writing – a **race condition**.

### The program – [`files.c`](files.c)

One program, the locking method chosen on the command line:

```
./files lockfile    a) own lock file
./files flock       b) flock()
./files fcntl       b) fcntl()
```

Every loop iteration of A and B:

1. **enter** – get the lock;
2. **critical section** – read `data.txt`; the first letter of the text says who wrote last. If it was the other process (or the file is empty and I am A), print what I read and write my own message (`ftruncate` + `write`);
3. **leave** – release the lock;
4. sleep 100 ms **outside** the lock, so the other process gets its turn.

Each process opens `data.txt` itself **after** `fork()`. This matters for `flock()`: its lock belongs to the open file, so if both shared one open file they would share the lock and not exclude each other.

### a) Own lock file

```c
while ((lfd = open("data.lock", O_CREAT | O_EXCL | O_WRONLY, 0644)) == -1) {
    if (errno != EEXIST) { perror("open"); exit(1); }   /* real error */
    usleep(1000);                                       /* taken: wait, retry */
}
close(lfd);               /* I own the lock */
/* ... critical section ... */
unlink("data.lock");      /* release */
```

- `O_CREAT | O_EXCL` = "create the file **only if it does not exist yet**". The kernel does check and create in **one atomic step**, so A and B can never both get the lock. Doing it in two steps (`access()`, then `open()`) would be a race condition itself.
- This is a **binary semaphore**: creating the file is `sem_wait`, `unlink` is `sem_post` (see [`demos/sem_demo.c`](demos/sem_demo.c) for the real semaphore).
- Waiting is **polling** – try, sleep 1 ms, try again.

### b) Kernel lock with `fcntl()`

```c
struct flock fl = {0};
fl.l_type   = F_WRLCK;        /* exclusive write lock     */
fl.l_whence = SEEK_SET;
fl.l_start  = 0;
fl.l_len    = 0;              /* 0 = up to the end = whole file */
fcntl(fd, F_SETLKW, &fl);     /* W: wait until it is free */
/* ... critical section ... */
fl.l_type = F_UNLCK;
fcntl(fd, F_SETLK, &fl);
```

The lock sits on `data.txt` itself. If it is taken, the kernel puts the process into **Blocked** and wakes it (**Ready**) as soon as the lock is released – no polling.

### Results

Both methods produced the same, correct alternation:

```
A wrote: "A: message 1"
B read : "A: message 1"
B wrote: "B: message 1"
A read : "B: message 1"
A wrote: "A: message 2"
...
```

| Run | Messages | Order | `data.lock` |
|---|---|---|---|
| `./files lockfile` | up to message 307 | never a message skipped or read twice | appears and disappears – it exists only for microseconds per cycle |
| `./files fcntl` | up to message 190 | same | never appears |

The lock file is hard to catch with a single `ls`; a fast loop catches it:

```console
$ for i in $(seq 500); do ls data.lock 2>/dev/null; sleep 0.001; done
data.lock
```

### Which method is better?

| | a) Lock file | b) `fcntl()` |
|---|---|---|
| What is locked | nothing – `data.lock` is a separate file, only a convention | `data.txt` itself, recorded in the kernel |
| Atomic | only thanks to `O_EXCL` | yes, guaranteed by the kernel |
| Waiting | polling with `usleep` | process sleeps (Blocked) until woken |
| Process killed while holding the lock | `data.lock` stays → **stale lock**, everybody waits forever | kernel releases the lock automatically |
| Can be broken by | anyone deleting `data.lock` or ignoring it | programs that ignore the lock (it is advisory) |
| Extra features | – | shared read locks (`F_RDLCK`), byte ranges |

**I prefer `fcntl()`.** The lock file is only a convention: it guards the data file indirectly, anyone can delete or ignore it, and the programmer has to build atomicity (`O_EXCL`), the waiting loop, error handling and stale-lock cleanup by hand – complex, with a small guarding effect. With `fcntl()` the kernel holds the lock on the data file itself: atomic, no busy waiting, and released automatically when a process dies. `files.c` detects a stale `data.lock` at start-up and refuses to run until it is deleted.

---

## Building blocks – [`demos/`](demos)

Small programs, one concept each, written in the style of the lecture examples:

| File | Concept | Lecture |
|---|---|---|
| [`fork_demo.c`](demos/fork_demo.c) | `fork()` returns the child's PID to the parent and 0 to the child; `wait()` prevents zombies | 07 |
| [`sleep_demo.c`](demos/sleep_demo.c) | `sleep()` / `usleep()`: the process is blocked and uses no CPU | 05 |
| [`lockfile_demo.c`](demos/lockfile_demo.c) | two processes, one "database", a lock file as the key | 02 |
| [`sem_demo.c`](demos/sem_demo.c) | named POSIX semaphore: `sem_open`, `sem_wait`, `sem_post` (build with `-pthread`) | 02 |
| [`fcntl_demo.c`](demos/fcntl_demo.c) | the same with an `fcntl()` write lock | 02, 08 |

All three lock demos print `A: lock taken` → `A: done` → `B: lock taken` → `B: done` → …: never both inside at once.

## Build

```bash
gcc -Wall -o sched sched.c
gcc -Wall -o files files.c
gcc -Wall -o load load.c
gcc -Wall -o load_threads load_threads.c -pthread
```
