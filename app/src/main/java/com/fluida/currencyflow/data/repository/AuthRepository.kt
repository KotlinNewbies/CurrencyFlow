package com.fluida.currencyflow.data.repository

import com.fluida.currencyflow.data.model.BackupData
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class RegisterResponse(
    val rcSuccess: Boolean,
    val message: String,
    val first_name: String? = null,
    val api_key: String? = null,
    val device_uuid: String? = null,
    val is_premium: Boolean = false
)

@Serializable
data class BackupResponse(
    val rcSuccess: Boolean,
    val message: String? = null,
    val backup_data: BackupData? = null
)

private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14; Mobile; CurrencyFlow/1.0)"

@Singleton
class AuthRepository @Inject constructor() {
    private val json = Json { ignoreUnknownKeys = true }
    private val baseUrl = "https://android.propages.pl"

    private fun HttpURLConnection.configureDefaultHeaders() {
        requestMethod = "POST"
        setRequestProperty("Content-Type", "application/json; charset=utf-8")
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", USER_AGENT)
        doOutput = true
        connectTimeout = 10000
        readTimeout = 10000
    }

    private fun String.isJsonValid(): Boolean {
        val trimmed = this.trimStart()
        return trimmed.startsWith("{") || trimmed.startsWith("[")
    }

    suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        deviceId: String,
        isPremium: Boolean = false
    ): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=register")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }

            val body = json.encodeToString(mapOf(
                "first_name" to firstName,
                "last_name" to lastName,
                "email" to email,
                "phone" to phone,
                "password" to password,
                "id" to deviceId,
                "is_premium" to isPremium.toString()
            ))

            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                if (!responseBody.isJsonValid()) {
                    Log.e("AuthRepository", "Server returned HTML/non-JSON: ${responseBody.take(200)}")
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<RegisterResponse>(responseBody)
                Result.success(response)
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Registration failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun login(email: String, password: String): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=login")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }

            val body = json.encodeToString(mapOf(
                "email" to email,
                "password" to password
            ))

            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                if (!responseBody.isJsonValid()) {
                    Log.e("AuthRepository", "Server returned HTML/non-JSON: ${responseBody.take(200)}")
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<RegisterResponse>(responseBody)
                Result.success(response)
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Login failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun forgotPassword(email: String): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=forgot_password")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }

            val body = json.encodeToString(mapOf(
                "email" to email
            ))

            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                if (!responseBody.isJsonValid()) {
                    Log.e("AuthRepository", "Server returned HTML/non-JSON: ${responseBody.take(200)}")
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<RegisterResponse>(responseBody)
                Result.success(response)
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Forgot password failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun saveBackup(apiKey: String, backupData: BackupData): Result<Boolean> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=backup")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }

            // PHP oczekuje "api_key" i "backup_data" jako obiekt JSON
            val body = json.encodeToString(buildJsonObject {
                put("api_key", apiKey)
                put("backup_data", json.encodeToJsonElement(BackupData.serializer(), backupData))
            })

            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                Log.d("AuthRepository", "Save backup response: $responseBody")
                if (!responseBody.isJsonValid()) {
                    Log.e("AuthRepository", "Server returned HTML/non-JSON: ${responseBody.take(200)}")
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<RegisterResponse>(responseBody)
                Result.success(response.rcSuccess)
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Save backup failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun getBackup(apiKey: String): Result<BackupData?> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=restore")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }

            val body = json.encodeToString(mapOf("api_key" to apiKey))
            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                Log.d("AuthRepository", "Restore backup response: $responseBody")
                if (!responseBody.isJsonValid()) {
                    Log.e("AuthRepository", "Server returned HTML/non-JSON: ${responseBody.take(200)}")
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<BackupResponse>(responseBody)
                if (response.rcSuccess) {
                    Result.success(response.backup_data)
                } else {
                    Result.success(null) // Brak backupu to nie błąd
                }
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Get backup failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun changeEmail(apiKey: String, newEmail: String, password: String): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=change_email")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }
            val body = json.encodeToString(mapOf(
                "api_key" to apiKey,
                "new_email" to newEmail,
                "password" to password
            ))
            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                if (!responseBody.isJsonValid()) {
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<RegisterResponse>(responseBody)
                Result.success(response)
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Change email failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun changePassword(apiKey: String, oldPassword: String, newPassword: String): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=change_password")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }
            val body = json.encodeToString(mapOf(
                "api_key" to apiKey,
                "old_password" to oldPassword,
                "new_password" to newPassword
            ))
            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                if (!responseBody.isJsonValid()) {
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<RegisterResponse>(responseBody)
                Result.success(response)
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Change password failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun deleteAccount(apiKey: String, password: String): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl?option=delete_account")
        var conn: HttpURLConnection? = null
        try {
            conn = (url.openConnection() as HttpURLConnection).apply { configureDefaultHeaders() }
            val body = json.encodeToString(mapOf(
                "api_key" to apiKey,
                "password" to password
            ))
            conn.outputStream.use { it.write(body.toByteArray()) }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
                if (!responseBody.isJsonValid()) {
                    return@withContext Result.failure(Exception("Serwer zwrócił odpowiedź w formacie HTML zamiast JSON."))
                }
                val response = json.decodeFromString<RegisterResponse>(responseBody)
                Result.success(response)
            } else {
                Result.failure(Exception("HTTP error: ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Delete account failed", e)
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }
}
