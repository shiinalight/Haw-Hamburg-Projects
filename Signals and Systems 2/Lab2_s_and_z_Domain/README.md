# Lab 2 – Poles and Zeros in the s-Domain and the z-Domain

Poles describe an LTI system completely. Where they sit says whether the system is stable, whether it oscillates and how fast it decays. This lab looks at that in continuous time (Laplace, s-plane), in discrete time (z-transform, z-plane), and at the link between the two, $z = e^{sT_s}$.

**Script:** [`SS2_Lab2.m`](SS2_Lab2.m), with one section per subtask.
**Toolbox:** Control System Toolbox (`tf`, `ss`, `pzmap`, `step`, `c2d`, `pole`, `zero`).
**Lectures:** 04 z-Transform, 05 z-Domain, and the Laplace transform from SS1.
**Full worked solution (PDF, every algebra step):** [`SS2_Lab2_Worked_Solution.pdf`](SS2_Lab2_Worked_Solution.pdf)

| | Continuous (a–f) | Discrete (g–i) |
|---|---|---|
| Transfer function | $H(s)$ from the differential equation | $H(z)$ from the difference equation |
| Stable if and only if | all poles in the left half-plane | all poles inside the unit circle |
| Decay is set by | real part $\text{Re}(p)$ | radius $\lvert p\rvert$ |
| Oscillation is set by | imaginary part $\text{Im}(p)$ | angle $\angle p$ |

## Results at a glance

| Subtask | Result |
|---|---|
| a | $H_a(s) = \frac{2s+1}{s^2+5s+6}$: zero $-0.5$, poles $-2$ and $-3$, $K = 2$ |
| b | $\ddot y + 2\dot y + 5y = 3\dot x + 12x$ |
| c | Stable if and only if all poles have $\text{Re}(p) < 0$; $\mathcal S_c$ is unstable (poles $0.5$ and $3 \pm j$) |
| f | RLC: no zeros; critical damping at $R = 2\sqrt{L/C} \approx 6.32\ \Omega$ |
| g | $H_{d,a}(z) = \frac{0.2575z - 0.2327}{(z - 0.6703)(z - 0.5488)}$, derived by hand and matching `c2d` |
| h | Poles $-1 \pm 2j$ map to radius $e^{-0.2} = 0.819$, angle $\pm 0.4$ rad |
| i | `c2d`: radius 0.905 and a sampling zero at $-0.935$. Lecture 3 method: radius 0.791 and a double zero at 0, so it over-damps |

---

## Theory used

**Continuous** (SS1): the Laplace transform turns $\frac{d^n}{dt^n}$ into $s^n$ (zero initial conditions):

```math
\sum_{n=0}^{N} a_n\, y^{(n)}(t) = \sum_{n=0}^{M} b_n\, x^{(n)}(t) \;\Longrightarrow\; H(s) = \frac{\sum b_n s^n}{\sum a_n s^n} = K\cdot\frac{(s-z_1)\cdots(s-z_M)}{(s-p_1)\cdots(s-p_N)}, \quad K = \frac{b_M}{a_N}
```

**Discrete** (lecture 05): the z-transform turns $y[n-k]$ into $z^{-k}Y(z)$:

```math
\sum_{k=0}^{N} a_k\, y[n-k] = \sum_{k=0}^{M} b_k\, x[n-k] \;\Longrightarrow\; H(z) = \frac{\sum b_k z^{-k}}{\sum a_k z^{-k}}, \qquad H(z) = \mathbf c^T(z\mathbf E - \mathbf A)^{-1}\mathbf b + d
```

**c2d with zero-order hold (ZOH):** the input is held constant between samples and the system is solved exactly. Poles map exactly, $p_d = e^{pT_s}$, and the step response is exact at every sample:

```math
H(z) = \frac{z-1}{z}\cdot\mathcal Z\Big\{a(nT_s)\Big\}, \qquad a(t) = \mathcal L^{-1}\!\left\{\frac{H(s)}{s}\right\}
```

---

## Continuous time

### a) Poles and zeros of $\mathcal S_a$

```math
\ddot y + 5\dot y + 6y = 2\dot x + x \;\xrightarrow{\;\mathcal L\;}\; (s^2 + 5s + 6)\,Y(s) = (2s + 1)\,X(s) \;\Longrightarrow\; H_a(s) = \frac{2s+1}{s^2+5s+6}
```

