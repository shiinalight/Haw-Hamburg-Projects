# Lab 3 – FFT Spectra, Phasors, Spectral Leakage and Touch-Tone Decoding

Which frequencies does a signal contain, how strong are they, and in which phase? This lab answers that with the FFT: first for simple test signals, where every spectral line can be predicted by hand, then for a real Touch-Tone (DTMF) recording, where a sequence of short-time spectra reveals the dialed phone number.

**Script:** [`SS2_Lab3.m`](SS2_Lab3.m), with one section per subtask (needs `touchtone.wav` from the lab in the same folder).
**Toolbox:** Signal Processing Toolbox (`pwelch`, `hann`, `hamming`, `blackman`).
**Lectures:** 06 Fourier Transform, 07 Frequency Domain.
**Full worked solution (PDF, every step):** [`SS2_Lab3_Worked_Solution.pdf`](SS2_Lab3_Worked_Solution.pdf)
**Interactive explorer:** [`interactive/index.html`](interactive/) – animated phasors, a leakage slider and a sliding-window spectrogram (open the file in a browser).

| Part | Question | Tool |
|---|---|---|
| 1a | What does the FFT of a sine, a cosine with offset, … look like? | `fft`, `fftshift`, `abs`, `angle` |
| 1b | Why are there two lines for every real sinusoid? | phasor diagrams |
| 1c | What happens if the window does not hold whole periods? | leakage, window functions |
| 2a | How many keys were pressed? | `audioread`, time plot |
| 2b | Which frequencies are in the recording, with how much power? | one-sided power spectrum, `pwelch` |
| 2c | Which key was pressed when? | short-time spectra (spectrogram) |

## Results at a glance

| Subtask | Result |
|---|---|
| 1a | A real sinusoid of amplitude $A$ gives two lines of height $A/2$ at $\pm f_0$ with opposite phases; a complex exponential gives one line |
| 1b | Each line is one rotating phasor; conjugate pairs keep the sum on the real axis |
| 1c | $f_0 = 50$ Hz holds 2.5 periods in the window, so the line leaks into all bins; Hann reduces far leakage from 0.044 to 0.006 at 100 Hz |
| 2a | 11 bursts of 0.21–0.29 s, so **11 key presses** |
| 2b | Peaks near all 7 DTMF frequencies; Parseval check $\sum ps = \overline{x^2} = 0.0401$ |
| 2c | $N_\text{win} = 1024$ (8 Hz, 125 ms) separates all presses: **dialed number 1 508 647 7001** |

---

## Theory used

**DFT** of $N$ samples and its frequency resolution:

```math
X[n] = \sum_{k=0}^{N-1} x[k]\, e^{-j\frac{2\pi}{N}nk}, \qquad f_n = n\cdot\frac{f_s}{N}, \qquad \Delta f = \frac{f_s}{N}
```

**Why `fft(x)/N` gives the phasors:** for $x[k] = c\,e^{j2\pi k_0 k/N}$ with an integer $k_0$, all terms add up only at $n = k_0$:

```math
X[n] = c\sum_{k=0}^{N-1} e^{j\frac{2\pi}{N}(k_0-n)k} = \begin{cases} N c, & n = k_0 \\ 0, & n \neq k_0 \end{cases} \quad\Longrightarrow\quad \frac{X[k_0]}{N} = c
```

**Euler's formula** splits every real sinusoid into two counter-rotating phasors:

```math
\cos\alpha = \frac{e^{j\alpha} + e^{-j\alpha}}{2}, \qquad \sin\alpha = \frac{e^{j\alpha} - e^{-j\alpha}}{2j} = \tfrac12 e^{-j90^\circ} e^{j\alpha} + \tfrac12 e^{+j90^\circ} e^{-j\alpha}
```

---

## Part 1: FFT amplitude and phase spectrum

$f_s = 1000$ Hz, $N = 50$ samples (50 ms), so $\Delta f = 20$ Hz. 40 Hz and 100 Hz are multiples of 20 Hz ($k_0 = 2$ and $5$): the window holds whole periods and every component falls exactly on one bin.

```matlab
X    = fftshift(fft(x))/N;      % two-sided spectrum, phasor amplitudes
f    = (-N/2:N/2-1)*f_s/N;      % -500 ... 480 Hz in 20 Hz steps
ampl = abs(X);                  % amplitude spectrum
phi  = rad2deg(angle(X));       % phase spectrum in degrees
phi(ampl < 1e-6) = 0;           % remove random phases of numerical noise
```

### 1a) The five signals, worked out by hand

