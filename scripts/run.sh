#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
H2_JAR="lib/h2-2.3.232.jar"
[[ -f app.jar ]] || ./scripts/build.sh
if [[ ! -f "$H2_JAR" ]]; then echo "Не найден драйвер $H2_JAR" >&2; exit 9; fi
SEP=':'
case "$(uname -s 2>/dev/null || echo unknown)" in MINGW*|MSYS*|CYGWIN*) SEP=';' ;; esac
java -cp "app.jar${SEP}${H2_JAR}" MainKt "$@"
exit $?
