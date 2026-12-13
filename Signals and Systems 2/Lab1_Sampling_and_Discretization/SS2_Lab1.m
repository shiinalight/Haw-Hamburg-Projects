%% SS2 Lab 1 - Solution script
% Signals and Systems 2, Prof. Lange - Lab exercises 1
% Nooshin Pourkamali, HAW Hamburg, Information Engineering, winter semester 2026/27
% Needs: Signal Processing Toolbox (downsample) + Control System Toolbox (ss, impulse, step, c2d)
% Run section by section: click into a section and press Ctrl+Enter ("Run Section").

clear; close all; clc;

%% ===================== EXERCISE 1: Sampling & reconstruction =====================

%% 1a) Quasi-continuous plot of x(t) = 4 sin(2*pi*t) + cos(pi/4 + 16*pi*t)
dT = 0.0025;                             % tiny step -> looks continuous on screen
t  = 0:dT:1;                             % time axis [0,1], 401 points
x  = 4*sin(2*pi*t) + cos(pi/4 + 16*pi*t);% f1 = 1 Hz, f2 = 8 Hz  ->  fc = 8 Hz

figure('Name','1a');
plot(t, x, 'b', 'LineWidth', 2); grid on;
title('1a) x(t), quasi-continuous'); xlabel('t in s'); ylabel('x(t)');

%% 1b) Sampling with downsample(): keep every m-th value -> Ts = m*dT
m   = 20;                % try 5, 10, 20, 24, 25, 30, 40 ...
T_s = m*dT;              % sampling period
f_s = 1/T_s;             % sampling frequency
t_n = downsample(t, m);  % sampling instants n*Ts
x_n = downsample(x, m);  % samples x[n] = x(n*Ts)

figure('Name','1b');
plot(t, x, 'b', 'LineWidth', 2); hold on; grid on;
stem(t_n, x_n, 'r', 'filled');              % stem = typical plot for a sequence
title(sprintf('1b) x(t) and samples x[n], m = %d, f_s = %.2f Hz', m, f_s));
xlabel('t in s'); ylabel('x'); legend('x(t)', 'x[n]'); hold off;

%% 1c) Maximum m that still fulfils Nyquist  (fs > 2 fc)
f_c   = 8;                          % highest frequency in x(t): 16*pi*t -> 8 Hz
m_lim = 1/(2*f_c*dT);               % m*dT < 1/(2 fc)  ->  m < 25
m_max = ceil(m_lim) - 1;            % strict inequality -> m_max = 24
fprintf('1c) m < %g  ->  m_max = %d  (fs = %.2f Hz > 2fc = %d Hz)\n', ...
        m_lim, m_max, 1/(m_max*dT), 2*f_c);

%% 1d) Reconstruction with sinc interpolation
% Lecture:  x(t) = sum_k x[k] * sinc_L( pi*(t - k*Ts)/Ts ),  sinc_L(u) = sin(u)/u
% MATLAB:   sinc(u) = sin(pi*u)/(pi*u)   -> the pi is already inside!
%           => sinc_L( pi*(t-kTs)/Ts ) = sinc( (t-kTs)/Ts )
m   = 20;
T_s = m*dT; t_n = downsample(t, m); x_n = downsample(x, m);

figure('Name','1d'); hold on; box on; grid on;
x_rec = zeros(size(t));
for k = 1:length(x_n)                        % MATLAB index k=1 is sample x[0]
    s_k   = x_n(k) * sinc((t - (k-1)*T_s)/T_s);   % k-th summand
    plot(t, s_k, 'g', 'HandleVisibility', 'off'); % individual sinc pulses
    x_rec = x_rec + s_k;                          % add up
end
plot(t_n, x_n, 'b*', 'LineWidth', 2);
plot(t, x_rec, 'r', 'LineWidth', 2);         % reconstruction (red)
plot(t, x, 'b', 'LineWidth', 2);             % original drawn LAST -> covers red line
title(sprintf('1d) reconstruction, m = %d', m));
legend('samples', 'reconstruction', 'original'); xlabel('t in s'); ylabel('x'); hold off;

% Check: error in the middle (edges suffer from the finite sum)
mid = (t > 0.2) & (t < 0.8);
fprintf('1d) max |x_rec - x| in 0.2..0.8 s: %.3f\n', max(abs(x_rec(mid) - x(mid))));

%% 1e) Violating Nyquist -> aliasing (m = 30 -> fs = 13.3 Hz < 16 Hz)
for m = [25 30 40]
    T_s = m*dT; t_n = downsample(t, m); x_n = downsample(x, m);
    x_rec = zeros(size(t));
    for k = 1:length(x_n)
        x_rec = x_rec + x_n(k) * sinc((t - (k-1)*T_s)/T_s);
    end
    figure('Name', sprintf('1e m=%d', m));
    plot(t, x, 'b', t, x_rec, 'r', 'LineWidth', 2); hold on; grid on;
    plot(t_n, x_n, 'k*', 'LineWidth', 2);
    title(sprintf('1e) m = %d, f_s = %.2f Hz  (Nyquist needs > 16 Hz)', m, 1/T_s));
    legend('original', 'reconstruction', 'samples'); xlabel('t in s'); hold off;
end
% m = 30: the 8 Hz part shows up at |8 - 13.33| = 5.33 Hz (alias)

%% ===================== EXERCISE 2: Discretization of LTI systems =====================

%% 2b) Component values
R   = 10;            % Ohm
C   = 10e-3;         % F   (10 mF)
L   = 100e-3;        % H   (100 mH)
tau = R*C;           % 0.1 s
wr  = 1/sqrt(L*C);   % 31.62 rad/s

