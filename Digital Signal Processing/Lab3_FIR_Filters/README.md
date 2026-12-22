# Lab 3 – Real-Time FIR Filters in Fixed-Point C

Two equiripple lowpass filters and a complementary highpass, designed in MATLAB, quantised to 16-bit (Q15) coefficients and run in real time on a TI TMS320C6747 DSP at 25 kHz. Every filter was measured with an audio analyser and compared with the simulation.

**Group 6:** Faizul Ahmed Robin, Nooshin Pourkamali · **Lab session:** 14 December 2026

**Full report:** [`Lab3_FIR_report.pdf`](Lab3_FIR_report.pdf)  
**MATLAB:** [`FIR_lab.m`](matlab/FIR_lab.m) · **C:** [`fir_lab_lp1_hp.c`](src/fir_lab_lp1_hp.c) · [`fir_lab_lp2_accumulator.c`](src/fir_lab_lp2_accumulator.c)  
**Coefficients:** [`FIR_LP1.h`](src/FIR_LP1.h) · [`FIR_LP2.h`](src/FIR_LP2.h) · [`FIR_HP.h`](src/FIR_HP.h)  
**Tools:** MATLAB (`firpmord`, `firpm`), Code Composer Studio, UniDAQ2 board, R&S UPV audio analyser

![Measured amplitude responses of the highpass (green) and lowpass 1 (yellow)](figures/measured_lp1_hp.png)

*Both filters running at the same time on the DSP: highpass (green) and lowpass 1 (yellow), 0–12.5 kHz.*

## Results at a glance

| | Simulation (int16) | Measured on the board |
|---|---|---|
| LP1 stopband attenuation (spec: 40 dB) | 40.6 dB | ≈ 41 dB |
| Highpass stopband attenuation (theory: 20 dB) | 20.6 dB | ≈ 20.7 dB |
| LP2 stopband, 32-bit accumulator (spec: 80 dB) | 68.7 dB (worst peak) | ≈ 71–75 dB |
| LP2 stopband, 16-bit accumulator | – | ≈ 60 dB |

| Real-time cost of LP1 + highpass (2 × 67 taps) | |
|---|---|
| Cycles per sample, measured | ≈ 4050 of 18,240 available |
| CPU load at 25 kHz | **≈ 22 %** |
| Highest possible sampling rate, filters only | ≈ 112.6 kHz |
| Build | Debug, no compiler optimisation |

**Main finding:** LP2 meets 80 dB only with unquantised coefficients. With 16-bit coefficients the word length sets the limit, and a higher filter degree does not remove it.

```
Lab3_FIR_Filters/
├── Lab3_FIR_report.pdf   full lab report
├── matlab/               FIR_lab.m: design, quantisation, plots, C header export
│                         write_coeff.m: writes one coefficient array (provided by the course)
├── src/                  interrupt routines and the generated coefficient headers
└── figures/              simulation plots, analyser screenshots, CCS profiling
```

---

## 1. Filter design

| | LP1 | LP2 |
|---|---|---|
| Passband / stopband edge | 4.5 kHz / 5 kHz | 4.5 kHz / 5 kHz |
| Passband deviation | 0.1 | 0.1 |
| Stopband attenuation | 40 dB | 80 dB |
| Degree estimated by `firpmord` | 63 | 117 |
| Final degree / coefficients | **66 / 67** | **118 / 119** |
| Attenuation, double | 40.58 dB | 80.08 dB |
| Attenuation, int16 | 40.55 dB | 68.73 dB |

`firpmord` only estimates the degree. For LP1 the estimate was too low: degree 64 gave 39.8 dB. The script therefore checks each design on 8192 frequency points and raises the degree by 2 until the specification is met. The degree stays even, so there is a centre coefficient, which the highpass needs.

![Amplitude responses of LP1 and LP2 with 16-bit coefficients](figures/amplitude_lp1_lp2_int16.png)

### Why a longer filter does not reach 80 dB

| LP2 degree | double | int16 |
|---|---|---|
| 118 | 80.1 dB | 68.7 dB |
| 130 | 83.2 dB | 70.7 dB |
| 156 | 90.6 dB | 71.3 dB |

Rounding changes each coefficient by up to 2⁻¹⁶. Over about 120 coefficients these errors act like a small extra filter with peaks near −70 dB, and the stopband cannot go below that. With 8-bit coefficients the effect is much stronger: LP1 drops from 40.6 dB to 26.6 dB.

