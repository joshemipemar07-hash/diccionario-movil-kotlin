package com.example.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.model.*
import com.example.app.network.ApiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ViewModel principal que conserva el estado de la UI y ejecuta las peticiones a la API
class AppViewModel : ViewModel() {

    // --- ESTADO DE SESIÓN ---
    // Token JWT recibido del backend para autenticar las rutas protegidas
    var token by mutableStateOf("")
    // Datos del usuario autenticado actualmente (nombre, correo, rol)
    var currentUser by mutableStateOf<UserDto?>(null)
    // Indica si hay una operación de red o carga en curso
    var isLoading by mutableStateOf(false)
    // Mensaje retroalimentado en pantalla para el usuario
    var statusMessage by mutableStateOf("")
    // Define si statusMessage representa un error (rojo) o éxito (verde)
    var isError by mutableStateOf(false)

    // --- DATOS DE PANTALLAS ---
    // Lista general de términos filtrados del diccionario
    var termsList by mutableStateOf<List<TermDto>>(emptyList())
    // Lista de términos creados por el usuario que inició sesión
    var myTermsList by mutableStateOf<List<TermDto>>(emptyList())
    // Resultado completo del análisis de Machine Learning y recomendaciones
    var mlResponse by mutableStateOf<MlAnalysisResponse?>(null)
    // Estadísticas generales, gráfica por lenguaje y tabla por cliente para el admin
    var adminStats by mutableStateOf<AdminStatsResponse?>(null)
    // Lista de usuarios registrada en el sistema
    var usersList by mutableStateOf<List<UserDto>>(emptyList())

    // --- ESTADO DE IA INSTANTÁNEA AL BUSCAR ---
    // Ficha sugerida generada por la IA para el término buscado
    var aiSuggestion by mutableStateOf<TermDto?>(null)
    // Indica si la consulta de vista previa con IA está esperando respuesta
    var isAiLoading by mutableStateOf(false)
    // Referencia a la corrutina con retraso (debounce) para cancelar búsquedas anteriores si el usuario sigue escribiendo
    private var aiDebounceJob: Job? = null

    // Construye el encabezado Bearer token que espera el middleware del backend
    private fun bearerToken() = "Bearer $token"

    // 1. INICIAR SESIÓN
    fun login(email: String, password: String) {
        // Limpiamos espacios del correo y validamos formato y contraseña antes de llamar a la red
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            isError = true
            statusMessage = "Corrige el correo: ingresa un correo electrónico válido."
            return
        }
        if (password.isBlank()) {
            isError = true
            statusMessage = "Corrige la contraseña: este campo es obligatorio."
            return
        }

