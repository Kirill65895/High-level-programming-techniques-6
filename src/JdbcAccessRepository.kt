import java.sql.Connection
import java.sql.SQLException

/** JDBC-реализация порта AccessRepository. Все Statement/ResultSet закрываются через use. */
class JdbcAccessRepository(private val connection: Connection) : AccessRepository {
    override fun findUser(login: String): User? {
        try {
            connection.prepareStatement(
                "SELECT salt, password_hash FROM app_user WHERE login = ?"
            ).use { statement ->
                statement.setString(1, login)
                statement.executeQuery().use { result ->
                    return if (result.next()) User(result.getString("salt"), result.getString("password_hash")) else null
                }
            }
        } catch (e: SQLException) {
            throw DatabaseQueryException(e)
        }
    }

    override fun findResourceMaxVolume(resourcePath: String): Int? {
        try {
            connection.prepareStatement(
                "SELECT max_volume FROM resource WHERE resource_path = ?"
            ).use { statement ->
                statement.setString(1, resourcePath)
                statement.executeQuery().use { result ->
                    return if (result.next()) result.getInt("max_volume") else null
                }
            }
        } catch (e: SQLException) {
            throw DatabaseQueryException(e)
        }
    }

    override fun hasPermission(login: String, resourcePath: String, action: Action): Boolean {
        // Права наследуются: проверяем точный путь и все его родительские пути.
        val ancestors = mutableListOf<String>()
        val parts = resourcePath.split(".")
        for (index in 1..parts.size) ancestors.add(parts.take(index).joinToString("."))
        val placeholders = ancestors.joinToString(",") { "?" }
        val sql = "SELECT 1 FROM permission WHERE login = ? AND action = ? AND resource_path IN ($placeholders) FETCH FIRST 1 ROW ONLY"
        try {
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, login)
                statement.setString(2, action.flag)
                ancestors.forEachIndexed { index, path -> statement.setString(index + 3, path) }
                statement.executeQuery().use { result -> return result.next() }
            }
        } catch (e: SQLException) {
            throw DatabaseQueryException(e)
        }
    }
}
