%% SS2 Lab 3 - Solution script
% Signals and Systems 2, Prof. Lange - Lab exercises 3 (Fourier transform, frequency domain)
% Nooshin Pourkamali, HAW Hamburg, Information Engineering, winter semester 2026/27
% Needs: Signal Processing Toolbox (pwelch, hann, hamming, blackman)
% Run section by section: click into a section and press Ctrl+Enter ("Run Section").
% Put touchtone.wav in the same folder as this script before running part 2.

clear; close all; clc;

%% ===================== PART 1: FFT amplitude and phase spectrum =====================

%% 1) Constants
f_s   = 1000;            % sampling rate in Hz
T_s   = 1/f_s;           % sampling period in s
t_max = 50*T_s;          % signal time interval [0, t_max]
t     = 0:T_s:t_max-T_s; % vector of sampling times
N     = length(t);       % number of samples (N = 50)
df    = f_s/N;           % frequency resolution: 20 Hz

%% 1a) Two-sided amplitude and phase spectrum of all five test signals
signals = { sin(2*pi*40*t), ...                                          % (1) sine, 40 Hz
            3 + 2*cos(2*pi*100*t), ...                                   % (2) offset 3 + cosine 100 Hz
            2*sin(2*pi*100*t + deg2rad(45)), ...                         % (3) sine with phase shift
            1*cos(2*pi*100*t + deg2rad(45)) + 2*sin(2*pi*40*t), ...      % (4) two components
            2*exp(1j*(2*pi*100*t + deg2rad(70))) };                      % (5) complex exponential
names   = {'sin(2\pi 40 t)', '3 + 2cos(2\pi 100 t)', '2sin(2\pi 100 t + 45°)', ...
           'cos(2\pi 100 t + 45°) + 2sin(2\pi 40 t)', '2e^{j(2\pi 100 t + 70°)}'};

for s = 1:numel(signals)
    x = signals{s};

    % ---- the solution of 1a ----
    X    = fftshift(fft(x))/N;          % two-sided spectrum, scaled by 1/N -> phasor amplitudes
    f    = (-N/2:N/2-1)*f_s/N;          % two-sided frequency axis: -500 ... 480 Hz in 20 Hz steps
    ampl = abs(X);                      % amplitude spectrum
    phi  = rad2deg(angle(X));           % phase spectrum in degrees
    tol  = 1e-6;
    phi(ampl < tol) = 0;                % remove random phases of numerical noise

    % ---- plotting (provided code) ----
    figure(s); clf;
    set(gcf, 'defaultlinelinewidth', 2);
    subplot(311); stem(t, real(x), 'filled'); grid on;
    xlabel('time t in s'); ylabel('x'); title(['time-domain signal: ', names{s}]);
    subplot(312); stem(f, ampl, 'filled'); grid on;
    xlabel('frequency in Hz'); ylabel('|X|'); title('two-sided amplitude spectrum');
    subplot(313); stem(f, phi, 'filled'); grid on;
    xlabel('frequency in Hz'); ylabel('\phi(X) in degrees'); title('phase spectrum');

    % print the non-zero spectral lines
    k = find(ampl > tol);
    fprintf('Signal %d: %s\n', s, names{s});
    fprintf('   f = %6.1f Hz   |X| = %5.3f   phase = %7.2f deg\n', [f(k); ampl(k); phi(k)]);
end

%% 1c) (optional) Spectral leakage at f0 = 50 Hz and window functions
x  = sin(2*pi*50*t);                       % 2.5 periods in the window -> not periodic in N
wins  = {ones(1,N), hann(N).', hamming(N).', blackman(N).'};
wname = {'rectangular (none)', 'hann', 'hamming', 'blackman'};
f  = (-N/2:N/2-1)*f_s/N;
figure(6); clf;
for w = 1:4
    X = fftshift(fft(x .* wins{w}))/N;
    subplot(2,2,w); stem(f, abs(X), 'filled'); grid on; xlim([-200 200]);
    title(['f_0 = 50 Hz, window: ', wname{w}]); xlabel('frequency in Hz'); ylabel('|X|');
end
% 50 Hz lies between the 40 Hz and 60 Hz bins -> the peak spreads (leakage).
% Windows taper the edges: the far-away leakage drops, the main peak gets wider and lower.

%% ===================== PART 2: Touch-Tone =====================

%% 2a) Time-domain signal
clear;
[x, f_s] = audioread('touchtone.wav');   % 8192 Hz
N   = length(x);                          % 74800 samples
T_s = 1/f_s;
t   = (0:N-1)*T_s;                        % 0 ... 9.13 s
% soundsc(x, f_s);                        % play it (uncomment)
figure(7); clf;
plot(t, x); grid on;
title('Touch-Tone signal in the time domain'); xlabel('time t in s'); ylabel('sample value');
% -> 11 bursts = 11 button presses