        // Lanzamos una corrutina ligada al ciclo de vida del ViewModel
        viewModelScope.launch {
            isLoading = true
            statusMessage = ""
            try {
                val res = ApiClient.api.login(LoginRequest(cleanEmail, password))
                if (res.isSuccessful && res.body()?.token != null) {
                    // Guardamos el token y el usuario en memoria y cargamos los términos iniciales
                    token = res.body()!!.token!!
                    currentUser = res.body()!!.user
                    isError = false
                    statusMessage = "Bienvenido, ${currentUser?.name}"
                    searchTerms("", "")
                } else {
                    isError = true
                    statusMessage = "Credenciales incorrectas o usuario inválido."
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error de conexión con el servidor: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // 2. REGISTRAR CLIENTE
    fun register(name: String, email: String, password: String) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()

        // Validamos longitud mínima del nombre, formato del correo y longitud de contraseña
        if (cleanName.length < 2) {
            isError = true
            statusMessage = "Corrige el nombre: debe tener al menos 2 caracteres."
            return
        }
        if (!cleanEmail.contains("@")) {
            isError = true
            statusMessage = "Corrige el correo: formato no válido."
            return
        }
        if (password.length < 6) {
            isError = true
            statusMessage = "Corrige la contraseña: mínimo 6 caracteres."
            return
        }

        viewModelScope.launch {
            isLoading = true
            try {
                val res = ApiClient.api.register(RegisterRequest(cleanName, cleanEmail, password))
                if (res.isSuccessful) {
                    isError = false
                    statusMessage = "Cuenta creada. Ya puedes iniciar sesión."
                } else {
                    isError = true
                    statusMessage = "No se pudo registrar (verifica si el correo ya existe)."
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error de red: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // 3. CERRAR SESIÓN
    fun logout() {
        // Cancelamos cualquier búsqueda pendiente de IA y limpiamos todo el estado de sesión y datos
        aiDebounceJob?.cancel()
        aiSuggestion = null
        isAiLoading = false
        token = ""
        currentUser = null
        termsList = emptyList()
        myTermsList = emptyList()
        mlResponse = null
        adminStats = null
        usersList = emptyList()
        statusMessage = ""
        isError = false
    }

    // 4. BUSCAR TÉRMINOS EN EL DICCIONARIO
    fun searchTerms(query: String, language: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                // Convertimos filtros vacíos o "Todos" en null para no enviar parámetros innecesarios
                val qParam = query.trim().ifEmpty { null }
                val langParam = if (language == "Todos" || language.isBlank()) null else language
                val res = ApiClient.api.searchTerms(bearerToken(), qParam, langParam)
                if (res.isSuccessful) {
                    termsList = res.body()?.terms ?: emptyList()
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error al buscar términos: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // 4B. BÚSQUEDA AUTOMÁTICA CON IA MIENTRAS SE ESCRIBE
    fun searchWithInstantAi(query: String, language: String) {
        // Primero filtramos los términos ya guardados en la base de datos
        searchTerms(query, language)
        // Cancelamos el temporizador anterior para esperar a que el usuario pause al escribir
        aiDebounceJob?.cancel()

        val clean = query.trim()
        if (clean.length < 2) {
            aiSuggestion = null
            isAiLoading = false
            return
        }

        // Esperamos 1.4 segundos antes de pedir la vista previa a la IA y evitar llamadas excesivas
        aiDebounceJob = viewModelScope.launch {
            delay(1400L)
            isAiLoading = true
            try {
                val langForAi = if (language == "Todos" || language.isBlank()) "Kotlin" else language
                val res = ApiClient.api.getAiPreview(
                    bearerToken(),
                    AiPreviewRequest(query = clean, language = langForAi)
                )
                if (res.isSuccessful) {
                    val suggestion = res.body()?.suggestion
                    aiSuggestion = suggestion
                    if (suggestion == null) {
                        isError = true
                        statusMessage = "La IA respondió vacío para '$clean'."
                    } else {
                        isError = false
                        statusMessage = ""
                    }
                } else {
                    aiSuggestion = null
                    isError = true
                    statusMessage = "Error IA (${res.code()}): revisa tu GEMINI_API_KEY o cuota."
                }
            } catch (e: Exception) {
                aiSuggestion = null
                isError = true
                statusMessage = "Error al consultar IA: ${e.message}"
            } finally {
                isAiLoading = false
            }
        }
    }

    // 4C. GUARDAR EN MONGODB LA FICHA GENERADA POR IA
    fun saveAiSuggestion() {
        // Tomamos la sugerencia actual y reutilizamos createTerm para guardarla con transacción
        val item = aiSuggestion ?: return
        createTerm(
            keyword = item.keyword,
            language = item.language,
            definition = item.definition,
            usagePurpose = item.usagePurpose,
            codeExample = item.codeExample,
            complexityText = item.complexity.toString()
        ) {
            aiSuggestion = null
        }
    }

    // 5. CONSULTAR MIS REGISTROS
    fun loadMyTerms() {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = ApiClient.api.getMyTerms(bearerToken())
                if (res.isSuccessful) {
                    myTermsList = res.body()?.terms ?: emptyList()
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error al cargar tus registros: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // 6. CAPTURAR NUEVO TÉRMINO (con validación en frontend + transacción en backend)
    fun createTerm(
        keyword: String,
        language: String,
        definition: String,
        usagePurpose: String,
        codeExample: String,
        complexityText: String,
        onSuccess: () -> Unit
    ) {
        val lenguajesValidos = listOf("Java", "JavaScript", "Kotlin", "Python")
        val complexityNum = complexityText.trim().toIntOrNull()

        // Validaciones previas en la app para dar retroalimentación inmediata si falta o sobra algo
        if (keyword.trim().isEmpty()) {
            isError = true
            statusMessage = "Corrige el término: la palabra clave es obligatoria."
            return
        }
        if (language !in lenguajesValidos) {
            isError = true
            statusMessage = "Corrige el lenguaje: elige Java, JavaScript, Kotlin o Python."
            return
        }
        if (definition.trim().isEmpty()) {
            isError = true
            statusMessage = "Corrige la definición: este campo es obligatorio."
            return
        }
        if (usagePurpose.trim().isEmpty()) {
            isError = true
            statusMessage = "Corrige el propósito: indica para qué se utiliza."
            return
        }
        if (codeExample.trim().isEmpty()) {
            isError = true
            statusMessage = "Corrige el ejemplo: escribe un ejemplo de código."
            return
        }
        if (complexityNum == null || complexityNum !in 1..5) {
            isError = true
            statusMessage = "Corrige la complejidad: debe ser un número entero del 1 al 5."
            return
        }

        viewModelScope.launch {
            isLoading = true
            try {
                val body = CreateTermRequest(
                    keyword = keyword.trim(),
                    language = language,
                    definition = definition.trim(),
                    usagePurpose = usagePurpose.trim(),
                    codeExample = codeExample.trim(),
                    complexity = complexityNum
                )
                val res = ApiClient.api.createTerm(bearerToken(), body)
                if (res.isSuccessful) {
                    isError = false
                    statusMessage = "Término guardado y almacenado correctamente."
                    // Refrescamos mis registros y el listado general tras guardar
                    loadMyTerms()
                    searchTerms("", "")
                    onSuccess()
                } else {
                    isError = true
                    statusMessage = "El servidor rechazó los datos (${res.code()})."
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error al guardar término: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // 7. MACHINE LEARNING
    fun runMachineLearning() {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = ApiClient.api.analyzeWithMl(bearerToken())
                if (res.isSuccessful) {
                    mlResponse = res.body()
                    isError = false
                } else {
                    isError = true
                    statusMessage = "No se pudo obtener el análisis de Machine Learning."
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error en Machine Learning: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // 8. PANEL DE ADMINISTRADOR
    fun loadAdminPanel() {
        viewModelScope.launch {
            isLoading = true
            try {
                // Consultamos tanto las estadísticas como la lista de usuarios para el panel admin
                val statsRes = ApiClient.api.getAdminStats(bearerToken())
                if (statsRes.isSuccessful) {
                    adminStats = statsRes.body()
                }
                val usersRes = ApiClient.api.getUsers(bearerToken())
                if (usersRes.isSuccessful) {
                    usersList = usersRes.body()?.users ?: emptyList()
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error al cargar panel admin: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // 9. PROMOVER USUARIO A ADMINISTRADOR
    fun promoteUser(userId: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = ApiClient.api.promoteToAdmin(bearerToken(), userId)
                if (res.isSuccessful) {
                    isError = false
                    statusMessage = "Usuario promovido a administrador. Tendrá acceso al volver a iniciar sesión."
                    // Recargamos el panel para reflejar el cambio de rol en la tabla
                    loadAdminPanel()
                } else {
                    isError = true
                    statusMessage = "No se pudo promover al usuario."
                }
            } catch (e: Exception) {
                isError = true
                statusMessage = "Error al promover: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}