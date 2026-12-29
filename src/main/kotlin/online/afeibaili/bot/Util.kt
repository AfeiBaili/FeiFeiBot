package online.afeibaili.bot

import Markdown
import com.fasterxml.jackson.databind.ObjectMapper
import io.github.kasukusakura.silkcodec.SilkCoder
import net.mamoe.mirai.contact.AudioSupported
import net.mamoe.mirai.message.data.OfflineAudio
import net.mamoe.mirai.utils.ExternalResource.Companion.toExternalResource
import online.afeibaili.bot.json.Message
import online.afeibaili.bot.json.RequestBody
import online.afeibaili.bot.json.ResponseBody
import online.afeibaili.bot.json.Stream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

typealias StreamJson = Stream

val httpClient: HttpClient = HttpClient.newHttpClient()

val jsonMapper = ObjectMapper()

val markdown = Markdown()

suspend fun sendAudio(request: HttpRequest, audioSupported: AudioSupported) {
    val response: HttpResponse<ByteArray> = httpClient.send(
        request,
        HttpResponse.BodyHandlers.ofByteArray()
    )
    val bytes: ByteArray = response.body()

    val silkBytes = ByteArrayOutputStream().use { output ->
        SilkCoder.encode(ByteArrayInputStream(bytes), output, 24000)
        output.toByteArray()
    }
    silkBytes.toExternalResource().use { resource ->
        val audio: OfflineAudio = audioSupported.uploadAudio(resource)
        audioSupported.sendMessage(audio)
    }
}

fun builderRequest(url: String, key: String, message: String): HttpRequest {
    return HttpRequest.newBuilder(URI(url)).setHeader("Authorization", "Bearer $key")
        .setHeader("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(message)).build()
}

fun sendRequest(requestBody: RequestBody, message: String, role: String, url: String, key: String)
        : Pair<String, ResponseBody> {

    val requestString: String = messageProcessing(requestBody, message, role)
    val request: HttpRequest = builderRequest(url, key, requestString)
    val response: HttpResponse<String> = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
    return response.body() to jsonMapper.readValue(response.body(), ResponseBody::class.java)
}

fun sendRequestAsStream(
    requestBody: RequestBody,
    message: String,
    role: String,
    url: String,
    key: String,
): HttpResponse<InputStream> {
    val requestString: String = messageProcessing(requestBody, message, role)
    val request: HttpRequest = builderRequest(url, key, requestString)
    return httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream())
}

fun parsingLine(sb: StringBuilder): String? {
    if (sb.trim().isEmpty()) return null
    val indexOf: Int = sb.toString().indexOf('\n')
    return if (indexOf != -1) {
        val substring = sb.substring(0, indexOf)
        sb.delete(0, indexOf + 1)
        val parsing = markdown.parsing(substring)
        if (parsing.trim().isEmpty()) null
        else parsing
    } else null
}

private fun messageProcessing(requestBody: RequestBody, message: String, role: String): String {
    requestBody.messages.add(Message(role, message))
    return jsonMapper.writeValueAsString(requestBody)
}