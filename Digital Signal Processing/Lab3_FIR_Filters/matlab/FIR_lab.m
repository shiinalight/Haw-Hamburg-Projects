% FIR_lab.m  -  DP Lab, chapter 3: FIR filter design (prep tasks 2 and 3)
% Needs write_coeff.m (from Moodle / Lab support zip) in the same folder.
clear all; close all; clc;

%% Specification
fs  = 25000;            % sampling frequency [Hz]
fp  = 4500;             % passband edge [Hz]
fst = 5000;             % stopband edge [Hz]
dp  = 0.1;              % max. passband ripple (linear, NOT dB)
ds1 = 10^(-40/20);      % LP1: 40 dB -> 0.01
ds2 = 10^(-80/20);      % LP2: 80 dB -> 0.0001

%% Prep task 2.1/2.2/2.5: design LP1 and LP2 (order even -> odd number of coefficients)
b_fir_coe_LP1 = designLP(fp, fst, dp, ds1, fs, 'LP1');
b_fir_coe_LP2 = designLP(fp, fst, dp, ds2, fs, 'LP2');

%% Prep task 2.3: impulse responses
figure('Name','Impulse responses');
subplot(2,1,1); stem(0:length(b_fir_coe_LP1)-1, b_fir_coe_LP1, '.'); grid on;
title(sprintf('LP1: %d coefficients', length(b_fir_coe_LP1))); xlabel('n'); ylabel('h[n]');
subplot(2,1,2); stem(0:length(b_fir_coe_LP2)-1, b_fir_coe_LP2, '.'); grid on;
title(sprintf('LP2: %d coefficients', length(b_fir_coe_LP2))); xlabel('n'); ylabel('h[n]');

%% Prep task 2.4/2.5: amplitude responses with int16 precision
b16_LP1 = round(b_fir_coe_LP1*32768)/32768;
b16_LP2 = round(b_fir_coe_LP2*32768)/32768;
[H1,f] = freqz(b16_LP1, 1, 8192, fs);
[H2,~] = freqz(b16_LP2, 1, 8192, fs);
[H2d,~] = freqz(b_fir_coe_LP2, 1, 8192, fs);
figure('Name','Amplitude responses (int16)');
plot(f/1000, 20*log10(abs(H1)), f/1000, 20*log10(abs(H2)), f/1000, 20*log10(abs(H2d)), ':'); grid on; hold on;
plot([0 fp]/1000, 20*log10([1.1 1.1]), 'k', [0 fp]/1000, 20*log10([0.9 0.9]), 'k');
plot([fst fs/2]/1000, [-40 -40], 'r--', [fst fs/2]/1000, [-80 -80], 'm--');
legend('LP1 int16','LP2 int16','LP2 double','Location','southwest');
xlabel('f [kHz]'); ylabel('|H| [dB]'); ylim([-110 5]);
fprintf('\nWith int16 coefficients:\n');
reportSpec(b16_LP1, fs, fp, fst, dp, ds1, 'LP1 int16');
reportSpec(b16_LP2, fs, fp, fst, dp, ds2, 'LP2 int16');   % about 69 dB: coefficient quantization limit

%% Prep task 2.6: header files
writeHeader('FIR_LP1.h', 'N_FIR_LP1_COE', 'asFirCoeLP1', b_fir_coe_LP1);
writeHeader('FIR_LP2.h', 'N_FIR_LP2_COE', 'asFirCoeLP2', b_fir_coe_LP2);

%% Prep task 2.7: LP1 with 8-bit coefficients
b8_LP1 = round(b_fir_coe_LP1*128)/128;
[H8,~] = freqz(b8_LP1, 1, 8192, fs);
figure('Name','LP1 8 bit');
plot(f/1000, 20*log10(abs(H1)), f/1000, 20*log10(abs(H8))); grid on; hold on;
plot([fst fs/2]/1000, [-40 -40], 'k--');
legend('16 bit','8 bit'); xlabel('f [kHz]'); ylabel('|H| [dB]'); ylim([-80 5]);
reportSpec(b8_LP1, fs, fp, fst, dp, ds1, 'LP1 8 bit');   % about 27 dB

%% Prep task 3: high-pass = all-pass - LP1
m = length(b_fir_coe_LP1) - 1;            % order (even)
b_AP = zeros(1, m+1);
b_AP(m/2 + 1) = 1;                         % single 1 in the middle = delay of m/2 samples
b_fir_coe_HP = b_AP - b_fir_coe_LP1;
[HH,~] = freqz(round(b_fir_coe_HP*32768)/32768, 1, 8192, fs);
figure('Name','High-pass');
plot(f/1000, 20*log10(abs(H1)), f/1000, 20*log10(abs(HH)), 'LineWidth', 1.5); grid on; hold on;
plot([0 fp]/1000, [-20 -20], 'k--');
legend('LP1','HP = AP - LP1'); xlabel('f [kHz]'); ylabel('|H| [dB]'); ylim([-60 5]);
A = abs(HH);
fprintf('HP: stopband (0..%d Hz) attenuation %.2f dB, passband (>= %d Hz) ripple %.4f\n', ...
        fp, -20*log10(max(A(f<=fp))), fst, max(abs(A(f>=fst)-1)));
writeHeader('FIR_HP.h', 'N_FIR_HP_COE', 'asFirCoeHP', b_fir_coe_HP);

%% ---------------- local functions ----------------
function b = designLP(fp, fst, dp, ds, fs, name)
    [n, fo, ao, w] = firpmord([fp fst], [1 0], [dp ds], fs);
    fprintf('%s: firpmord order %d, weights [%g %g]\n', name, n, w(1), w(2));
    if mod(n, 2) == 1, n = n + 1; end      % even order -> odd number of coefficients
    while true
        b = firpm(n, fo, ao, w);
        ok = reportSpec(b, fs, fp, fst, dp, ds, sprintf('%s order %d', name, n));
        if ok, break; end
        n = n + 2;                         % keep the order even
    end
end

function ok = reportSpec(b, fs, fp, fst, dp, ds, name)
    [H, f] = freqz(b, 1, 8192, fs);
    A = abs(H);
    rip = max(abs(A(f <= fp) - 1));
    att = -20*log10(max(A(f >= fst)));
    ok  = (rip <= dp) && (att >= -20*log10(ds));
    fprintf('  %-16s ripple %.4f (max %.2f), stopband %.2f dB (min %.0f dB) -> %s\n', ...
            name, rip, dp, att, -20*log10(ds), string(ok));
end

function writeHeader(fileName, defName, arrName, b)
    if max(abs(round(b*32768))) > 32767
        error('%s: coefficient too large for int16', arrName);
    end
    fid = fopen(fileName, 'w');
    fprintf(fid, '#define %s %d\n', defName, length(b));
    write_coeff(fid, arrName, b, length(b));
    fclose(fid);
    fprintf('written %s (%d coefficients)\n', fileName, length(b));
end
