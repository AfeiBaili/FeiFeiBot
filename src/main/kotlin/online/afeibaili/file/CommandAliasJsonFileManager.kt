package online.afeibaili.file

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import online.afeibaili.FeiFeiBot
import online.afeibaili.command.alias.UserCommandAlias
import java.io.File


/**
 * # 获取命令别名数据文件
 *
 * @author AfeiBaili
 * @version 2026/12/6 20:37
 */

object CommandAliasJsonFileManager {
    val objectMapper = ObjectMapper().registerKotlinModule()
    val logger = FeiFeiBot.logger

    fun getAllUserCommandAlias(pathDir: File): List<UserCommandAlias> {
        if (!pathDir.isDirectory) return emptyList()
        val listFiles = pathDir.listFiles()!!
        return listFiles.mapNotNull { userJsonFile ->
            try {
                return@mapNotNull objectMapper.readValue(userJsonFile, UserCommandAlias::class.java)
            } catch (e: Exception) {
                logger.error("解析CommandAlias文件出现错误: $e")
                null
            }
        }
    }

    fun saveUserCommandAliases(userCommandAlias: UserCommandAlias) {
        val file = File(runtimeDataPath, "command-alias")
        val data = File(file, "${userCommandAlias.id}.json")
        if (!data.exists()) {
            data.parentFile.mkdirs()
            data.createNewFile()
        }
        val writeValueAsString: String =
            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(userCommandAlias)

        data.writeText(writeValueAsString)
    }
}