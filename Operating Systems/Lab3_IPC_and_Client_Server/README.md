# Lab 3 – Interprocess Communication and a Client–Server Messenger

**Goal:** use the ways Linux processes talk to each other – **signals** for events, **message queues** for data – and build a network service in which the operating system does almost all of the work: a server program that is just `stdin → file`, turned into a TCP service by the internet superdaemon **xinetd**, and finally a small messenger between all Raspberry Pis in the lab.

| Part | Program | Ran on | Result |
|---|---|---|---|
| 3.1 Signals | [`reload.c`](reload.c) | lab PC | file reread only on `SIGUSR1` / `SIGQUIT`, never otherwise |
| 3.2 Message queues | [`mq_send.c`](mq_send.c), [`mq_recv.c`](mq_recv.c) | lab PC | sender blocks on a full queue, receiver on an empty one; `O_NONBLOCK` gives `EAGAIN` |
| 3.3 Server | [`peer.c`](peer.c) + [`xinetd/peer`](xinetd/peer) | Raspberry Pi 5 | telnet from the PC → line in `/var/chat/room.log` |
| 3.3 Messenger | [`chat.c`](chat.c) + [`xinetd/chat`](xinetd/chat) | Raspberry Pi 5 | `/canary` answered by the room server; chatting with the class |

Why interprocess communication at all: every process has its own **protected address space** (lecture 02, 05). Process A cannot read B's variables, so the **kernel** has to carry events and data between them.

| Method | Carries | Addressed by | Lecture properties |
|---|---|---|---|
| Signal | only a number, no data | PID | asynchronous; no order, no priorities, no queue |
| Pipe / FIFO | byte stream | – / file name | pipe: related processes only; FIFO: any process |
| Message queue | separate messages | `/name` | priorities, defined order, handled by the kernel |
| Socket | byte stream / packets | IP + port | between machines – the base of client–server |

---

## 3.1 Reconfiguring a program via signal – [`reload.c`](reload.c)

The program reads a text file and prints it every second. It reads the file **again only when a signal arrives** – the same mechanism real daemons use to reload their configuration without restarting.

```c
volatile sig_atomic_t reload = 0;

void sigh(int signum) { reload = 1; }      /* handler: only set a flag */

struct sigaction act = {0};
act.sa_handler = sigh;
sigemptyset(&act.sa_mask);
sigaction(SIGUSR1, &act, NULL);            /* kill -USR1 <pid> */
sigaction(SIGQUIT, &act, NULL);            /* Ctrl+\ on the keyboard */

while (1) {
    if (reload) { reload = 0; read_file(...); }   /* the only place the file is read */
    printf("%s", text);
    sleep(1);
}
```

**Design:** a signal is a **software interrupt** – it can arrive at any instruction of `main`. The handler therefore does the smallest possible thing (set a `volatile sig_atomic_t` flag); the file is read in `main` at a safe point. A signal also wakes `sleep()` early, so the reload is immediate.

### Test

| Step | Terminal 2 | Terminal 1 shows |
|---|---|---|
| start | – | `hello version 1` every second |
| change the file | `echo "NEW version 2" > text.txt` | **still** `hello version 1` – no signal, no reread |
| send SIGUSR1 | `kill -USR1 $(pgrep reload)` | `--- signal received: reading text.txt again ---`, then `NEW version 2` |
| change again | `echo "third version 3" > text.txt` | still `NEW version 2` |
| SIGQUIT | `kill -QUIT $(pgrep reload)` (= **Ctrl+\\**) | `--- signal received ---`, then `third version 3` |
| Ctrl+C | – | program ends: **SIGINT** has no handler, so the default action (terminate) runs |

On the German keyboard, Ctrl+\\ is **Strg + AltGr + ß**.

| Keyboard | Signal | Default action |
|---|---|---|
| Ctrl+C | SIGINT | terminate |
| Ctrl+\\ | SIGQUIT | terminate + core dump |
| Ctrl+Z | SIGTSTP | stop (pause) |

---

## 3.2 Message queues – [`mq_send.c`](mq_send.c), [`mq_recv.c`](mq_recv.c)

Two **separate programs** in two terminals, connected only by the POSIX message queue `/lab3` in the kernel. The queue is deliberately tiny so that blocking is easy to see:

```c
attr.mq_maxmsg  = 3;          /* only 3 messages fit */
attr.mq_msgsize = 80;
mq = mq_open("/lab3", O_WRONLY | O_CREAT, 0644, &attr);    /* receiver: O_RDONLY */
mq_send(mq, msg, strlen(msg) + 1, 0);       /* blocks when the queue is full  */
mq_receive(mq, msg, sizeof msg, &prio);     /* blocks when the queue is empty */
```

