# Lab 2 – VHDL Essentials: Boolean Logic from a Schematic

A gate-level schematic is turned into Boolean equations, then into a VHDL design module and a testbench, and checked with a behavioral simulation in Vivado.

**Design:** [`Part2_Boolean_Logic/boolean_logic.vhd`](Part2_Boolean_Logic/boolean_logic.vhd)
**Testbench:** [`Part2_Boolean_Logic/boolean_logic_tb.vhd`](Part2_Boolean_Logic/boolean_logic_tb.vhd)
**Tools:** Vivado behavioral simulator (target device XC7A100T CSG324-1), EDA Playground / GHDL for preparation.

## Results at a glance

| Step | Result |
|---|---|
| Interface | 6 input bits on three ports (`din0`: 1 bit, `din1`: 2 bits, `din2`: 3 bits); 6 output bits on three ports (`dout0`: 4 bits, `dout1`, `dout2`: 1 bit) |
| Gates | First stage NOR, AND, XNOR; second stage OR, NOT, NOR; one input wired straight to two outputs |
| Test | A single `1` walks through all six input bits, one step every 10 ns |
| Outcome | The simulation matches the values derived by hand for all six test cases |

---

## The circuit

The schematic was handed out during the lab (photo: [`figures/lab_drawing_photo.jpg`](figures/lab_drawing_photo.jpg)). Redrawn:

![Schematic of the Boolean logic circuit](figures/schematic.svg)

| Port | Direction | Width | Pins in the drawing |
|---|---|---|---|
| `din0` | in | 1 bit | 0 |
| `din1` | in | 2 bits | 0, 1 |
| `din2` | in | 3 bits | 0, 1, 2 |
| `dout0` | out | 4 bits | 0, 1, 2, 3 |
| `dout1` | out | 1 bit | 0 |
| `dout2` | out | 1 bit | 0 |

## Boolean equations

Reading the drawing from the inputs to the outputs, the three gates of the first stage become intermediate signals $n_1$, $n_2$, $n_3$:

```math
\begin{aligned}
n_1 &= \overline{din0 \lor din1(0)} && \text{(NOR)}\\
n_2 &= din0 \land din2(0) && \text{(AND)}\\
n_3 &= \overline{din2(0) \oplus din2(2)} && \text{(XNOR)}
\end{aligned}
```

The second stage gives the outputs:

```math
\begin{aligned}
dout0(0) &= n_1 \lor n_2 \\
dout0(1) &= dout0(2) = \overline{n_2} \\
dout0(3) &= \overline{n_3 \lor din1(1)} \\
dout1 &= dout2 = din2(1)
\end{aligned}
```

Two things in the drawing are easy to miss: the output of the NOT gate fans out to two pins, and `din2(1)` skips every gate and goes straight to `dout1` and `dout2`. A dot marks a junction; wires crossing without a dot are not connected.

## Design module

[`boolean_logic.vhd`](Part2_Boolean_Logic/boolean_logic.vhd) uses one combinatorial process. The three intermediate signals are variables (`x1`, `x2`, `x3`), so each one is computed once and then reused by the second stage. The sensitivity list contains every input the process reads (`din0`, `din1`, `din2`); a missing entry could make the simulation correct and the synthesized hardware wrong.

VHDL gives `and`, `or`, `nor`, `xnor` the same precedence, so mixed expressions always need brackets. Here every gate is its own assignment, so none are needed.

## Testbench

[`boolean_logic_tb.vhd`](Part2_Boolean_Logic/boolean_logic_tb.vhd) follows the usual structure:

1. **Component declaration** of the device under test, identical to the entity.
2. **One signal per port**, inputs initialised to `'0'`.
3. **Instantiation** with a port map that connects each port to its signal.
4. **Stimuli process**: six test cases, 10 ns apart. The process ends with `wait for DELAY; wait;` so the last case stays visible and the process does not loop.

The stimuli are the lab's test table, with the six input bits read as `din = din2 & din1 & din0`.

## Simulation

![Timing diagram of the behavioral simulation](figures/waveform.svg)

| t | din | $n_1$ | $n_2$ | $n_3$ | dout0 (3..0) | dout1 | dout2 |
|---|---|---|---|---|---|---|---|
| 0 ns | 000001 | 0 | 0 | 1 | 0110 | 0 | 0 |
| 10 ns | 000010 | 0 | 0 | 1 | 0110 | 0 | 0 |
| 20 ns | 000100 | 1 | 0 | 1 | 0111 | 0 | 0 |
| 30 ns | 001000 | 1 | 0 | 0 | 1111 | 0 | 0 |
| 40 ns | 010000 | 1 | 0 | 1 | 0111 | 1 | 1 |
| 50 ns | 100000 | 1 | 0 | 0 | 1111 | 0 | 0 |

The simulated waveform matches the hand-derived table in every step.

### What the test does not show

A walking `1` checks that every input reaches the circuit, but not that every input changes an output:

- **`din1(1)`** (20 ns): with all other inputs at 0, $n_3 = 1$, so the NOR forces `dout0(3) = 0` whatever `din1(1)` is. The result equals the all-zero case. A case such as `din2(0) = 1, din1(1) = 1` would show its effect.
- **$n_2$** (the AND) is 0 in every case, because it needs `din0` and `din2(0)` at the same time. `dout0(1)` and `dout0(2)` therefore never change.

A full check would use all $2^6 = 64$ input combinations, for example with a `for` loop in the stimuli process.

## Run it

**Vivado:** create an RTL project (device XC7A100T CSG324-1), add `boolean_logic.vhd` as a design source and `boolean_logic_tb.vhd` as a simulation source, set the testbench as top, then *Run Simulation → Run Behavioral Simulation*.

**GHDL:**

```bash
ghdl -a boolean_logic.vhd boolean_logic_tb.vhd
ghdl -e boolean_logic_tb
ghdl -r boolean_logic_tb --vcd=wave.vcd --stop-time=70ns
```
