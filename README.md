# HAW Hamburg – Course Labs and Projects

Labs, reports and projects from my Bachelor of Science in **Information Engineering** at the Hamburg University of Applied Sciences (HAW Hamburg).
Each folder is one course. Below, every lab gets a short summary of what I built or measured and what it taught me.

Most labs were done in teams of two to four; my lab partners are named in each lab's own README or report.

## Quick guide

| If you're looking for… | Start here |
|---|---|
| Bare-metal C on a microcontroller | [Microcontrollers – Lab 3](Microcontrollers/Lab%203%20interrupt%20based%20distance%20measurement): interrupt-driven distance measurement on an ARM Cortex-M4F with direct register access, no polling |
| VHDL and FPGA work | [Digital Design – Lab 3](Digital%20Design/Lab3_Basic_Arithmetic_and_Status_Flags): 8-bit adder/subtractor with status flags on an Artix-7, with timing analysis |
| Embedded Linux | [Operating Systems – Lab 1](Operating%20Systems/Lab1_GPIO_Register_Access): Raspberry Pi 5 GPIO through memory-mapped registers, measured on the scope |
| DSP on real hardware | [Digital Signal Processing](Digital%20Signal%20Processing): fixed-point radix-2 FFT, a real-time spectrum analyser and [real-time FIR filters](Digital%20Signal%20Processing/Lab3_FIR_Filters) on a TI C6747 DSP |
| Signal processing in MATLAB | [Signals and Systems 2](Signals%20and%20Systems%202): sampling and aliasing, DTMF decoding with the FFT, system identification with white noise |
| Lab measurement and reporting | [Digital Communications](Digital%20Communications), [Electrical Engineering 1](Electrical%20Engineering%201), [Electronics 1](Electronics%201) |
| Object-oriented design and design patterns | [Software Engineering](Software%20Engineering) Labs 3–6, [Algorithms and Data Structures](Algorithms%20and%20Data%20Structures) |
| Distributed systems | [Software Engineering](Software%20Engineering) Lab 5 (Java RMI) and Lab 6 (JMS with ActiveMQ) |
| SQL and data modelling | [Databases](Databases): ER → relational mapping, joins, subqueries, aggregation and views on a 93,000-row flight dataset |

## Hardware, electronics and signals

### [Microcontrollers](Microcontrollers) – bare-metal C on the TI TM4C1294 (ARM Cortex-M4F)

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – GPIO, Keypad and BCD Display](Microcontrollers/Lab1) | Scanned a 4×4 hex keypad, detected multiple key presses and showed the key on a 7-segment display | GPIO configuration through registers, matrix scanning and debouncing |
| [Lab 2 – Ultrasonic Sensor and LED Pendulum](Microcontrollers/Lab%202%20ultrasonic%20sensor%20and%20LED%20pendulum) | Triggered an HC-SR04 sensor, measured the echo time and showed the distance on an LED pendulum | Generating and timing signals with Timer0, and checking them on an oscilloscope |
| [Lab 3 – Interrupt-Based Distance Measurement](Microcontrollers/Lab%203%20interrupt%20based%20distance%20measurement) | Rebuilt Lab 2 without any polling: timers and GPIO edges trigger the ISRs | NVIC and vector table, timer and edge interrupts, sharing data through `volatile`, double buffering |
| [Lab 4 – UART Communication](Microcontrollers/Lab%204%20UART%20communication) | Talked to a PC terminal over UART6, read text lines and decoded `led+2`-style commands to switch LEDs | UART frames, baud-rate divisors, parity and stop bits, pin muxing and string parsing |

### [Digital Design](Digital%20Design) – VHDL, Vivado, Artix-7 FPGA

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 2 – VHDL Essentials](Digital%20Design/Lab2_VHDL_Essentials) | Turned a gate-level schematic into Boolean equations, a VHDL design module and a testbench; checked it with behavioral simulation in Vivado | The basic VHDL flow: entity/architecture, multi-bit ports, writing a testbench and comparing simulation against hand-derived values |
| [Lab 3 – Basic Arithmetic and Status Flags](Digital%20Design/Lab3_Basic_Arithmetic_and_Status_Flags) | Built an 8-bit ripple-carry adder from full adders, extended it to an adder/subtractor with C, V, N and Z flags, ran it on the MODSYS 2.0 board and checked all 256 × 256 × 2 inputs with an exhaustive testbench | Two's-complement arithmetic and overflow, pin constraints (`.xdc`), getting a design onto real hardware, and reading Vivado timing reports to find the critical path |

### [Signals and Systems 1](Signals%20and%20Systems%201) – MATLAB

