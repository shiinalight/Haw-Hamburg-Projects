# Digital Signal Processing

Labs and projects for the Digital Signal Processing course at HAW Hamburg. The filters and transforms are written in fixed-point C and run on a TI TMS320C6747 DSP (UniDAQ2 board).

| Lab | Topic | Highlights |
|---|---|---|
| [Lab 2 – FFT (report)](Lab2_FFT_report%20%281%29.pdf) | Radix-2 FFT and real-time spectrum analyser | 16-bit fixed point, overflow fixed by scaling each stage, 64 points at 12.5 kHz |
| [Lab 3 – FIR filters](Lab3_FIR_Filters) | Equiripple lowpass filters and a complementary highpass | Two 67-tap filters in real time at 25 kHz with about 22 % CPU load; measured stopbands match the simulation |
