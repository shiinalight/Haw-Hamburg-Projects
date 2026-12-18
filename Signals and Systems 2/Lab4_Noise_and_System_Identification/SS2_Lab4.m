%% SS2 Lab 4 - Solution script (same code as the solved Live Script)
% Signals and Systems 2, Prof. Lange - Lab exercises 4 (stochastic signals, power density spectrum, LTI systems)
% Nooshin Pourkamali, HAW Hamburg, Information Engineering, winter semester 2026/27
% Needs: Signal Processing Toolbox (pwelch, cpsd, xcorr) and Control System Toolbox (ss, c2d, lsim, step, bode)
% Run section by section (Ctrl+Enter) from top to bottom.

clear all;
% general plot settings
set(groot,'defaultLineLineWidth',2.0);         % make lines thicker 
set(groot,'defaulttextinterpreter','latex');   % allow LaTeX syntax for labels, title, ...

%% Stochastic input signal
% band-limited white noise
N = 2^10;                % number of samples 
T_s = 0.01;              % sampling period in s
f_s = 1/T_s;             % sampling frequency in Hz
t = 0*T_s:T_s:(N-1)*T_s; % time axis for plotting
sigma = 10;              % standard deviation of sample values in V
mu = 0;                  % constant offset in V
rng('shuffle');          % start MATLAB random number generator
gwn = sigma*randn(1,N);  % Gaussian white noise sequence in V
x = mu + gwn;            % input signal: deterministic offset plus stochastic white noise in V

%% Time domain sequence
% figure(1); clf; % open / clear plot window
plot(t,x,'b');  % plot input signal (time domain)
xlabel('time $t=n\cdot T_s$ in s'); ylabel('input samples $x[n]$ in V');
title(strcat('Input signal: offset $\mu=\,$', num2str(mu), ...
    '\,V plus Gaussian white noise with $\sigma=\,$', num2str(sigma),'\,V'));
subtitle(strcat('sampling period $T_s=\,$', num2str(T_s),'\,s, $N=\,$', num2str(N),' samples'));
grid on;

%% Value distribution
figure(2); clf;     % open / clear plot window
histogram(x,20,'Normalization','probability','FaceColor','b'); 
xlabel('sample value $x$ in V'); ylabel('probability');
mean_x = mean(x);   % average value (offset)
sigma_x = std(x,1); % standard deviation
title('Distribution of input values:')
subtitle(strcat('$E(x)=\,$', num2str(mean_x,3),'\,V, $\sigma(x)=\,$', num2str(sigma_x,5),'\,V'));

%% Autocorrelation
figure(3); clf;           % open / clear plot window
[r_xx,lags] = xcorr(x,x); % autocorrelation estimate
r_xx = r_xx/N;            % 'biased' normalization by length of signal
r_xx_t = 0*lags;
plot(lags*T_s,r_xx,'b');
xlabel('lag time $n\cdot T_s$ in s'); ylabel('$r_{xx}[n]$ in W');
title('Input signal autocorrelation')
grid on; % xlim([-50,50]);

%% Power spectrum
%% a) Power spectrum from DFT of autocorrelation
figure(4); clf; % open / clear plot window

r_xx = circshift([r_xx 0],N+1); % zero-pad for even length and shift for first element to represent zero lag
Nr = length(r_xx);              % length is now Nr=2*N
S_xx_a = fft(r_xx)/(Nr);        % DFT to yield two-sided power spectrum, should be real and non-negative
I = max(imag(S_xx_a));          % for check that imaginary part is very small (caused by numerical noise)
S_xx_a = real(S_xx_a);          % remove nuisance imaginary part                                  
S_xx_a_one_sided = S_xx_a(1:Nr/2+1); % elements corresponding to non-negative frequencies 0...f_s/2
S_xx_a_one_sided(2:Nr/2) = 2*S_xx_a_one_sided(2:Nr/2); % double to account for negative frequency phasors
f_a = (0:Nr/2)*f_s/Nr;          % one-sided frequency axis corresponding to the one-sided spectrum

subplot(3,1,1)
plot(f_a,S_xx_a_one_sided,'b');
ylabel('PS[n] in W');
title('\textbf{Input signal power spectrum}','fontsize',12)
subtitle('a) from DFT of autocorrelation')
grid on;

%% b) Power spectrum from DFT of signal
% S_xx_b_one_sided should hold the one-sided power spectrum of x and
% f_b the corresponding one-sided frequency axis
% your code goes here ...
X = fft(x);                                          % DFT of the signal
S_xx_b_one_sided = abs(X(1:N/2+1)).^2/N^2;           % |X[n]|^2/N^2 for 0 ... f_s/2
S_xx_b_one_sided(2:N/2) = 2*S_xx_b_one_sided(2:N/2); % one-sided power spectrum: x2 except f=0 and f=f_s/2
f_b = (0:N/2)*f_s/N;                                 % one-sided frequency axis corresponding to the one-sided spectrum


