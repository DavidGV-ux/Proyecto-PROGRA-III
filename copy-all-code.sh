#!/bin/bash
find ./src -name "*.java" -exec cat {} \; | clip.exe
echo "✅ Todo el código Java copiado al portapapeles"
