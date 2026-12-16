# Lab 3 – Basic Arithmetic and Status Flags

An 8-bit ripple-carry adder is built from full adders in VHDL, extended into an adder/subtractor with the status flags C, V, N and Z, verified in simulation, run on the Artix-7 FPGA of the MODSYS 2.0 board, and analysed with Vivado's timing reports.

**Part 1 – Adder:** [`adder.vhd`](Part1_Adder/adder.vhd) · [`adder_tb.vhd`](Part1_Adder/adder_tb.vhd) · [`adder.xdc`](Part1_Adder/adder.xdc)
**Part 2 – Adder/subtractor:** [`addsub.vhd`](Part2_AddSub/addsub.vhd) · [`addsub_tb.vhd`](Part2_AddSub/addsub_tb.vhd) · [`addsub.xdc`](Part2_AddSub/addsub.xdc)
**Extra check:** [`verification/exhaustive_tb.vhd`](verification/exhaustive_tb.vhd)
**Tools:** Vivado 2025.2 (target XC7A100T CSG324-1), EDA Playground (Cadence Xcelium) and GHDL for simulation.

## Results at a glance

| | Part 1: adder | Part 2: addsub |
|---|---|---|
| Function | S = A + B + ci, carry out co | S = A + B (sel = 0) or A − B (sel = 1), flags C, V, N, Z |
| Simulation | 12 test vectors, no assertion warnings | 12 test vectors, no assertion warnings |
| Exhaustive check | all 256 × 256 × 2 inputs, 0 errors | all 256 × 256 × 2 inputs, 0 errors |
| Board test | 0 + 31 = 31 | 4 + 5 = 9, 4 − 5 = −1, 127 + 1 with V and N |
| Critical path, synthesis | 8.553 ns (A[1] → S[6]) | – |
| Critical path, implementation | 15.815 ns (B[0] → S[6]) | 17.766 ns (B[0] → N) |

```
Lab3_Basic_Arithmetic_and_Status_Flags/
├── Part1_Adder/       adder.vhd, adder_tb.vhd, adder.xdc
├── Part2_AddSub/      addsub.vhd, addsub_tb.vhd, addsub.xdc
├── verification/      exhaustive_tb.vhd
└── figures/           diagrams, simulation waveforms, board photos, Vivado screenshots
```

---

## Part 1 – Ripple-carry adder

### Full adder

A full adder adds three bits: a, b and the carry c from the bit to its right. Its output is the number of ones, written in binary as (co, S).

| a | b | c | co | S |
|---|---|---|---|---|
| 0 | 0 | 0 | 0 | 0 |
| 0 | 0 | 1 | 0 | 1 |
| 0 | 1 | 0 | 0 | 1 |
| 0 | 1 | 1 | 1 | 0 |
| 1 | 0 | 0 | 0 | 1 |
| 1 | 0 | 1 | 1 | 0 |
| 1 | 1 | 0 | 1 | 0 |
| 1 | 1 | 1 | 1 | 1 |

The sum of products of the rows with a 1, simplified:

```math
S = a \oplus b \oplus c \qquad\qquad c_o = a\,b + c\,(a \oplus b)
```

S is 1 for an odd number of ones. The carry is 1 when both bits are 1 (*generate*) or when exactly one is 1 and a carry comes in (*propagate*).

### Eight full adders in a chain

![8-bit ripple-carry adder](figures/ripple_carry_adder.svg)

The carry out of each stage is the carry in of the next. FA7 cannot settle before the carry has passed through FA0 to FA6, so the delay grows with the number of bits. The timing results below show this.

### Design module

[`adder.vhd`](Part1_Adder/adder.vhd) has one combinatorial process with the three steps from the lecture:

1. **Variable assignment:** copy `A`, `B`, `ci` into variables.
2. **Data processing:** `for i in 0 to 7 loop` – each iteration is one full adder. The sum line comes first, because it needs the carry *into* the stage; the next line overwrites `c_v` with the carry *out*.
3. **Signal assignment:** copy the variables to `S` and `co`.

`c_v` is a variable, so each iteration sees the carry of the previous one immediately. Synthesis unrolls the loop into eight parallel copies of the hardware. `numeric_std` is not used: the adder is built from the gate equations only.

### Testbench and simulation

[`adder_tb.vhd`](Part1_Adder/adder_tb.vhd) is self-checking. Each record of `TEST_DATA` holds the inputs and the expected outputs; the stimuli process applies one record every 100 ns and an `assert` reports any difference.

