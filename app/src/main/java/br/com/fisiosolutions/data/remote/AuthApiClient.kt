package br.com.fisiosolutions.data.remote

import br.com.fisiosolutions.domain.model.AuthResult
import br.com.fisiosolutions.domain.model.ForgotPasswordResult
import br.com.fisiosolutions.domain.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class AuthApiClient(
    private var baseUrl: String = "http://10.0.2.2:5002/api/auth"
) {

    fun setBaseUrl(url: String) {
        this.baseUrl = url.trimEnd('/')
    }

    suspend fun register(
        fullName: String,
        birthDate: String,
        email: String,
        profession: String,
        password: String,
        confirmPassword: String,
        role: String = "cliente",
        matricula: String? = null,
        profilePictureUrl: String? = null
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            val normalizedRole = if (role.equals("admin", ignoreCase = true)) "admin" else "cliente"
            val capitalizedRole = if (normalizedRole == "admin") "Admin" else "Cliente"
            val uppercaseRole = if (normalizedRole == "admin") "ADMIN" else "CLIENTE"
            val roleIntValue = if (normalizedRole == "admin") 1 else 0

            val jsonBody = JSONObject().apply {
                put("fullName", fullName)
                put("FullName", fullName)
                put("birthDate", birthDate)
                put("BirthDate", birthDate)
                put("email", email)
                put("Email", email)
                put("profession", profession)
                put("Profession", profession)
                put("password", password)
                put("Password", password)
                put("confirmPassword", confirmPassword)
                put("ConfirmPassword", confirmPassword)

                // Compatibilidade com todas as variações de nomes e tipos de propriedades DTO em C# .NET
                put("role", normalizedRole)
                put("Role", capitalizedRole)
                put("ROLE", uppercaseRole)
                put("roleName", capitalizedRole)
                put("RoleName", capitalizedRole)
                put("userRole", capitalizedRole)
                put("UserRole", capitalizedRole)
                put("perfil", capitalizedRole)
                put("Perfil", capitalizedRole)
                put("tipoUsuario", capitalizedRole)
                put("TipoUsuario", capitalizedRole)
                put("roleValue", roleIntValue)
                put("RoleValue", roleIntValue)
                put("roleId", roleIntValue)
                put("RoleId", roleIntValue)
                put("isAdmin", normalizedRole == "admin")
                put("IsAdmin", normalizedRole == "admin")
                put("isAdminUser", normalizedRole == "admin")
                put("IsAdminUser", normalizedRole == "admin")

                if (!matricula.isNullOrBlank()) {
                    put("matricula", matricula)
                    put("Matricula", matricula)
                    put("matriculaFuncionario", matricula)
                    put("MatriculaFuncionario", matricula)
                    put("employeeId", matricula)
                    put("EmployeeId", matricula)
                }
                if (!profilePictureUrl.isNullOrBlank()) {
                    put("profilePictureUrl", profilePictureUrl)
                    put("ProfilePictureUrl", profilePictureUrl)
                }
            }

            // Timeout ampliado no registro pois a API utiliza IA para gerar a playlist inicial da profissão
            val response = executePost("$baseUrl/register", jsonBody.toString(), timeoutMs = 15000)
            if (response.code in 200..299) {
                val json = JSONObject(response.body)
                val token = json.optString("token")
                val userObj = json.optJSONObject("user") ?: JSONObject()

                val rawParsedRole = userObj.optString("role",
                    userObj.optString("Role",
                        userObj.optString("roleName",
                            userObj.optString("RoleName",
                                userObj.optString("perfil",
                                    userObj.optString("Perfil", normalizedRole)
                                )
                            )
                        )
                    )
                )
                val finalRole = if (normalizedRole == "admin") "admin" else if (rawParsedRole.isNotBlank()) rawParsedRole else "cliente"

                val user = UserProfile(
                    id = userObj.optInt("id", userObj.optInt("Id", 0)),
                    fullName = userObj.optString("fullName", userObj.optString("FullName", fullName)),
                    birthDate = userObj.optString("birthDate", userObj.optString("BirthDate", birthDate)),
                    email = userObj.optString("email", userObj.optString("Email", email)),
                    profession = userObj.optString("profession", userObj.optString("Profession", profession)),
                    role = finalRole,
                    matricula = userObj.optString("matricula", userObj.optString("Matricula", matricula ?: "")),
                    profilePictureUrl = userObj.optString("profilePictureUrl", userObj.optString("ProfilePictureUrl", profilePictureUrl ?: ""))
                )
                AuthResult(success = true, token = token, user = user)
            } else if (response.code == 409) {
                val json = runCatching { JSONObject(response.body) }.getOrNull()
                val msg = json?.optString("message") ?: "Este e-mail já está cadastrado no sistema."
                AuthResult(success = false, errorMessage = msg)
            } else {
                val json = runCatching { JSONObject(response.body) }.getOrNull()
                val msg = json?.optString("message") ?: "Erro ao registrar conta (Código ${response.code})."
                AuthResult(success = false, errorMessage = msg)
            }
        } catch (e: Exception) {
            AuthResult(success = false, errorMessage = "Falha de conexão com a API: ${e.message}")
        }
    }

    suspend fun login(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("email", email)
                put("password", password)
            }

            val response = executePost("$baseUrl/login", jsonBody.toString())
            if (response.code in 200..299) {
                val json = JSONObject(response.body)
                val token = json.optString("token")
                val userObj = json.getJSONObject("user")
                val user = UserProfile(
                    id = userObj.optInt("id", 0),
                    fullName = userObj.optString("fullName"),
                    birthDate = userObj.optString("birthDate"),
                    email = userObj.optString("email", email),
                    profession = userObj.optString("profession"),
                    role = userObj.optString("role", userObj.optString("Role", "cliente"))
                )
                AuthResult(success = true, token = token, user = user)
            } else if (response.code == 401) {
                AuthResult(success = false, errorMessage = "Credenciais inválidas. Verifique seu e-mail e senha.")
            } else {
                val json = runCatching { JSONObject(response.body) }.getOrNull()
                val msg = json?.optString("message") ?: "Erro na autenticação (Código ${response.code})."
                AuthResult(success = false, errorMessage = msg)
            }
        } catch (e: Exception) {
            AuthResult(success = false, errorMessage = "Falha de conexão com a API: ${e.message}")
        }
    }

    suspend fun googleLogin(googleId: String, email: String, fullName: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("googleId", googleId)
                put("email", email)
                put("fullName", fullName)
            }

            val response = executePost("$baseUrl/google", jsonBody.toString(), timeoutMs = 15000)
            if (response.code in 200..299) {
                val json = JSONObject(response.body)
                val token = json.optString("token")
                val userObj = json.getJSONObject("user")
                val user = UserProfile(
                    id = userObj.optInt("id", 0),
                    fullName = userObj.optString("fullName", fullName),
                    birthDate = userObj.optString("birthDate", ""),
                    email = userObj.optString("email", email),
                    profession = userObj.optString("profession", "Paciente"),
                    role = userObj.optString("role", userObj.optString("Role", "cliente")),
                    isGoogleUser = true
                )
                AuthResult(success = true, token = token, user = user)
            } else {
                AuthResult(success = false, errorMessage = "Erro no login com Google (Código ${response.code}).")
            }
        } catch (e: Exception) {
            AuthResult(success = false, errorMessage = "Falha de conexão com a API: ${e.message}")
        }
    }

    suspend fun forgotPassword(email: String): ForgotPasswordResult = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("email", email)
            }

            val response = executePost("$baseUrl/forgot-password", jsonBody.toString())
            if (response.code in 200..299) {
                val json = JSONObject(response.body)
                val msg = json.optString("message", "Link temporário de redefinição de senha enviado com sucesso!")
                ForgotPasswordResult(success = true, message = msg)
            } else {
                ForgotPasswordResult(
                    success = false,
                    message = "Não foi possível solicitar a redefinição de senha. Tente novamente."
                )
            }
        } catch (e: Exception) {
            ForgotPasswordResult(
                success = false,
                message = "Erro de conexão: ${e.message}"
            )
        }
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun executePost(endpointUrl: String, jsonString: String, timeoutMs: Int = 5000): HttpResponse {
        val url = URL(endpointUrl)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        conn.setRequestProperty("Accept", "application/json")
        conn.connectTimeout = timeoutMs
        conn.readTimeout = timeoutMs
        conn.doOutput = true
        conn.doInput = true

        OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
            writer.write(jsonString)
            writer.flush()
        }

        val responseCode = conn.responseCode
        val stream = if (responseCode in 200..299) conn.inputStream else conn.errorStream

        val responseBody = if (stream != null) {
            BufferedReader(InputStreamReader(stream, "UTF-8")).use { it.readText() }
        } else {
            ""
        }

        conn.disconnect()
        return HttpResponse(responseCode, responseBody)
    }
}
