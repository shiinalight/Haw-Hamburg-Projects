#!/bin/bash
# Prints remaining working days of the week using case only.
day=$(date +%u)                 # 1 = Monday ... 7 = Sunday
case $day in
    1) echo "4 days to go" ;;
    2) echo "3 days to go" ;;
    3) echo "2 days to go" ;;
    4) echo "1 day to go" ;;
    5) echo "0 days to go - last working day" ;;
    6|7) echo "weekend" ;;
esac
