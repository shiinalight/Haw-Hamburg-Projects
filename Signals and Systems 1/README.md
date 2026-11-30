# Signals and Systems 1 – MATLAB Labs

Laboratory exercises for *Signals and Systems I* (Prof. Dr. B. Lange), HAW Hamburg, Information Engineering.

All four labs use the same two circuits, analysed with a different tool each time:

- **System 1:** RC low-pass, 1st order
- **System 2:** RLC resonant circuit, 2nd order

| Lab | Topic | Main MATLAB functions |
|---|---|---|
| [Lab 1](Lab1_RC_Pulse_Response/) | RC output for step, delayed step and rectangular pulse; limit towards the impulse response | vectors, logical masks, `plot` |
| [Lab 2](Lab2_State_Space_Time_Domain/) | State-space models, impulse/step responses, damping and oscillation | `ss`, `impulse`, `step`, `lsim` |
| [Lab 3](Lab3_Transfer_Functions_Feedback/) | Transfer functions, poles and stability, feedback, initial/final value theorems | `tf`, `pole`, `pzmap`, `feedback`, `dcgain` |
| [Lab 4](Lab4_Bode_Frequency_Response/) | Frequency response, cut-off frequencies, high-pass, resonance | `bode` |

Each lab folder contains the MATLAB script and a README with the analytical solution, the figures and a short explanation.

**Component values (Labs 2–4):** $R = 10\ \Omega$, $C = 10\ \text{mF}$, $L = 100\ \text{mH}$. Lab 1 uses normalized values ($\tau = 1$).

**Running the scripts:** MATLAB with the Control System Toolbox (Labs 2–4). Each script is self-contained.
