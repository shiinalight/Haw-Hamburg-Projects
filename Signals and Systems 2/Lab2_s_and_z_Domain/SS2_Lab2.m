%% SS2 Lab 2 - Solution script
% Signals and Systems 2, Prof. Lange - Lab exercises 2 (z-transform, z-domain, s-domain)
% Nooshin Pourkamali, HAW Hamburg, Information Engineering, winter semester 2026/27
% Needs: Control System Toolbox (tf, ss, pzmap, step, c2d, pole, zero)
% Run section by section: click into a section and press Ctrl+Enter ("Run Section").

clear; close all; clc;

%% ===================== CONTINUOUS TIME =====================

%% a) System S_a:  y'' + 5y' + 6y = 2x' + x   ->  H_a(s) = (2s+1)/(s^2+5s+6)
% zeros: 2s+1 = 0      -> z1 = -0.5
% poles: s^2+5s+6 = 0  -> (s+2)(s+3) = 0 -> p1 = -2, p2 = -3
% gain:  K = b_M/a_N = 2/1 = 2
numerator   = [2, 1];
denominator = [1, 5, 6];
sys_a = tf(numerator, denominator);
disp('a) zeros of S_a:'); disp(zero(sys_a).');
disp('a) poles of S_a:'); disp(pole(sys_a).');

%% b) System S_b: p = -1 +- 2j, z = -4, K = 3
% H_b(s) = 3(s+4) / ((s+1-2j)(s+1+2j)) = (3s+12)/(s^2+2s+5)
% -> differential equation: y'' + 2y' + 5y = 3x' + 12x
numerator   = [3, 12];
denominator = [1, 2, 5];
sys_b = tf(numerator, denominator);
disp('b) zeros of S_b:'); disp(zero(sys_b).');
disp('b) poles of S_b:'); disp(pole(sys_b).');

%% c) Homogeneous response: contribution of each pole (or pole pair) of S_c
% poles: -3 | 0.5 | -1 +- 2j | 3 +- j    (C_i = 1 for the sketch)
t = 0:0.005:4;
figure('Name','c');
subplot(2,2,1); plot(t, exp(-3*t), 'b', 'LineWidth', 2); grid on;
title('p = -3: e^{-3t} (decays)'); xlabel('t in s');
subplot(2,2,2); plot(t, exp(0.5*t), 'r', 'LineWidth', 2); grid on;
title('p = 0.5: e^{0.5t} (grows)'); xlabel('t in s');
subplot(2,2,3); plot(t, exp(-t).*cos(2*t), 'b', t, exp(-t), 'k--', t, -exp(-t), 'k--', 'LineWidth', 1.5); grid on;
title('p = -1 \pm 2j: e^{-t}cos(2t) (decaying oscillation)'); xlabel('t in s');
subplot(2,2,4); plot(t, exp(3*t).*cos(t), 'r', t, exp(3*t), 'k--', t, -exp(3*t), 'k--', 'LineWidth', 1.5); grid on;
title('p = 3 \pm j: e^{3t}cos(t) (growing oscillation)'); xlabel('t in s');
% Re(p) < 0 -> decays, Re(p) > 0 -> grows  => stable iff all poles in the left half-plane

%% d) Pole-zero diagram of S_a
figure(1); clf; pzmap(sys_a); title('system "a" pole-zero');

%% e) Pole-zero diagram of S_b
figure(2); clf; pzmap(sys_b); title('system "b" pole-zero');

%% f) RLC resonant circuit (system 2): pole-zero diagram and step response
R   = 1;            % resistance in Ohm (try 1, 6.32, 10)
C   = 0.01;         % capacitance in F
L   = 0.100;        % inductance in H
tau = R*C;          % constant 1
wr  = 1/sqrt(L*C);  % constant 2
A2 = [0 -wr^2; 1 -tau*wr^2];  b2 = [1; 0];  c2 = [0 wr^2];  d2 = 0;
sys_2 = ss(A2, b2, c2, d2);

figure(3); clf;
subplot(1,2,1); pzmap(sys_2); title('RLC resonant pole-zero');
subplot(1,2,2); step(sys_2);  title('RLC resonant step response');
disp('f) poles of RLC (R = 1 Ohm):'); disp(pole(sys_2).');

%% f) extra: the three damping cases side by side
% critical damping: zeta = (R/2)*sqrt(C/L) = 1  ->  R_crit = 2*sqrt(L/C) = 6.32 Ohm
R_list = [1, 2*sqrt(L/C), 10];
names  = {'oscillating (R = 1 \Omega)', 'critically damped (R = 6.32 \Omega)', 'over-damped (R = 10 \Omega)'};
figure('Name','f cases');
for i = 1:3
    tau = R_list(i)*C;
    sysR = ss([0 -wr^2; 1 -tau*wr^2], [1; 0], [0 wr^2], 0);
    subplot(2,3,i);   pzmap(sysR); title(names{i});
    subplot(2,3,i+3); step(sysR, 0.8); title('step response');
