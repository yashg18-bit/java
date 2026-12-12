#!/bin/bash
# Usage: ./run.sh Topic01_JavaFundamentals   (compiles into /tmp/java-out and runs)
set -e
cd "$(dirname "$0")"
mkdir -p /tmp/java-out
javac -d /tmp/java-out "$1.java"
java -cp /tmp/java-out "$1"
