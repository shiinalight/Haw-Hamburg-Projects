# Lab 1 – Sampling, Reconstruction and Discretization of LTI Systems

Two questions about going from continuous to discrete time:

1. **Signals:** when can a signal be rebuilt exactly from its samples, and what goes wrong when it can't (aliasing)?
2. **Systems:** how do you turn a differential equation into a difference equation, and how good is the result?

**Script:** [`SS2_Lab1.m`](SS2_Lab1.m), with one section per subtask (run section by section with `Ctrl+Enter`).
**Toolboxes:** Signal Processing Toolbox (`downsample`), Control System Toolbox (`ss`, `impulse`, `step`, `c2d`).
**Lectures:** 01 Introduction, 02 Sampling, 03 Discrete-time signals and LTI systems in the time domain.

## Results at a glance

| Subtask | Result |
|---|---|
| 1a | $x(t)$ has components at 1 Hz and 8 Hz, so it is band-limited with $f_c = 8$ Hz |
| 1c | Nyquist requires $f_s > 16$ Hz, so $m < 25$ and $m_{max} = 24$ |
| 1d | sinc reconstruction is exact: the red reconstruction is hidden under the original |
| 1e | $m = 30$ ($f_s = 13.3$ Hz): the 8 Hz part aliases to 5.33 Hz |
| 2a | Continuous state space by sorting derivatives: one state for RC, two for RLC, DC gain 1 for both |
| 2e | Discrete state space by sorting index shifts, with direct feedthrough $d = b_0 \neq 0$ |
| 2g/h | Lecture method (backward Euler) is only first-order accurate; `c2d` (ZOH) is exact at every sample for a step input |
| 2i | Oscillation for $R < 2\sqrt{L/C} \approx 6.32\ \Omega$; the lecture method damps it too much (peak 1.37 instead of 1.605) |

---

## Exercise 1: Reconstruction of a signal from sampled data

```math
x(t) = 4\sin(2\pi t) + \cos\!\left(\tfrac{\pi}{4} + 16\pi t\right)
```

### 1a) Quasi-continuous plot

Comparing each term with $\sin(2\pi f t)$ and $\cos(2\pi f t + \varphi)$ gives the frequencies:

```math
4\sin(2\pi\cdot \underbrace{1}_{f_1}\cdot t) \qquad \cos\!\left(2\pi\cdot\underbrace{8}_{f_2}\cdot t + \tfrac{\pi}{4}\right) \qquad\Longrightarrow\qquad f_c = f_{max} = 8\ \text{Hz}
```

The spectrum has lines only at $\pm 1$ Hz and $\pm 8$ Hz, so the signal is **band-limited with $f_c = 8$ Hz**. With $dT = 2.5$ ms there are 401 points on $[0, 1]$ s, which is 50 points per period of the 8 Hz part. That is enough to look continuous on screen.

![Quasi-continuous signal x(t)](fig1_signal_quasi_continuous.svg)

### 1b) Sampling with `downsample`

`downsample(x, m)` keeps elements $1, 1+m, 1+2m, \dots$, so

```math
T_s = m\cdot dT, \qquad f_s = \frac{1}{m\cdot dT}, \qquad x[n] = x(nT_s)
```

![Samples for m = 20](fig2_sampled_signal_m20.svg)

| $m$ | $T_s$ | $f_s$ | samples | $f_s > 16$ Hz? |
|---|---|---|---|---|
| 10 | 0.025 s | 40 Hz | 41 | yes |
| 20 | 0.05 s | 20 Hz | 21 | yes |
| 24 | 0.06 s | 16.67 Hz | 17 | yes |
| 25 | 0.0625 s | 16 Hz | 17 | no (equal) |
| 30 | 0.075 s | 13.33 Hz | 14 | no |
| 40 | 0.1 s | 10 Hz | 11 | no |

### 1c) Largest $m$ that still allows full recovery

Sampling theorem (lecture 02): a signal band-limited to $f_c$ is fully represented by its samples if $f_s > 2f_c$.

```math
f_s > 2f_c \;\Longleftrightarrow\; \frac{1}{m\,dT} > 2f_c \;\Longleftrightarrow\; m < \frac{1}{2 f_c\, dT} = \frac{1}{2\cdot 8\cdot 0.0025} = 25 \;\Longrightarrow\; m_{max} = 24
```

The inequality is strict. $m = 25$ gives exactly $f_s = 16$ Hz $= 2f_c$, which is **not** enough (see 1e).

