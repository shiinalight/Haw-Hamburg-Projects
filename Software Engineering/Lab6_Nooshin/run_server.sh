#!/bin/zsh
set -euo pipefail

ROOT="/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin"
CP="$ROOT/bin:$ROOT/lib/*"

cd "$ROOT"
java -cp "$CP" server.Responder