end

%% ===================== DISCRETE TIME =====================

%% g) Discretize S_a with c2d (ZOH), Ts = 0.2 s
T_s = 0.2;
sys_d_a = c2d(sys_a, T_s);
figure(4); clf;
subplot(2,2,1); pzmap(sys_a);   title('continuous system "a" pole-zero');
subplot(2,2,2); step(sys_a);    title('continuous system "a" step response');
subplot(2,2,3); pzmap(sys_d_a); axis equal; title('discrete system "a" pole-zero');
subplot(2,2,4); step(sys_d_a);  title('discrete system "a" step response');
disp('g) discrete poles:'); disp(pole(sys_d_a).');
disp('g) check exp(p*Ts):'); disp(exp(pole(sys_a)*T_s).');
disp('g) discrete zero:');  disp(zero(sys_d_a).');

%% h) Discretize S_b with c2d (ZOH), Ts = 0.2 s
T_s = 0.2;
sys_d_b = c2d(sys_b, T_s);
figure(5); clf;
subplot(2,2,1); pzmap(sys_b);   title('continuous system "b" pole-zero');
subplot(2,2,2); step(sys_b);    title('continuous system "b" step response');
subplot(2,2,3); pzmap(sys_d_b); axis equal; title('discrete system "b" pole-zero');
subplot(2,2,4); step(sys_d_b);  title('discrete system "b" step response');
disp('h) discrete poles:'); disp(pole(sys_d_b).');
disp('h) |p| and angle:');  disp([abs(pole(sys_d_b)) angle(pole(sys_d_b))]);
disp('h) discrete zero:');  disp(zero(sys_d_b).');

%% i) Discretize the RLC circuit, Ts = 0.02 s (c2d and the lecture 3 method)
R   = 1;  C = 0.01;  L = 0.100;
tau = R*C;  wr = 1/sqrt(L*C);
sys_2 = ss([0 -wr^2; 1 -tau*wr^2], [1; 0], [0 wr^2], 0);

T_s = 0.02;
sys_d_2 = c2d(sys_2, T_s);                       % ZOH

% alternative: discretization from lecture 3 (backward differences)
D   = 1 + tau*T_s*wr^2 + (T_s*wr)^2;
a_1 = -(2 + tau*T_s*wr^2)/D;
a_2 = 1/D;
b_0 = (T_s*wr)^2/D;
sys_d_2_lec = ss([0 -a_2; 1 -a_1], [-b_0*a_2; -b_0*a_1], [0 1], b_0, T_s);

figure(6); clf;
subplot(2,2,1); pzmap(sys_2); title('continuous system "2" pole-zero');
subplot(2,2,2); step(sys_2, 5*(2*L)/R); title('continuous system "2" step response');
subplot(2,2,3); pzmap(sys_d_2, 'b', sys_d_2_lec, 'g'); axis equal;
title('discrete "2": c2d (blue) vs lecture 3 (green)');
subplot(2,2,4); step(sys_d_2, 'b', sys_d_2_lec, 'g', 5*(2*L)/R);
title('discrete system "2" step response'); legend('c2d (zoh)', 'lecture 3');
disp('i) c2d poles:');        disp([abs(pole(sys_d_2)) angle(pole(sys_d_2))]);
disp('i) lecture 3 poles:');  disp([abs(pole(sys_d_2_lec)) angle(pole(sys_d_2_lec))]);
disp('i) c2d zero:');         disp(zero(sys_d_2).');
disp('i) lecture 3 zeros:');  disp(zero(sys_d_2_lec).');

%% i) extra: effect of Ts on the discrete poles (Nyquist: Ts < pi/wd = 0.1 s)
figure('Name','i Ts');
Ts_list = [0.005, 0.02, 0.08];
for i = 1:3
    sd = c2d(sys_2, Ts_list(i));
    subplot(2,3,i);   pzmap(sd); axis equal; title(sprintf('T_s = %g s', Ts_list(i)));
    subplot(2,3,i+3); step(sys_2, 'r', sd, 'b', 1); title('step: cont. (red) vs c2d (blue)');
end
