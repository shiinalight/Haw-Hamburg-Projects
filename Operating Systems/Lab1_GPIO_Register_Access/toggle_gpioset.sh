#!/bin/bash
# toggle_gpioset.sh - toggle GPIO 24 as fast as possible from the shell,
# using the Linux GPIO character device tools (libgpiod v2.2.1 on the lab Pi).
# The legacy /sys/class/gpio interface is deprecated and not used.
#
# Run:  chmod +x toggle_gpioset.sh && ./toggle_gpioset.sh     (Ctrl+C to stop)
#
# Every gpioset call is a new process: fork + exec, open /dev/gpiochip0,
# request the line, set it (ioctl), release, exit.
# Measured on GPIO 24: about 967 Hz, roughly 20,000 times slower than toggle.c.

CHIP=gpiochip0
PIN=24

while true
do
    gpioset -c $CHIP -t0 $PIN=1     # -t0: set the value and exit (libgpiod v2)
    gpioset -c $CHIP -t0 $PIN=0
done