All four labs model the same RC low-pass and RLC resonant circuit, each time from a different angle.

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – RC Pulse Response](Signals%20and%20Systems%201/Lab1_RC_Pulse_Response) | Solved the RC low-pass analytically for a step, a delayed step and a rectangular pulse, and compared with MATLAB | Time invariance, and why a narrow pulse with constant area approaches the impulse response |
| [Lab 2 – State Space](Signals%20and%20Systems%201/Lab2_State_Space_Time_Domain) | Built state-space models of the RC and RLC circuits and computed impulse, step and arbitrary-input responses | Describing first- and second-order systems in state space with the Control System Toolbox |
| [Lab 3 – Transfer Functions](Signals%20and%20Systems%201/Lab3_Transfer_Functions_Feedback) | Derived transfer functions, poles and stability, combined both circuits in a feedback loop, applied the initial and final value theorems | Working in the s-domain and cross-checking it against the time-domain results |
| [Lab 4 – Bode Plots](Signals%20and%20Systems%201/Lab4_Bode_Frequency_Response) | Computed frequency responses and cut-off frequencies, turned the low-pass into a high-pass, tuned the RLC circuit for resonance | Reading and drawing Bode diagrams, and how component values shape a filter |

### [Signals and Systems 2](Signals%20and%20Systems%202) – MATLAB

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – Sampling and Discretization](Signals%20and%20Systems%202/Lab1_Sampling_and_Discretization) | Sampled and reconstructed a band-limited signal, forced aliasing, and discretized the RC/RLC models by hand and with `c2d` | The Nyquist limit in practice, sinc reconstruction, and why backward Euler is less accurate than zero-order hold |
| [Lab 2 – s- and z-Domain](Signals%20and%20Systems%202/Lab2_s_and_z_Domain) | Placed poles and zeros in the s-plane and z-plane and linked the two through $z = e^{sT_s}$ | How pole positions decide stability, oscillation and decay in continuous and discrete time |
| [Lab 3 – FFT and Touch-Tone](Signals%20and%20Systems%202/Lab3_FFT_and_Touch_Tone) | Predicted FFT spectra of test signals by hand, studied leakage and windowing, then decoded a phone number from a real DTMF recording with short-time spectra; built an [interactive explorer](Signals%20and%20Systems%202/Lab3_FFT_and_Touch_Tone/interactive) | Using the FFT on real data: amplitude and phase, spectral leakage, window choice and time–frequency analysis |
| [Lab 4 – Noise and System Identification](Signals%20and%20Systems%202/Lab4_Noise_and_System_Identification) | Analysed white noise (statistics, autocorrelation, power density spectrum), fed it through the RLC filter and reconstructed the filter's amplitude and phase response from input and output alone | Measuring an unknown system's frequency response with random signals |

### [Digital Signal Processing](Digital%20Signal%20Processing) – TI TMS320C6747 DSP (UniDAQ2 board)

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 2 – Radix-2 FFT and Real-Time Spectrum Analyser](Digital%20Signal%20Processing/Lab2_FFT_report%20%281%29.pdf) | Derived the butterfly equations and an 8-point FFT by hand, implemented the FFT in 16-bit fixed point, reproduced and fixed the overflow by scaling each stage by 1/2, extended it to 64 points and built a real-time spectrum analyser at 12.5 kHz | Fixed-point arithmetic and overflow on a real DSP; measured spectra matched theory within about 4 % |
| [Lab 3 – Real-Time FIR Filters](Digital%20Signal%20Processing/Lab3_FIR_Filters) | Designed two equiripple lowpass filters and a complementary highpass in MATLAB, quantised them to Q15, ran them in C at 25 kHz with a circular buffer, measured them with an audio analyser and profiled the code (about 22 % CPU load for two 67-tap filters) | How coefficient and accumulator word length limit the stopband: 16-bit coefficients hold an 80 dB design at about 70 dB, and a 16-bit accumulator costs another 12–15 dB |

### [Digital Communications](Digital%20Communications) – hands-on hardware lab

| Lab | What I did | What it taught me |
|---|---|---|
| [DCL-1 – Oscilloscope and Pseudo-Random Bit Sequences](Digital%20Communications/DCL_Lab1_Report_Overleaf__1_.pdf) | Triggered and measured signals on the oscilloscope, set up a pseudo-random generator for a maximal-length sequence and verified the 64 kbit/s bit rate by measurement | Careful scope work, and not trusting a generator setting without measuring it |
| [DCL-2 – Baseband Channel and Equalization](Digital%20Communications/DCL_Lab2_report.pdf) | Sent rectangular pulses over an RC cable model and studied how the channel distorts them | Why cables act as low-pass filters, how intersymbol interference closes the eye diagram, and how an equalizer reopens it (First Nyquist Criterion) |
| [DCL-3 – Impulse Transmission, Synchronisation and Matched Filter](Digital%20Communications/DCL_Lab3_Report_Overleaf.pdf) | Modulated a bit sequence onto a 20 kHz carrier (OOK and BPSK), demodulated it coherently, integrated over each bit, sampled against a threshold and added noise | The full receive chain: coherent demodulation, matched filtering, synchronisation and decisions under noise |

