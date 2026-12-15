# Консольное приложение проверки доступа к ресурсам

## Требования
- JDK и Kotlin compiler (`kotlinc`)
- `lib/kotlinx-cli-jvm-0.3.6.jar`
- `lib/h2-2.3.232.jar` (H2 JDBC driver)
- Для модульных тестов: `lib/junit-platform-console-standalone-1.12.2.jar`

Системы сборки Gradle/Maven не используются. JAR-файлы подключаются вручную.

## Подготовка
1. Скачайте [H2 2.3.232 JDBC JAR](https://repo.maven.apache.org/maven2/com/h2database/h2/2.3.232/h2-2.3.232.jar) и сохраните его как `lib/h2-2.3.232.jar`.
3. Выполните `./scripts/build.sh`.
4. Выполните `./scripts/init-db.sh` — создаст `data/accessdb` и заполнит тестовыми данными.

## Запуск
```bash
./scripts/run.sh --login alice --password qwerty --action read --resource A.B.C --volume 10
echo $?
```

Формат аргументов сохранён: `--login`, `--password`, `--action`, `--resource`, `--volume`, `--help`.
Программа не выводит текст при обычной работе; справка выводится только по `--help` или некорректному запуску.

## Коды возврата
| Код | Описание |
|---:|---|
| 0 | Успех |
| 1 | Справка / неверный формат запуска |
| 2 | Неверный пароль |
| 3 | Неверный логин |
| 4 | Неизвестное действие |
| 5 | Нет доступа |
| 6 | Несуществующий ресурс |
| 7 | Некорректный формат ресурса или объема |
| 8 | Превышение максимального объема |
| 9 | Ошибка подключения к БД |
| 10 | Ошибка SQL-запроса |

## Скрипты
- `scripts/build.sh` — компиляция.
- `scripts/init-db.sh` — создание и заполнение БД.
- `scripts/run.sh` — запуск приложения.
- `scripts/e2e-test.sh` — сквозные проверки.
- `scripts/unit-test.sh` — модульные тесты.
- `scripts/init.sql`, `scripts/fill.sql` — SQL-схема и начальные данные.

Подробный SQL-план: `doc/lab6/sql-plan.md`.