- **Zero:** $2s + 1 = 0 \Rightarrow s = -0.5$
- **Poles** ($pq$-formula): $s = -\frac{5}{2} \pm \sqrt{\frac{25}{4} - 6} = -2.5 \pm 0.5 \Rightarrow s = -2,\ s = -3$ (Vieta: sum $-5$, product $6$ ✓)
- **Gain:** $K = \frac{2}{1} = 2$, so $H_a(s) = 2\,\frac{s+0.5}{(s+2)(s+3)}$. DC gain $H_a(0) = 1/6$.

Both poles are real and negative: **stable, no oscillation**.

### b) Differential equation of $\mathcal S_b$

Given $p_{1,2} = -1 \pm 2j$, $z_1 = -4$, $K = 3$. The conjugate pair multiplies out with $(a - b)(a + b) = a^2 - b^2$:

```math
\big((s+1) - 2j\big)\big((s+1) + 2j\big) = (s+1)^2 - (2j)^2 = s^2 + 2s + 5
```

```math
H_b(s) = \frac{3(s+4)}{s^2 + 2s + 5} = \frac{3s+12}{s^2+2s+5} \;\Longrightarrow\; (s^2 + 2s + 5)Y = (3s + 12)X \;\Longrightarrow\; \ddot y + 2\dot y + 5y = 3\dot x + 12x
```

Real part $-1$ means **stable** (envelope $e^{-t}$). Imaginary part $\pm 2$ means it **oscillates** with period $\pi$ s. DC gain $H_b(0) = 12/5 = 2.4$.

### c) Homogeneous response and the stability argument

<img src="pole_diagram_Sc.png" alt="Pole diagram of S_c" width="340">

With $x = 0$ the ansatz $y = e^{st}$ gives $(\sum a_n s^n)\,e^{st} = 0$, so $s$ must be a pole. Each pole contributes $C\,e^{pt}$. A conjugate pair $\sigma \pm j\omega$, with $C_{1,2} = \frac{M}{2}e^{\pm j\varphi}$ and Euler's identity $e^{j\alpha} + e^{-j\alpha} = 2\cos\alpha$, gives one real oscillation:

```math
C_1 e^{(\sigma + j\omega)t} + C_2 e^{(\sigma - j\omega)t} = M\,e^{\sigma t}\cos(\omega t + \varphi)
```

| Pole | Contribution | Behaviour |
|---|---|---|
| $-3$ | $C e^{-3t}$ | decays |
| $0.5$ | $C e^{0.5t}$ | grows |
| $-1 \pm 2j$ | $M e^{-t}\cos(2t + \varphi)$ | decaying oscillation |
| $3 \pm j$ | $M e^{3t}\cos(t + \varphi)$ | growing oscillation |

![Contribution of each pole](fig1_homogeneous_response_per_pole.svg)

**Stability argument:** the size of each term is $\lvert C e^{pt}\rvert = \lvert C\rvert\, e^{\sigma t}$, because $\lvert e^{j\omega t}\rvert = 1$. Only the real part decides growth or decay; the imaginary part only adds oscillation (dashed: envelope $\pm e^{\sigma t}$). So a continuous-time system is **stable if and only if all poles lie in the left half-plane**. $\mathcal S_c$ is unstable because of $0.5$ and $3 \pm j$.

### d) and e) Pole-zero maps in MATLAB

```matlab
sys_a = tf([2 1], [1 5 6]);   pzmap(sys_a)
sys_b = tf([3 12], [1 2 5]);  pzmap(sys_b)
```

![Pole-zero maps of S_a and S_b](fig2_pzmap_Sa_Sb.svg)

The poles (×) and zeros (○) are exactly the hand results of a) and b).

### f) RLC resonant circuit: three damping cases

<img src="circuit_rlc_resonant.png" alt="RLC resonant circuit" width="480">

Transfer function from the state space of Lab 1, with $\det(s\mathbf E - \mathbf A) = s^2 + \tau\omega_r^2 s + \omega_r^2$:

```math
H_2(s) = \mathbf c^T(s\mathbf E - \mathbf A)^{-1}\mathbf b = (0,\ \omega_r^2)\cdot\frac{1}{\det}\begin{pmatrix} s + \tau\omega_r^2 & -\omega_r^2 \\ 1 & s\end{pmatrix}\begin{pmatrix}1\\0\end{pmatrix} = \frac{\omega_r^2}{s^2 + \tau\omega_r^2 s + \omega_r^2}
```