### [Electrical Engineering 1](Electrical%20Engineering%201) – circuit lab

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – Voltage and Current Measurement](Electrical%20Engineering%201/Electrical%20Engineering1%20Lab%20Report%201.pdf) | Measured voltage drop, no-load voltage and internal resistance; checked voltage dividers, current dividers and Thévenin's theorem | Using meters correctly, and calculating measurement error and correction |
| [Lab 2 – Non-Linear Characteristics and Wheatstone Bridge](Electrical%20Engineering%201/Electrical%20Engineering1%20Lab%20Report%202.pdf) | Recorded non-linear component characteristics and balanced a Wheatstone bridge | Measuring components that don't follow Ohm's law, and precise resistance measurement with a bridge |
| [Lab 3 – Reactive Power Compensation](Electrical%20Engineering%201/Electrical%20Engineering1%20Lab%20Repoert%203.pdf) | Measured the reactance of a capacitor and the impedance of an air coil and an iron-core coil | AC circuits with complex numbers and phasors, and the resonance condition for compensation |

### [Electronics 1](Electronics%201) – component lab

| Lab | What I did | What it taught me |
|---|---|---|
| Report 1 | Measured the series inductance of a wire resistor and the behaviour of series and parallel RLC circuits | That real components have parasitic effects, and how RLC circuits respond over frequency |
| Reports 2–3 | Measured diode characteristics | How a diode behaves in a real circuit compared with the ideal model |

## Software

### [Operating Systems](Operating%20Systems) – C on Linux and the Raspberry Pi 5

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – GPIO Register Access](Operating%20Systems/Lab1_GPIO_Register_Access) | Toggled GPIO 24 of a Pi 5 once by writing straight into the RP1 chip's memory-mapped registers (19.9955 MHz on the scope) and once through bash + libgpiod (967.53 Hz) | How a pin is really driven on the Pi 5, and where the factor of about 20,000 goes: processes, system calls and the driver stack |
| [Lab 2 – Processes, Scheduling and Locking](Operating%20Systems/Lab2_Processes_Scheduling_and_Locking) | Watched the scheduler split the CPU between forked processes, changed priorities with `nice`, loaded all 12 threads, and protected a shared file with a lock file, `flock()` and `fcntl()` | Buffered vs. unbuffered output, scheduling under load, race conditions and why kernel locks beat hand-made lock files |
| [Lab 3 – IPC and Client–Server](Operating%20Systems/Lab3_IPC_and_Client_Server) | Reloaded a program's config with signals, passed data through POSIX message queues, and turned a `stdin → file` program into a TCP service with xinetd; ended with a messenger between all Pis in the lab | The main Linux IPC mechanisms and how much of a network service the OS can do for you |

### [Algorithms and Data Structures](Algorithms%20and%20Data%20Structures) – Java, no `java.util` collections

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – Elementary Data Structures](Algorithms%20and%20Data%20Structures/Lab1_Elementary_Data_Structures) | Wrote a doubly linked list, a dequeue on top of it and a stack, plus conversions between them | Pointer edge cases (empty list, last element) and composition over duplicated logic |
| [Lab 2 – Dequeue Sort](Algorithms%20and%20Data%20Structures/Lab2_Dequeue_Sort) | Invented a sorting algorithm that may only use dequeues as temporary storage | Designing an algorithm under strict constraints and reasoning about its cost |
| [Lab 3 – Search Trees](Algorithms%20and%20Data%20Structures/Lab3_Search_Trees) | Built a binary search tree with an in-order iterator and used it to prove the tree stays sorted | BST operations (insert, delete, successor) and implementing Java's `Iterator` |
| [Lab 4 – Graphs](Algorithms%20and%20Data%20Structures/Lab4_Graphs) | Stored a weighted graph as adjacency lists, drew it in Swing, and highlighted a path found by my own algorithm | Adjacency lists vs. matrices, and turning a UML diagram into code |
| [Harry Plotter](Algorithms%20and%20Data%20Structures/Worksheet1_HarryPlotter) | A Swing function plotter with zoom, pan, zeros/extrema and histograms | GUI programming and coordinate transforms |
| [Earlier versions (WS 2025/26)](Algorithms%20and%20Data%20Structures/Earlier_Labs_WS2025) | Quicksort with pivot strategies and a live bar chart; two BST labs with tree merging | Pivot choice, and debugging an iterator that broke while the tree changed under it |
| [Lecture exercises](Algorithms%20and%20Data%20Structures/Lecture_Exercises) | A list-based stack, a generic BST with JUnit 5 tests, complete trees in arrays, insertion and selection sort | Generics, unit testing, and array-based trees |

