# Lab 4 – Random Signals, Power Density Spectrum and System Identification

How do you measure the frequency response of a system you cannot open? Feed it **white noise** – a signal with equal power at all frequencies – and compare the output with the input. This lab builds the tools step by step: statistics, autocorrelation and power (density) spectra of a random signal, the response of the RLC resonant filter to it, and finally the reconstruction of the filter's amplitude and phase response from the two signals alone.

**Script:** [`SS2_Lab4.m`](SS2_Lab4.m), with one section per subtask.
**Toolboxes:** Signal Processing Toolbox (`xcorr`, `pwelch`, `cpsd`) and Control System Toolbox (`ss`, `c2d`, `lsim`, `step`, `bode`, `freqresp`).
**Lectures:** 08 Stochastic Processes, 09 Power Density Spectrum, 10 LTI Systems and Stochastic Signals.
**Full worked solution (PDF, every step):** [`SS2_Lab4_Worked_Solution.pdf`](SS2_Lab4_Worked_Solution.pdf)

| Part | Question | Tool |
|---|---|---|
| Input | What does white noise look like in time, value distribution, autocorrelation and spectrum? | `randn`, `histogram`, `xcorr`, `fft`, `pwelch` |
| System | Frequency response of the RLC filter; is $T_s$ small enough? | `ss`, `bode`, `c2d`, `step` |
| Output | How does the filter change the noise? | `lsim` + the same tools |
| Amplitude | Recover $\lvert H(f)\rvert$ from input and output | $\sqrt{S_{yy}/S_{xx}}$ |
| Amplitude + phase | Recover the complex $H(f)$ | $S_{xy}/S_{xx}$ with `cpsd` |

## Results at a glance

*(One random run with $N = 1024$, $T_s = 0.01$ s, $\sigma = 10$ V, $\mu = 0$; every run differs slightly.)*

| Quantity | Measured | Theory |
|---|---|---|
| Mean / std of input | 0.145 V / 10.08 V | 0 V / 10 V (spread of the mean $\sigma/\sqrt N = 0.31$ V) |
| Mean power $P_1 \dots P_6$ (six ways) | 101.58 W, all equal to $10^{-13}$ | $\mu^2 + \sigma^2 = 100$ W |
| $P_7$ from averaged PSD (Riemann sum) | 101.96 W | 100 W |
| Input PSD level (one-sided) | ≈ 2.05 W/Hz | $2\sigma^2/f_s = 2$ W/Hz |
| RLC filter | – | $f_r = 5.03$ Hz, $\zeta = 0.158$, peak +10.1 dB at 4.91 Hz, −40 dB/decade |
| Output mean / std | 0.151 V / 6.56 V | $H(0)\cdot E(x)$ / $\sigma\sqrt{T_s/2\tau} = 7.13$ V |
| Reconstructed $\lvert H\rvert$ at 1.2 / 10.2 / 19.9 Hz | 0.47 / −10.3 / −23.7 dB | 0.46 / −10.1 / −24.0 dB (discretized system) |

---

## Theory used

**Autocorrelation, power and power density spectrum** (lecture 09, Wiener–Khinchin):

```math
r_{xx}[n] = E\big(x[k]\,x[k+n]\big), \qquad P = r_{xx}[0] = \mu^2 + \sigma^2, \qquad S_{xx}(j\Omega) = \sum_n r_{xx}[n]\, e^{-j\Omega n}
```

**White noise:** independent samples, so

```math
r_{xx}[n] = \mu^2 + \sigma^2\delta[n], \qquad S_{xx}(f) = \frac{2\sigma^2}{f_s} \;\text{(one-sided, } 0 < f < f_s/2\text{)}
```

**LTI system with random input** (lecture 10, Wiener–Lee):

```math
E(y) = H(0)\,E(x), \qquad S_{yy} = |H|^2 S_{xx}, \qquad S_{xy} = H\,S_{xx} \quad\Longrightarrow\quad |H| = \sqrt{\frac{S_{yy}}{S_{xx}}}, \qquad H = \frac{S_{xy}}{S_{xx}}
```

---

## Part 1: The random input signal

### Time domain and value distribution

![Input white noise](fig01_input_time.svg)
![Histogram of the input values](fig02_input_hist.svg)

The histogram follows the Gauss bell of `randn`. The estimates $\hat\mu$, $\hat\sigma$ are random themselves: $V(\hat\mu) = \sigma^2/N$, so $\hat\mu$ scatters by $\sigma/\sqrt N = 0.31$ V.

### Autocorrelation

`xcorr` sums $N - |n|$ products and we divide by $N$ (biased estimate):

```math
E\big(\hat r_{xx}[n]\big) = \frac{N-|n|}{N}\big(\mu^2 + \sigma^2\delta[n]\big) = \sigma^2\delta[n] + \mu^2\Big(1 - \frac{|n|}{N}\Big)
```

