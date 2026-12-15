#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
./scripts/build.sh
./scripts/init-db.sh
passed=0; total=0
check() {
  local name="$1" expected="$2"; shift 2
  set +e
  ./scripts/run.sh "$@" >/dev/null 2>&1
  local actual=$?
  set -e
  total=$((total+1))
  if [[ "$actual" -eq "$expected" ]]; then echo "OK [$name] $actual"; passed=$((passed+1)); else echo "FAIL [$name] ожидался $expected, получен $actual"; fi
}
check "успех" 0 --login alice --password qwerty --action read --resource A.B.C --volume 10
check "справка" 1 --help
check "неверный пароль" 2 --login alice --password wrong --action read --resource A.B.C --volume 10
check "неверный логин" 3 --login nobody --password qwerty --action read --resource A.B.C --volume 10
check "неизвестное действие" 4 --login alice --password qwerty --action delete --resource A.B.C --volume 10
check "нет доступа" 5 --login bob --password 12345 --action read --resource A.B --volume 10
check "несуществующий ресурс" 6 --login alice --password qwerty --action read --resource A.Z --volume 10
check "некорректный формат" 7 --login alice --password qwerty --action read --resource A.B.C --volume abc
check "превышение объема" 8 --login alice --password qwerty --action read --resource A.B.C --volume 21
check "без аргументов" 1
printf 'Итого: %s/%s\n' "$passed" "$total"
[[ "$passed" -eq "$total" ]]
