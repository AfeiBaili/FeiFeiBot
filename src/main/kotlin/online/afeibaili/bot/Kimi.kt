package online.afeibaili.bot

import online.afeibaili.bot.json.Message
import online.afeibaili.bot.json.RequestBody
import online.afeibaili.config

class Kimi : AbstractBot() {
    override val url: String = "https://api.moonshot.cn/v1/chat/completions"
    override val key: String = config.kimi.key
    override val requestBody: RequestBody = RequestBody("moonshot-v1-8k", FixedSizeQueue<Message>(pollIndex = 1))

    override fun init(): Kimi {
        requestBody.messages.add(Message("system", config.kimi.setting))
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
                requestBody.messages.add(responseMessage)
                sb.append(responseMessage.content)
            }.onFailure {
                error("${it}\n\n响应json: $responseJson")
            }
            return markdown.parsingText(sb.toString())
        }
    }
}