| Signal | Phasor form | Lines (frequency: amplitude, phase) |
|---|---|---|
| $\sin(2\pi\,40t)$ | $\tfrac12 e^{-j90^\circ}e^{j\alpha} + \tfrac12 e^{j90^\circ}e^{-j\alpha}$ | $\pm 40$: $\tfrac12$, $\mp 90^\circ$ |
| $3 + 2\cos(2\pi\,100t)$ | $3 + e^{j\alpha} + e^{-j\alpha}$ | $0$: $3$; $\pm 100$: $1$, $0^\circ$ |
| $2\sin(2\pi\,100t + 45^\circ)$ | $e^{-j45^\circ}e^{j\alpha} + e^{j45^\circ}e^{-j\alpha}$ | $\pm 100$: $1$, $\mp 45^\circ$ |
| $\cos(2\pi\,100t + 45^\circ) + 2\sin(2\pi\,40t)$ | sum of both (the DFT is linear) | $\pm 100$: $\tfrac12$, $\pm 45^\circ$; $\pm 40$: $1$, $\mp 90^\circ$ |
| $2e^{j(2\pi\,100t + 70^\circ)}$ | one phasor $2e^{j70^\circ}$ | $+100$ only: $2$, $70^\circ$ |

For every **real** signal the amplitude spectrum is even and the phase spectrum odd, $\varphi(-f) = -\varphi(f)$, because the two phasors are complex conjugates.

![FFT of sin(2π40t)](fig1a_fft_signal1.svg)
![FFT of 3+2cos(2π100t)](fig1b_fft_signal2.svg)
![FFT of 2sin(2π100t+45°)](fig1c_fft_signal3.svg)
![FFT of cos(2π100t+45°)+2sin(2π40t)](fig1d_fft_signal4.svg)
![FFT of 2exp(j(2π100t+70°))](fig1e_fft_signal5.svg)

**How to read them:** top, the 50 samples; middle, one stem per phasor with height $|c|$; bottom, the phase of each phasor. The sample at $-500$ Hz $= -f_s/2$ holds both Nyquist components together, which is why the plot warns about incomplete information there.

### 1b) Phasor diagrams

Each spectral line is one arrow: length $|c|$, angle $\arg c$ at $t = 0$. Positive frequencies turn counter-clockwise, negative ones clockwise. The real signal is the sum of all arrows; for real signals the mirror pairs cancel their imaginary parts.

![Phasor diagrams of the five signals](fig2_phasor_diagrams.svg)

**Check with signal 1 at $t = T/4$:** both phasors have turned by $90^\circ$ and point along the real axis, so the sum is $\tfrac12 + \tfrac12 = 1 = \sin(\pi/2)$ ✓.

### 1c) Spectral leakage and windows

At $f_0 = 50$ Hz the window holds $N f_0/f_s = 2.5$ periods. With a non-integer $k_0$ the sum no longer cancels:

```math
\sum_{k=0}^{N-1} e^{j\frac{2\pi}{N}(k_0-n)k} = \frac{1 - e^{j2\pi(k_0-n)}}{1 - e^{j\frac{2\pi}{N}(k_0-n)}} \neq 0 \quad \text{for all } n
```

The DFT treats the window as one period of a periodic signal; with 2.5 periods the repetition has a jump at every seam, and a jump contains many frequencies. A window $w[k]$ fades both edges to zero, so the repetition has no jump. Remember to transpose: `hann(N)` returns a column vector, `x` is a row vector.

```matlab
X = fftshift(fft(x .* hann(N).'))/N;
```

| $\lvert X\rvert$ at | 40 Hz | 60 Hz | 100 Hz | 200 Hz |
|---|---|---|---|---|
| rectangular | 0.353 | 0.290 | 0.044 | 0.0096 |
| Hann | 0.209 | 0.210 | 0.006 | 0.0002 |

![Leakage with different windows](fig3_leakage_windows.svg)

The price of a window: a wider and lower main peak (coherent gain $\approx 0.5$ for Hann; divide by `sum(w)` instead of `N` for correct amplitudes). A tone exactly between two bins also reads about 15 % (1.4 dB) too low with Hann (scalloping loss).

---

## Part 2: Touch-Tone (DTMF)

Every key sends the sum of two sines, one row tone and one column tone:

| | 1209 Hz | 1336 Hz | 1477 Hz |
|---|---|---|---|
| **697 Hz** | 1 | 2 | 3 |
| **770 Hz** | 4 | 5 | 6 |
| **852 Hz** | 7 | 8 | 9 |
| **941 Hz** | * | 0 | # |

### 2a) Time domain

`audioread` gives 74 800 samples at $f_s = 8192$ Hz (9.13 s). The plot shows **11 bursts**, i.e. 11 key presses of 0.21–0.29 s each, but all bursts look alike: the time domain shows *when*, not *which* key.

