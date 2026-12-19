#!/bin/bash
# Usage: ./exam.sh <percentage 0..100>   -> prints "passed" if > 50, else "failed"
if [ $# -ne 1 ]; then
    echo "usage: $0 <percentage>"
    exit 1
fi
if [ "$1" -gt 50 ]; then        # same as: if test "$1" -gt 50
    echo "passed"
else
    echo "failed"
fi
