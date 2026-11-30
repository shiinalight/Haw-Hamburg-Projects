clear;
clc;
close all;

%% Part e: Rectangular input and RC output

% Parameters
U0 = 1;              % pulse peak value, height of pulse
T = 1;               % pulse duration, width of pulse
tau = 1;             % time constant, RC
t = -1:0.001:6;      % time vector, t goes from -1 to 6 in steps of 0.001

% Rectangular input signal
Uin = 0*t;           % Creates a vector of zeros, same size as t, Uin =0
Uin(t>0) = U0;       % At t=0, signal jumps from 0 → 1
Uin(t>T) = 0;        % For all times after T=1: set signal back to 0

% Output signal of RC low-pass
Uout = 0*t;          % Initialize output vector to zeros, same size as time vector

% Response after upward step at t = 0
Uout(t>0) = U0*(1 - exp(-t(t>0)/tau));

% Response after downward step at t = T , only take values of t where t > 0
Uout(t>T) = U0*(1 - exp(-t(t>T)/tau)) ...   % same charging response
          - U0*(1 - exp(-(t(t>T)-T)/tau));  % delayed step response (starts at t = T)

% Theoretical impulse response for comparison
h = 0*t;
h(t>0) = (1/tau)*exp(-t(t>0)/tau);

% Plot for part e
figure(1);
plot(t,Uin,'r',t,Uout,'b','LineWidth',1.5);
grid on;
xlabel('time t');
ylabel('signals');
legend('Uin','Uout');
title('Exercise 1e: Rectangular input and RC output');

%% Part f: Vary U0 = n and T = 1/n for n = 1 to 100

figure(2);
hold on;
grid on;

for n = 1:100   % Repeat the following code for n=1,2,3,…,100
    U0 = n;
    T = 1/n;

    % Input signal  % For each n, pulse height U0=n, width T = 1/n
    % an n increses puld gets taller, pulse gets narrower, but area stays
    % constant
    Uin_n = 0*t;
    Uin_n(t>0) = U0;
    Uin_n(t>T) = 0;

    % Output signal
    Uout_n = 0*t;
    Uout_n(t>0) = U0*(1 - exp(-t(t>0)/tau));
    Uout_n(t>T) = U0*(1 - exp(-t(t>T)/tau)) ...
                - U0*(1 - exp(-(t(t>T)-T)/tau));

    plot(t,Uout_n);
end

% 
% Plot theoretical impulse response
plot(t,h,'k','LineWidth',2);

xlabel('time t');
ylabel('Uout');
title('Exercise 1f: RC output for U0 = n and T = 1/n');
legend('Uout for n = 1...100','Impulse response h(t)');
hold off;
