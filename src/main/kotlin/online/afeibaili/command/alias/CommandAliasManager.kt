package online.afeibaili.command.alias

import online.afeibaili.config
import online.afeibaili.file.CommandAliasJsonFileManager
import online.afeibaili.file.runtimeDataPath
import java.io.File


/**
 * # 命令别名管理器
 *
 * @author AfeiBaili
 * @version 2026/12/6 20:21
 */

object CommandAliasManager {
    var map = hashMapOf<Long, UserCommandAlias>()

    fun load() {
        map.clear()
        val dir = File(runtimeDataPath, "command-alias")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val userCommandAliases: List<UserCommandAlias> =
            CommandAliasJsonFileManager.getAllUserCommandAlias(dir)

        for (alias in userCommandAliases) map.put(alias.id, alias)
    }

    fun getCommand(id: Long, alias: String): String? {
        val userCommandAlias: UserCommandAlias = getCommandAliasById(id) ?: return null
        val command: String? = userCommandAlias.commandAliseMap[alias]
        return command
    }

    fun getCommandAliasById(id: Long): UserCommandAlias? {
        return map[id]
    }

    fun getCommandAliasAsString(id: Long, nick: String): String {
        val commandAlias: UserCommandAlias? = getCommandAliasById(id)
        if (commandAlias == null || commandAlias.commandAliseMap.isEmpty()) return "$nick 你的命令别名列表为空"

        return buildString {
            appendLine("$nick 你的当前的命令别名有")
            for ((alias, command) in commandAlias.commandAliseMap) {
                val aliseCommand = config.setting.commandPrefix + alias
                appendLine("$aliseCommand ->")
                appendLine("\t" + command)
            }
        }
    }

    /**
     * @return 如果别名已存在返回false
     */
    fun putCommandAlias(id: Long, alias: String, command: String): Boolean {
        val userCommandAlias: UserCommandAlias = map[id] ?: let {
            val userCommandAlias = UserCommandAlias(id, hashMapOf())
            map[id] = userCommandAlias
            userCommandAlias
        }
        val bool: Boolean = alias in userCommandAlias.commandAliseMap
        if (bool) return false

        userCommandAlias.commandAliseMap.put(alias, command)
        CommandAliasJsonFileManager.saveUserCommandAliases(userCommandAlias)
        return true
    }

    fun deleteCommandAlias(id: Long, alias: String): Boolean {
        val userCommandAlias: UserCommandAlias = map[id] ?: return false
        val bool: Boolean = alias in userCommandAlias.commandAliseMap
        if (!bool) return false
        userCommandAlias.commandAliseMap.remove(alias)
        CommandAliasJsonFileManager.saveUserCommandAliases(userCommandAlias)
        return true
    }
}