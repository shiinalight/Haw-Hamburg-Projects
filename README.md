# HAW Hamburg – Course Labs and Projects

Labs, reports and projects from my Bachelor of Science in **Information Engineering** at the Hamburg University of Applied Sciences (HAW Hamburg).
Each folder is one course. Below, every lab gets a short summary of what I built or measured and what it taught me.

Most labs were done in teams of two to four; my lab partners are named in each lab's own README or report.

## Quick guide

| If you're looking for… | Start here |
|---|---|
| VHDL and FPGA work | [Digital Design – Lab 3](Digital%20Design/Lab3_Basic_Arithmetic_and_Status_Flags): 8-bit adder/subtractor with status flags on an Artix-7, with timing analysis |
| Low-level C and embedded Linux | [Operating Systems – Lab 1](Operating%20Systems/Lab1_GPIO_Register_Access): Raspberry Pi 5 GPIO through memory-mapped registers, measured on the scope |
| DSP on real hardware | [Digital Signal Processing](Digital%20Signal%20Processing): fixed-point radix-2 FFT and a real-time spectrum analyser on a TI C6747 DSP |
| Signal processing in MATLAB | [Signals and Systems 2](Signals%20and%20Systems%202): sampling and aliasing, DTMF decoding with the FFT, system identification with white noise |
| Lab measurement and reporting | [Digital Communications](Digital%20Communications), [Electrical Engineering 1](Electrical%20Engineering%201), [Electronics 1](Electronics%201) |
| Object-oriented design and design patterns | [Software Engineering](Software%20Engineering) Labs 3–6, [Algorithms and Data Structures](Algorithms%20and%20Data%20Structures) |
| Distributed systems | [Software Engineering](Software%20Engineering) Lab 5 (Java RMI) and Lab 6 (JMS with ActiveMQ) |
| SQL and data modelling | [Databases](Databases): ER → relational mapping, joins, subqueries, aggregation and views on a 93,000-row flight dataset |

## Hardware, electronics and signals

### [Digital Design](Digital%20Design) – VHDL, Vivado, Artix-7 FPGA

| Lab | What I did | What it taught me |
|---|---|---|
| [Lab 2 – VHDL Essentials](Digital%20Design/Lab2_VHDL_Essentials) | Turned a gate-level schematic into Boolean equations, a VHDL design module and a testbench; checked it with behavioral simulation in Vivado | The basic VHDL flow: entity/architecture, multi-bit ports, writing a testbench and comparing simulation against hand-derived values |
| [Lab 3 – Basic Arithmetic and Status Flags](Digital%20Design/Lab3_Basic_Arithmetic_and_Status_Flags) | Built an 8-bit ripple-carry adder from full adders, extended it to an adder/subtractor with C, V, N and Z flags, ran it on the MODSYS 2.0 board and checked all 256 × 256 × 2 inputs with an exhaustive testbench | Two's-complement arithmetic and overflow, pin constraints (`.xdc`), getting a design onto real hardware, and reading Vivado timing reports to find the critical path |