%% 2b) One-sided power spectrum of the whole signal
X  = fft(x)/N;                            % phasors
ps = abs(X(1:N/2+1)).^2;                  % one-sided part (N is even), |X|^2
ps(2:end-1) = 2*ps(2:end-1);              % (2|X|/sqrt(2))^2 = 2|X|^2 for 0 < f < fs/2
f  = (0:N/2)*f_s/N;                       % one-sided frequency axis, resolution fs/N = 0.11 Hz

figure(8); clf;
plot(f/1000, ps); grid on;
title('power spectrum of Touch-Tone signal');
xlabel('frequency f in kHz'); ylabel('power spectrum ~|X|^2');
xlim([0.6 1.7]);

% check against pwelch()
[P1, f1] = pwelch(x, rectwin(N), 0, N, f_s, 'one-sided', 'power');
figure(9); clf;
plot(f1/1000, P1); grid on; xlim([0.6 1.7]);
title('power spectrum of Touch-Tone signal using pwelch()');
xlabel('frequency f in kHz'); ylabel('power spectrum ~|X|^2');
e = max(abs(ps - P1));
fprintf('max |ps - pwelch| = %g\n', e);
fprintf('Parseval check: sum(ps) = %.5f, mean(x.^2) = %.5f\n', sum(ps), mean(x.^2));

%% 2c) Short-time spectra (spectrogram)
logFlag = true;           % true = log scale, false = linear
useHann = false;          % optional: true -> Hann window instead of rectangular
N_win   = 2^10;           % section length (try 2^8, 2^10, 2^12)
df      = f_s/N_win;      % frequency resolution: 8 Hz for N_win = 1024
WinStep = floor(N_win/2); % 50 % overlap

if useHann, win = hann(N_win); else, win = rectwin(N_win); end
M = zeros(N_win/2+1, floor(N/WinStep));
start = 1; column = 1;
while start + N_win <= N
    M(:, column) = pwelch(x(start:start+N_win-1), win, 0, N_win, f_s, 'one-sided', 'power');
    start  = start + WinStep;
    column = column + 1;
end

f_range = [600, 1700];
lower = max(round(f_range(1)/df), 1);
upper = min(round(f_range(2)/df), N_win);

figure(10); clf;
if logFlag
    imagesc(log10(M(lower:upper, 1:column-1)));
    title(['spectrogram (log scale): N_{win} = ', int2str(N_win)]);
else
    imagesc(M(lower:upper, 1:column-1));
    title(['spectrogram (lin scale): N_{win} = ', int2str(N_win)]);
end
set(gca, 'XTickLabel', 0:1.5:N*T_s)
set(gca, 'XTick', 1:round(1.5/(T_s*WinStep)):size(M,2))
set(gca, 'YTickLabel', 600:100:1700)
set(gca, 'YTick', 1:round(100/df):size(M,1))
set(gca, 'YDir', 'normal')        % low frequencies at the bottom
xlabel('time in s'); ylabel('frequency in Hz'); colorbar;

%% 2c) extra: decode the number automatically (not required, checks the by-eye result)
low  = [697 770 852 941];  high = [1209 1336 1477];
keys = ['1','2','3'; '4','5','6'; '7','8','9'; '*','0','#'];
env  = movmean(x.^2, 256);  on = env > 0.05*max(env);       % where a tone is playing
edges = diff([0; on; 0]);  starts = find(edges == 1);  stops = find(edges == -1) - 1;
number = '';
for k = 1:numel(starts)
    seg = x(starts(k):stops(k)) .* hann(stops(k)-starts(k)+1);
    S = abs(fft(seg, 8192));  fk = (0:8191)*f_s/8192;
    lb = fk > 600 & fk < 1050;  hb = fk > 1100 & fk < 1700;
    [~, il] = max(S .* lb(:));  [~, ih] = max(S .* hb(:));
    [~, r] = min(abs(low  - fk(il)));  [~, c] = min(abs(high - fk(ih)));
    number(end+1) = keys(r, c); %#ok<SAGROW>
end
fprintf('Dialed number: %s\n', number);   % -> 15086477001
