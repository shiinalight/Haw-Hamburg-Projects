#!/bin/bash
# Print 0..10 three ways: for, while, until
echo "for:";   for i in 0 1 2 3 4 5 6 7 8 9 10; do echo -n "$i "; done; echo
echo "while:"; i=0; while [ $i -le 10 ]; do echo -n "$i "; i=$((i+1)); done; echo
echo "until:"; i=0; until [ $i -gt 10 ]; do echo -n "$i "; i=$((i+1)); done; echo