Options: `./mq_send [count] [delay_ms] [nb]`, `./mq_recv [delay_ms] [nb]`, `./mq_recv clean` (`mq_unlink`); `nb` opens the queue with `O_NONBLOCK`.

### Parameter variation

| # | Test | Observation |
|---|---|---|
| 1 | receiver running, `./mq_send 5` | receiver prints messages 1–5 in order, all from the sender's PID |
| 2 | **no receiver**, `./mq_send 6` | messages 1–3 sent, then the sender **hangs at message 4**: queue full, `mq_send` blocks |
| 3 | look into the kernel while it hangs | `cat /dev/mqueue/lab3` → `QSIZE:72` |
| 4 | start `./mq_recv` | receiver gets 1–3, and the blocked sender **continues immediately** with 4–6 |
| 5 | `./mq_recv` on an empty queue | waits silently; one `./mq_send 1` and the message arrives at once |
| 6 | `./mq_send 5 0 nb` into a fresh queue | 1–3 sent, 4 and 5: `queue FULL -> EAGAIN (not sent)` |
| 7 | `./mq_recv 0 nb` on an empty queue | `queue EMPTY -> EAGAIN` every second instead of waiting |

```console
$ cat /dev/mqueue/lab3
QSIZE:72         NOTIFY:0     SIGNO:0     NOTIFY_PID:0
```

`QSIZE:72` = 3 messages × 24 bytes (`"message 1 from PID 6359"` = 23 characters + `'\0'`) – the messages are stored **in the kernel**, not in either program.

**Blocking in terms of process states** (lecture 05): a sender on a full queue or a receiver on an empty queue goes from **Running → Blocked** and uses no CPU; the kernel moves it back to **Ready** when the other side changes the queue. With `O_NONBLOCK` the call returns −1 at once with `errno = EAGAIN`, and the program decides itself what to do.

---

## 3.3 Client–server with the internet superdaemon

### Architecture

```mermaid
flowchart LR
    subgraph PC["Lab PC (client)"]
        T1["telnet …168 2324"]
        T2["telnet …168 2323"]
    end
    subgraph PI["Raspberry Pi 5 os8 (server)"]
        X["xinetd<br/>listens on 2323 + 2324"]
        P["peer<br/>stdin → room.log"]
        C["chat<br/>parent: stdin → server<br/>child: tail -f room.log"]
        L[("/var/chat/room.log")]
    end
    S["Room server<br/>(Pi 0, port 2325)"]
    T1 --> X
    T2 --> X
    X -- "fork + exec,<br/>socket = stdin/stdout" --> P
    X -- "fork + exec" --> C
    P --> L
    L --> C
    C -- "send_line()" --> S
    S -- "messages of the others<br/>to port 2324" --> X
```

A normal TCP server has to do `socket → bind → listen → accept → read/write` itself (lecture 12, `simple_iterative_server.c`). **xinetd** does all of that: it listens on the port, and for every connection it starts the configured program with `fork` + `exec` and connects the socket to the program's **stdin and stdout**. The server program needs no network code at all.

### The server program – [`peer.c`](peer.c)

```c
FILE *fp = fopen("/var/chat/room.log", "a");          /* append */
while (fgets(line, sizeof line, stdin) != NULL) {     /* until the client closes */
    fputs(line, fp);
    fflush(fp);                                       /* in the file at once */
}
```

`fflush` after every line matters: otherwise the text waits in the stdio buffer and appears in the log only when the program ends.

### The service – [`xinetd/peer`](xinetd/peer)

```
service peer
{
    type        = UNLISTED      # not in /etc/services
    port        = 2324
    socket_type = stream        # TCP byte stream
    protocol    = tcp
    wait        = no            # a new peer process for every connection
    user        = os            # runs with the rights of user os
    server      = /usr/local/bin/peer
    disable     = no
}
```

### Running it on the Pi

![Raspberry Pi 5 os8](images/raspberry_pi_os8.jpg)

*The lab Pi (number 8, written on the Ethernet port) with power and network.*

