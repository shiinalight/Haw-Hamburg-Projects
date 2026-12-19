# Lab 1 – GPIO 24 at Maximum Speed: Registers vs. the Operating System

**Goal:** toggle GPIO 24 of a Raspberry Pi 5 as fast as possible, once by writing straight into the hardware registers and once through the operating system's GPIO interface, measure both with an oscilloscope, and explain the difference.

| Method | Path of one pin change | Measured frequency |
|---|---|---|
| [`toggle.c`](toggle.c): direct register access | one 32-bit store into a memory-mapped register | **19.9955 MHz** |
| [`toggle_gpioset.sh`](toggle_gpioset.sh): bash + libgpiod | new process → open GPIO chip → `ioctl` into the kernel → driver → register → exit | **967.53 Hz** |

The register version is about **20,000 times faster**. The whole lab is about where that factor comes from.

---

## 1. Background: how a pin is driven on the Pi 5

On the Pi 5 the 40-pin header is not controlled by the main SoC but by the **RP1 I/O chip**, which is connected over PCIe. Its registers are 32-bit cells mapped into the physical address space at base `0x1f00000000`. Three register blocks matter:

| Block | Job | Offset found on my Pi |
|---|---|---|
| `IO_BANK0` | `FUNCSEL` picks who drives the pin (5 = RIO, the "registered I/O" block) | `0xd0000` |
| `SYS_RIO0` | `OUT` = pin value, `OE` = output enable | `0xe0000` |
| `PADS_BANK0` | pad settings; bit 7 `OD` (output disable) must be 0 | `0xf0000` |

I read the offsets from the kernel's list of hardware regions (root only, otherwise all addresses show as 0):

```console
os@BSORSPI4:~/lab1 $ sudo grep gpio /proc/iomem
107d508500-107d50853f : 107d508500.gpio gpio@7d508500
107d517c00-107d517c3f : 107d517c00.gpio gpio@7d517c00
      1f000d0000-1f000dbfff : 1f000d0000.gpio gpio@d0000
      1f000e0000-1f000ebfff : 1f000d0000.gpio gpio@d0000
      1f000f0000-1f000fbfff : 1f000d0000.gpio gpio@d0000
```

The last three lines are the RP1 blocks in the order IO_BANK0, SYS_RIO0, PADS_BANK0; offset = start address − `0x1f00000000`. The first two belong to the SoC's own small GPIO controller and are not used for the header.

### The "doors" of a RIO register

Every RIO register can be written through four addresses:

| Address | Effect of writing value `v` |
|---|---|
| `+0x0000` | normal write |
| `+0x1000` | **XOR**: flip the bits that are 1 in `v` |
| `+0x2000` | **SET**: set the bits that are 1 in `v` |
| `+0x3000` | **CLEAR**: clear the bits that are 1 in `v` |

So `*(SYS_RIO0 + 0x1000) = 1u << 24` flips GPIO 24 in a single write, without reading the register and without touching the other 53 pins. That makes the toggle loop one instruction long.

---

## 2. Method 1: direct register access – [`toggle.c`](toggle.c)

User programs cannot use physical addresses. The program opens `/dev/mem` (a device file for physical memory, root only) and asks the kernel with `mmap()` to map the three register blocks into its own virtual address space. After that, the registers are just memory behind a `volatile uint32_t *`.

| Step | Code | Why |
|---|---|---|
| Open physical memory | `open("/dev/mem", O_RDWR \| O_SYNC)` | `O_SYNC`: no caching |
| Map the blocks | `mmap(NULL, size, PROT_READ\|PROT_WRITE, MAP_SHARED, fd, RP1_BASE + offset)` | one mapping per block; `MAP_FAILED` (not `NULL`) on error |
| **My part:** error check | `if (… == MAP_FAILED) { perror("mmap"); …; close(fd); return 1; }` | stop cleanly instead of using a broken pointer |
| Pin → RIO | `io_bank0[2*24+1] = (io_bank0[2*24+1] & ~0x1F) \| 5` | CTRL register of GPIO *n* is at byte `8n+4`, index `2n+1` |
| Pad on | `pads_bank0[1+24] &= ~(1u << 7)` | index 0 is VOLTAGE_SELECT, GPIO *n* at index `1+n` |
| Output enable | `sys_rio0[0x2004/4] = 1u << 24` | `OE` at `0x04`, through the SET door |
| Toggle forever | `while (1) *out_xor = 1u << 24;` | XOR door: every store flips the pin |

`volatile` is essential: without it the compiler sees the same value written again and again and may remove the stores.

```console
$ gcc -Wall -O2 -o toggle toggle.c
$ sudo ./toggle
FUNCSEL = 5, OD = 0
Toggling GPIO 24. Ctrl+C to stop.
```

`FUNCSEL = 5, OD = 0` confirms that the configuration registers were written correctly before the loop starts.

### Result

![Register toggle at 19.9955 MHz](images/scope_register_toggle_20MHz.jpg)

*Tektronix MSO 2024, 500 mV/div, 40 ns/div: a periodic signal at **19.9955 MHz**, i.e. one full period every 50 ns and one pin change every **25 ns**.*