There are **no zeros**, and the DC gain is $H_2(0) = 1$. The poles are

```math
p_{1,2} = -\sigma \pm \sqrt{\sigma^2 - \omega_r^2}, \qquad \sigma = \frac{\tau\omega_r^2}{2} = \frac{R}{2L}
```

The sign under the root decides the case. Setting it to zero gives the boundary:

```math
\sigma = \omega_r \;\Longleftrightarrow\; \frac{R}{2L} = \frac{1}{\sqrt{LC}} \;\Longleftrightarrow\; R_{crit} = 2\sqrt{\frac{L}{C}} = 2\sqrt{10}\ \Omega \approx 6.32\ \Omega
```

| $R$ | $\sigma$ | $\sigma^2 - \omega_r^2$ | poles (s⁻¹) | $\zeta$ | case |
|---|---|---|---|---|---|
| 1 Ω | 5 | $-975$ | $-5 \pm j\,31.22$ | 0.16 | oscillating: overshoot to 1.6 at ≈ 5 Hz |
| 6.32 Ω | 31.6 | 0 | $-31.6$ (double) | 1 | critically damped: fastest without overshoot |
| 10 Ω | 50 | $+1500$ | $-11.27,\ -88.73$ | 1.58 | over-damped: slow rise |

![RLC damping cases](fig3_rlc_damping_cases.svg)

Distance from the imaginary axis is the decay rate; height is the oscillation frequency. Increasing $R$ moves the complex pair to the left until both poles meet at $-\omega_r$, then they split along the real axis.

---

## The link between s and z

Sampling keeps $x(nT_s)$. Its Laplace transform is

```math
X_s(s) = \int_0^\infty e^{-st}\sum_n x(nT_s)\,\delta(t - nT_s)\,dt = \sum_{n=0}^{\infty} x[n]\left(e^{sT_s}\right)^{-n}
```

which equals the z-transform $\sum x[n] z^{-n}$ for

```math
z = e^{sT_s} = e^{\sigma T_s}\cdot e^{j\omega T_s} \qquad\Longrightarrow\qquad \lvert z\rvert = e^{\sigma T_s}, \quad \angle z = \omega T_s
```

| s-plane | z-plane |
|---|---|
| imaginary axis ($\sigma = 0$) | unit circle |
| left half-plane (stable) | inside the unit circle (stable) |
| $s = 0$ | $z = 1$ |
| Nyquist frequency $\omega = \pi/T_s$ | $z = -1$ |

The angle is only unique in $(-\pi, \pi]$. Frequencies above the Nyquist frequency land on the same $z$ as lower ones, which is aliasing seen in the z-plane.

---

## Discrete time

### g) `c2d` of $\mathcal S_a$, $T_s = 0.2$ s

**Poles:** $-2 \to e^{-0.4} = 0.6703$ and $-3 \to e^{-0.6} = 0.5488$, both inside the unit circle.

**H(z) by hand.** Step response by partial fractions (cover-up rule):

```math
\frac{2s+1}{s(s+2)(s+3)} = \frac{1/6}{s} + \frac{3/2}{s+2} - \frac{5/3}{s+3} \;\Longrightarrow\; a(t) = \frac16 + \frac32 e^{-2t} - \frac53 e^{-3t}
```

Sample ($e^{-2nT_s} = 0.6703^n$), z-transform ($a^n \to \frac{z}{z-a}$) and multiply by $\frac{z-1}{z}$:

```math
H_{d,a}(z) = \frac16 + \frac32\cdot\frac{z-1}{z-0.6703} - \frac53\cdot\frac{z-1}{z-0.5488} = \frac{0.2575\,z - 0.2327}{z^2 - 1.2191\,z + 0.3679}
```

The $z^2$ coefficient is $\frac16 + \frac32 - \frac53 = 0$ (that is $a(0) = 0$). The result is exactly what MATLAB returns for `c2d(sys_a, 0.2)`.

- **Zero:** $0.2327/0.2575 = 0.9037$, while the naive mapping gives $e^{-0.5\cdot 0.2} = 0.9048$. **Zeros don't map exactly; poles do.**
- **DC gain:** $H_{d,a}(1) = 0.0248/0.1488 = 1/6 = H_a(0)$ ✓

![c2d of S_a](fig4_c2d_Sa.svg)

