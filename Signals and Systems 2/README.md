# Signals and Systems 2 – MATLAB Labs

Laboratory exercises for *Signals and Systems II* (Prof. Dr. B. Lange), HAW Hamburg, Information Engineering, winter semester 2026/27.

SS1 analysed an RC low-pass and an RLC resonant circuit in continuous time. SS2 moves the same circuits into **discrete time**: sampling signals, turning differential equations into difference equations, and describing systems by their poles in the s-plane and the z-plane.

| Lab | Topic | Main MATLAB functions |
|---|---|---|
| [Lab 1](Lab1_Sampling_and_Discretization/) | Sampling and sinc reconstruction, Nyquist criterion and aliasing; discretizing the RC and RLC circuits with backward differences, discrete state space, comparison with `c2d` | `downsample`, `sinc`, `ss`, `impulse`, `step`, `c2d` |
| [Lab 2](Lab2_s_and_z_Domain/) | Poles and zeros in the s-domain, homogeneous response and stability, RLC damping cases, the mapping $z = e^{sT_s}$, `c2d` derived by hand, sampling zeros and the effect of $T_s$ | `tf`, `ss`, `pzmap`, `pole`, `zero`, `step`, `c2d` |

Each lab folder contains:

- the MATLAB script, with one section per subtask;
- a README with the theory, the derivations step by step, the figures and how to read them;
- Lab 2 also has a typeset PDF with every algebra step.

## The thread through both labs

| | Lab 1 | Lab 2 |
|---|---|---|
| Question | What is lost when continuous time becomes discrete? | What do the poles tell us, in s and in z? |
| Key rule | Sampling: $f_s > 2f_c$. Discretization: $T_s \ll \tau$ | Stable if and only if poles lie in the left half-plane (s) or inside the unit circle (z) |
| Link | Backward differences approximate the derivative; ZOH is exact for step inputs | $z = e^{sT_s}$: real part becomes radius, imaginary part becomes angle |
| Main finding | The lecture discretization over-damps oscillations | `c2d` maps poles exactly; zeros move, and new sampling zeros appear |

**Component values:** $R = 10\ \Omega$ (and $1\ \Omega$ for the oscillating case), $C = 10\ \text{mF}$, $L = 100\ \text{mH}$.

**Running the scripts:** MATLAB with the Control System Toolbox; Lab 1 also needs the Signal Processing Toolbox. Run the scripts section by section (`Ctrl+Enter`).