At this speed the edges are no longer sharp and the swing on the screen is well below the 3.3 V logic level: the pin has to charge the jumper leads and the probe capacitance within a few nanoseconds. The frequency, not the amplitude, is the result here.

---

## 3. Method 2: the operating system's way – [`toggle_gpioset.sh`](toggle_gpioset.sh)

The kickoff sheet asks to use Linux's **GPIO character device** (`/dev/gpiochip*`, library and tools *libgpiod*), not the deprecated `/sys/class/gpio` interface. The professor asked for this attempt as a bash script. On the lab Pi:

```console
$ gpioset --version
gpioset (libgpiod) v2.2.1
```

In libgpiod v2, `gpioset` holds the line until it is killed; `-t0` makes it set the value and exit immediately, so a bash loop can alternate between 1 and 0:

```bash
while true
do
    gpioset -c gpiochip0 -t0 24=1
    gpioset -c gpiochip0 -t0 24=0
done
```

### Result

![bash gpioset toggle at 967.53 Hz](images/scope_bash_gpioset_967Hz.jpg)

*Same probe, 500 mV/div, 40 ns/div: the measurement reads **967.53 Hz**. At 40 ns/div only a single edge fits on the screen – the next one comes about half a millisecond later.*

---

## 4. Why 20 MHz vs. 1 kHz?

$$\frac{19.9955\ \text{MHz}}{967.53\ \text{Hz}} \approx 20\,700$$

| | Register toggle | bash + `gpioset` |
|---|---|---|
| Work per pin change | 1 store instruction | `fork()` + `exec()` a new process, load the program, open `/dev/gpiochip0`, request the line, `ioctl` to set it, release, exit, `wait()` in bash |
| User ↔ kernel switches | none (after the one-time `mmap`) | many system calls per change |
| Who protects the hardware | nobody – the program has raw access to physical memory | the kernel: line ownership, permissions, consistent state |
| Time per change | ~25 ns | ~0.5 ms |
| Limit | the PCIe path to the RP1 chip; every store has to travel over the bus | process creation and system calls |

**Connection to the lecture:**

- **Processes are expensive** (lecture 05/07): creating a process means a new PID, a process control block, an address space and loading a program. `gpioset` does this twice per period.
- **System calls cost a mode switch** (lecture 05, user vs. kernel mode): the CPU has to enter kernel mode and come back for every request.
- **Linux is not a real-time OS:** even the register loop can be paused at any moment, because timer interrupts and the scheduler may take the CPU away from it (lecture 03, interrupts). The output is fast, but not guaranteed to be regular.
- **Protection vs. speed:** `/dev/mem` bypasses the operating system's resource management completely – fast, but one wrong offset can crash the board. The GPIO character device is the safe, intended interface.

---

## 5. Getting a clean measurement (debugging the setup)

The first readings were not the toggle signal at all. These photos document how I narrowed it down:

| Step | Scope | What it showed | Fix |
|---|---|---|---|
| 1 | ![](images/debug_1_probe_unconnected.jpg) | flat line, 200 mV/div | probe not connected to the header yet |
| 2 | ![](images/debug_2_mains_hum_150Hz.jpg) | wavy signal at **150 Hz**, 5 mV/div | a floating probe picks up mains hum (a harmonic of 50 Hz) – Autoset zoomed into noise |
| 3 | ![](images/debug_3_tip_and_ground_swapped.jpg) | bursts at **2.52 MHz**, only millivolts | the toggle was already running, but the probe tip and ground lead were on the wrong jumpers, so only coupled noise was measured |
| 4 | ![](images/scope_register_toggle_20MHz.jpg) | clean **20 MHz** signal | tip on pin 18 (GPIO 24), ground on pin 20 |

Wiring used in the end:

![Header wiring diagram](images/probe_wiring_diagram.png)

| Probe and jumpers | Final setup |
|---|---|
| ![](images/probe_and_jumpers.jpg) | ![](images/setup_pi5_probe_on_gpio24.jpg) |

---

## 6. Linux basics (kickoff)

The kickoff also covered the Linux environment: working over SSH, copying with `scp`, editing with `nano`, compiling with `gcc`, and shell scripting. The exercises are in [`linux_basics/`](linux_basics):

| File | Topic |
|---|---|
| [`argvdemo.c`](linux_basics/argvdemo.c) | `argc`/`argv`: command-line arguments in C |
| [`exam.sh`](linux_basics/exam.sh) | `if` + `test`: "passed" above 50 %, otherwise "failed" |
| [`workdays.sh`](linux_basics/workdays.sh) | `case` on `date +%u`: remaining working days |
| [`loops.sh`](linux_basics/loops.sh) | the numbers 0–10 with `for`, `while` and `until` |

Workflow used on the lab Pi:

```bash
ssh os@141.22.13.16X                        # X = number of the Pi
scp toggle.c os@141.22.13.16X:lab1/         # copy from the lab PC
gcc -Wall -O2 -o toggle toggle.c && sudo ./toggle
sudo poweroff                               # at the end of the lab
```
