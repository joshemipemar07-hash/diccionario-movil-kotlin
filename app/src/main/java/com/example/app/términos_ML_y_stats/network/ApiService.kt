package com.example.app.network

import com.example.app.model.*
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// Interfaz con las rutas (endpoints) de la API REST que consume la aplicación móvil
interface ApiService {

    // --- AUTENTICACIÓN ---
    // Envía correo y contraseña para iniciar sesión y obtener el token JWT
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    // Registra un usuario nuevo con rol "cliente"
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    // Obtiene la lista de usuarios (requiere token de administrador en el backend)
    @GET("api/auth/users")
    suspend fun getUsers(
        @Header("Authorization") token: String
    ): Response<UsersListResponse>

    // Promueve a un usuario específico al rol de administrador usando su ID en la ruta
    @PATCH("api/auth/users/{id}/promote")
    suspend fun promoteToAdmin(
        @Header("Authorization") token: String,
        @Path("id") userId: String
    ): Response<PromoteResponse>

    // --- DICCIONARIO Y TÉRMINOS ---
    // Busca o lista términos con filtros opcionales de texto (q) y lenguaje
    @GET("api/terms")
    suspend fun searchTerms(
        @Header("Authorization") token: String,
        @Query("q") query: String? = null,
        @Query("language") language: String? = null
    ): Response<TermsListResponse>

    // Consulta únicamente los términos creados por el usuario autenticado
    @GET("api/terms/mine")
    suspend fun getMyTerms(
        @Header("Authorization") token: String
    ): Response<TermsListResponse>

    // Envía un término nuevo para guardarlo en MongoDB mediante transacción
    @POST("api/terms")
    suspend fun createTerm(
        @Header("Authorization") token: String,
        @Body body: CreateTermRequest
    ): Response<CreateTermResponse>

    // --- BÚSQUEDA INSTANTÁNEA CON IA ---
    // Solicita al backend una ficha generada con IA para el término y lenguaje consultados
    @POST("api/terms/ai-preview")
    suspend fun getAiPreview(
        @Header("Authorization") token: String,
        @Body body: AiPreviewRequest
    ): Response<AiPreviewResponse>

    // --- MACHINE LEARNING ---
    // Ejecuta el análisis de dificultad y obtiene recomendaciones según los registros del usuario
    @GET("api/terms/ml/analyze")
    suspend fun analyzeWithMl(
        @Header("Authorization") token: String
    ): Response<MlAnalysisResponse>

    // --- ESTADÍSTICAS ADMIN ---
    // Obtiene totales, gráfica por lenguaje y tabla por cliente para el panel de administración
    @GET("api/terms/admin/stats")
    suspend fun getAdminStats(
        @Header("Authorization") token: String
    ): Response<AdminStatsResponse>
}

// Objeto singleton que construye y expone la instancia de Retrofit lista para usarse
object ApiClient {
    // URL base del backend desplegado en Vercel (o http://10.0.2.2:3000/ si se probara en emulador local)
    private const val BASE_URL = "https://diccionario-backend1.vercel.app/"

    // Cliente HTTP con timeouts amplios (45s en lectura/escritura) para soportar respuestas de IA o cold start en Vercel
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    // Instancia perezosa (lazy) de ApiService configurada con Gson para convertir JSON automáticamente
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}