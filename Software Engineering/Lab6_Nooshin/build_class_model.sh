#!/bin/zsh
set -euo pipefail

ROOT="/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin/class_model"

cd "$ROOT"
mkdir -p bin
javac -d bin *.java
echo "Class model build complete."
