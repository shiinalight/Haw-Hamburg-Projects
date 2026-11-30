%% ss1_lab_exercise_4.m
% Signals and Systems I - Laboratory Exercise 4
% LTI Systems in the Frequency Domain
%
% Task c) Define System 1 and System 2
% Task d) Plot Bode diagrams and verify the cut-off frequencies
% Task e) Modify System 1 into a high-pass filter
% Task f) Modify System 2 to obtain resonance
%
% The analytical calculations for a), b), e), and f) should still be written
% separately in the report/PDF.

clear;
clc;
close all;

%% ------------------------------------------------------------
% Given component values
% ------------------------------------------------------------

R = 10;              % Resistance in Ohm
C = 10e-3;           % Capacitance in Farad, 10 mF = 0.01 F
L = 100e-3;          % Inductance in Henry, 100 mH = 0.1 H

% Important constants
tau = R*C;           % Time constant tau = R*C
omega_r = 1/sqrt(L*C);   % Natural/resonance angular frequency of System 2

fprintf('Original parameters:\n');
fprintf('R = %.2f Ohm\n', R);
fprintf('C = %.4f F\n', C);
fprintf('L = %.4f H\n', L);
fprintf('tau = R*C = %.4f s\n', tau);
fprintf('omega_r = 1/sqrt(L*C) = %.4f rad/s\n\n', omega_r);

%% ------------------------------------------------------------
% Define Laplace variable s
% ------------------------------------------------------------

s = tf('s');

%% ------------------------------------------------------------
% Task c) Define System 1 and System 2
% ------------------------------------------------------------

% System 1 differential equation:
% tau*y_dot(t) + y(t) = x(t)
%
% Transfer function:
% H1(s) = Y(s)/X(s) = 1 / (tau*s + 1)

H1 = 1/(tau*s + 1);

% System 2 differential equation:
% LC*y_ddot(t) + RC*y_dot(t) + y(t) = x(t)
%
% Transfer function:
% H2(s) = Y(s)/X(s) = 1 / (L*C*s^2 + R*C*s + 1)

H2 = 1/(L*C*s^2 + R*C*s + 1);

disp('System 1 transfer function H1(s):');
H1

disp('System 2 transfer function H2(s):');
H2

%% ------------------------------------------------------------
% Task d) Bode diagrams and damping at cut-off frequencies
% ------------------------------------------------------------

% Analytical cut-off frequencies from Task b:
omega_c1 = 1/tau;    % System 1 cut-off frequency
omega_c2 = 11.1;     % System 2 cut-off frequency from analytical solution

% Bode diagram of System 1
figure;
bode(H1);
grid on;
title('Bode Diagram of System 1 - Low-pass Filter');

% Bode diagram of System 2
figure;
bode(H2);
grid on;
title('Bode Diagram of System 2 - Low-pass Filter');

% Calculate magnitude at the cut-off frequencies.
% bode(sys, omega) returns magnitude in linear scale, not dB.

mag1 = bode(H1, omega_c1);
damping1_dB = 20*log10(mag1);

mag2 = bode(H2, omega_c2);
damping2_dB = 20*log10(mag2);

fprintf('\nTask d results:\n');
fprintf('System 1 cut-off frequency omega_c1 = %.4f rad/s\n', omega_c1);
fprintf('Magnitude of System 1 at omega_c1 = %.4f\n', mag1);
fprintf('Damping of System 1 at omega_c1 = %.4f dB\n\n', damping1_dB);

fprintf('System 2 cut-off frequency omega_c2 = %.4f rad/s\n', omega_c2);
fprintf('Magnitude of System 2 at omega_c2 = %.4f\n', mag2);
fprintf('Damping of System 2 at omega_c2 = %.4f dB\n\n', damping2_dB);

%% ------------------------------------------------------------
% Task e) Modify System 1 into a first-order high-pass filter
% ------------------------------------------------------------

% Original System 1 was a low-pass filter because the output was measured
% across the capacitor.
%
% To obtain a high-pass filter, the output is measured across the resistor.
%
% High-pass transfer function:
% H_HP(s) = (tau*s) / (tau*s + 1)
%
% The denominator is the same as before, so the cut-off frequency stays:
% omega_c = 1/tau

H_HP = (tau*s)/(tau*s + 1);

disp('Modified System 1 - High-pass transfer function H_HP(s):');
H_HP

% Bode diagram of high-pass filter
figure;
bode(H_HP);
grid on;
title('Bode Diagram of Modified System 1 - High-pass Filter');

% Verify damping at the cut-off frequency
omega_c_HP = 1/tau;

mag_HP = bode(H_HP, omega_c_HP);
damping_HP_dB = 20*log10(mag_HP);

fprintf('Task e results:\n');
fprintf('High-pass cut-off frequency omega_c_HP = %.4f rad/s\n', omega_c_HP);
fprintf('Magnitude of high-pass filter at omega_c_HP = %.4f\n', mag_HP);
fprintf('Damping of high-pass filter at omega_c_HP = %.4f dB\n\n', damping_HP_dB);

%% ------------------------------------------------------------
% Task f) Modify System 2 to obtain resonance
% ------------------------------------------------------------

% Resonance becomes visible when damping is small.
% In this circuit, the resistance R causes damping.
% Therefore, we reduce R while keeping L and C the same.

R_res = 1;           % New smaller resistance in Ohm
C_res = 10e-3;       % Same capacitance
L_res = 100e-3;      % Same inductance

% Quality factor:
% Q = (1/R) * sqrt(L/C)

Q = (1/R_res)*sqrt(L_res/C_res);

% Resonance frequency:
% omega_r = 1 / sqrt(L*C)

omega_r_res = 1/sqrt(L_res*C_res);

% Modified transfer function:
% H2_res(s) = 1 / (L*C*s^2 + R*C*s + 1)

H2_res = 1/(L_res*C_res*s^2 + R_res*C_res*s + 1);

disp('Modified System 2 with resonance H2_res(s):');
H2_res

fprintf('Task f results:\n');
fprintf('Modified resistance R_res = %.4f Ohm\n', R_res);
fprintf('Quality factor Q = %.4f\n', Q);
fprintf('Resonance frequency omega_r_res = %.4f rad/s\n\n', omega_r_res);

% Bode diagram of modified resonant system
figure;
bode(H2_res);
grid on;
title('Bode Diagram of Modified System 2 with Resonance');

%% ------------------------------------------------------------
% Optional: Compare original System 2 and resonant System 2 in one plot
% ------------------------------------------------------------

figure;
bode(H2, H2_res);
grid on;
legend('Original System 2', 'Modified System 2 with Resonance');
title('Comparison of Original and Resonant System 2');

%% ------------------------------------------------------------
% End of script
% ------------------------------------------------------------

disp('Lab 4 MATLAB script finished successfully.');