| A | B | ci | S | co | Why |
|---|---|---|---|---|---|
| 15 | 1 | 0 | 16 | 0 | carry ripples over 4 bits |
| 127 | 1 | 0 | 128 | 0 | ripple up to the MSB |
| 128 | 128 | 0 | 0 | 1 | carry out only |
| 255 | 1 | 0 | 0 | 1 | carry through all 8 stages |
| 170 | 85 | 0 | 255 | 0 | `10101010 + 01010101`, no carry |
| 170 | 85 | 1 | 0 | 1 | same with ci: longest ripple |
| 255 | 255 | 1 | 255 | 1 | maximum, 511 |
| 100 | 50 | 0 | 150 | 0 | normal case |

The first three and the last vector were given; the eight above were added. The simulation ends at 1500 ns (12 vectors × 100 ns + 300 ns) with no warnings:

![Part 1 simulation in EPWave, decimal radix](figures/part1_simulation_waveform.png)

`co` goes high exactly when the true sum is 256 or more; S then shows the sum minus 256.

### On the board

Two IO boards sit on Connector 3 and Connector 4 of the MODSYS 2.0 board. The pins are set in [`adder.xdc`](Part1_Adder/adder.xdc); every pin of the template that is not used is commented out.

| Port | Board element |
|---|---|
| A(7:0) | switches SW7–SW0, Connector 3 |
| B(7:0) | switches SW7–SW0, Connector 4 |
| ci | button T0, Connector 3 |
| S(7:0) | LED7–LED0, Connector 3 |
| co | LED8, Connector 3 |

![Board setup](figures/board_setup.jpg)

**Test 0 + 31:** SW4–SW0 up on Connector 4, all switches down on Connector 3 → LED4–LED0 on, LED8 off. S = `00011111` = 31, co = 0.

![0 + 31 on the board](figures/part1_board_0_plus_31.jpg)

### Timing: synthesis vs. implementation

Without a clock or timing constraint, every path is *unconstrained* (Report Timing Summary → Unconstrained Paths → NONE to NONE → Setup) and the slack is infinite. Each row is one path from an input pin to an output pin.

| To | Synthesis: total (ns) | Synthesis: logic / net | Implementation: total (ns) | Implementation: logic / net | Levels |
|---|---|---|---|---|---|
| S[0] | 6.772 | 5.167 / 1.606 | 12.310 | 5.167 / 7.143 | 3 |
| S[1] | 6.790 | 5.184 / 1.606 | 12.577 | 5.414 / 7.162 | 3 |
| S[2] | 7.405 | 5.332 / 2.073 | 12.723 | 5.305 / 7.418 | 4 |
| S[3] | 7.388 | 5.315 / 2.073 | 13.254 | 5.287 / 7.967 | 4 |
| S[4] | 7.968 | 5.428 / 2.540 | 14.105 | 5.636 / 8.469 | 5 |
| S[5] | 7.982 | 5.442 / 2.540 | 14.483 | 5.650 / 8.833 | 5 |
| S[6] | **8.553** | 5.546 / 3.007 | **15.815** | 5.992 / 9.823 | 6 |
| S[7] | 8.539 | 5.532 / 3.007 | 15.375 | 5.978 / 9.397 | 6 |
| co | 8.547 | 5.540 / 3.007 | 15.765 | 6.224 / 9.540 | 6 |

Start point: A[1] after synthesis (B[0] for S[0]), B[0] after implementation.

**What the numbers show:**

- **The carry ripples.** Higher output bits are slower and need more levels (3 → 6), because each sum bit waits for the carry from all bits below it.
- **The steps come in pairs** (S2/S3, S4/S5, S6/S7). A 6-input LUT can compute the carry over two bits at once (A_i, B_i, A_i+1, B_i+1, carry in), so the chain has four LUT levels instead of eight.
- **Logic delay is almost constant (≈5.2–6.2 ns).** Most of it is the input and output buffers (IBUF, OBUF); a LUT adds about 0.1 ns.
- **Net delay roughly triples after implementation (3.0 → 9.8 ns).** After synthesis the wire delays are estimates, because nothing is placed yet. After place and route they are real, and the fixed pins of Connectors 3 and 4 force long routes across the chip. The critical path grows from 8.553 ns to 15.815 ns.

Synthesized schematic (38 cells, 26 I/O ports = 8 + 8 + 1 + 8 + 1, 55 nets) and the two Vivado reports:

![Synthesized schematic](figures/part1_synth_schematic.jpg)

| After synthesis | After implementation |
|---|---|
| ![Timing after synthesis](figures/part1_timing_synthesis.jpg) | ![Timing after implementation](figures/part1_timing_implementation.jpg) |

---

## Part 2 – Adder/subtractor with status flags

### Subtraction with the same adder

In two's complement, −B = not(B) + 1, so

```math
A - B = A + \overline{B} + 1
```

The adder only needs two changes, both controlled by one select bit `sel`:

- a **multiplexer** passes B (sel = 0) or not(B) (sel = 1) – per bit this is B(i) XOR sel;
- **sel is the carry in**, which supplies the +1.

![Adder/subtractor block diagram](figures/addsub_block.svg)

### Status flags

| Flag | Equation | Meaning |
|---|---|---|
| C | co | Addition: 1 = unsigned overflow. Subtraction: 1 = no borrow (A ≥ B) |
| V | co ⊕ c7 | Signed overflow: carry into and out of the sign bit differ, so the sign is wrong |
| N | S(7) | Result is negative when read as signed |
| Z | 1 if S = 0 | Result is zero |

C and V answer the same question for two readings of the same bits: C for unsigned numbers (0 … 255), V for signed numbers (−128 … 127).

### Design module

[`addsub.vhd`](Part2_AddSub/addsub.vhd) keeps the three-step process of Part 1:

- **Entity:** `ci` and `co` are removed; `sel` and `C`, `V`, `N`, `Z` are new.
- **Sensitivity list:** `(A, B, sel)`. The multiplexers are inside the process and read only these signals.
- **Step 1:** `if sel = '1'` sets `B_v := not B` and `c_v := '1'`, otherwise `B_v := B` and `c_v := '0'`. Synthesis turns this into multiplexers. Every branch assigns every variable, and `c7_v` gets a default, so no latch is inferred.
- **Step 2a:** the same carry chain. At `i = 7`, before the carry is overwritten, it is saved in `c7_v` (the carry *into* the MSB).
- **Step 2b:** the flags are computed on variables.
- **Step 3:** only copies variables to the ports.

The flag variables are called `C_flag_v` etc., not `C_v`: VHDL is not case-sensitive, so `C_v` would clash with `c_v`.

### Testbench and simulation

[`addsub_tb.vhd`](Part2_AddSub/addsub_tb.vhd) has one `assert` per output (S, C, V, N, Z) and waits `OFFSET` = 20 ns per vector.

**Correction to the given testbench:** its last vector expected 255 + 1 = `00001000`. The correct result is `00000000` with C = 1 and Z = 1 (the flags in that line already matched S = 0). It was fixed; without the fix the simulation reports "error in sum" for a correct design.

| Operation | S (unsigned / signed) | C | V | N | Z | Shows |
|---|---|---|---|---|---|---|
| 2 + 1 | 3 / 3 | 0 | 0 | 0 | 0 | normal addition |
| 2 − 1 | 1 / 1 | 1 | 0 | 0 | 0 | no borrow → C = 1 |
| 64 + 120 | 184 / −72 | 0 | 1 | 1 | 0 | two positives look negative |
| 64 − 120 | 200 / −56 | 0 | 0 | 1 | 0 | borrow, signed result correct |
| 5 − 5 | 0 / 0 | 1 | 0 | 0 | 1 | zero flag |
| 127 + 1 | 128 / −128 | 0 | 1 | 1 | 0 | signed overflow (addition) |
| 128 − 1 | 127 / 127 | 1 | 1 | 0 | 0 | signed overflow (subtraction) |
| 128 + 128 | 0 / 0 | 1 | 1 | 0 | 1 | C, V and Z at once |
| 1 − 2 | 255 / −1 | 0 | 0 | 1 | 0 | borrow, negative |
| 100 + 50 | 150 / −106 | 0 | 1 | 1 | 0 | 150 > 127 |
| 200 − 20 | 180 / −76 | 1 | 0 | 1 | 0 | correct in both readings |
| 255 + 1 | 0 / 0 | 1 | 0 | 0 | 1 | corrected vector |

Every flag is tested as 0 and as 1, in addition and in subtraction. The simulation ends at 540 ns (12 × 20 ns + 300 ns) with no warnings:

![Part 2 simulation in EPWave, decimal radix](figures/part2_simulation_waveform.png)

### On the board

| Port | Board element |
|---|---|
| A(7:0) | switches SW7–SW0, Connector 3 |
| B(7:0) | switches SW7–SW0, Connector 4 |
| sel | button T0, Connector 3 (released = add, held = subtract) |
| S(7:0) | LED7–LED0, Connector 3 |
| C / V | LED8 / LED9, Connector 3 |
| N / Z | LED8 / LED9, Connector 4 |

**Tests on the hardware:**

- **A = 4, B = 5, T0 released → 4 + 5 = 9:** LED3 and LED0 on (`00001001`).
- **Same switches, T0 held → 4 − 5 = −1:** LED7–LED0 on (`11111111`), C off (borrow, 4 < 5).
- **127 + 1:** LED7 on (`10000000`), V on (Connector 3 LED9), N on (Connector 4 LED8), C and Z off. As unsigned, 128 is correct (C = 0); as signed it does not fit (V = 1).

