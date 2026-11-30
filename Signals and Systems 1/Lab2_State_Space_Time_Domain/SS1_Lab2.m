%% ss1_lab_exercise_2.m
% Laboratory 2 - Signals and Systems I
% Exercise 2: Signals and LTI systems in the time-domain

clear;
close all;
clc;

%% b) Define component constants

R = 10;          % Resistance in Ohm
C = 10e-3;       % Capacitance in Farad = 10 mF
L = 100e-3;      % Inductance in Henry = 100 mH

tau = R*C;               % Time constant of RC system
omega_r = 1/sqrt(L*C);   % Resonance angular frequency of RLC system [rad/s]

%% c) Define state-space systems

% System 1: RC low-pass filter
% tau*y_dot + y = u
A1 = -1/(R*C);
b1 =  1/(R*C);
c1 =  1;
d1 =  0;

sys1 = ss(A1,b1,c1,d1)

% System 2: RLC resonant circuit
% State variables:
% x1 = I(t)
% x2 = Uout(t)

A2 = [-R/L   -1/L;
       1/C    0];

b2 = [1/L;
      0];

c2 = [0 1];

d2 = 0;

sys2 = ss(A2,b2,c2,d2)

%% d) Impulse and step responses

figure(1);

subplot(2,1,1);
impulse(sys1, sys2);
grid on;
legend('RC low-pass', 'RLC resonant circuit');
title('Impulse responses of System 1 and System 2');

subplot(2,1,2);
step(sys1, sys2);
grid on;
legend('RC low-pass', 'RLC resonant circuit');
title('Step responses of System 1 and System 2');

%% e) Try different R, L, C values

% For the RC system:
% Increasing R or C increases tau = R*C.
% A larger tau makes the step response slower.
% A smaller tau makes the step response faster.

R_values = [5 10 50];
C_values = [10e-3 10e-3 10e-3];

figure(2);
hold on;
grid on;

for k = 1:length(R_values)
    R_test = R_values(k);
    C_test = C_values(k);

    A1_test = -1/(R_test*C_test);
    b1_test =  1/(R_test*C_test);
    c1_test =  1;
    d1_test =  0;

    sys1_test = ss(A1_test,b1_test,c1_test,d1_test);

    step(sys1_test);
end

legend('R = 5 Ohm', 'R = 10 Ohm', 'R = 50 Ohm');
title('Effect of increasing R on RC step response');
hold off;

% For the RLC system:
% Oscillations appear when damping is low.
% The condition is:
% delta < omega_r
% where delta = R/(2L) and omega_r = 1/sqrt(L*C).
%
% Therefore oscillations occur when:
% R/(2L) < 1/sqrt(L*C)

R_test = 1;        % Small resistance gives low damping
C_test = 10e-3;
L_test = 100e-3;

delta = R_test/(2*L_test);
omega_r_test = 1/sqrt(L_test*C_test);

A2_test = [-R_test/L_test   -1/L_test;
            1/C_test         0];

b2_test = [1/L_test;
           0];

c2_test = [0 1];
d2_test = 0;

sys2_osc = ss(A2_test,b2_test,c2_test,d2_test);

figure(3);

subplot(2,1,1);
impulse(sys2_osc);
grid on;
title('Oscillating impulse response of RLC system');

subplot(2,1,2);
step(sys2_osc);
grid on;
title('Oscillating step response of RLC system');

fprintf('For oscillation test:\n');
fprintf('delta = %.2f\n', delta);
fprintf('omega_r = %.2f\n', omega_r_test);

if delta < omega_r_test
    fprintf('Oscillations are expected because delta < omega_r.\n');
else
    fprintf('No oscillations expected because delta >= omega_r.\n');
end

%% f) Rectangular input signal using lsim()

% Rectangular input:
% amplitude U0
% starts at t = 0
% ends at t = T

U0 = 1;        % Input amplitude
T_rect = 0.2;  % Pulse duration

t = 0:0.001:1; % Time vector

u = zeros(size(t));
u(t >= 0 & t <= T_rect) = U0;

[y1,t1] = lsim(sys1,u,t);
[y2,t2] = lsim(sys2,u,t);

figure(4);

subplot(3,1,1);
plot(t,u,'LineWidth',1.5);
grid on;
ylabel('u(t)');
title('Rectangular input signal');

subplot(3,1,2);
plot(t1,y1,'LineWidth',1.5);
grid on;
ylabel('y_1(t)');
title('Output of RC low-pass filter');

subplot(3,1,3);
plot(t2,y2,'LineWidth',1.5);
grid on;
xlabel('Time t in seconds');
ylabel('y_2(t)');
title('Output of RLC resonant circuit');