### h) `c2d` of $\mathcal S_b$, $T_s = 0.2$ s

```math
z_{1,2} = e^{(-1 \pm 2j)\cdot 0.2} = e^{-0.2}\cdot e^{\pm 0.4j} = 0.8187\,(\cos 0.4 \pm j\sin 0.4) \approx 0.7541 \pm 0.3188j
```

Real part → radius 0.819, imaginary part → angle 0.4 rad (about 16 samples per period of $\pi$ s). Same recipe as g), with $s^2 + 2s + 5 = (s+1)^2 + 2^2$:

```math
a(t) = 2.4 - e^{-t}\left(2.4\cos 2t - 0.3\sin 2t\right) \;\Longrightarrow\; H_{d,b}(z) = \frac{0.6858\,z - 0.2967}{z^2 - 1.5082\,z + 0.6703}
```

Zero at $0.4327$ (naive $e^{-0.8} = 0.4493$), DC gain $0.3891/0.1621 = 2.4$ ✓.

![c2d of S_b](fig5_c2d_Sb.svg)

### i) RLC circuit: `c2d` vs. the lecture 3 method, $T_s = 0.02$ s

**`c2d`:** $z = e^{(-5 \pm j31.22)\cdot 0.02} = e^{-0.1}e^{\pm j0.6245}$, so radius 0.905 and angle 0.62 rad. Sampling $a(t) = 1 - e^{-\sigma t}(\cos\omega_d t + \frac{\sigma}{\omega_d}\sin\omega_d t)$ gives

```math
H_{d,2}(z) = \frac{0.1812\,z + 0.1694}{z^2 - 1.4681\,z + 0.8187}
```

The continuous circuit has no zero, but ZOH creates a **sampling zero at $-0.935$**.

**Lecture 3 method:** $D = 1 + 0.2 + 0.4 = 1.6$, $a_1 = -1.375$, $a_2 = 0.625$, $b_0 = 0.25$. z-transforming the difference equation:

```math
y[n] + a_1 y[n-1] + a_2 y[n-2] = b_0 x[n] \;\Longrightarrow\; H(z) = \frac{b_0 z^2}{z^2 + a_1 z + a_2} = \frac{0.25\,z^2}{z^2 - 1.375\,z + 0.625}
```

This has a **double zero at 0**. Its poles: $\lvert z\rvert = \sqrt{a_2} = 0.791$, $\cos\theta = \frac{1.375}{2\cdot 0.791} \Rightarrow \theta = 0.516$ rad.

| | poles | radius | angle | oscillation | zeros | step peak |
|---|---|---|---|---|---|---|
| `c2d` (ZOH) | $0.734 \pm 0.529j$ | 0.905 | 0.625 rad | 4.97 Hz (exact) | $-0.935$ | 1.6 |
| lecture 3 | $0.688 \pm 0.390j$ | 0.791 | 0.516 rad | 4.11 Hz | 0, 0 | ≈ 1.24 |

![RLC: c2d vs lecture 3](fig6_rlc_c2d_vs_lecture3.svg)

After one period (10 samples) the lecture method keeps $0.791^{10} \approx 10\,\%$ of the amplitude, while the true system keeps $0.905^{10} \approx 37\,\%$. The backward-difference method over-damps, as in Lab 1.

**Effect of $T_s$:** radius $e^{-5T_s}$, angle $31.22\,T_s$. The angle reaches $\pi$ ($z = -1$) at $T_s = \pi/31.22 \approx 0.1$ s, which is the Nyquist limit for the 4.97 Hz oscillation. Stability never changes, because $\lvert z\rvert = e^{\sigma T_s} < 1$ for every $T_s$.

![Effect of Ts](fig7_rlc_effect_of_Ts.svg)

---

## Key takeaways

- Continuous time: real part means decay, imaginary part means oscillation, and the system is stable if and only if all poles are in the left half-plane.
- Discrete time: radius means decay, angle means oscillation, and the system is stable if and only if all poles are inside the unit circle.
- $z = e^{sT_s}$ links both. `c2d` (ZOH) maps poles exactly, keeps the DC gain and the step response at the samples, but zeros move differently and new sampling zeros can appear.
- The sampling time limits which oscillations can be represented: $\omega T_s < \pi$.

---
<sub>Figures are generated from the same transfer functions and parameter values as `SS2_Lab2.m`.</sub>