| 4 + 5 (T0 released) | 4 − 5 (T0 held) |
|---|---|
| ![4 + 5 on the board](figures/part2_board_4_plus_5.jpg) | ![4 − 5 on the board](figures/part2_board_4_minus_5.jpg) |

### Timing after implementation

| To | Levels | Fanout | Total (ns) | Logic (ns) | Net (ns) |
|---|---|---|---|---|---|
| **N** | 6 | 5 | **17.766** | 5.510 | 12.256 |
| S[6] | 6 | 5 | 15.355 | 5.764 | 9.591 |
| S[7] | 6 | 5 | 14.792 | 5.520 | 9.271 |
| Z | 6 | 4 | 14.710 | 5.548 | 9.162 |
| C | 6 | 5 | 14.698 | 5.536 | 9.162 |
| V | 6 | 5 | 14.310 | 5.565 | 8.745 |
| S[5] | 5 | 4 | 14.161 | 5.422 | 8.739 |
| S[4] | 5 | 4 | 14.146 | 5.408 | 8.738 |
| S[2] | 4 | 4 | 13.275 | 5.305 | 7.970 |
| S[3] | 4 | 4 | 13.053 | 5.287 | 7.765 |

All ten worst paths start at B[0].

![Timing after implementation, Part 2](figures/part2_timing_implementation.jpg)

---

## Comparison

![Worst path delay per output](figures/timing_per_output.svg)

![Critical path split into logic and net delay](figures/critical_path_breakdown.svg)

- **The addsub is about 2 ns slower** than the adder after implementation (17.766 vs. 15.815 ns, +12 %).
- **The logic did not get deeper.** The XOR on B and the flag logic fit into the same 6-input LUTs: the paths still have at most 6 levels and the logic delay stays near 5.5 ns.
- **The extra time is routing.** `sel` drives nine places (eight XORs on B and the carry in), and the highest fanout on the worst paths rises from 3 to 5, so there are more and longer wires.
- **The flags come at the end of the carry chain.** C is the final carry, V needs c7 and co, Z needs all eight sum bits and N is S(7), so all four have 6 levels like the top sum bits.
- **N is the slowest output although it is the same signal as S(7).** N needs 17.766 ns, S[7] 14.792 ns. The 3 ns difference is only the wire: N goes to LED8 on Connector 4, further from the logic, while S[7] goes to Connector 3. In a design this small, the position of the I/O pins matters more than the logic.

## Verification

[`verification/exhaustive_tb.vhd`](verification/exhaustive_tb.vhd) instantiates both designs and applies all 256 × 256 × 2 = 131,072 input combinations. It compares S and co of the adder, and S, C, V, N, Z of the addsub, with integer arithmetic (here `numeric_std` is used only as the reference, not in the designs). Result: **0 errors**.

## Run it

**Simulation with GHDL** (from the lab folder):

```bash
ghdl -a Part1_Adder/adder.vhd Part2_AddSub/addsub.vhd \
        Part1_Adder/adder_tb.vhd Part2_AddSub/addsub_tb.vhd verification/exhaustive_tb.vhd
ghdl -e adder_tb      && ghdl -r adder_tb       # planned end at 1500 ns
ghdl -e addsub_tb     && ghdl -r addsub_tb      # planned end at 540 ns
ghdl -e exhaustive_tb && ghdl -r exhaustive_tb  # "errors: 0"
```

"planned end of simulation" is reported with `severity failure` on purpose: it stops the simulator, so GHDL then prints "simulation failed". Any other message ("error in sum", "error in carry flag", …) means a vector did not match.

**EDA Playground:** design file on the right, testbench on the left, language VHDL, top entity `adder_tb` or `addsub_tb`, simulator Cadence Xcelium.

**Vivado, one project per part:**

1. RTL project, part `xc7a100tcsg324-1`.
2. Add the `.vhd` design file as a design source, the testbench as a simulation source and the matching `.xdc` as constraints. The top module must be `adder` or `addsub`, not the testbench.
3. Generate Bitstream → Open Hardware Manager → Open Target → Auto Connect → Program Device.
4. Timing: Open Synthesized / Implemented Design → Report Timing Summary → Unconstrained Paths → NONE to NONE → Setup.

**Practical notes from the lab:**

- Vivado rejects source paths that contain spaces or brackets (`ERROR: [Vivado 12-385] Illegal file or directory name`). Copy the files to a folder such as `D:\Projekte\lab3_files` first.
- Generating the bitstream does not touch the board, but the FPGA keeps its configuration in volatile SRAM: after switching the power off (for example to plug in an IO board), program it again.
- Never add both `.xdc` files to one project: they use the same pins with different port names.
