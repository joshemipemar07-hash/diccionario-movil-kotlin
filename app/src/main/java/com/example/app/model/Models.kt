// Paquete donde se agrupan los modelos de datos de la aplicación móvil
package com.example.app.model

// Datos seguros del usuario que regresa el backend (sin contraseña ni hash)
data class UserDto(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "cliente"
)

// Respuesta que devuelve el servidor al iniciar sesión o registrarse
data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

// Datos que envía la app al backend para iniciar sesión
data class LoginRequest(
    val email: String,
    val password: String
)

// Datos que envía la app para registrarse (el backend siempre asigna rol "cliente")
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

// Estructura de un término del diccionario (Java, JavaScript, Kotlin o Python)
data class TermDto(
    val _id: String = "",
    val keyword: String = "",
    val language: String = "",
    val definition: String = "",
    val usagePurpose: String = "",
    val codeExample: String = "",
    val complexity: Int = 1
)

// Datos que envía la app para guardar un nuevo término (dispara la transacción en MongoDB)
data class CreateTermRequest(
    val keyword: String,
    val language: String,
    val definition: String,
    val usagePurpose: String,
    val codeExample: String,
    val complexity: Int
)

// Respuesta al consultar una lista de términos y su total
data class TermsListResponse(
    val total: Int = 0,
    val terms: List<TermDto> = emptyList()
)

// Respuesta al crear un término nuevo
data class CreateTermResponse(
    val message: String? = null,
    val term: TermDto? = null
)

// Datos enviados para pedir una vista previa generada con IA
data class AiPreviewRequest(
    val query: String,
    val language: String
)

// Respuesta que trae la sugerencia generada por la IA
data class AiPreviewResponse(
    val suggestion: TermDto? = null
)

// Resultado de la predicción de Machine Learning para un término
data class MlPrediction(
    val nivelPredicho: String = "",
    val indiceCalculado: Double = 0.0,
    val totalMuestrasEntrenamiento: Int = 0
)

// Detalle de cada término evaluado por el modelo de Machine Learning
data class MlItemResult(
    val id: String = "",
    val keyword: String = "",
    val language: String = "",
    val complexity: Int = 1,
    val prediccionML: MlPrediction = MlPrediction()
)

// Respuesta completa del análisis de Machine Learning (resultados y recomendaciones)
data class MlAnalysisResponse(
    val message: String? = null,
    val resultados: List<MlItemResult> = emptyList(),
    val recomendaciones: List<TermDto> = emptyList()
)

// Cantidad de términos válidos por lenguaje (para construir la gráfica del admin)
data class LanguageStat(
    val language: String = "",
    val count: Int = 0
)

// Resumen de registros válidos por cada cliente (para la tabla del admin)
data class ClientStat(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val registrosValidos: Int = 0
)

// Respuesta general del panel de estadísticas para el administrador
data class AdminStatsResponse(
    val totalUsuariosValidos: Int = 0,
    val totalTerminosValidos: Int = 0,
    val graficaPorLenguaje: List<LanguageStat> = emptyList(),
    val tablaPorCliente: List<ClientStat> = emptyList()
)

// Respuesta con la lista de usuarios registrados
data class UsersListResponse(
    val users: List<UserDto> = emptyList()
)

// Respuesta al promover un cliente a administrador
data class PromoteResponse(
    val message: String? = null,
    val user: UserDto? = null
)