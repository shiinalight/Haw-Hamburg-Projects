# Lab 4 – LTI Systems in the Frequency Domain

Frequency responses, cut-off frequencies and Bode diagrams of the RC and RLC circuits. The RC low-pass is turned into a high-pass, and the RLC circuit is tuned to show resonance.

**Script:** [`SS1_Lab4.m`](SS1_Lab4.m)

Component values: $R = 10\ \Omega$, $C = 10\ \text{mF}$, $L = 100\ \text{mH}$, $\tau = RC = 0.1\ \text{s}$.

## a) Frequency response, amplitude and phase spectrum

**System 1 (RC low-pass):**

```math
H_1(j\omega) = \frac{1}{1 + j\omega\tau}, \qquad |H_1(j\omega)| = \frac{1}{\sqrt{1 + (\omega\tau)^2}}, \qquad \varphi_1(\omega) = -\arctan(\omega\tau)
```

**System 2 (RLC circuit):**

```math
H_2(j\omega) = \frac{1}{1 - \omega^2 LC + j\omega RC}, \qquad |H_2(j\omega)| = \frac{1}{\sqrt{(1 - \omega^2 LC)^2 + (\omega RC)^2}}
```

```math
\varphi_2(\omega) = -\arg\left(1 - \omega^2 LC + j\,\omega RC\right) \quad (\text{from } 0^\circ \text{ to } -180^\circ)
```

## b) Cut-off frequencies

The cut-off frequency is defined by $|H(j\omega_c)| = \frac{1}{\sqrt 2}$, i.e. −3 dB.

**System 1:** $\omega_{c,1} = \frac{1}{\tau} = 10\ \text{rad/s}$. Above $\omega_c$ the magnitude falls at −20 dB/decade, and the phase goes from 0° to −90°.

**System 2:** setting $(1 - \omega^2 LC)^2 + (\omega RC)^2 = 2$ and substituting $u = \omega^2$ gives

```math
(LC)^2 u^2 + \left((RC)^2 - 2LC\right)u - 1 = 0 \;\Rightarrow\; 10^{-6}u^2 + 0.008\,u - 1 = 0 \;\Rightarrow\; u = 123.1
```

```math
\omega_{c,2} = \sqrt{123.1} \approx 11.1\,\text{rad/s}
```

The two real poles (11.3 and 88.7 rad/s) make the slope go to −20 and then −40 dB/decade. The phase goes from 0° to −180°.

## d) Bode diagrams and damping at the cut-off frequency

![Bode diagram of System 1](fig1_bode_system1_lowpass.svg)

![Bode diagram of System 2](fig2_bode_system2_lowpass.svg)

| | $\omega_c$ | Damping at $\omega_c$ | Phase at $\omega_c$ |
|---|---|---|---|
| System 1 | 10 rad/s | −3.01 dB | −45.0° |
| System 2 | 11.1 rad/s | −3.01 dB | −51.7° |

Both match the analytical −3 dB definition.

## e) First-order high-pass

To turn the RC low-pass into a high-pass, take the output across the **resistor** instead of the capacitor. The capacitor is in series and $R$ goes to ground:

```math
H_{HP}(s) = \frac{\tau s}{\tau s + 1}, \qquad |H_{HP}(j\omega)| = \frac{\omega\tau}{\sqrt{1 + (\omega\tau)^2}}, \qquad \varphi_{HP}(\omega) = 90^\circ - \arctan(\omega\tau)
```

The denominator is unchanged, so the cut-off frequency stays at $\omega_c = 1/\tau = 10\ \text{rad/s}$. There the damping is −3.01 dB and the phase is +45°. Below $\omega_c$ the magnitude rises at +20 dB/decade.

![Bode diagram of the high-pass](fig3_bode_system1_highpass.svg)

## f) Resonance in System 2

Resonance appears when the damping is low, so $R$ is reduced to **1 Ω** while $L$ and $C$ stay the same:

```math
Q = \frac{1}{R}\sqrt{\frac{L}{C}} = \sqrt{10} \approx 3.16, \qquad \omega_r = \frac{1}{\sqrt{LC}} = 31.6\,\text{rad/s}
```

At $\omega_r$ the gain is $|H_2(j\omega_r)| = \frac{1}{\omega_r RC} = Q$, i.e. $20\log_{10} Q = 10.0\ \text{dB}$. The actual peak is slightly lower in frequency, at $\omega_r\sqrt{1 - \frac{1}{2Q^2}} \approx 30.8\ \text{rad/s}$, with 10.1 dB. The Bode diagram confirms this.

![Bode diagram of System 2 with resonance](fig4_bode_system2_resonance.svg)

With the original $R = 10\ \Omega$, $Q = 0.32$. A peak only exists for $Q > \frac{1}{\sqrt 2}$, i.e. $R < \sqrt{2L/C} = 4.47\ \Omega$.

![Original vs. resonant System 2](fig5_bode_comparison_system2.svg)

---
<sub>The figures are generated from the same transfer functions and parameter values as `SS1_Lab4.m`.</sub>
