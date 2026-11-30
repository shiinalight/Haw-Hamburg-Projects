# Lab 2 – Signals and LTI Systems in the Time Domain

State-space models of the RC low-pass (1st order) and the RLC resonant circuit (2nd order), with impulse, step and arbitrary-input responses computed in MATLAB using the Control System Toolbox.

**Script:** [`SS1_Lab2.m`](SS1_Lab2.m)

## Systems

| | Differential equation | Parameters |
|---|---|---|
| System 1: RC low-pass | $\tau\ \dot y + y = x$ | $\tau = RC$ |
| System 2: RLC circuit | $\frac{1}{\omega_r^2}\ \ddot y + \tau\ \dot y + y = x$ | $\tau = RC$, $\omega_r^2 = \frac{1}{LC}$ |

with $x = U_{in}$, $y = U_{out}$ and component values $R = 10\ \Omega$, $C = 10\ \text{mF}$, $L = 100\ \text{mH}$. This gives $\tau = 0.1\ \text{s}$ and $\omega_r = 31.62\ \text{rad/s}$.

## a) State-space representations

Standard form: $\dot{\mathbf{x}} = \mathbf{A}\mathbf{x} + \mathbf{b}\ u$ and $y = \mathbf{c}^T\mathbf{x} + d\ u$

**System 1:** the capacitor voltage is the state, $x_1 = U_{out}$.

```math
\dot x_1 = -\frac{1}{RC}\,x_1 + \frac{1}{RC}\,u, \qquad y = x_1
```

```math
A = -\tfrac{1}{RC},\quad b = \tfrac{1}{RC},\quad c = 1,\quad d = 0
```

**System 2:** the states are the inductor current and the capacitor voltage, $\mathbf{x} = [I,\ U_C]^T$. From $U_{in} = RI + L\dot I + U_C$ and $C\ \dot U_C = I$:

```math
\begin{bmatrix}\dot I \\ \dot U_C\end{bmatrix} = \begin{bmatrix}-\frac{R}{L} & -\frac{1}{L} \\ \frac{1}{C} & 0\end{bmatrix}\begin{bmatrix}I \\ U_C\end{bmatrix} + \begin{bmatrix}\frac{1}{L} \\ 0\end{bmatrix}U_{in}, \qquad y = \begin{bmatrix}0 & 1\end{bmatrix}\begin{bmatrix}I \\ U_C\end{bmatrix}
```

## d) Impulse and step responses

![Impulse and step responses of both systems](fig1_impulse_step_rc_rlc.svg)

- **RC impulse response** jumps to $1/\tau = 10$ at $t = 0$ and decays exponentially.
- **RLC impulse response** starts at 0, because the 2nd-order output cannot jump.
- **Both step responses** rise to 1, since both systems have DC gain 1. With these values the RLC circuit is overdamped, so its step response rises monotonically.

## e) Varying R, L and C

**System 1:** increasing $R$ or $C$ increases $\tau = RC$, so the step response gets slower. It reaches 63 % of its final value at $t = \tau$.

![RC step response for R = 5, 10, 50 Ω](fig2_rc_step_varying_R.svg)

**System 2:** oscillations appear when the damping $\delta = \frac{R}{2L}$ is smaller than $\omega_r = \frac{1}{\sqrt{LC}}$:

```math
\frac{R}{2L} < \frac{1}{\sqrt{LC}} \quad\Longleftrightarrow\quad R < 2\sqrt{\frac{L}{C}} = 6.32\,\Omega
```

So oscillations need a small $R$, a large $L$ or a small $C$.

- With $R = 10\ \Omega$: $\delta = 50 > \omega_r = 31.6$, so there are no oscillations.
- With $R = 1\ \Omega$: $\delta = 5$, and the poles are $s = -5 \pm j\ 31.2$. The response oscillates at about 31 rad/s (period ≈ 0.2 s) inside an $e^{-5t}$ envelope.

![Oscillating RLC responses for R = 1 Ω](fig3_rlc_oscillation_R1.svg)

## f) Arbitrary input with `lsim()`

A rectangular pulse ($U_0 = 1$, $T = 0.2\ \text{s}$) is fed to both systems.

![Rectangular input and both outputs](fig4_lsim_rectangular_input.svg)

The RC output reaches $1 - e^{-T/\tau} = 1 - e^{-2} = 0.865$ at $t = T$ and then decays. This is exactly the analytical result from Lab 1, so `lsim()` confirms it.

---
<sub>The figures are generated from the same state-space models and parameter values as `SS1_Lab2.m`.</sub>
