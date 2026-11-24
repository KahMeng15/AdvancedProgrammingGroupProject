#!/usr/bin/env bash
set -e

# Change to project root directory
cd "$(dirname "$0")"

echo "=== Compiling Smart Library UI ==="
javac --module-path lib --add-modules javafx.controls -d bin $(find src -name "*.java")

echo "=== Copying Resources ==="
cp -r resources/* bin/ 2>/dev/null || true

echo "=== Launching UI ==="
java --module-path lib --add-modules javafx.controls -cp "bin:lib/*" com.smartlibrary.App
