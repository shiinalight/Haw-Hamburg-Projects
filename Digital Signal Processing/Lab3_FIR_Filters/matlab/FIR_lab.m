%% FIR_lab.m - Prep task 2: FIR lowpass filter design
% Needs write_coeff.m in the same folder.

clc;
clear;
close all;

%% 1. SPECIFICATIONS

Fs = 25000;                % Sampling frequency (Hz)
fp = 4500;                 % Passband edge (Hz)
fst = 5000;                % Stopband edge (Hz)

f = [fp fst];              % Band edges
a = [1 0];                 % Desired gain: passband 1, stopband 0

dp = 0.1;                  % Passband deviation (linear, not dB)
ds1 = 10^(-40/20);         % LP1: 40 dB -> 0.01
ds2 = 10^(-80/20);         % LP2: 80 dB -> 0.0001

%% 2. DESIGN LP1 (40 dB)

[n1,fo1,ao1,w1] = firpmord(f,a,[dp ds1],Fs);

% Even order -> odd number of coefficients
if mod(n1,2) ~= 0
    n1 = n1 + 1;
end

% Increase order until the (unrounded) filter meets the spec
while true
    b1 = firpm(n1,fo1,ao1,w1);

    [H,F] = freqz(b1,1,8192,Fs);
    ripple = max(abs(abs(H(F <= fp)) - 1));
    Att    = -20*log10(max(abs(H(F >= fst))));

    if ripple <= dp && Att >= 40
        break;
    end
    n1 = n1 + 2;
end

%% 3. DESIGN LP2 (80 dB)

[n2,fo2,ao2,w2] = firpmord(f,a,[dp ds2],Fs);

if mod(n2,2) ~= 0
    n2 = n2 + 1;
end

while true
    b2 = firpm(n2,fo2,ao2,w2);

    [H,F] = freqz(b2,1,8192,Fs);
    ripple = max(abs(abs(H(F <= fp)) - 1));
    Att    = -20*log10(max(abs(H(F >= fst))));

    if ripple <= dp && Att >= 80
        break;
    end
    n2 = n2 + 2;
end

% Names as used in the task text
b_fir_coe_LP1 = b1;
b_fir_coe_LP2 = b2;

%% 4. 16-BIT QUANTIZATION (int16)

b1q = round(b1*32768)/32768;
b2q = round(b2*32768)/32768;

[H1,F] = freqz(b1q,1,8192,Fs);
[H2,~] = freqz(b2q,1,8192,Fs);

ripple1 = max(abs(abs(H1(F <= fp)) - 1));
Att1    = -20*log10(max(abs(H1(F >= fst))));

ripple2 = max(abs(abs(H2(F <= fp)) - 1));
Att2    = -20*log10(max(abs(H2(F >= fst))));

%% 5. DISPLAY RESULTS (spec check)

fprintf('========== LP1 (16 bit) ==========\n');
fprintf('Filter order:           %d\n',n1);
fprintf('Number of coefficients: %d\n',length(b1));
fprintf('Passband deviation:     %.4f (max 0.1)\n',ripple1);
fprintf('Stopband attenuation:   %.2f dB (min 40 dB)\n',Att1);

fprintf('\n========== LP2 (16 bit) ==========\n');
fprintf('Filter order:           %d\n',n2);
fprintf('Number of coefficients: %d\n',length(b2));
fprintf('Passband deviation:     %.4f (max 0.1)\n',ripple2);
fprintf('Stopband attenuation:   %.2f dB (min 80 dB)\n',Att2);

%% 6. COEFFICIENTS

fprintf('\n========== LP1 COEFFICIENTS (double) ==========\n');
disp(b_fir_coe_LP1);

fprintf('\n========== LP2 COEFFICIENTS (double) ==========\n');
disp(b_fir_coe_LP2);

fprintf('\n========== LP1 INTEGER COEFFICIENTS ==========\n');
disp(round(b1*32768));

fprintf('\n========== LP2 INTEGER COEFFICIENTS ==========\n');
disp(round(b2*32768));

%% 7. FIGURE 1 - IMPULSE RESPONSES

figure;

subplot(2,1,1);
stem(0:n1,b_fir_coe_LP1,'b','filled');
grid on;
title('Impulse Response - LP1 (b\_fir\_coe\_LP1)');
xlabel('n');
ylabel('h[n]');

subplot(2,1,2);
stem(0:n2,b_fir_coe_LP2,'r','filled');
grid on;
title('Impulse Response - LP2 (b\_fir\_coe\_LP2)');
xlabel('n');
ylabel('h[n]');

%% 8. FIGURE 2 - AMPLITUDE RESPONSES IN dB (16 bit)

figure;

plot(F,20*log10(abs(H1)),'b','LineWidth',1.5);
hold on;
plot(F,20*log10(abs(H2)),'r','LineWidth',1.5);

yline(-40,'--b','40 dB');
yline(-80,'--r','80 dB');
xline(fp,'--k','f_p');
xline(fst,'--k','f_{st}');

grid on;
title('Amplitude Responses (16-bit coefficients)');
xlabel('Frequency (Hz)');
ylabel('Magnitude (dB)');
legend('LP1','LP2');
xlim([0 Fs/2]);
ylim([-120 5]);
hold off;