subplot(3,1,2)
plot(f_b,S_xx_b_one_sided,'b');
ylabel('PS[n] in W');
title('b) from DFT of signal')
grid on;

%% c) Power spectrum using MATLAB's pwelch() function
% option 'power' in pwelch() yields the power spectrum 
[S_xx_c,f] = pwelch(x,rectwin(N),0,N,f_s,'power');
subplot(3,1,3)
plot(f,S_xx_c,'b-')
xlabel('frequency $f=n\cdot \frac{f_s}{N}$ in Hz'); ylabel('PS[n] in W');
title("c) from MATLAB's pwelch")
grid on;
e_bc = max(abs(S_xx_b_one_sided(:) - S_xx_c));   % b) and c) should be equal (difference ~1e-15)
fprintf('max |S_xx_b - S_xx_c| = %g W\n', e_bc);

% Calculate the mean power in W of the signal x in the following ways:
% your code goes here ...
P1 = mean(x.^2);           % from time domain samples
P2 = r_xx(1);              % from autocorrelation function: r_xx[0] (after the circshift in a), element 1 is lag 0)
P3 = sum(S_xx_a);          % from two-sided power spectrum a)
P4 = sum(S_xx_a_one_sided);% from one-sided power spectrum a)
P5 = sum(S_xx_b_one_sided);% from one-sided power spectrum b)
P6 = sum(S_xx_c);          % from one-sided power spectrum c)
P_theo = mu^2 + sigma^2;   % theoretical value
fprintf('P1...P6 = %.4f  %.4f  %.4f  %.4f  %.4f  %.4f W   (theory mu^2+sigma^2 = %.1f W)\n', ...
        P1, P2, P3, P4, P5, P6, P_theo);


%% Power spectrum vs. power density spectrum
[psd_x_sr,f_sr] = pwelch(x,rectwin(N),0,N,f_s,'psd'); % sr: single rectangular window
% compare with power spectrum from c) divided by spectral resolution:
psd_x_c = S_xx_c/(f_s/N);
e_psd = max(abs(psd_x_sr-psd_x_c)); % the difference is on the order of 1e-15 (numerical noise)

%% Averaged power density spectrum estimate
% averaged psd with reduced spectral resolution using default pwelch call
N_win = 2^8; % reduced DFT length
[psd_x,f] = pwelch(x,[],[],N_win,f_s,'psd'); % length of one-sided power density spectrum is N_win/2+1

% Calculate mean power estimate by integrating over the psd estimate (Riemann sum). It should
% be very close to  P1...P6. The difference comes from the statistics being applied to a limited 
% number of samples N and should decrease for growing N.
% your code goes here ...
P7 = sum(psd_x)*(f(2)-f(1)); % Riemann sum: densities (W/Hz) times bin width (Hz)
fprintf('P7 = %.4f W\n', P7);            

% compare raw and averaged power density spectrum
figure(5); clf; % open / clear plot window
plot(f_sr,psd_x_sr,'c',f,psd_x,'b-')
xlabel('frequency $f=n\cdot \frac{f_s}{N}$ in Hz'); ylabel('power density in W/Hz');
title("Input signal power density spectrum from MATLAB's \tt{pwelch()}")
legend('one rectangular window','default: Hamming window + averaging')
grid on;

figure(6); clf; % open / clear plot window
semilogx(f,10*log10(psd_x),'b'); 
xlabel('frequency $f=n\cdot \frac{f_s}{N}$ in Hz'); 
ylabel('power density $10\cdot \log_{10}\big(S_{yy}[n]\big)$ in dBW/Hz');
title('Input signal power density spectrum')
grid on;

%% Discrete LTI system
% definition of the system parameters
R  = 1;           % resistance in Ohms
C  = 0.01;        % capacitance in F
L  = 0.100;       % inductance in H
tau = R*C;        % constant 1 in s
wr = 1/sqrt(L*C); % constant 2 in Hz

% declaration of the continuous-time system
A2 = [0 -wr^2; 1 -tau*wr^2];
b2 = [1; 0];
c2 = [0 wr^2];
d2 = 0;
sys = ss(A2,b2,c2,d2);

figure(7);clf; % open / clear plot window

% frequency response of RLC resonant circuit as known 
% from Signals and Systems 1 lecture
s = j*2*pi*f; H = 1./(1+s*tau+s.^2/wr^2);
subplot(2,1,1);
semilogx(f,20*log10(abs(H)), 'm-')
ylabel({'amplitude response';'$|H(f)|$ in dB'});
title('\textbf{Theoretical frequency response of $RLC$ resonant filter}','fontsize',12);
subtitle(strcat('$R=\,$', num2str(R), '\,$\Omega$, $L=\,$', num2str(L), '\,H, $C=\,$', num2str(C),'\,F'));
grid on;
subplot(2,1,2)
semilogx(f,rad2deg(angle(H)), 'm-')
xlabel('frequency $f$ in Hz'); ylabel({'phase response';['$\varphi\big(H(f)\big)$ in $^\circ$']})
grid on;
% alternatively: use MATLAB bode command
figure(8); clf;
bode(sys);

