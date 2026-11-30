package com.leandro.unibook.attendance.data.remote

import com.leandro.unibook.attendance.data.remote.dto.AttendanceRequestDto
import com.leandro.unibook.attendance.data.remote.dto.AttendanceResponseDto
import com.leandro.unibook.attendance.data.remote.dto.ReminderResponseDto
import com.leandro.unibook.core.device.DeviceIdProvider
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json

class AttendanceApiService(
    private val client: HttpClient,
    private val deviceIdProvider: DeviceIdProvider? = null,
    private val baseUrl: String = ATTENDANCE_API_BASE_URL
) {
    private fun resolveDeviceId(overrideId: String?): String {
        return overrideId.takeUnless { it.isNullOrBlank() }
            ?: deviceIdProvider?.getDeviceId()
            ?: "123e4567-e89b-12d3-a456-426614174000"
    }

    suspend fun create(
        request: AttendanceRequestDto,
        deviceId: String? = null
    ): AttendanceResponseDto? {
        val activeDeviceId = resolveDeviceId(deviceId)
        try {
            val payloadJson = Json.encodeToString(request)
            println("📤 [AttendanceApiService] POST $baseUrl/api/atendimentos | Device-Id: $activeDeviceId | Payload: $payloadJson")

            val response = client.post("$baseUrl/api/atendimentos") {
                contentType(ContentType.Application.Json)
                header("X-Device-Id", activeDeviceId)
                setBody(request)
            }
            val responseBody = response.body<AttendanceResponseDto>()
            println("📥 [AttendanceApiService] POST Success | Response ID: ${responseBody.id}")
            return responseBody
        } catch (e: ResponseException) {
            val errorBody = try { e.response.body<String>() } catch (_: Exception) { "" }
            println("❌ AttendanceApiService.create 4xx/5xx error: status=${e.response.status}, body=$errorBody")
            throw e
        } catch (e: Exception) {
            println("❌ AttendanceApiService.create error: ${e.message}")
            throw e
        }
    }

    suspend fun update(
        id: String,
        request: AttendanceRequestDto,
        deviceId: String? = null
    ) {
        val activeDeviceId = resolveDeviceId(deviceId)
        try {
            val payloadJson = Json.encodeToString(request)
            println("📤 [AttendanceApiService] PUT $baseUrl/api/atendimentos/$id | Device-Id: $activeDeviceId | Payload: $payloadJson")

            client.put("$baseUrl/api/atendimentos/$id") {
                contentType(ContentType.Application.Json)
                header("X-Device-Id", activeDeviceId)
                setBody(request)
            }
            println("📥 [AttendanceApiService] PUT Success for id: $id")
        } catch (e: ResponseException) {
            val errorBody = try { e.response.body<String>() } catch (_: Exception) { "" }
            println("❌ AttendanceApiService.update 4xx/5xx error: status=${e.response.status}, body=$errorBody")
            throw e
        } catch (e: Exception) {
            println("❌ AttendanceApiService.update error: ${e.message}")
            throw e
        }
    }

    suspend fun delete(
        id: String,
        deviceId: String? = null
    ) {
        val activeDeviceId = resolveDeviceId(deviceId)
        println("🗑️ [AttendanceApiService] DELETE $baseUrl/api/atendimentos/$id")
        client.delete("$baseUrl/api/atendimentos/$id") {
            header("X-Device-Id", activeDeviceId)
        }
    }

    suspend fun getAll(
        deviceId: String? = null
    ): List<AttendanceResponseDto> {
        val activeDeviceId = resolveDeviceId(deviceId)
        return client.get("$baseUrl/api/atendimentos") {
            header("X-Device-Id", activeDeviceId)
        }.body()
    }

    suspend fun getReminders(
        deviceId: String? = null
    ): List<ReminderResponseDto> {
        val activeDeviceId = resolveDeviceId(deviceId)
        return client.get("$baseUrl/api/atendimentos/lembretes") {
            header("X-Device-Id", activeDeviceId)
        }.body()
    }

    suspend fun confirmReminder(
        id: String,
        deviceId: String? = null
    ) {
        val activeDeviceId = resolveDeviceId(deviceId)
        client.post("$baseUrl/api/atendimentos/$id/lembrete/concluir") {
            header("X-Device-Id", activeDeviceId)
        }
    }

    suspend fun ping(): Boolean {
        return try {
            client.get("$baseUrl/api/atendimentos") {
                header("X-Device-Id", resolveDeviceId(null))
            }
            true
        } catch (e: Exception) {
            println("❌ AttendanceApiService.ping error: ${e.message}")
            false
        }
    }
}