![LP1 with double, 16-bit and 8-bit coefficients](figures/lp1_coefficient_wordlength.png)

## 2. A highpass from the lowpass

An allpass that only delays by 33 samples, minus LP1, gives a highpass:

```math
b_{HP} = b_{AP} - b_{LP1} \qquad\Rightarrow\qquad A_{HP}(\Omega) = 1 - A_{LP}(\Omega)
```

This works only because the delay of the allpass equals the group delay of LP1. The tolerances swap as well: the lowpass passband ripple of 0.1 becomes a highpass stopband of only 20 dB, while the lowpass stopband of 0.01 becomes a very flat highpass passband.

![Simulated amplitude responses of LP1 and the highpass](figures/amplitude_lp1_hp.png)

The measurement at the top of this page shows the same shape. At 16.9 Hz the outputs were 591.7 mV (LP1) and 59.7 mV (highpass), a ratio of −19.9 dB.

## 3. Real-time implementation

Both filters run inside the ADC interrupt, once per sample:

```c
asFirDelays[sWriteIdx] = sX;                  // newest sample replaces the oldest
k = sWriteIdx;
for (i = 0; i < N_COE; i++)
{
    lFirAccu32HP += (int32_t)asFirCoeHP[i]  * asFirDelays[k];
    lFirAccu32LP += (int32_t)asFirCoeLP1[i] * asFirDelays[k];
    if (--k < 0) k = N_COE - 1;               // one step back in time, wrap
}
if (++sWriteIdx >= N_COE) sWriteIdx = 0;
```

- **Circular buffer:** no samples are shifted, only an index moves. Shifting would cost 66 extra memory moves per sample.
- **Shared work:** both filters use one delay line and one loop.
- **32-bit accumulators:** products are added at full precision and shifted back by 15 bits once at the end.
- **Saturation:** the lowpass gain can reach 1.1, so the result is limited to the int16 range instead of wrapping around.

## 4. Accumulator width: 32 bit vs. 16 bit

LP2 was computed twice in the same loop. One version adds full 32-bit products; the other cuts every product to 16 bits before adding it.

![LP2 with 32-bit accumulator (green) and 16-bit accumulator (yellow)](figures/measured_lp2_accumulator.png)

The passband is identical, but the 16-bit version (yellow) has a stopband floor about 12–15 dB higher. The size of this effect can be estimated: 119 truncations per sample, each with variance 1/12, give

```math
\sqrt{119/12} \approx 3.1 \text{ LSB} \qquad\Rightarrow\qquad 20\log_{10}\frac{3.1}{2600} \approx -58 \text{ dB}
```

for an input of about 0.8 V RMS (2600 LSB). The measurement shows about −60 dB.

## 5. Profiling

The CPU runs at 456 MHz, so at 25 kHz there are 18,240 cycles for each sample. The time was measured in Code Composer Studio with the profile clock between two breakpoints, after several warm-up runs to fill the cache: 4044, 4052 and 4056 cycles.

| | Cycles | Highest sampling rate |
|---|---|---|
| Both filters | ≈ 4050 | ≈ 112.6 kHz |
| Including the rest of the interrupt routine | ≈ 4190 | ≈ 108.8 kHz |

![Code Composer Studio halted after the filter code, profile clock at 4044 cycles](figures/ccs_profiling_stop.png)

That is about 60 cycles per loop pass for two multiply-accumulates and the index handling, without compiler optimisation. The C6747 can run several multiply-accumulates in parallel, so an optimised build should need far fewer.

## 6. What the board itself does

![Measured amplitude response of the board in loopback](figures/measured_board_loopback.png)

With the ADC copied straight to the DAC, the response is almost flat up to 25 kHz, with no drop at half the sampling rate. The board has no anti-aliasing filter, so a 15 kHz input comes out as 10 kHz. For this reason only 0–12.5 kHz shows the real filter response.

## Running it

1. The coefficient headers are already in `src/`. To generate them again, run `FIR_lab.m` from the `matlab/` folder (needs the Signal Processing Toolbox). It also prints the specification check and draws the plots.
2. In the CCS project `adda_simple`, set `ADC_DIV` and `DAC_DIV` to 4 (100 kHz / 4 = 25 kHz).
3. Put one of the files from `src/` into `main_adda_simple_Lab.c` in place of its globals and `adcInt()`, and copy the matching `.h` files into the project.

The C files contain only the parts written for this lab; the board starter code belongs to the course and is not included. `FIR_lab.m` is a tidier version of the script printed in the report's appendix, with the same specification and design method.