figure(9); clf; % open / clear plot window
sys_d = c2d(sys,T_s);
%impulse(sys, sys_d);
step(sys,sys_d);
legend('continuous','discrete')

%% Response of LTI system to the stochastic input signal
%% Time domain sequence
y = lsim(sys_d,x,t); % calculate output of sys_d for given input
figure(10); clf;      % open / clear plot window
plot(t,y,'r');
xlabel('time $t=n\cdot T_s$ in s'); ylabel('output samples $y[n]$ in V');
title({strcat('Output signal: $RLC$ filtered with $R=\,$', num2str(R), '\,$\Omega$, $L=\,$', num2str(L), ...
    '\,H, $C=\,$', num2str(C),'\,F'),''});
subtitle(strcat('constants $\tau=RC=\,$', num2str(tau,3), '\,s, $\omega_r=\frac{1}{\sqrt{LC}}=\,$', ...
    num2str(wr,3),'\,Hz'));

%% Value distribution
figure(11); clf; % open / clear plot window
histogram(y,'Normalization','probability','FaceColor','r'); 
xlabel('sample value $y$ in V'); ylabel('probability');
mean_y = mean(y);   % average value (offset)
sigma_y = std(y,1); % standard deviation
sigma_y_theo=sigma_x*sqrt(T_s/(2*tau)); % theoretical standard deviation
title('Distribution of output values')
subtitle(strcat('$E(y)=\,$', num2str(mean_y,3), ...
    '\,V (theory:\,',num2str(mean_x,3),'\,V), $\sigma(y)=\,$', num2str(sigma_y,3), ...
    '\,V (theory:\,',num2str(sigma_y_theo,3), '\,V)'));
grid on;

%% Autocorrelation
figure(12); clf;        % open / clear plot window
[r_yy,lags] = xcorr(y); % autocorrelation estimate
r_yy = r_yy/N;          % 'biased' normalization by length of signal
plot(lags*T_s,r_yy,'r');
xlabel('lag time $n\cdot T_s$ in s'); ylabel('$r_{yy}[n]$ in W');
title('Output signal autocorrelation')
grid on; % xlim([-50,50]);

%% Power density spectrum
figure(13); clf; % open / clear plot window
[psd_y,f] = pwelch(y,[],[],N_win,f_s,'psd');
semilogx(f,10*log10(psd_y),'r'); 
xlabel('frequency $f=n\cdot \frac{f_s}{N}$ in Hz'); 
ylabel('power density $10\cdot \log_{10}\big(S_{yy}(f)\big)$ in dBW/Hz');
title('Output signal power density spectrum')
grid on;

%% Reconstruction of system amplitude response
figure(14); clf; % open / clear plot window
% your code goes here ...
% Wiener-Lee: S_yy = |H|^2 * S_xx  ->  |H| = sqrt(S_yy / S_xx)
H_amp_est = sqrt(psd_y./psd_x);              % estimated amplitude response
Hd = squeeze(freqresp(sys_d, 2*pi*f));       % response of the discretized system (for comparison)
semilogx(f, 20*log10(H_amp_est), 'b', f, 20*log10(abs(H)), 'm--', f, 20*log10(abs(Hd)), 'k:');
xlabel('frequency $f$ in Hz'); ylabel('$|H(f)|$ in dB');
title('Amplitude response estimated from $\sqrt{S_{yy}/S_{xx}}$');
legend('estimate from noise', 'theory (continuous RLC)', 'discretized system sys\_d', 'Location', 'southwest');
grid on;



%% Reconstruction of system amplitude and phase response
figure(15); clf; % open / clear plot window
% your code goes here ...
% Wiener-Lee: S_xy = H * S_xx  ->  H = S_xy / S_xx
% Note: MATLAB's cpsd(x,y) puts the conjugate on y (X.*conj(Y)); the lecture defines
% S_xy = X^* . Y. So the lecture's S_xy is conj(cpsd(x,y)) (= cpsd(y,x)).
[S_xy_m, f] = cpsd(x(:), y(:), [], [], N_win, f_s);  % same windows / sections as pwelch
H_est = conj(S_xy_m)./psd_x;                         % complex frequency response estimate
subplot(2,1,1);
semilogx(f, 20*log10(abs(H_est)), 'b', f, 20*log10(abs(H)), 'm--', f, 20*log10(abs(Hd)), 'k:');
ylabel('$|H(f)|$ in dB'); grid on;
title('Frequency response estimated from $S_{xy}/S_{xx}$');
legend('estimate from noise', 'theory (continuous RLC)', 'discretized system sys\_d', 'Location', 'southwest');
subplot(2,1,2);
semilogx(f, rad2deg(angle(H_est)), 'b', f, rad2deg(angle(H)), 'm--', f, rad2deg(angle(Hd)), 'k:');
xlabel('frequency $f$ in Hz'); ylabel('$\varphi\big(H(f)\big)$ in $^\circ$'); grid on;