**Why $2f_c$:** sampling repeats the spectrum every $f_s$. The baseband copy covers $[-8, 8]$ Hz and the next copy starts at $f_s - 8$ Hz. They don't overlap only if $f_s - 8 > 8$.

### 1d) Reconstruction with sinc pulses

**Where the formula comes from** (lecture 02):

1. Sampling multiplies $x(t)$ by an impulse comb: $x_s(t) = \sum_k x(kT_s)\,\delta(t - kT_s)$.
2. In the frequency domain the spectrum is repeated every $\omega_s$: $X_s(j\omega) = \frac{1}{T_s}\sum_k X\big(j(\omega - k\omega_s)\big)$.
3. If $f_c < f_s/2$, an ideal low-pass $H_{LP}(j\omega) = T_s\,\text{rect}(\omega/\omega_s)$ cuts out the original copy.
4. Its impulse response is a sinc, and convolving the impulse comb with it places one sinc at every sample:

```math
x(t) = \sum_{k=-\infty}^{\infty} x[k]\cdot \text{sinc}\big(\pi f_s (t - kT_s)\big), \qquad \text{sinc}(u) = \frac{\sin u}{u}
```

**MATLAB's sinc** is defined as $\text{sinc}(v) = \frac{\sin(\pi v)}{\pi v}$, so the $\pi$ is already inside:

```math
\text{sinc}_{\text{lecture}}\!\left(\frac{\pi(t-kT_s)}{T_s}\right) = \text{sinc}_{\text{MATLAB}}\!\left(\frac{t - kT_s}{T_s}\right) \quad\longrightarrow\quad \texttt{x\_n(k)*sinc((t-(k-1)*T\_s)/T\_s)}
```

`(k-1)` appears because MATLAB indices start at 1, while the first sample is $x[0]$ at $t = 0$.

**Why the sum passes exactly through every sample:** at $t = nT_s$ the argument becomes $\pi(n-k)$.

```math
\text{sinc}\big(\pi(n-k)\big) = \begin{cases} 1, & n = k \\ 0, & n \neq k \end{cases} \qquad\Longrightarrow\qquad x(nT_s) = x[n]
```

![Sinc reconstruction for m = 20](fig3_sinc_reconstruction_m20.svg)

- **Green:** one sinc pulse per sample, each equal to 1 at its own sample and 0 at all others.
- **Why the red line is invisible:** the reconstruction matches the original, and the blue original is drawn on top.
- **Small errors at the edges:** the formula needs infinitely many samples, but we only have $t \in [0, 1]$. The script prints the error in the middle: `max |x_rec - x| in 0.2..0.8 s: 0.060`.

### 1e) Violating the Nyquist criterion: aliasing

For $f_s < 2f_c$ the spectral copies overlap, and the 8 Hz component appears at a lower **alias frequency**:

```math
f_{alias} = |f_2 - f_s|: \qquad m = 30:\ |8 - 13.33| = 5.33\ \text{Hz}, \qquad m = 40:\ |8 - 10| = 2\ \text{Hz}
```

**Proof that the samples are identical:** $2\pi f_s n T_s = 2\pi n$, and cosine is $2\pi$-periodic and even:

```math
\cos\!\left(2\pi\cdot 8\cdot nT_s + \tfrac{\pi}{4}\right) = \cos\!\left(2\pi(8 - f_s)\,nT_s + \tfrac{\pi}{4}\right) = \cos\!\left(2\pi\cdot 5.33\cdot nT_s - \tfrac{\pi}{4}\right)
```

So the samples cannot tell 8 Hz from 5.33 Hz, and the reconstruction picks the one inside the passband $|f| < f_s/2$.

![Aliasing for m = 25, 30, 40](fig4_aliasing_m25_m30_m40.svg)

- **m = 25 (borderline):** $\omega T_s = \pi$, so the samples only alternate $\pm 0.707$. Amplitude and phase of the 8 Hz part are lost. That is why the theorem needs $>$, not $\geq$.
- **m = 30, 40:** the red curve still passes through every sample but follows a slower ripple.

In practice an **anti-aliasing low-pass** before the ADC removes everything above $f_s/2$.

---

## Exercise 2: Discretization of LTI systems in the time domain

| RC low-pass (System 1) | RLC resonant circuit (System 2) |
|---|---|
| ![RC low-pass](circuit_rc_lowpass.png) | ![RLC resonant circuit](circuit_rlc_resonant.png) |

