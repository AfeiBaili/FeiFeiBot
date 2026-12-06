package online.afeibaili.command.alias


/**
 * # 命令别名
 *
 * @author AfeiBaili
 * @version 2026/12/6 20:18
 */

data class UserCommandAlias(
    val id: Long,
    val commandAliseMap: MutableMap<String, String>,
)