%% 2a + 2c) Continuous-time state space models
% System 1 (RC):  tau*y' + y = x
%   state x1 = tau*y :  x1' = -1/tau*x1 + 1*x ,  y = 1/tau*x1
A1 = -1/tau;  b1 = 1;  c1 = 1/tau;  d1 = 0;
sys1 = ss(A1, b1, c1, d1);

% System 2 (RLC): (1/wr^2)*y'' + tau*y' + y = x
%   states x2 = y/wr^2 , x1 = (1/wr^2)*y' + tau*y
%   x1' = -wr^2*x2 + x ,  x2' = x1 - tau*wr^2*x2 ,  y = wr^2*x2
A2 = [0, -wr^2; 1, -tau*wr^2];  b2 = [1; 0];  c2 = [0, wr^2];  d2 = 0;
sys2 = ss(A2, b2, c2, d2);

%% 2d) Impulse and step responses (continuous)
figure('Name','2d');
subplot(2,1,1); impulse(sys1, 'b', sys2, 'r'); grid on;
title('2d) impulse responses'); legend('RC', 'RLC');
subplot(2,1,2); step(sys1, 'b', sys2, 'r'); grid on;
title('2d) step responses'); legend('RC', 'RLC');

%% 2e + 2f) Discrete-time state space from the lecture difference equations
T_s = 0.01;          % try 0.001, 0.005, 0.01, 0.02, 0.05

% System 1: y[n] + a1*y[n-1] = b0*x[n]
a1 = -tau/(tau + T_s);
b0 =  T_s/(tau + T_s);
A1d = -a1;  b1d = -a1*b0;  c1d = 1;  d1d = b0;
sys1_d = ss(A1d, b1d, c1d, d1d, T_s);

% System 2: y[n] + a1*y[n-1] + a2*y[n-2] = b0*x[n]   (b1 = 0)
den = 1 + tau*T_s*wr^2 + (T_s*wr)^2;
a1  = -(2 + tau*T_s*wr^2)/den;
a2  =  1/den;
b0  = (T_s*wr)^2/den;
b1  = 0;
A2d = [0, -a2; 1, -a1];  b2d = [-a2*b0; b1 - a1*b0];  c2d_ = [0, 1];  d2d = b0;
sys2_d = ss(A2d, b2d, c2d_, d2d, T_s);
% (c2d_ with underscore so we don't overwrite MATLAB's c2d() function!)

%% 2g) Continuous vs. lecture discretization
figure('Name','2g');
subplot(2,2,1); impulse(sys1, 'r', sys1_d, 'g'); title('RC impulse'); grid on;
legend('continuous', 'discrete (lecture)');
subplot(2,2,2); impulse(sys2, 'r', sys2_d, 'g'); title('RLC impulse'); grid on;
subplot(2,2,3); step(sys1, 'r', sys1_d, 'g');    title('RC step');    grid on;
subplot(2,2,4); step(sys2, 'r', sys2_d, 'g');    title('RLC step');   grid on;
sgtitle(sprintf('2g) T_s = %g s', T_s));

%% 2h) MATLAB's automatic discretization c2d (default: zero-order hold 'zoh')
sys1_d2 = c2d(sys1, T_s);          % try also c2d(sys1, T_s, 'tustin')
sys2_d2 = c2d(sys2, T_s);

figure('Name','2h');
subplot(2,2,1); impulse(sys1, 'r', sys1_d, 'g', sys1_d2, 'b'); title('RC impulse'); grid on;
legend('continuous', 'lecture', 'c2d (zoh)');
subplot(2,2,2); impulse(sys2, 'r', sys2_d, 'g', sys2_d2, 'b'); title('RLC impulse'); grid on;
subplot(2,2,3); step(sys1, 'r', sys1_d, 'g', sys1_d2, 'b');    title('RC step');    grid on;
subplot(2,2,4); step(sys2, 'r', sys2_d, 'g', sys2_d2, 'b');    title('RLC step');   grid on;
sgtitle(sprintf('2h) lecture vs. c2d, T_s = %g s', T_s));

%% 2i) Oscillating RLC circuit: need tau < 2/wr  <=>  R < 2*sqrt(L/C) = 6.32 Ohm
R   = 1;  C = 10e-3;  L = 100e-3;     % zeta = tau*wr/2 = 0.16 -> oscillates
tau = R*C;  wr = 1/sqrt(L*C);
fprintf('2i) zeta = %.3f  (oscillation if < 1), R_crit = %.2f Ohm\n', tau*wr/2, 2*sqrt(L/C));

A2 = [0, -wr^2; 1, -tau*wr^2];  b2 = [1; 0];  c2 = [0, wr^2];  d2 = 0;
sys2 = ss(A2, b2, c2, d2);

T_s = 0.01;
den = 1 + tau*T_s*wr^2 + (T_s*wr)^2;
a1  = -(2 + tau*T_s*wr^2)/den;  a2 = 1/den;  b0 = (T_s*wr)^2/den;  b1 = 0;
sys2_d  = ss([0, -a2; 1, -a1], [-a2*b0; b1 - a1*b0], [0, 1], b0, T_s);
sys2_d2 = c2d(sys2, T_s);

figure('Name','2i');
subplot(2,1,1); impulse(sys2, 'r', sys2_d, 'g', sys2_d2, 'b'); grid on;
title(sprintf('2i) RLC impulse, R = %g \\Omega, T_s = %g s', R, T_s));
legend('continuous', 'lecture', 'c2d (zoh)');
subplot(2,1,2); step(sys2, 'r', sys2_d, 'g', sys2_d2, 'b'); grid on;
title('2i) RLC step');
% Observe: lecture method (backward Euler) damps the oscillation too much and
% gets worse for larger Ts; c2d (zoh) hits the continuous step response exactly
% at the sampling instants.
