package com.slatex.pos.data.remote

import com.slatex.pos.core.utils.Logger
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class SimpleApiLogger : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.currentTimeMillis()

        val response = chain.proceed(request)
        val duration = System.currentTimeMillis() - startTime

        val statusIcon = if (response.isSuccessful) "✅" else "❌"

        // Get nicely formatted request & response
        val requestBody = request.bodyAsPrettyString()
        val responseBody = response.safePeekBody()

        // Build log
        val logMessage = buildString {
            appendLine("$statusIcon API REQUEST")
            appendLine("├─ URL       : ${request.url}")
            appendLine("├─ Status    : ${response.code}")
            appendLine("├─ Time      : $duration ms")
            appendLine("├─ Request   :")
            appendLine(requestBody.prependIndent("│   "))
            appendLine("├─ Response  :")
            appendLine(responseBody.prependIndent("│   "))
            appendLine("└──────────────────────────────")
        }

        Logger.i(tag = "API_LOG", msg = logMessage)

        return response
    }

    // Safely peek response body
    private fun Response.safePeekBody(): String {
        val contentLength = body?.contentLength() ?: -1L
        val maxBytes = when {
            contentLength in 1..(5 * 1024 * 1024) -> contentLength
            contentLength == -1L -> 512 * 1024
            else -> 1024 * 1024
        }
        return try {
            peekBody(maxBytes).string().ifBlank { "—" }
        } catch (e: Exception) {
            "Unable to read response body"
        }
    }

    // Pretty-print request body
    private fun Request.bodyAsPrettyString(): String {
        return try {
            val body = this.body ?: return "—"
            val buffer = okio.Buffer()
            body.writeTo(buffer)
            val bodyString = buffer.readUtf8()

            // Split form parameters
            val parts = bodyString.split("&").map { it.trim() }

            val decodedParts = parts.map { part ->
                val idx = part.indexOf("=")
                if (idx != -1) {
                    val key = part.substring(0, idx)
                    val value = part.substring(idx + 1)
                    val decodedValue = java.net.URLDecoder.decode(value, "UTF-8")

                    // Pretty print JSON if it looks like JSON
                    if ((decodedValue.startsWith("{") && decodedValue.endsWith("}")) ||
                        (decodedValue.startsWith("[") && decodedValue.endsWith("]"))
                    ) {
                        key + " = " + try {
                            val jsonElement = com.google.gson.JsonParser.parseString(decodedValue)
                            com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(jsonElement)
                        } catch (e: Exception) {
                            decodedValue
                        }
                    } else {
                        "$key = $decodedValue"
                    }
                } else {
                    part
                }
            }

            if (decodedParts.isEmpty()) "—" else decodedParts.joinToString("\n")
        } catch (e: Exception) {
            "Unable to read request body"
        }
    }
}


