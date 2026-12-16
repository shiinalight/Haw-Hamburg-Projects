# Digital Design – VHDL Labs

Laboratory exercises for *Digital Design* (IE3-DI/DIL, Prof. Dr.-Ing. J. Rust), HAW Hamburg, Information Engineering, winter semester 2026/27.

The labs follow the digital design flow on an FPGA: describe a circuit in VHDL, verify it with a testbench in behavioral simulation, and later synthesize it for a Xilinx Artix-7 (XC7A100T).

| Lab | Topic | VHDL elements |
|---|---|---|
| [Lab 2](Lab2_VHDL_Essentials/) | From a gate schematic to Boolean equations, a design module and a testbench | entity/architecture, combinatorial process with variables, sensitivity list, component instantiation, stimuli process |
| [Lab 3](Lab3_Basic_Arithmetic_and_Status_Flags/) | 8-bit ripple-carry adder, adder/subtractor with status flags C, V, N, Z, on the FPGA board with timing analysis | for loop with variables, multiplexer with if/else, self-checking testbench with records, XDC pin constraints, synthesis vs. implementation timing |

Each lab folder contains the VHDL sources and a README with the derivation, the simulation results and how to read them. From Lab 3 on, the designs also run on the MODSYS 2.0 board, and the README includes the board tests and Vivado's timing reports.

**Tools:** Vivado (simulation, synthesis, implementation, programming), EDA Playground and GHDL.
