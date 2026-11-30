# Lab 1 – RC Low-Pass: Response to a Rectangular Pulse

Output of a first-order RC low-pass for a step, a delayed step and a rectangular pulse, and what happens when the pulse gets narrower while keeping its area.

**Script:** [`SS1_Lab1.m`](SS1_Lab1.m)

## System

The RC low-pass with $\tau = RC$ is described by

```math
\tau\,\dot U_{out}(t) + U_{out}(t) = U_{in}(t)
```

and, for an initially uncharged capacitor,

```math
U_{out}(t) = \frac{1}{\tau}\int_{-\infty}^{t} U_{in}(t')\,e^{t'/\tau}\,dt' \cdot e^{-t/\tau}.
```

## Analytical solution (a–c)

**a) Unit step** $U_{in}(t) = \sigma(t)$:

```math
U_{out}(t) = \left(1 - e^{-t/\tau}\right)\sigma(t)
```

**b) Delayed step** $U_{in}(t) = \sigma(t - t_0)$. By time invariance, the output is shifted by the same delay:

```math
U_{out}(t) = \left(1 - e^{-(t - t_0)/\tau}\right)\sigma(t - t_0)
```

**c) Rectangular pulse** $U_{in}(t) = U_0\left[\sigma(t) - \sigma(t - T)\right]$. By linearity (superposition of a) and b)):

```math
U_{out}(t) = U_0\left[\left(1 - e^{-t/\tau}\right)\sigma(t) - \left(1 - e^{-(t-T)/\tau}\right)\sigma(t-T)\right]
```

Piecewise:

| Interval | $U_{out}(t)$ |
|---|---|
| $t < 0$ | $0$ |
| $0 \le t < T$ | $U_0\left(1 - e^{-t/\tau}\right)$ (charging) |
| $t \ge T$ | $U_0\left(e^{T/\tau} - 1\right)e^{-t/\tau}$ (discharging) |

## MATLAB (d–f)

**e) Rectangular pulse with $U_0 = 1$, $\tau = 1$, $T = 1$**

![Rectangular input and RC output](fig1_rectangular_input_rc_output.svg)

The capacitor charges while the pulse is on and reaches $1 - e^{-1} \approx 0.632$ at $t = T$. After the pulse it discharges exponentially with the same time constant $\tau$.

**f) Pulse height $U_0 = n$, width $T = 1/n$, for $n = 1 \dots 100$**

Every pulse has area $U_0 \cdot T = 1$.

![RC output for narrowing pulses compared with the impulse response](fig2_pulse_family_vs_impulse_response.svg)

The output peaks at $t = T$ with value $n\left(1 - e^{-1/n}\right)$. This rises from 0.632 for $n = 1$ towards 1 as $n$ grows.

**Limit for $n \to \infty$:** the pulse becomes the Dirac impulse $\delta(t)$, so the output converges to the impulse response of the RC low-pass:

```math
h(t) = \frac{1}{\tau}\,e^{-t/\tau}\,\sigma(t)
```

This is the black curve in the plot.

---
<sub>The figures are generated from the same equations and parameter values as `SS1_Lab1.m`.</sub>