![Touch-Tone signal in the time domain](fig4_touchtone_time.svg)

### 2b) One-sided power spectrum

A component $\hat u\sin(2\pi f_0 t)$ appears as a phasor of length $|X| = \hat u/2$. Its power on $1\ \Omega$:

```math
P = U_\text{eff}^2 = \left(\frac{\hat u}{\sqrt2}\right)^2 = \left(\frac{2|X|}{\sqrt2}\right)^2 = 2|X|^2
```

×2 for the negative-frequency partner, ÷√2 for the RMS value, squared for power. $f = 0$ and $f = f_s/2$ have no partner and are not doubled.

```matlab
X  = fft(x)/N;
ps = abs(X(1:N/2+1)).^2;
ps(2:end-1) = 2*ps(2:end-1);
f  = (0:N/2)*f_s/N;
```

Checks: `pwelch(x, rectwin(N), 0, N, f_s, 'one-sided', 'power')` gives the same values (difference $\approx 10^{-17}$), and Parseval holds: $\sum ps = \overline{x^2} = 0.0401$.

![Power spectrum of the whole recording](fig5_power_spectrum.svg)

Peaks appear near all seven DTMF frequencies, a few percent off the standard values (e.g. 682 Hz instead of 697 Hz); the nearest standard frequency is still unambiguous because they are at least 73 Hz apart. The spectrum of the whole signal shows *which* tones occur, but not their order. (The lab's axis limit of $0.2\cdot 10^{-3}$ clips the tallest peaks, which does not matter for their positions.)

### 2c) Short-time spectra (spectrogram)

Sections of $N_\text{win}$ samples, shifted by $N_\text{win}/2$ (50 % overlap); each power spectrum becomes one column of the image. Time and frequency resolution trade off:

```math
\Delta f = \frac{f_s}{N_\text{win}}, \qquad T_\text{win} = \frac{N_\text{win}}{f_s} \qquad\Longrightarrow\qquad \Delta f \cdot T_\text{win} = 1
```

| $N_\text{win}$ | $T_\text{win}$ | $\Delta f$ | Result |
|---|---|---|---|
| 256 | 31 ms | 32 Hz | sharp in time, wide frequency lines |
| **1024** | **125 ms** | **8 Hz** | **best compromise** |
| 4096 | 500 ms | 2 Hz | window longer than a tone: presses merge |

![Spectrograms for three window lengths](fig6_spectrogram_Nwin.png)

Every press shows two bright dashes, one row and one column frequency:

| Press | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Time (s) | 0.23 | 1.22 | 2.10 | 2.93 | 3.75 | 4.62 | 5.31 | 6.17 | 6.96 | 7.74 | 8.59 |
| Low (Hz) | 697 | 770 | 941 | 852 | 770 | 770 | 852 | 852 | 941 | 941 | 697 |
| High (Hz) | 1209 | 1336 | 1336 | 1336 | 1477 | 1209 | 1209 | 1209 | 1336 | 1336 | 1209 |
| Key | **1** | **5** | **0** | **8** | **6** | **4** | **7** | **7** | **0** | **0** | **1** |

**Dialed number: 1 508 647 7001.** The last section of the script decodes it automatically (energy envelope to find the presses, Hann-windowed FFT of each press, nearest DTMF frequency in each band).

A Hann window per section reduces leakage, so the lines get thinner and the background darker:

![Rectangular vs. Hann window](fig7_spectrogram_rect_vs_hann.png)

---

## Interactive explorer

[`interactive/index.html`](interactive/) is a single HTML file with three animated views: rotating phasors next to their spectra, a leakage slider with window selection, and a window sliding over the Touch-Tone recording that builds the spectrogram and lights up the keypad (load `touchtone.wav` with the file picker).

<img src="interactive/preview_phasors.png" alt="Phasor view" width="49%"> <img src="interactive/preview_dtmf.png" alt="Touch-Tone view" width="49%">

---

## Key takeaways

- `fft(x)/N` gives the phasors; a real sinusoid is a conjugate pair at $\pm f_0$ with half the amplitude each.
- Leakage appears whenever the window does not hold a whole number of periods; windows trade main-lobe width for much lower side lobes.
- One-sided power: $2|X|^2$ for $0 < f < f_s/2$; Parseval links the spectrum to the mean power.
- A spectrum of the whole signal loses timing; short-time spectra keep both, limited by $\Delta f\cdot T_\text{win} = 1$.

---
<sub>Figures are generated with the same parameters as `SS2_Lab3.m` and the lab's `touchtone.wav`.</sub>