%% 9. FIGURE 3 - PASSBAND DETAIL

figure;

plot(F,abs(H1),'b','LineWidth',1.5);
hold on;
plot(F,abs(H2),'r','LineWidth',1.5);

yline(1+dp,'--k','1 + dp');
yline(1-dp,'--k','1 - dp');

grid on;
title('Passband Magnitude Response');
xlabel('Frequency (Hz)');
ylabel('Magnitude');
legend('LP1','LP2');
xlim([0 fp]);
ylim([0.85 1.15]);
hold off;

%% 10. HEADER FILES

fid = fopen('FIR_LP1.h','w');
fprintf(fid,'#define N_FIR_LP1_COE %d\n',length(b1));
write_coeff(fid,'asFirCoeLP1',b1,length(b1));
fclose(fid);

fid = fopen('FIR_LP2.h','w');
fprintf(fid,'#define N_FIR_LP2_COE %d\n',length(b2));
write_coeff(fid,'asFirCoeLP2',b2,length(b2));
fclose(fid);

fprintf('\nHeader files FIR_LP1.h and FIR_LP2.h written.\n');

%% 11. LP1 WITH 8-BIT COEFFICIENTS

b1q8 = round(b1*128)/128;            % 8 bit: scale 2^7 = 128

[H1_8,~] = freqz(b1q8,1,8192,Fs);
Att1_8    = -20*log10(max(abs(H1_8(F >= fst))));
ripple1_8 = max(abs(abs(H1_8(F <= fp)) - 1));

fprintf('\n========== LP1 (8 bit) ==========\n');
fprintf('Passband deviation:     %.4f (max 0.1)\n',ripple1_8);
fprintf('Stopband attenuation:   %.2f dB (min 40 dB)\n',Att1_8);
fprintf('Coefficients rounded to 0: %d of %d\n',sum(b1q8 == 0),length(b1q8));

figure;

plot(F,20*log10(abs(H1)),'b','LineWidth',1.5);
hold on;
plot(F,20*log10(abs(H1_8)),'m','LineWidth',1.5);

yline(-40,'--k','40 dB');
xline(fst,'--k','f_{st}');

grid on;
title('LP1: 16-bit vs 8-bit coefficients');
xlabel('Frequency (Hz)');
ylabel('Magnitude (dB)');
legend('16 bit','8 bit');
xlim([0 Fs/2]);
ylim([-100 5]);
hold off;

%% =====================================================================
%% PREP TASK 3: HIGHPASS FROM LOWPASS 1 (HP = Allpass - LP1)
%% =====================================================================

%% 12. ALLPASS WITH THE SAME ORDER AS LP1
% Allpass = pure delay of n1/2 samples:
% all coefficients 0, only the middle one is 1    ->   H_AP = z^(-n1/2)

b_AP = zeros(1,n1+1);
b_AP(n1/2+1) = 1;            % middle coefficient (MATLAB index starts at 1)

%% 13. HIGHPASS = ALLPASS - LOWPASS

b_fir_coe_HP = b_AP - b_fir_coe_LP1;

fprintf('\n========== HP COEFFICIENTS (double) ==========\n');
disp(b_fir_coe_HP);

%% 14. AMPLITUDE RESPONSE OF THE HIGHPASS (16 bit)

bHPq = round(b_fir_coe_HP*32768)/32768;

[HHP,F] = freqz(bHPq,1,8192,Fs);

% Highpass: stopband = old LP passband, passband = old LP stopband
rippleHP = max(abs(abs(HHP(F >= fst)) - 1));        % passband 5000 ... 12500 Hz
AttHP    = -20*log10(max(abs(HHP(F <= fp))));       % stopband 0 ... 4500 Hz

fprintf('\n========== HP (16 bit) ==========\n');
fprintf('Filter order:           %d\n',n1);
fprintf('Number of coefficients: %d\n',length(b_fir_coe_HP));
fprintf('Stopband 0 ... %d Hz:     attenuation %.2f dB\n',fp,AttHP);
fprintf('Passband %d ... %d Hz: deviation %.4f\n',fst,Fs/2,rippleHP);

figure;

plot(F,20*log10(abs(H1)),'b','LineWidth',1.5);
hold on;
plot(F,20*log10(abs(HHP)),'r','LineWidth',1.5);

xline(fp,'--k','f_p');
xline(fst,'--k','f_{st}');

grid on;
title('Lowpass 1 and Highpass (HP = AP - LP1), 16-bit coefficients');
xlabel('Frequency (Hz)');
ylabel('Magnitude (dB)');
legend('LP1','HP','Location','southeast');
xlim([0 Fs/2]);
ylim([-80 5]);
hold off;

%% 15. HEADER FILE FIR_HP.h

fid = fopen('FIR_HP.h','w');
fprintf(fid,'#define N_FIR_HP_COE %d\n',length(b_fir_coe_HP));
write_coeff(fid,'asFirCoeHP',b_fir_coe_HP,length(b_fir_coe_HP));
fclose(fid);

fprintf('\nHeader file FIR_HP.h written.\n');