```console
os@os8:~/lab3 $ whoami && hostname -I
os
141.22.13.168
os@os8:~/lab3 $ sudo mkdir -p /var/chat && sudo touch /var/chat/room.log && sudo chown -R $USER /var/chat
os@os8:~/lab3 $ gcc -Wall -o peer peer.c
os@os8:~/lab3 $ echo test | ./peer && cat /var/chat/room.log
test
os@os8:~/lab3 $ sudo cp peer /usr/local/bin/
os@os8:~/lab3 $ sudo cp peer.xinetd /etc/xinetd.d/peer
os@os8:~/lab3 $ sudo systemctl restart xinetd
os@os8:~/lab3 $ sudo systemctl status xinetd
● xinetd.service - Xinetd A Powerful Replacement For Inetd
     Loaded: loaded (/usr/lib/systemd/system/xinetd.service; enabled; ...)
     Active: active (running) since Wed 2026-12-09 13:12:33 CET; 29ms ago
   Main PID: 1014 (xinetd)
os@os8:~/lab3 $ sudo ss -tlnp | grep 2324
LISTEN 0      64                 *:2324            *:*    users:(("xinetd",pid=1014,fd=5))
```

xinetd (PID 1014) – not `peer` – owns the listening socket. `peer` only exists while a client is connected.

**Test from the lab PC:**

```console
student@PC2880:~$ telnet 141.22.13.168 2324
Trying 141.22.13.168...
Connected to 141.22.13.168.
Escape character is '^]'.
hello
```

```console
os@os8:~/lab3 $ cat /var/chat/room.log
test
hello
```

`hello` travelled from the PC over TCP to port 2324, xinetd started `peer`, and `peer` appended it to the log. The connection was closed from the server side with `pkill peer` (telnet: *Connection closed by foreign host*).

### Extra: the lab messenger – [`chat.c`](chat.c)

`chat` runs behind port **2323** and has two jobs at once, so it splits itself with `fork()`:

| Gap | Solution | Why |
|---|---|---|
| 1 | `#define NAME "Nooshin"` | my name in front of every message |
| 2 | `#define SERVER "141.22.13.160"` | the room server (Pi 0) |
| 3 | `int child = fork();` | one process reads what I type, one shows new messages |
| 4 | `execlp("tail", "tail", "-n", "0", "-f", LOG, NULL);` | the child **becomes** `tail -f`: **l** = arguments listed one by one, **p** = `tail` is searched in `PATH` |
| 5 | `send_line(SERVER, PORT, msg);` | send to the server on port 2325 |

[`sendline.h`](sendline.h) was provided with the lab. It is the client side of lecture 12: `socket(AF_INET, SOCK_STREAM, 0)` → fill `sockaddr_in` (`htons(port)`, `inet_pton`) → `connect` → `write` → `close`, with a 1.5 s send timeout and one retry so a single lost connection does not lose the message.

**Two ports, two doors:** 2323 is the door for what I type (`chat` sends it to the server), 2324 is the door for what the server sends (`peer` only stores it, never forwards). With a single door a message would circle forever.

```console
student@PC2880:~/Downloads$ telnet 141.22.13.168 2323
Trying 141.22.13.168...
Connected to 141.22.13.168.
Escape character is '^]'.
/canary
Server: Good job, you are done with the task!
Student 1: HELLO guys!!!
Student 1: is there anybody out there???
Student 1: Hello hello is there anybody out there???
yesss
Student 1: Those who can read this message can go home!
thank youuu
```

What happened for `/canary`: telnet → port 2323 → xinetd starts `chat` → the parent sends the line to the room server → the server answers to port 2324 on my Pi → xinetd starts `peer` → the answer lands in `room.log` → the child (`tail -f`) prints it in my telnet window. Messages of other students arrive the same way; my own lines are not sent back to me.

---

## Concepts in one table

| Concept | Where it appeared |
|---|---|
| Signal = software interrupt, asynchronous | 3.1: reload on `SIGUSR1`/`SIGQUIT`, `kill(child, SIGTERM)` at the end of `chat` |
| Interrupt vs. trap | interrupt: external event (timer, I/O); trap: caused by the current instruction (division by zero → `SIGFPE`) |
| Blocked / Ready | 3.2: full or empty queue; 3.3: xinetd waiting on its ports |
| `fork` + `exec` | 3.3: xinetd starting `peer`/`chat`; `chat` turning its child into `tail` |
| stdin/stdout as an interface | 3.3: `peer` never sees the network |
| TCP client | `sendline.h`: `socket`, `connect`, `write`, `close` |

## Build

```bash
gcc -Wall -o reload reload.c
gcc -Wall -o mq_send mq_send.c -lrt
gcc -Wall -o mq_recv mq_recv.c -lrt
gcc -Wall -o peer peer.c
gcc -Wall -o chat chat.c        # needs sendline.h in the same folder
```