For $\mu = 0$: one spike $r_{xx}[0] = 101.6$ W (= mean power), nothing else. A non-zero offset adds a **triangle** of height $\mu^2$ and raises the PSD at the lowest frequencies:

![Input autocorrelation](fig03_input_autocorr.svg)
![Effect of an offset mu = 5 V](fig16_offset_mu5.svg)

### Power spectrum three ways, and the mean power six ways

| Method | Code | Mean bin height |
|---|---|---|
| a) DFT of the autocorrelation | `S_xx_a = real(fft(circshift([r_xx 0],N+1)))/(2N)` | $2\sigma^2/(2N) = 0.098$ W |
| b) DFT of the signal | `2*abs(X(1:N/2+1)).^2/N^2` (not doubled at 0 and $f_s/2$) | $2\sigma^2/N = 0.195$ W |
| c) `pwelch(x, rectwin(N), 0, N, f_s, 'power')` | – | identical to b) |

`circshift` puts lag 0 first and the negative lags at the end, as the periodic DFT expects. Because $\hat r_{xx} = \frac1N(x\star x)$, its $2N$-point DFT is $\frac1N|X_{2N}|^2$, so

```math
\sum_n S_{xx,a}[n] = \frac{1}{2N^2}\sum_n |X_{2N}[n]|^2 \overset{\text{Parseval}}{=} \frac1N\sum_k x^2[k] = P
```

![Power spectra a, b, c](fig04_power_spectra_abc.svg)

```matlab
P1 = mean(x.^2);  P2 = r_xx(1);  P3 = sum(S_xx_a);
P4 = sum(S_xx_a_one_sided);  P5 = sum(S_xx_b_one_sided);  P6 = sum(S_xx_c);
```

All six give **101.58 W**. Theory 100 W; the difference is the statistics of this one run.

### Power density spectrum and Welch averaging

Dividing by the bin width makes the result independent of $N$:

```math
\text{PSD}[n] = \frac{\text{PS}[n]}{f_s/N} = 2\,\frac{|X[n]|^2}{N f_s}
```

A single periodogram is as random as the noise; a larger $N$ only adds more random bins. Welch's method averages the spectra of overlapping windowed sections: less variance, coarser resolution. Total power by Riemann sum:

```matlab
[psd_x, f] = pwelch(x, [], [], N_win, f_s, 'psd');
P7 = sum(psd_x)*(f(2)-f(1));     % 101.96 W
```

![Raw vs. averaged PSD](fig05_psd_raw_vs_avg.svg)
![Input PSD in dB](fig06_input_psd_db.svg)

Note: with an empty window argument, `pwelch` always uses Hamming sections of length $\lfloor N/4.5\rfloor = 227$ with 50 % overlap; `N_win` only sets the DFT length. For sections of length $N_\text{win}$ use `pwelch(x, hamming(N_win), [], N_win, f_s, 'psd')`.

---

## Part 2: The discrete LTI system

```math
\frac{1}{\omega_r^2}\ddot y + \tau\dot y + y = x \;\xrightarrow{\;\mathcal L\;}\; H(s) = \frac{1}{1 + s\tau + s^2/\omega_r^2}, \qquad \tau = RC,\ \omega_r = \frac{1}{\sqrt{LC}}
```

$R = 1\ \Omega$, $C = 10$ mF, $L = 100$ mH: $\tau = 0.01$ s, $f_r = 5.03$ Hz, $\zeta = \frac{R}{2}\sqrt{C/L} = 0.158$ (oscillating). At $f_r$: $H = 1/(j\tau\omega_r)$, so $|H| = 3.16$ and $-90^\circ$; above it $-40$ dB/decade towards $-180^\circ$.

![Theoretical frequency response](fig07_theory_H.svg)

`c2d` (ZOH, $T_s = 0.01$ s) maps the poles $-5 \pm j31.2$ to $z = e^{sT_s} = 0.905 \pm j0.292$:

```math
H_d(z) = \frac{0.0480\,z + 0.0464}{z^2 - 1.8105\,z + 0.9048}
```

The ZOH adds a zero at $z = -0.967$ (close to $f_s/2$). One oscillation period holds about 20 samples, so $T_s$ resolves the dynamics:

![Step response, continuous vs. discrete](fig09_step.svg)

---

## Part 3: The output signal

`y = lsim(sys_d, x, t)` – the output is smoother, smaller and wobbles at about 5 Hz:

![Output vs. input](fig10_output_time.svg)

- **Mean:** $E(y) = H(0)E(x) = E(x)$ because $H(0) = 1$ (0.151 V vs. 0.145 V).
- **Still Gaussian:** a weighted sum of Gaussian samples is Gaussian.
- **Standard deviation:** discrete white noise ≈ continuous white noise of density $\sigma^2 T_s$; with $\frac{1}{2\pi}\int|H|^2 d\omega = \frac{b_0^2}{2a_0a_1} = \frac{1}{2\tau}$:

```math
\sigma_y = \sigma\sqrt{\frac{T_s}{2\tau}} = 10.08\cdot\sqrt{0.5} = 7.13\ \text{V} \qquad (\text{measured } 6.56\ \text{V})
```

The same as for the RC low-pass: $L$ moves power around but does not change the total. The 8 % gap is statistics – correlated output samples carry fewer independent pieces of information.

![Output histogram](fig11_output_hist.svg)

**Autocorrelation:** $r_{yy}[n] = \sigma^2 r_{hh}[n]$ – coloured noise that oscillates at $f_r$ and decays with $e^{-\zeta\omega_r|t|}$:

![Output autocorrelation](fig12_output_autocorr.svg)

**PSD:** $S_{yy} = |H|^2 S_{xx}$ – flat input shaped by the filter: peak at 5 Hz ($3 + 10 = 13$ dBW/Hz), then −40 dB/decade, the signature of a 2nd-order system:

![Output PSD](fig13_output_psd.svg)

---

## Part 4: Reconstructing the amplitude response

```matlab
H_amp_est = sqrt(psd_y ./ psd_x);              % Wiener-Lee
Hd = squeeze(freqresp(sys_d, 2*pi*f));         % discretized system for comparison
```

![Reconstructed amplitude response](fig14_amp_est.svg)

| $f$ (Hz) | Estimate | Continuous | Discrete `sys_d` |
|---|---|---|---|
| 1.2 | 0.47 dB | 0.46 dB | 0.46 dB |
| 5.1 | 8.0 dB | 9.9 dB | 9.9 dB |
| 10.2 | −10.3 dB | −9.9 dB | −10.1 dB |
| 19.9 | −23.7 dB | −23.4 dB | −24.0 dB |
| 39.8 | −40.5 dB | −35.8 dB | −41.0 dB |

- The peak is about 2 dB low: 227-sample sections cannot resolve the narrow resonance.
- Above 20 Hz the estimate follows the **discretized** system, which falls faster than the continuous formula because of the ZOH zero near $z = -1$.
- It gets noisy at high frequencies: the output power there is 40–60 dB below the input, so small estimation errors (window leakage, few averages) are large in relative terms.

**Damping cases** ($\zeta = \frac{R}{2}\sqrt{C/L}$): $R = 1\ \Omega$ oscillating, $R = 2\sqrt{L/C} = 6.32\ \Omega$ critically damped, $R = 20\ \Omega$ over-damped.

![Damping cases](fig17_damping.svg)

**Harmonics instead of noise:** a sine only excites its own frequency. With less noise, $S_{yy}/S_{xx}$ becomes small/small elsewhere and the estimate degrades – broadband noise is the ideal test signal.

---

## Part 5: Reconstructing amplitude and phase

```math
S_{xy} \propto E(X^*Y) = E(X^* H X) = H\,E(|X|^2) \propto H\,S_{xx} \quad\Longrightarrow\quad H = \frac{S_{xy}}{S_{xx}}
```

MATLAB's `cpsd(x,y)` puts the conjugate on `y`, i.e. it returns the conjugate of the lecture's $S_{xy}$ (equal to `cpsd(y,x)`). Without `conj`, the phase would have the wrong sign.

```matlab
[S_xy_m, f] = cpsd(x(:), y(:), [], [], N_win, f_s);   % same sections as pwelch
H_est = conj(S_xy_m) ./ psd_x;                        % complex frequency response
```

![Reconstructed amplitude and phase](fig15_amp_phase_est.svg)

The phase passes $-90^\circ$ at the resonance. The jump from $-180^\circ$ to $+180^\circ$ near 9 Hz is only wrapping. The estimate follows the discretized system exactly: the ZOH acts like a delay of $T_s/2$, i.e. an extra $-360^\circ\cdot f\cdot T_s/2$ – at 20 Hz that is $-36^\circ$ (discrete $149^\circ = -211^\circ$ vs. continuous $-175^\circ$ ✓).

---

## Key takeaways

- White noise: delta autocorrelation, flat PSD $2\sigma^2/f_s$; all power estimates agree by Parseval and Wiener–Khinchin.
- Single periodograms are noisy; Welch averaging trades resolution for variance.
- Through an LTI system: $E(y) = H(0)E(x)$, $S_{yy} = |H|^2 S_{xx}$, $S_{xy} = H S_{xx}$.
- $\sqrt{S_{yy}/S_{xx}}$ gives only the amplitude; $S_{xy}/S_{xx}$ gives amplitude and phase, and stays unbiased when uncorrelated noise is added at the output – the basis of industrial system identification (vibration testing, control-loop tuning, audio measurement).

---
<sub>Figures are generated with the same parameters as `SS2_Lab4.m` and one fixed noise realization.</sub>
