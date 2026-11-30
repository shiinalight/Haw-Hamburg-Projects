%% Signals and Systems I - Lab Exercise 3
% Signals and LTI systems in the s-domain
% Transfer functions, poles, feedback systems

clear;
clc;
close all;

%% ============================================================
% Part b) Define constants
%% ============================================================

R = 10;          % Resistance in Ohm
C = 10e-3;       % Capacitance in Farad = 10 mF
L = 100e-3;      % Inductance in Henry = 100 mH

tau = R*C;       % Time constant tau = RC

%% ============================================================
% Part c) Define transfer functions tx1 and tx2
%% ============================================================

% System 1: RC low-pass filter
% H1(s) = 1 / (tau*s + 1)

num1 = [1];
den1 = [tau, 1];

tx1 = tf(num1, den1)

% System 2: RLC resonant circuit
% H2(s) = 1 / (L*C*s^2 + R*C*s + 1)

num2 = [1];
den2 = [L*C, R*C, 1];

tx2 = tf(num2, den2)

%% Cross-check: impulse and step responses

figure('Name', 'Impulse and Step Responses of Systems 1 and 2');

subplot(2,1,1);
impulse(tx1, tx2);
grid on;
legend('System 1: RC', 'System 2: RLC');
title('Impulse Responses of RC and RLC Systems');

subplot(2,1,2);
step(tx1, tx2);
grid on;
legend('System 1: RC', 'System 2: RLC');
title('Step Responses of RC and RLC Systems');

%% ============================================================
% Part d) Poles and pole-zero diagrams
%% ============================================================

poles_tx1 = pole(tx1)
poles_tx2 = pole(tx2)

figure('Name', 'Pole-Zero Maps of Systems 1 and 2');

subplot(1,2,1);
pzmap(tx1);
grid on;
sgrid;
title('Pole-Zero Map of System 1: RC');

subplot(1,2,2);
pzmap(tx2);
grid on;
sgrid;
title('Pole-Zero Map of System 2: RLC');

%% Analytical damping check for system 2

delta = R/(2*L);
omega_r = 1/sqrt(L*C);

disp('Damping check for System 2:');
fprintf('delta   = %.4f\n', delta);
fprintf('omega_r = %.4f\n', omega_r);

if delta < omega_r
    disp('System 2 is underdamped: oscillations expected.');
elseif abs(delta - omega_r) < 1e-10
    disp('System 2 is critically damped: aperiodic limit case.');
else
    disp('System 2 is overdamped: no oscillations expected.');
end

%% Aperiodic limit case for system 2

Rcrit = 2*sqrt(L/C);

fprintf('Critical resistance Rcrit = %.4f Ohm\n', Rcrit);

% Transfer function with critical resistance
tau_crit = Rcrit*C;
den2_crit = [L*C, Rcrit*C, 1];
tx2_crit = tf(num2, den2_crit)

figure('Name', 'RLC Step Response: Different Damping Cases');

R_small = 2;
R_large = 10;

tx2_smallR = tf([1], [L*C, R_small*C, 1]);
tx2_largeR = tf([1], [L*C, R_large*C, 1]);

step(tx2_smallR, tx2_crit, tx2_largeR);
grid on;
legend('Underdamped R = 2 Ohm', ...
       'Critical damping R = Rcrit', ...
       'Overdamped R = 10 Ohm');
title('RLC Step Response for Different Damping Cases');

%% ============================================================
% Part e) Analytical feedback transfer function
%% ============================================================

% H_comb(s) = H1(s) / (1 + H1(s)*H2(s))
%
% MATLAB can generate this in part f using feedback().

%% ============================================================
% Part f) Feedback combination system
%% ============================================================

tx_comb = feedback(tx1, tx2)

figure('Name', 'Impulse and Step Response of Feedback Combination System');

subplot(2,1,1);
impulse(tx_comb);
grid on;
title('Impulse Response of Feedback Combination System');

subplot(2,1,2);
step(tx_comb);
grid on;
title('Step Response of Feedback Combination System');

%% ============================================================
% Part g) s-domain impulse and step equivalents
%% ============================================================

% Impulse input:
% X_imp(s) = 1
% Y_imp(s) = H_comb(s)

Y_imp_s = tx_comb

% Step input:
% X_step(s) = 1/s
% Y_step(s) = H_comb(s) * 1/s

s = tf('s');
Y_step_s = tx_comb / s

%% ============================================================
% Part h) Initial and final value theorem
%% ============================================================

% For the step response:
% y(0)   = lim s->inf s*Y_step(s) = lim s->inf H_comb(s)
% y(inf) = lim s->0   s*Y_step(s) = lim s->0   H_comb(s)

dc_gain_comb = dcgain(tx_comb)

disp('For a unit step input:');
disp('Initial value y(0) is expected to be 0.');
fprintf('Final value y(infinity) = dcgain(tx_comb) = %.4f\n', dc_gain_comb);

%% ============================================================
% Part i) Modified feedback system with final value 1/3
%% ============================================================

% With feedback gain K:
% H_K(s) = H1(s) / (1 + K*H1(s)*H2(s))
%
% Since H1(0) = 1 and H2(0) = 1:
% H_K(0) = 1 / (1 + K)
%
% We want H_K(0) = 1/3
% Therefore K = 2

K = 2;

tx_comb_modified = feedback(tx1, K*tx2)

figure('Name', 'Modified Feedback System with Final Value 1/3');

subplot(2,1,1);
impulse(tx_comb_modified);
grid on;
title('Impulse Response of Modified Feedback System');

subplot(2,1,2);
step(tx_comb_modified);
grid on;
title('Step Response of Modified Feedback System');

dc_gain_modified = dcgain(tx_comb_modified);
fprintf('Final value of modified system = %.4f\n', dc_gain_modified);
