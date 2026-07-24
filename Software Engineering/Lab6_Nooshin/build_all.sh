#!/bin/zsh
set -euo pipefail

ROOT="/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin"

cd "$ROOT"
./build_runtime.sh
./build_class_model.sh
echo "All Lab 6 builds complete."
