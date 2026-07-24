#!/bin/zsh
set -euo pipefail

ROOT="/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin"

cd "$ROOT"
mkdir -p bin
javac -cp .:"$ROOT/lib/*" -d bin serobjs/*.java common/*.java server/*.java client/*.java
echo "Runtime build complete."
