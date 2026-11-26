package com.example.app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app.model.TermDto
import com.example.app.viewmodel.AppViewModel

@Composable
fun AuthScreen(vm: AppViewModel) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Diccionario de Código",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Rincón del Aprendizaje • Java | JS | Kotlin | Python",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isRegisterMode) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (vm.statusMessage.isNotEmpty()) {
            Text(
                text = vm.statusMessage,
                color = if (vm.isError) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                if (isRegisterMode) {
                    vm.register(name, email, password)
                } else {
                    vm.login(email, password)
                }
            },
            enabled = !vm.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isRegisterMode) "Registrarme como Cliente" else "Iniciar Sesión")
        }

        TextButton(
            onClick = {
                isRegisterMode = !isRegisterMode
                vm.statusMessage = ""
            }
        ) {
            Text(
                if (isRegisterMode) "¿Ya tienes cuenta? Inicia sesión"
                else "¿No tienes cuenta? Regístrate aquí"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboardScreen(vm: AppViewModel) {
    val isAdmin = vm.currentUser?.role == "administrador"
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = if (isAdmin) {
        listOf("Diccionario", "Capturar", "ML", "Admin")
    } else {
        listOf("Diccionario", "Capturar", "ML")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Diccionario Código", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${vm.currentUser?.name} (${vm.currentUser?.role})",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { vm.logout() }) {
                        Text("Salir")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            vm.statusMessage = ""
                            when (index) {
                                0 -> vm.searchTerms("", "")
                                1 -> vm.loadMyTerms()
                                2 -> vm.runMachineLearning()
                                3 -> if (isAdmin) vm.loadAdminPanel()
                            }
                        },
                        text = { Text(title, fontSize = 13.sp) }
                    )
                }
            }

            if (vm.statusMessage.isNotEmpty()) {
                Text(
                    text = vm.statusMessage,
                    color = if (vm.isError) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            when (selectedTab) {
                0 -> DictionaryTab(vm)
                1 -> CaptureAndMineTab(vm)
                2 -> MachineLearningTab(vm)
                3 -> if (isAdmin) AdminPanelTab(vm)
            }
        }
    }
}

@Composable
fun DictionaryTab(vm: AppViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("Todos") }
    val languages = listOf("Todos", "Java", "JavaScript", "Kotlin", "Python")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                vm.searchWithInstantAi(searchQuery, selectedLang)
            },
            label = { Text("Escribe palabra o código (IA instantánea)...") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(languages) { lang ->
                FilterChip(
                    selected = selectedLang == lang,
                    onClick = {
                        selectedLang = lang
                        vm.searchWithInstantAi(searchQuery, selectedLang)
                    },
                    label = { Text(lang) }
                )
            }
        }

        if (vm.isAiLoading) {
            Text(
                text = "Generando definición, uso y ejemplo con IA...",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }

        vm.aiSuggestion?.let { suggestion ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Generado al instante con IA • ${suggestion.language} (Nivel ${suggestion.complexity})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = suggestion.keyword, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(text = "Definición: ${suggestion.definition}", fontSize = 13.sp)
                    Text(text = "Para qué sirve: ${suggestion.usagePurpose}", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color(0xFF1E1E1E),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = suggestion.codeExample,
                            color = Color(0xFFA5D6A7),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            vm.saveAiSuggestion()
                            searchQuery = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar en diccionario")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (vm.termsList.isEmpty()) {
            Text("No hay términos guardados que coincidan todavía.", color = Color.Gray)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vm.termsList) { term ->
                    TermCard(term)
                }
            }
        }
    }
}