From Kirchhoff's voltage law with $U_R = RI$, $I = C\dot U_C$, $U_L = L\dot I$ and $x = U_{in}$, $y = U_C$:

```math
\text{RC:}\quad U_{in} = RC\,\dot U_C + U_C \;\Longrightarrow\; \tau\dot y + y = x, \qquad \tau = RC
```

```math
\text{RLC:}\quad U_{in} = LC\,\ddot U_C + RC\,\dot U_C + U_C \;\Longrightarrow\; \frac{1}{\omega_r^2}\ddot y + \tau\dot y + y = x, \qquad \omega_r = \frac{1}{\sqrt{LC}}
```

Component values: $R = 10\ \Omega$, $C = 10$ mF, $L = 100$ mH, so $\tau = 0.1$ s, $\omega_r = 31.62$ rad/s, $\omega_r^2 = 1000\ \text{s}^{-2}$, $\tau\omega_r^2 = 100\ \text{s}^{-1}$.

### 2a) Continuous state-space representations

**Method: sorting derivatives.** Put the derivative terms on one side, recognise them as the derivative of some quantity, and call that quantity a state.

**RC:** $\tau\dot y = x - y$. Choose $x_1 = \tau y$, so $\dot x_1 = x - y$ and $y = x_1/\tau$:

```math
\dot x_1 = -\frac{1}{\tau}x_1 + 1\cdot x, \qquad y = \frac{1}{\tau}x_1 \qquad\Longrightarrow\qquad A = -\frac{1}{\tau},\; b = 1,\; c = \frac{1}{\tau},\; d = 0
```

**RLC:** $\frac{1}{\omega_r^2}\ddot y + \tau\dot y = x - y$. The left side is the derivative of $x_1 = \frac{1}{\omega_r^2}\dot y + \tau y$, so $\dot x_1 = x - y$. Sorting again, $\frac{1}{\omega_r^2}\dot y = x_1 - \tau y$ is the derivative of $x_2 = y/\omega_r^2$. Inserting $y = \omega_r^2 x_2$:

```math
\begin{aligned}
\dot x_1 &= -\omega_r^2\,x_2 + x\\
\dot x_2 &= x_1 - \tau\omega_r^2\,x_2\\
y &= \omega_r^2\,x_2
\end{aligned}
\qquad\Longrightarrow\qquad
\mathbf A = \begin{pmatrix}0 & -\omega_r^2\\ 1 & -\tau\omega_r^2\end{pmatrix},\;
\mathbf b = \begin{pmatrix}1\\0\end{pmatrix},\;
\mathbf c^T = (0,\ \omega_r^2),\; d = 0
```

**Check:** differentiating $y = \omega_r^2 x_2$ twice and inserting the state equations gives back $\frac{1}{\omega_r^2}\ddot y + \tau\dot y + y = x$. For a constant input all derivatives vanish, so $y = x$: the **DC gain is 1** (the capacitor charges to $U_{in}$).

### 2b/2c) Declaring the systems

```matlab
sys1 = ss(-1/tau, 1, 1/tau, 0);
sys2 = ss([0 -wr^2; 1 -tau*wr^2], [1; 0], [0 wr^2], 0);
```

### 2d) Continuous impulse and step responses

```math
\text{RC:}\quad H(s) = \frac{1}{1+\tau s},\qquad h(t) = \frac{1}{\tau}e^{-t/\tau},\qquad a(t) = 1 - e^{-t/\tau}
```

```math
\text{RLC:}\quad H(s) = \frac{1000}{s^2 + 100s + 1000},\qquad s_{1,2} = -50 \pm \sqrt{2500 - 1000} = -11.27,\ -88.73\ \text{s}^{-1}
```

Both RLC poles are real, $\zeta = \tau\omega_r/2 \approx 1.58 > 1$: the circuit is **over-damped**.

![Continuous impulse and step responses](fig5_continuous_impulse_step.svg)

The RC impulse response jumps to $1/\tau = 10$ and decays. The RLC impulse response starts at 0 and peaks at about 8.35 after 27 ms. Both step responses end at 1, and the RLC one starts with zero slope.

### 2e) From differential to difference equations, then to state space

**Recipe (lecture 03):** evaluate at $t = nT_s$ and replace the derivatives by backward differences:

```math
\dot y[n] \approx \frac{y[n] - y[n-1]}{T_s}, \qquad \ddot y[n] \approx \frac{\dot y[n] - \dot y[n-1]}{T_s} = \frac{y[n] - 2y[n-1] + y[n-2]}{T_s^2}
```

**RC:** multiply by $T_s$, collect $y[n]$ and normalise with $\frac{T_s}{\tau + T_s}$:

```math
\tau\frac{y[n]-y[n-1]}{T_s} + y[n] = x[n] \;\Longrightarrow\; y[n] \underbrace{-\frac{\tau}{\tau+T_s}}_{a_1} y[n-1] = \underbrace{\frac{T_s}{\tau+T_s}}_{b_0} x[n]
```

**RLC:** multiply by $T_s^2$, collect by index shift and divide by $D = 1 + \tau T_s\omega_r^2 + (T_s\omega_r)^2$:

```math
y[n] + a_1 y[n-1] + a_2 y[n-2] = b_0 x[n], \qquad a_1 = -\frac{2 + \tau T_s\omega_r^2}{D},\quad a_2 = \frac{1}{D},\quad b_0 = \frac{(T_s\omega_r)^2}{D}
```

**Sorting index shifts** (lecture 03, slides 33–34): move the largest shift to the right, name it a state, repeat, then substitute $y[n-1] = x_2[n-1] + b_0 x[n-1]$:

```math
\begin{aligned}
x_1[n] &= -a_2\,y[n-1] = -a_2\,x_2[n-1] - a_2 b_0\,x[n-1]\\
x_2[n] &= x_1[n-1] - a_1\,y[n-1] = x_1[n-1] - a_1\,x_2[n-1] - a_1 b_0\,x[n-1]\\
y[n] &= x_2[n] + b_0\,x[n]
\end{aligned}
```

```math
\text{RC:}\; A = -a_1,\; b = -a_1 b_0,\; c = 1,\; d = b_0 \qquad
\text{RLC:}\; \mathbf A = \begin{pmatrix}0 & -a_2\\ 1 & -a_1\end{pmatrix},\;
\mathbf b = \begin{pmatrix}-a_2 b_0\\ -a_1 b_0\end{pmatrix},\;
\mathbf c^T = (0,\ 1),\; d = b_0
```

$d = b_0 \neq 0$: unlike the continuous model, the output reacts to the current input immediately. The DC gain stays 1 because $1 + a_1 + a_2 = b_0$.

**Numbers for $T_s = 0.01$ s:** RC $a_1 = -0.909$, $b_0 = 0.091$. RLC $D = 2.1$, $a_1 = -1.429$, $a_2 = 0.476$, $b_0 = 0.048$.

### 2f) Discrete systems in MATLAB

```matlab
sys1_d = ss(-a1, -a1*b0, 1, b0, T_s);                          % 5th argument -> discrete
sys2_d = ss([0 -a2; 1 -a1], [-a2*b0; -a1*b0], [0 1], b0, T_s);
```

MATLAB uses $\mathbf x[n+1] = \mathbf A\mathbf x[n] + \mathbf b u[n]$, which is the lecture form shifted by one index, so the matrices are the same.

### 2g) Lecture method vs. continuous

With $a = \tau/(\tau + T_s)$ and the geometric sum, the RC step response has a closed form:

```math
y[n] = b_0\sum_{j=0}^{n} a^j = b_0\,\frac{1 - a^{n+1}}{1 - a} = 1 - a^{n+1} \qquad (1 - a = b_0)
```

compared with the exact $a(nT_s) = 1 - e^{-nT_s/\tau}$. At $n = 0$ the discrete value is $b_0 \approx 0.09$ instead of 0, and at $t = \tau$ it is 0.650 instead of 0.632.

![Lecture method vs continuous, Ts = 0.01 s](fig6_lecture_vs_continuous_Ts001.svg)

![Lecture method vs continuous, Ts = 0.05 s](fig7_lecture_vs_continuous_Ts005.svg)

At $T_s = 0.01$ s the green staircase follows the continuous curve closely. At $T_s = 0.05$ s the gap is clearly larger. The impulse responses are on the same scale because MATLAB's `impulse()` feeds a discrete system a pulse of height $1/T_s$ (area 1).

### 2h) `c2d` with zero-order hold

ZOH holds the input constant between samples and then solves the differential equation **exactly**. For the RC filter:

```math
y[n] = e^{-T_s/\tau}\,y[n-1] + \left(1 - e^{-T_s/\tau}\right)x[n-1] \quad\Longrightarrow\quad \text{step: } y[n] = 1 - e^{-nT_s/\tau} = a(nT_s)
```

In general $\mathbf A_d = e^{\mathbf A T_s}$, $\mathbf b_d = \mathbf A^{-1}(e^{\mathbf A T_s} - \mathbf E)\,\mathbf b$. Comparing the poles with $u = T_s/\tau$:

```math
\text{lecture: } \frac{1}{1+u} = 1 - u + u^2 - \dots \qquad \text{exact: } e^{-u} = 1 - u + \frac{u^2}{2} - \dots \qquad\Longrightarrow\qquad \text{error} \approx \frac{u^2}{2}
```

| $T_s$ | $u = T_s/\tau$ | lecture $\frac{1}{1+u}$ | exact $e^{-u}$ |
|---|---|---|---|
| 0.001 s | 0.01 | 0.990099 | 0.990050 |
| 0.01 s | 0.1 | 0.909091 | 0.904837 |
| 0.05 s | 0.5 | 0.666667 | 0.606531 |

![Lecture method vs c2d](fig8_lecture_vs_c2d.svg)

The corner of every blue step lies on the continuous curve. ZOH has $d = 0$, so its step starts at 0, while the lecture method jumps to $b_0$.

### 2i) Making the RLC circuit oscillate

Complex poles need a negative discriminant:

```math
\left(\frac{\tau\omega_r^2}{2}\right)^2 < \omega_r^2 \;\Longleftrightarrow\; \tau < \frac{2}{\omega_r} \;\Longleftrightarrow\; RC < 2\sqrt{LC} \;\Longleftrightarrow\; R < 2\sqrt{\frac{L}{C}} = 2\sqrt{10}\ \Omega \approx 6.32\ \Omega
```

With $R = 1\ \Omega$: $\sigma = R/(2L) = 5\ \text{s}^{-1}$, $\omega_d = \sqrt{1000 - 25} = 31.22$ rad/s (4.97 Hz), $\zeta = 0.158$.

```math
a(t) = 1 - e^{-\sigma t}\left(\cos\omega_d t + \frac{\sigma}{\omega_d}\sin\omega_d t\right), \qquad a(t_p) = 1 + e^{-\pi\zeta/\sqrt{1-\zeta^2}} \approx 1.605 \text{ at } t_p = \frac{\pi}{\omega_d} \approx 0.1\ \text{s}
```

**Why the lecture method damps too much:** its poles are the roots of $z^2 + a_1 z + a_2$. For a complex pair $|z|^2 = a_2 = 1/D$:

| $T_s = 0.01$ s | pole radius $\lvert z\rvert$ | angle | frequency | amplitude left after 20 samples |
|---|---|---|---|---|
| lecture method | $1/\sqrt{1.2} = 0.913$ | 0.289 rad | 4.60 Hz | $0.913^{20} \approx 0.16$ |
| exact / `c2d` | $e^{-0.05} = 0.951$ | 0.312 rad | 4.97 Hz | $0.951^{20} \approx 0.37$ |

![Oscillating RLC circuit, R = 1 Ω](fig9_rlc_oscillating_R1.svg)

The lecture poles sit further inside the unit circle, so the oscillation decays too fast and the step peaks at about 1.37 instead of 1.605. The extra $(T_s\omega_r)^2$ term in $D$ is the cause, and it is the same $u^2/2$ error as in 2h. The method stays stable for every $T_s$, because $D > 1$ means $|z| < 1$.

---

## Verified in MATLAB

Command window output of `SS2_Lab1.m`:

```text
1c) m < 25  ->  m_max = 24  (fs = 16.67 Hz > 2fc = 16 Hz)
1d) max |x_rec - x| in 0.2..0.8 s: 0.060
2i) zeta = 0.158  (oscillation if < 1), R_crit = 6.32 Ohm
```

## Key takeaways

- A band-limited signal is fully described by its samples only if $f_s > 2f_c$. Otherwise frequencies alias, and the information can't be recovered.
- The backward-difference discretization is simple and always stable, but only first-order accurate. It needs $T_s \ll \tau$ and damps oscillations too much.
- `c2d` with zero-order hold maps the poles exactly ($z = e^{pT_s}$) and reproduces the step response exactly at every sample.

---
<sub>Figures are generated from the same models and parameter values as `SS2_Lab1.m`.</sub>
