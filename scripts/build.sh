#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
CLI_JAR="lib/kotlinx-cli-jvm-0.3.6.jar"
if [[ ! -f "$CLI_JAR" ]]; then echo "Не найден $CLI_JAR" >&2; exit 1; fi
rm -rf build app.jar
mkdir -p build/cli
kotlinc src/*.kt -cp "$CLI_JAR" -include-runtime -d app.jar
(cd build/cli && jar xf "../../$CLI_JAR")
rm -rf build/cli/META-INF
jar uf app.jar -C build/cli .
rm -rf build/cli
