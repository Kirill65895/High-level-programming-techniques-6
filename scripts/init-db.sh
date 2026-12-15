#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
H2_JAR="lib/h2-2.3.232.jar"
if [[ ! -f "$H2_JAR" ]]; then
  echo "Не найден $H2_JAR. Скачайте H2 2.3.232 и поместите JAR в lib/." >&2
  exit 1
fi
mkdir -p data
java -cp "${H2_JAR}" org.h2.tools.RunScript -url 'jdbc:h2:file:./data/accessdb' -user sa -script scripts/init.sql
java -cp "${H2_JAR}" org.h2.tools.RunScript -url 'jdbc:h2:file:./data/accessdb' -user sa -script scripts/fill.sql
echo "База данных инициализирована: data/accessdb"
