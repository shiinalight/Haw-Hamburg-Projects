# Lab 3 – Signals and LTI Systems in the s-Domain

Transfer functions, poles and stability of the RC and RLC circuits, a feedback combination of both, and the initial and final value theorems.

**Script:** [`SS1_Lab3.m`](SS1_Lab3.m)

Component values: $R = 10\ \Omega$, $C = 10\ \text{mF}$, $L = 100\ \text{mH}$, $\tau = RC = 0.1\ \text{s}$.

## a) Transfer functions

Laplace transform of the differential equations, with zero initial conditions:

```math
H_1(s) = \frac{Y(s)}{X(s)} = \frac{1}{\tau s + 1} = \frac{1}{0.1\,s + 1}
```

```math
H_2(s) = \frac{1}{\frac{1}{\omega_r^2}s^2 + \tau s + 1} = \frac{1}{LC\,s^2 + RC\,s + 1} = \frac{1}{0.001\,s^2 + 0.1\,s + 1}
```

## c) Cross-check with Lab 2

![Impulse and step responses from the transfer functions](fig1_impulse_step_tf.svg)

These responses are identical to those from the state-space models in Lab 2. Both descriptions represent the same systems.

## d) Poles and stability

```math
H_1:\quad s = -\frac{1}{\tau} = -10\ \text{s}^{-1}
```

```math
H_2:\quad s_{1,2} = \frac{-RC \pm \sqrt{(RC)^2 - 4LC}}{2LC} = -11.27\ \text{s}^{-1},\ -88.73\ \text{s}^{-1}
```

All poles lie in the left half-plane, so **both systems are stable**.

![Pole-zero maps](fig2_pole_zero_maps.svg)

**How the poles of $H_2$ move:** lowering $R$ moves the two real poles towards each other. They meet at $s = -\omega_r = -31.6\ \text{s}^{-1}$, then split into a complex pair with real part $-\frac{R}{2L}$ on a circle of radius $\omega_r$, which gives oscillations.

**Aperiodic limit case:** the discriminant is zero, so there is a double real pole:

```math
(RC)^2 = 4LC \quad\Longrightarrow\quad R_{crit} = 2\sqrt{\frac{L}{C}} = 6.32\,\Omega
```

![RLC step response for under-, critically and overdamped cases](fig3_rlc_damping_cases.svg)

## e) Feedback combination (analytical)

System 1 in the forward path, System 2 in negative feedback:

```math
H_{comb}(s) = \frac{H_1}{1 + H_1 H_2} = \frac{LC\,s^2 + RC\,s + 1}{(\tau s + 1)(LC\,s^2 + RC\,s + 1) + 1}
```

With the given values:

```math
H_{comb}(s) = \frac{0.001\,s^2 + 0.1\,s + 1}{0.0001\,s^3 + 0.011\,s^2 + 0.2\,s + 2}
```

Its poles are $-90.3$ and $-9.85 \pm j\ 11.2\ \text{s}^{-1}$. The complex pair explains the small overshoot below.

## f) Combination system in MATLAB (`feedback()`)

![Impulse and step response of the feedback system](fig4_feedback_combination.svg)

## g) Laplace transforms of the responses

```math
\text{Impulse } X(s) = 1:\qquad Y_\delta(s) = H_{comb}(s)
```

```math
\text{Step } X(s) = \tfrac{1}{s}:\qquad Y_\sigma(s) = \frac{H_{comb}(s)}{s}
```

## h) Initial and final value theorems

Applied to the step response $Y_\sigma(s) = H_{comb}(s)/s$:

```math
y(0) = \lim_{s\to\infty} s\,Y_\sigma(s) = \lim_{s\to\infty} H_{comb}(s) = 0 \quad (\text{numerator degree } 2 < \text{denominator degree } 3)
```

```math
y(\infty) = \lim_{s\to 0} s\,Y_\sigma(s) = H_{comb}(0) = \frac{1}{2}
```

The final value theorem applies because all poles are in the left half-plane. The initial value theorem applied to the impulse response gives $h(0^+) = \lim_{s\to\infty} s\ H_{comb}(s) = \frac{0.001}{0.0001} = 10 = \frac{1}{\tau}$. This matches the start of the impulse response above.

## i) Final value of 1/3

With a feedback gain $K$, and using $H_1(0) = H_2(0) = 1$:

```math
H_K(s) = \frac{H_1}{1 + K\,H_1 H_2} \quad\Longrightarrow\quad H_K(0) = \frac{1}{1 + K} \overset{!}{=} \frac{1}{3} \quad\Longrightarrow\quad K = 2
```

So **twice** the output of System 2 must be fed back.

![Modified feedback system with K = 2](fig5_modified_feedback_K2.svg)

---
<sub>The figures are generated from the same transfer functions and parameter values as `SS1_Lab3.m`.</sub>
