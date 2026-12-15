#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
CLI_JAR="lib/kotlinx-cli-jvm-0.3.6.jar"
JUNIT_JAR="lib/junit-platform-console-standalone-1.12.2.jar"
SEP=':'
case "$(uname -s 2>/dev/null || echo unknown)" in MINGW*|MSYS*|CYGWIN*) SEP=';' ;; esac
for file in "$CLI_JAR" "$JUNIT_JAR"; do [[ -f "$file" ]] || { echo "Не найден $file" >&2; exit 1; }; done
mkdir -p build
kotlinc src/*.kt tests/*.kt -cp "${CLI_JAR}${SEP}${JUNIT_JAR}" -include-runtime -d build/tests.jar
java -jar "$JUNIT_JAR" execute --class-path "build/tests.jar${SEP}${CLI_JAR}" --scan-class-path --details=tree
