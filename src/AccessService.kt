/** Сценарий проверки доступа. Не знает о JDBC, SQL и способе хранения данных. */
class AccessService(private val repository: AccessRepository) {
    fun checkAccess(login: String, password: String, actionText: String, resourcePath: String, volumeText: String): Int {
        val user = repository.findUser(login) ?: return Code.WRONG_LOGIN

        val actualHash = hashPassword(password, user.salt).toByteArray(Charsets.UTF_8)
        if (!java.security.MessageDigest.isEqual(actualHash, user.hash.toByteArray(Charsets.UTF_8))) {
            return Code.WRONG_PASSWORD
        }

        val action = Action.parse(actionText) ?: return Code.UNKNOWN_ACTION
        if (!RESOURCE_REGEX.matches(resourcePath)) return Code.BAD_FORMAT
        val volume = volumeText.toIntOrNull()
        if (volume == null || volume < 0) return Code.BAD_FORMAT

        val maxVolume = repository.findResourceMaxVolume(resourcePath) ?: return Code.NO_RESOURCE
        if (!repository.hasPermission(login, resourcePath, action)) return Code.NO_ACCESS
        if (volume > maxVolume) return Code.VOLUME_EXCEEDED
        return Code.OK
    }
}
