package online.afeibaili.bot

import net.mamoe.mirai.contact.Contact
import online.afeibaili.bot.json.Message
import online.afeibaili.bot.json.RequestBody
import online.afeibaili.config
import java.io.BufferedReader
import java.io.InputStream
import java.net.http.HttpResponse

class ChatGPT : AbstractBot(), Stream, Customizable {
    override val url: String = "https://api.chatanywhere.tech/v1/chat/completions"
    override val key: String = config.chatgpt.key
    override val requestBody: RequestBody = RequestBody("gpt-5.4-mini", FixedSizeQueue<Message>(pollIndex = 1), false)

    override fun init(): ChatGPT {
        requestBody.messages.add(Message("system", config.chatgpt.setting))
        return this
    }

    override fun customize(setting: String): Customizable {
        requestBody.messages.add(Message("system", setting))
        return this
    }

    override fun reset() {
        requestBody.messages.clear()
        init()
    }

    override fun send(message: String, role: String): String {
        synchronized(this) {
            val sb = StringBuilder()
            var responseJson = "未知"
            runCatching {
                val (json, responseBody) = sendRequest(requestBody, message, role, url, key)
                responseJson = json
                val responseMessage: Message = responseBody.choices[0].message
                if (responseMessage.content == null) {
                    return "${config.bot.name}不能回答~，服务器过滤了惹！"
                }
                requestBody.messages.add(responseMessage)
                sb.append(responseMessage.content)
            }.onFailure {
                error("${it}\n\n响应json: $responseJson")
            }
            return markdown.parsingText(sb.toString())
        }
    }

    override suspend fun sendAsStream(
        message: String,
        contact: Contact,
        role: String,
    ) {
        val responseInputStream: HttpResponse<InputStream> = sendRequestAsStream(requestBody, message, role, url, key)
        val inputStream: BufferedReader = responseInputStream.body().bufferedReader()
        val contentSb: StringBuilder = StringBuilder()
        var line: String?
        val mergedSb = StringBuilder()

        while (inputStream.readLine().also { line = it } != null) {
            val newLine = line!!
            if (newLine.isEmpty()) continue
            try {
                val stream: StreamJson = jsonMapper.readValue(newLine.substring(6), StreamJson::class.java)
                var content: String? = ""
                if (stream.choices.isNotEmpty() && stream.choices[0].delta.content.also { content = it } != null) {
                    contentSb.append(content)
                    mergedSb.append(content)
                    val line = parsingLine(mergedSb)
                    if (line != null) contact.sendMessage(line)
                }
            } catch (ignore: Exception) {
            }
        }
        if (message.isNotEmpty()) contact.sendMessage(mergedSb.toString())
        requestBody.messages.add(Message("assistant", contentSb.toString()))
    }

    fun getStream(): Boolean {
        return requestBody.stream
    }
}