@Composable
fun TermCard(term: TermDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(term.keyword, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                AssistChip(onClick = {}, label = { Text("${term.language} • Nivel ${term.complexity}") })
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Definición: ${term.definition}", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Para qué se usa: ${term.usagePurpose}", fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = Color(0xFF1E1E1E),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = term.codeExample,
                    color = Color(0xFFA5D6A7),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
fun CaptureAndMineTab(vm: AppViewModel) {
    var keyword by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("Kotlin") }
    var definition by remember { mutableStateOf("") }
    var usagePurpose by remember { mutableStateOf("") }
    var codeExample by remember { mutableStateOf("") }
    var complexity by remember { mutableStateOf("1") }

    val languages = listOf("Java", "JavaScript", "Kotlin", "Python")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Registrar nuevo término (manual)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it },
            label = { Text("Término o palabra clave (ej. fun, map, class)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text("Lenguaje:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(languages) { lang ->
                FilterChip(
                    selected = language == lang,
                    onClick = { language = lang },
                    label = { Text(lang) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = definition,
            onValueChange = { definition = it },
            label = { Text("Definición") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = usagePurpose,
            onValueChange = { usagePurpose = it },
            label = { Text("¿Para qué se utiliza?") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = codeExample,
            onValueChange = { codeExample = it },
            label = { Text("Ejemplo de código") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = complexity,
            onValueChange = { complexity = it },
            label = { Text("Complejidad (1 al 5)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                vm.createTerm(
                    keyword = keyword,
                    language = language,
                    definition = definition,
                    usagePurpose = usagePurpose,
                    codeExample = codeExample,
                    complexityText = complexity
                ) {
                    keyword = ""
                    definition = ""
                    usagePurpose = ""
                    codeExample = ""
                    complexity = "1"
                }
            },
            enabled = !vm.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar Término (Transacción)")
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(12.dp))

        Text("Mis registros (${vm.myTermsList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        vm.myTermsList.forEach { term ->
            TermCard(term)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun MachineLearningTab(vm: AppViewModel) {
    val ml = vm.mlResponse

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Clasificación Inteligente (Machine Learning)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(
            "El backend analiza tus registros y los datos válidos de la BD para clasificar dificultad y recomendar términos.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = { vm.runMachineLearning() }) {
            Text("Actualizar análisis ML")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (ml == null) {
            Text("Cargando resultados...")
        } else {
            if (ml.resultados.isEmpty()) {
                Text(ml.message ?: "Registra al menos un término para ver tu análisis.")
            } else {
                ml.resultados.forEach { item ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${item.keyword} (${item.language})", fontWeight = FontWeight.Bold)
                            Text("Nivel predicho por ML: ${item.prediccionML.nivelPredicho}")
                            Text(
                                "Índice: ${item.prediccionML.indiceCalculado} • Muestras entrenadas: ${item.prediccionML.totalMuestrasEntrenamiento}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            if (ml.recomendaciones.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Términos recomendados para ti:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                ml.recomendaciones.forEach { rec ->
                    TermCard(rec)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun AdminPanelTab(vm: AppViewModel) {
    val stats = vm.adminStats

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Panel de Administración", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        if (stats == null) {
            Text("Cargando estadísticas...")
            return
        }

        Text(
            "Usuarios válidos: ${stats.totalUsuariosValidos}  |  Términos válidos: ${stats.totalTerminosValidos}",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Gráfica: Términos por Lenguaje", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        val maxCount = (stats.graficaPorLenguaje.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                stats.graficaPorLenguaje.forEach { item ->
                    val fraction = item.count.toFloat() / maxCount.toFloat()
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.language, fontWeight = FontWeight.SemiBold)
                            Text("${item.count}")
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(Color(0xFFE0E0E0), RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                                    .height(16.dp)
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Tabla: Clientes y Registros Válidos", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Usuario / Correo", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f))
                    Text("Reg.", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f))
                    Text("Rol / Acción", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                stats.tablaPorCliente.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(row.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(row.email, fontSize = 11.sp, color = Color.Gray)
                        }
                        Text(
                            text = "${row.registrosValidos}",
                            modifier = Modifier.weight(0.5f),
                            fontWeight = FontWeight.Bold
                        )
                        Box(modifier = Modifier.weight(1.2f)) {
                            if (row.role == "cliente") {
                                OutlinedButton(
                                    onClick = { vm.promoteUser(row.userId) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Hacer Admin", fontSize = 11.sp)
                                }
                            } else {
                                Text("Administrador", fontSize = 12.sp, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}