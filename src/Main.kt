import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import java.sql.DriverManager
import kotlin.system.exitProcess

private const val JDBC_URL = "jdbc:h2:file:./data/accessdb"
private const val DB_USER = "sa"
private const val DB_PASSWORD = ""

val HELP_TEXT = """
Использование: java -jar app.jar --login <логин> --password <пароль> --action <действие> --resource <путь> --volume <объем>

Аргументы:
  -l, --login     <строка>  Логин пользователя
  -p, --password  <строка>  Пароль пользователя
  -a, --action    <строка>  Действие: read, write или execute
  -r, --resource  <строка>  Путь до ресурса, например A.B.C
  -v, --volume    <число>   Объем запрашиваемого ресурса
  -h, --help                Показать эту справку

Коды ответа:
  0 Успешное выполнение          5 Нет доступа
  1 Запрошена справка            6 Несуществующий ресурс
  2 Неверный пароль              7 Некорректный формат ресурса или объема
  3 Неверный логин               8 Превышение максимального объема
  4 Неизвестное действие         9 Ошибка подключения к базе данных
 10 Ошибка SQL-запроса
""".trimIndent()

fun help(): Int {
    println(HELP_TEXT)
    return Code.HELP
}

fun run(args: Array<String>): Int {
    if (args.any { it == "-h" || it == "--help" }) return help()
    val parser = ArgParser("app")
    val login by parser.option(ArgType.String, "login", "l", "Логин")
    val password by parser.option(ArgType.String, "password", "p", "Пароль")
    val action by parser.option(ArgType.String, "action", "a", "Действие")
    val resource by parser.option(ArgType.String, "resource", "r", "Путь до ресурса")
    val volume by parser.option(ArgType.String, "volume", "v", "Объем")

    try { parser.parse(args) } catch (_: Throwable) { return help() }
    val loginValue = login ?: return help()
    val passwordValue = password ?: return help()
    val actionValue = action ?: return help()
    val resourceValue = resource ?: return help()
    val volumeValue = volume ?: return help()

    val connection = try {
        DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD)
    } catch (_: Exception) {
        return Code.DATABASE_CONNECTION_ERROR
    }

    return try {
        connection.use {
            try {
                AccessService(JdbcAccessRepository(it)).checkAccess(
                    loginValue, passwordValue, actionValue, resourceValue, volumeValue
                )
            } catch (_: DatabaseQueryException) {
                Code.DATABASE_QUERY_ERROR
            } catch (_: Exception) {
                Code.DATABASE_QUERY_ERROR
            }
        }
    } catch (_: Exception) {
        Code.DATABASE_QUERY_ERROR
    }
}

fun main(args: Array<String>) {
    exitProcess(run(args))
}
