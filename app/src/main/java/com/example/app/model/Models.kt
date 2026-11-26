package com.example.app.model

// Datos seguros del usuario que regresa el backend (sin contraseña ni hash)
data class UserDto(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "cliente"
)

// Respuesta de login o registro
data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

// Cuerpo para iniciar sesión
data class LoginRequest(
    val email: String,
    val password: String
)

// Cuerpo para registrarse (el backend siempre asigna rol "cliente")
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

// Término del diccionario (Java, JavaScript, Kotlin o Python)
data class TermDto(
    val _id: String = "",
    val keyword: String = "",
    val language: String = "",
    val definition: String = "",
    val usagePurpose: String = "",
    val codeExample: String = "",
    val complexity: Int = 1
)

// Cuerpo para crear un nuevo término (dispara la transacción en MongoDB)
data class CreateTermRequest(
    val keyword: String,
    val language: String,
    val definition: String,
    val usagePurpose: String,
    val codeExample: String,
    val complexity: Int
)

data class TermsListResponse(
    val total: Int = 0,
    val terms: List<TermDto> = emptyList()
)

data class CreateTermResponse(
    val message: String? = null,
    val term: TermDto? = null
)

// Clases para búsqueda automática con IA
data class AiPreviewRequest(
    val query: String,
    val language: String
)

data class AiPreviewResponse(
    val suggestion: TermDto? = null
)

// Resultado de Machine Learning
data class MlPrediction(
    val nivelPredicho: String = "",
    val indiceCalculado: Double = 0.0,
    val totalMuestrasEntrenamiento: Int = 0
)

data class MlItemResult(
    val id: String = "",
    val keyword: String = "",
    val language: String = "",
    val complexity: Int = 1,
    val prediccionML: MlPrediction = MlPrediction()
)

data class MlAnalysisResponse(
    val message: String? = null,
    val resultados: List<MlItemResult> = emptyList(),
    val recomendaciones: List<TermDto> = emptyList()
)

// Datos del panel de administrador (gráfica + tabla + promover usuario)
data class LanguageStat(
    val language: String = "",
    val count: Int = 0
)

data class ClientStat(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val registrosValidos: Int = 0
)

data class AdminStatsResponse(
    val totalUsuariosValidos: Int = 0,
    val totalTerminosValidos: Int = 0,
    val graficaPorLenguaje: List<LanguageStat> = emptyList(),
    val tablaPorCliente: List<ClientStat> = emptyList()
)

data class UsersListResponse(
    val users: List<UserDto> = emptyList()
)

data class PromoteResponse(
    val message: String? = null,
    val user: UserDto? = null
)