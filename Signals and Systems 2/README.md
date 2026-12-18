# Signals and Systems 2 – MATLAB Labs

Laboratory exercises for *Signals and Systems II* (Prof. Dr. B. Lange), HAW Hamburg, Information Engineering, winter semester 2026/27.

SS1 analysed an RC low-pass and an RLC resonant circuit in continuous time. SS2 moves the same circuits into **discrete time**: sampling signals, turning differential equations into difference equations, and describing systems by their poles in the s-plane and the z-plane. Labs 3 and 4 move to the **frequency domain**: FFT spectra, spectral leakage, power density spectra of random signals, and identifying the RLC filter from noise.

| Lab | Topic | Main MATLAB functions |
|---|---|---|
| [Lab 1](Lab1_Sampling_and_Discretization/) | Sampling and sinc reconstruction, Nyquist criterion and aliasing; discretizing the RC and RLC circuits with backward differences, discrete state space, comparison with `c2d` | `downsample`, `sinc`, `ss`, `impulse`, `step`, `c2d` |
| [Lab 2](Lab2_s_and_z_Domain/) | Poles and zeros in the s-domain, homogeneous response and stability, RLC damping cases, the mapping $z = e^{sT_s}$, `c2d` derived by hand, sampling zeros and the effect of $T_s$ | `tf`, `ss`, `pzmap`, `pole`, `zero`, `step`, `c2d` |
| [Lab 3](Lab3_FFT_and_Touch_Tone/) | Two-sided amplitude and phase spectra, phasors, spectral leakage and window functions; power spectrum and spectrogram of a Touch-Tone recording, decoding the dialed number | `fft`, `fftshift`, `hann`, `pwelch`, `audioread`, `imagesc` |
| [Lab 4](Lab4_Noise_and_System_Identification/) | White noise statistics, autocorrelation, power and power density spectra, Welch averaging; RLC filter driven by noise, reconstructing amplitude and phase response | `randn`, `xcorr`, `pwelch`, `cpsd`, `c2d`, `lsim`, `freqresp` |

Each lab folder contains:

- the MATLAB script, with one section per subtask;
- a README with the theory, the derivations step by step, the figures and how to read them;
- Labs 2, 3 and 4 also have a typeset PDF with every derivation step;
- Lab 3 has an interactive HTML explorer (animated phasors, leakage slider, sliding-window spectrogram).

## The thread through the labs

| | Lab 1 | Lab 2 | Lab 3 | Lab 4 |
|---|---|---|---|---|
| Question | What is lost when continuous time becomes discrete? | What do the poles tell us, in s and in z? | Which frequencies does a signal contain, and when? | How do you measure a system you cannot open? |
| Key rule | Sampling: $f_s > 2f_c$. Discretization: $T_s \ll \tau$ | Stable if and only if poles lie in the left half-plane (s) or inside the unit circle (z) | $\Delta f = f_s/N$; time and frequency resolution: $\Delta f\cdot T_\text{win} = 1$ | $S_{yy} = \lvert H\rvert^2 S_{xx}$, $S_{xy} = H\,S_{xx}$ (Wiener–Lee) |
| Link | Backward differences approximate the derivative; ZOH is exact for step inputs | $z = e^{sT_s}$: real part becomes radius, imaginary part becomes angle | A real sinusoid = two conjugate phasors at $\pm f_0$ | White noise excites all frequencies at once |
| Main finding | The lecture discretization over-damps oscillations | `c2d` maps poles exactly; zeros move, and new sampling zeros appear | Dialed number 1 508 647 7001, read from the spectrogram | The noise-based estimate matches the discretized RLC filter, including the ZOH phase lag |

**Component values:** $R = 10\ \Omega$ (and $1\ \Omega$ for the oscillating case), $C = 10\ \text{mF}$, $L = 100\ \text{mH}$.

**Running the scripts:** MATLAB with the Control System Toolbox; Labs 1, 3 and 4 also need the Signal Processing Toolbox; Lab 3 needs `touchtone.wav` from the lab. Run the scripts section by section (`Ctrl+Enter`).