### [Databases](Databases) – PostgreSQL in pgAdmin 4

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – Getting Started](Databases/Lab1) | Set up PostgreSQL 18 with pgAdmin 4, created and queried first tables | Basic table design and choosing data types (e.g. `bigint` for populations) |
| [Lab 2 – Joins and Set Operations](Databases/Lab2) | Queried recipe and country databases with `JOIN`, `UNION`, `INTERSECT`, `EXCEPT`, and wrote requirements questions for a customer | Combining tables, and starting a data model from customer requirements |
| [Lab 3 – ER to Relational to SQL](Databases/Lab3) | Mapped a fitness-studio ER model to a relational model and created it in SQL | Mapping rules for composite, multivalued and derived attributes and for 1:1, 1:N and N:M relationships |
| [Lab 4 – Flights](Databases/Lab4_Flights) | Added keys to raw flight data (93,260 rows), removed duplicates, and answered questions with subqueries, `GROUP BY`/`HAVING` and a view | Working with real, messy data and writing the same query in several equivalent ways |
| [Practice Exam](Databases/Practice_Exam) | Team answers on normalization, SQL and a hospital ER model | Functional dependencies, anomalies and 3NF |

### [Software Engineering](Software%20Engineering) – a robot vacuum monitoring app, from requirements to a distributed system

All labs build on the same project, so together they show one system growing step by step.

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 2 – Requirements](Software%20Engineering/Lab2) | Wrote use cases, use-case and activity diagrams in PlantUML, a React UI prototype and a Java CLI simulation of the robot firmware for an offline voice-control feature | Requirements engineering across teams, and prototyping to check them |
| [Lab 3 – Domain Model and Sequence Diagrams](Software%20Engineering/Lab3) | Picked a use-case cluster, built the domain model and a class model in BlueJ, and drew sequence diagrams | Going from use cases to classes and their interactions |
| [Lab 4 – Design Patterns](Software%20Engineering/Lab4_Nooshin) | Applied Observer (robot status), Decorator (map layers for rooms and regions) and Singleton (app controller) | When each GoF pattern fits, and what it changes in the code |
| [Lab 5 – Java RMI](Software%20Engineering/Lab5_Nooshin) | Split the demonstrator into a robot-side server and an app-side client with remote interfaces and DTOs | Client–server contracts and what changes when objects live in two JVMs |
| [Lab 6 – Message-Oriented Middleware](Software%20Engineering/Lab6_Nooshin) | Replaced RMI with JMS messaging through an ActiveMQ broker, with build and run scripts | Asynchronous messaging and decoupling sender from receiver |

### [Software Construction 1 – C](Software%20Construction%201-%20C)

| Lab | What I did | What it taught me |
|---|---|---|
| Lab 2 | Printed a chess board's fields and solved the wheat-and-chessboard problem in several versions | Loops, formatted output and integer overflow with 64-bit types |
| Lab 3 | Functions on GPS coordinates: hemisphere checks and distances with the haversine formula | Writing and testing small functions, and floating-point math in C |

### [Software Construction 2 – Java](Software%20Construction%202-%20Java)

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 1 – Rooster Model](Software%20Construction%202-%20Java/Lab1_Rooster_Model) | Drew a rooster from 10+ part classes, each with its own `drawAt(left, bottom)` | Splitting a whole into parts, composition, and drawing polygons with Java 2D |
| [Labs 2–3 – Rooster Scene and GUI](Software%20Construction%202-%20Java/Lab2-3_Rooster_Scene_and_GUI) | Built an inheritance hierarchy three levels deep, a scene of randomly sized roosters that never overlap, and Swing buttons that change the scene ([intermediate step](Software%20Construction%202-%20Java/Lab2_Rooster_Intermediate)) | Inheritance, aggregation vs. composition, interfaces for collision checks, and Swing event handling |
| [Lecture exercises](Software%20Construction%202-%20Java/Lecture_Exercises) | Small programs: Template Method text converters, a Decorator for car equipment, a Stroop-effect game | Applying design patterns in small, focused examples |

## Tools used across these labs

MATLAB (Control System and Signal Processing Toolboxes) · VHDL with Vivado, GHDL and EDA Playground · C on Linux and the Raspberry Pi · Code Composer Studio on a TI DSP and a TM4C1294 LaunchPad · Java (Swing, RMI, JMS/ActiveMQ, BlueJ) · React · PostgreSQL with pgAdmin 4 · PlantUML · LaTeX/Overleaf · oscilloscopes, function generators and multimeters

— Nooshin Pourkamali
