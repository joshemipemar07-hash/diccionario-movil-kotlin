package com.example.app.network

import com.example.app.model.*
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface ApiService {

    // --- AUTENTICACIÓN ---
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @GET("api/auth/users")
    suspend fun getUsers(
        @Header("Authorization") token: String
    ): Response<UsersListResponse>

    @PATCH("api/auth/users/{id}/promote")
    suspend fun promoteToAdmin(
        @Header("Authorization") token: String,
        @Path("id") userId: String
    ): Response<PromoteResponse>

    // --- DICCIONARIO Y TÉRMINOS ---
    @GET("api/terms")
    suspend fun searchTerms(
        @Header("Authorization") token: String,
        @Query("q") query: String? = null,
        @Query("language") language: String? = null
    ): Response<TermsListResponse>

    @GET("api/terms/mine")
    suspend fun getMyTerms(
        @Header("Authorization") token: String
    ): Response<TermsListResponse>

    @POST("api/terms")
    suspend fun createTerm(
        @Header("Authorization") token: String,
        @Body body: CreateTermRequest
    ): Response<CreateTermResponse>

    // --- BÚSQUEDA INSTANTÁNEA CON IA ---
    @POST("api/terms/ai-preview")
    suspend fun getAiPreview(
        @Header("Authorization") token: String,
        @Body body: AiPreviewRequest
    ): Response<AiPreviewResponse>

    // --- MACHINE LEARNING ---
    @GET("api/terms/ml/analyze")
    suspend fun analyzeWithMl(
        @Header("Authorization") token: String
    ): Response<MlAnalysisResponse>

    // --- ESTADÍSTICAS ADMIN ---
    @GET("api/terms/admin/stats")
    suspend fun getAdminStats(
        @Header("Authorization") token: String
    ): Response<AdminStatsResponse>
}

object ApiClient {
    // Cambia esta URL según dónde corra tu backend (emulador: http://10.0.2.2:3000/)
    private const val BASE_URL = "https://diccionario-backend1.vercel.app/"
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}