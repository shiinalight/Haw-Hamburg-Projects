# Operating Systems – Labs in C on Linux and the Raspberry Pi 5

Laboratory work for *Operating Systems / Betriebssysteme* (IE6-OS, lecture: Georg Westerkamp and Prof. Dr.-Ing. Holger Gräßner), HAW Hamburg, Information Engineering, winter semester 2026/27.

The lectures follow Stallings, *Operating Systems*: processes and their states, interrupts, scheduling, concurrency and critical sections, interprocess communication and network access. The labs make each of these visible on real hardware – an oscilloscope on a GPIO pin, the scheduler under full load, two processes fighting over one file, and a small network messenger between all Raspberry Pis in the lab.

| Lab | Topic | Key system calls and tools | Main result |
|---|---|---|---|
| [Lab 1](Lab1_GPIO_Register_Access/) | GPIO 24 at maximum speed: direct register access vs. the OS's GPIO interface; Linux and shell basics | `open("/dev/mem")`, `mmap`, `volatile`, `/proc/iomem`, libgpiod `gpioset`, oscilloscope | **19.9955 MHz** with registers vs. **967.53 Hz** with `gpioset` – about 20 000× |
| [Lab 2](Lab2_Processes_Scheduling_and_Locking/) | Two competing processes, priorities, full CPU load; concurrent file access with a lock file and kernel locks | `fork`, `wait`, `write` vs. `putchar`, `renice`, `taskset`, `top`, `pthread_create`, `open(O_CREAT\|O_EXCL)`, `unlink`, `fcntl`, `flock`, `sem_open` | on one core, nice 19 drops a process from 50 % to **1.7 %** CPU; with free cores it changes nothing |
| [Lab 3](Lab3_IPC_and_Client_Server/) | Signals, POSIX message queues, a TCP service through the internet superdaemon, a lab-wide messenger | `sigaction`, `kill`, `mq_open`/`mq_send`/`mq_receive`, `O_NONBLOCK`, xinetd, `execlp`, `socket`/`connect`, telnet | blocking queues shown live (`QSIZE:72`); messages from my PC land in the Pi's log; messenger answered by the room server |

Each lab folder contains the C programs (and shell scripts), a README with the theory, the commands, the measured results and how to explain them, and photos or figures where the result is physical.

## The thread through the labs

| | Lab 1 | Lab 2 | Lab 3 |
|---|---|---|---|
| Question | What does the OS cost – and what does it protect? | How does the OS share the CPU and a file? | How do separate processes and machines talk? |
| Key idea | a system call and a new process per pin change vs. one store into a mapped register | the scheduler only decides when processes compete; a critical section needs one atomic lock | the kernel carries events (signals) and data (queues); xinetd turns a stdin program into a network server |
| Process states | the register loop is always Running; `gpioset` processes are created and destroyed | Running ↔ Ready under load, Blocked while sleeping or waiting for a lock | Blocked on a full or empty queue; xinetd Blocked on its ports |
| Lecture | 03 Computer system overview, 05 Processes, 06 Linux basics | 02 Motivation (critical sections), 05 Processes, 07 Multitasking, 08 Files | 10 Interprocess communication, 12 Network access |

**Hardware and tools:** Raspberry Pi 5 (Raspberry Pi OS, kernel 6.18, libgpiod v2.2.1, xinetd), lab PC with Ubuntu and 12 CPU threads, Tektronix MSO 2024 oscilloscope, `gcc -Wall`, `ssh`/`scp`, `nano`, `top`, `ps`, `telnet`.

**Running the code:** every program builds with `gcc -Wall -o name name.c`; add `-pthread` for threads and semaphores and `-lrt` for message queues. Lab 1's `toggle.c` and Lab 3's xinetd services need root (`sudo`) on a Raspberry Pi 5.
