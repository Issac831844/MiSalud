package com.issac831844.misalud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta de colores amigable e intuitiva (Consistente con tus wireframes)
val PrimaryBlue = Color(0xFF0284C7)
val LightBlueBg = Color(0xFFE0F2FE)
val DarkText = Color(0xFF0F172A)
val MutedText = Color(0xFF64748B)
val CardBg = Color(0xFFF8FAFC)
val BorderGray = Color(0xFFCBD5E1)
val SuccessGreen = Color(0xFF10B981)

// Modelo de datos del Medicamento
data class Medicamento(
    val id: Int,
    val nombre: String,
    val dosis: String,
    val hora: String,
    val periodo: String,
    val instruccion: String,
    val forma: String,
    val color: Color,
    var tomado: Boolean = false
)

// Rutas de navegación
enum class Pantalla {
    LOGIN, INICIO, REGISTRO_PASO_1, REGISTRO_PASO_2, ALERTA
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = PrimaryBlue,
                    background = Color.White,
                    surface = Color.White
                )
            ) {
                MiSaludApp()
            }
        }
    }
}

@Composable
fun MiSaludApp() {
    var pantallaActual by remember { mutableStateOf(Pantalla.LOGIN) }

    // Lista reactiva inicial con ejemplos
    val listaMedicamentos = remember {
        mutableStateListOf(
            Medicamento(1, "Paracetamol 500mg", "1 pastilla", "08:00 AM", "Mañana", "Con agua", "Pastilla", PrimaryBlue, true),
            Medicamento(2, "Gotas Oftálmicas", "2 gotas", "02:00 PM", "Tarde", "En ojo derecho", "Gotas", Color(0xFF0EA5E9), false),
            Medicamento(3, "Enalapril 10mg", "1 pastilla", "09:00 PM", "Noche", "Antes de dormir", "Pastilla", Color(0xFF8B5CF6), false)
        )
    }

    // Estados temporales para el flujo de Registro (Pasos 1 y 2)
    var tempNombre by remember { mutableStateOf("") }
    var tempForma by remember { mutableStateOf("Pastilla") }
    var tempDosis by remember { mutableStateOf("1") }
    var tempUnidad by remember { mutableStateOf("pastilla(s)") }
    var tempColor by remember { mutableStateOf(PrimaryBlue) }
    var medicamentoAlerta by remember { mutableStateOf<Medicamento?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        when (pantallaActual) {
            Pantalla.LOGIN -> PantallaLogin(
                onLoginSuccess = { pantallaActual = Pantalla.INICIO }
            )

            Pantalla.INICIO -> PantallaInicio(
                medicamentos = listaMedicamentos,
                onMarcarTomado = { med ->
                    val index = listaMedicamentos.indexOfFirst { it.id == med.id }
                    if (index != -1) {
                        listaMedicamentos[index] = med.copy(tomado = true)
                    }
                },
                onAbrirRegistro = {
                    tempNombre = ""
                    tempForma = "Pastilla"
                    tempDosis = "1"
                    pantallaActual = Pantalla.REGISTRO_PASO_1
                },
                onSimularAlerta = { med ->
                    medicamentoAlerta = med
                    pantallaActual = Pantalla.ALERTA
                }
            )

            Pantalla.REGISTRO_PASO_1 -> PantallaRegistroPaso1(
                nombre = tempNombre,
                onNombreChange = { tempNombre = it },
                formaSeleccionada = tempForma,
                onFormaChange = { tempForma = it },
                dosis = tempDosis,
                onDosisChange = { tempDosis = it },
                colorSeleccionado = tempColor,
                onColorChange = { tempColor = it },
                onCerrar = { pantallaActual = Pantalla.INICIO },
                onContinuar = { pantallaActual = Pantalla.REGISTRO_PASO_2 }
            )

            Pantalla.REGISTRO_PASO_2 -> PantallaRegistroPaso2(
                onVolver = { pantallaActual = Pantalla.REGISTRO_PASO_1 },
                onGuardar = { hora, instruccion ->
                    val nuevoMed = Medicamento(
                        id = listaMedicamentos.size + 1,
                        nombre = tempNombre.ifBlank { "Nuevo Medicamento" },
                        dosis = "$tempDosis $tempUnidad",
                        hora = hora,
                        periodo = "Programado",
                        instruccion = instruccion.ifBlank { "Seguir indicación médica" },
                        forma = tempForma,
                        color = tempColor,
                        tomado = false
                    )
                    listaMedicamentos.add(nuevoMed)
                    pantallaActual = Pantalla.INICIO
                }
            )

            Pantalla.ALERTA -> {
                val med = medicamentoAlerta ?: listaMedicamentos.first()
                PantallaAlerta(
                    medicamento = med,
                    onTomado = {
                        val index = listaMedicamentos.indexOfFirst { it.id == med.id }
                        if (index != -1) {
                            listaMedicamentos[index] = med.copy(tomado = true)
                        }
                        pantallaActual = Pantalla.INICIO
                    },
                    onPosponer = { pantallaActual = Pantalla.INICIO }
                )
            }
        }
    }
}

// PANTALLA 0: INICIO DE SESIÓN / BIENVENIDA
@Composable
fun PantallaLogin(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Encabezado ilustrativo
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(LightBlueBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Logo",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text("¡Bienvenido a Mi Salud!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Cuidar de tu medicación nunca fue tan fácil",
                fontSize = 14.sp,
                color = MutedText,
                textAlign = TextAlign.Center
            )
        }

        // Formulario
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("CORREO ELECTRÓNICO", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("ejemplo@correo.com", color = MutedText) },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MutedText) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("CONTRASEÑA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("••••••••", color = MutedText) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MutedText) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Mostrar contraseña"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                "¿Olvidaste tu contraseña?",
                color = PrimaryBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 8.dp)
                    .clickable { }
            )
        }

        // Acciones principales (Zona del pulgar)
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onLoginSuccess,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkText),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("INICIAR SESIÓN", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onLoginSuccess,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, BorderGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Entrar como invitado / Modo Demo", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MutedText)
            }
        }
    }
}

// PANTALLA 1: INICIO / HOY (VISTA PRINCIPAL)
@Composable
fun PantallaInicio(
    medicamentos: List<Medicamento>,
    onMarcarTomado: (Medicamento) -> Unit,
    onAbrirRegistro: () -> Unit,
    onSimularAlerta: (Medicamento) -> Unit
) {
    var tabSeleccionada by remember { mutableIntStateOf(0) }
    val completados = medicamentos.count { it.tomado }
    val total = medicamentos.size
    val progreso = if (total > 0) completados.toFloat() / total else 0f

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAbrirRegistro,
                containerColor = DarkText,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(62.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir medicamento", modifier = Modifier.size(30.dp))
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(
                    selected = tabSeleccionada == 0,
                    onClick = { tabSeleccionada = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Hoy") },
                    label = { Text("Hoy", fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 1,
                    onClick = { tabSeleccionada = 1 },
                    icon = { Icon(Icons.Default.Medication, contentDescription = "Medicinas") },
                    label = { Text("Medicinas") }
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 2,
                    onClick = { tabSeleccionada = 2 },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Historial") },
                    label = { Text("Historial") }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cabecera y Saludo
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("¡Hola, María!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkText)
                        Text("Martes, 1 de Diciembre", fontSize = 14.sp, color = MutedText)
                    }
                    // Botón de prueba rápida para disparar Pantalla de Alerta
                    val siguientePendiente = medicamentos.firstOrNull { !it.tomado }
                    if (siguientePendiente != null) {
                        FilledTonalButton(
                            onClick = { onSimularAlerta(siguientePendiente) },
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = LightBlueBg)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Probar Alarma", fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Card de Progreso Diario
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("PROGRESO DEL DÍA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MutedText)
                            Text("${(progreso * 100).toInt()}% ($completados de $total)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progreso },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = PrimaryBlue,
                            trackColor = BorderGray
                        )
                    }
                }
            }

            item {
                Text("PRÓXIMAS TOMAS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkText)
            }

            // Tarjetas de Medicamentos
            items(medicamentos) { med ->
                TarjetaMedicamento(
                    medicamento = med,
                    onTomar = { onMarcarTomado(med) },
                    onPosponer = { /* Lógica de posponer */ }
                )
            }

            item { Spacer(modifier = Modifier.height(70.dp)) }
        }
    }
}

@Composable
fun TarjetaMedicamento(
    medicamento: Medicamento,
    onTomar: () -> Unit,
    onPosponer: () -> Unit
) {
    val borderColor = if (medicamento.tomado) BorderGray else PrimaryBlue
    val bgColor = if (medicamento.tomado) CardBg else Color.White

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(if (medicamento.tomado) 1.dp else 2.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${medicamento.hora} • ${medicamento.periodo}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (medicamento.tomado) MutedText else PrimaryBlue
                )
                if (medicamento.tomado) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFDCFCE7)
                    ) {
                        Text(
                            "Tomado ✓",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(medicamento.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = obtenerIconoForma(medicamento.forma),
                        contentDescription = null,
                        tint = if (medicamento.tomado) MutedText else medicamento.color
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        medicamento.nombre,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (medicamento.tomado) MutedText else DarkText
                    )
                    Text(
                        "${medicamento.dosis} • ${medicamento.instruccion}",
                        fontSize = 13.sp,
                        color = MutedText
                    )
                }
            }

            // Botones Primario y Secundario si está pendiente
            if (!medicamento.tomado) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPosponer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderGray),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text("Posponer 10m", fontSize = 13.sp, color = MutedText, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onTomar,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkText),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(44.dp)
                    ) {
                        Text("TOMAR AHORA", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// PANTALLA 2: ALERTA / RECORDATORIO (PANTALLA COMPLETA)
@Composable
fun PantallaAlerta(
    medicamento: Medicamento,
    onTomado: () -> Unit,
    onPosponer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Cabecera de alarma
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(LightBlueBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Alarm, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(38.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(medicamento.hora, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Text("ES HORA DE TU MEDICAMENTO", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MutedText)
        }

        // Tarjeta visual del medicamento
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            border = BorderStroke(2.dp, BorderGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, BorderGray, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = obtenerIconoForma(medicamento.forma),
                        contentDescription = null,
                        tint = medicamento.color,
                        modifier = Modifier.size(52.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(medicamento.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Dosis: ${medicamento.dosis}", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = DarkText)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Nota: ${medicamento.instruccion}", fontSize = 14.sp, color = MutedText)
            }
        }

        // Botones gigantes en la zona del pulgar
        Column(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onTomado,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkText),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
            ) {
                Text("✔️  MARCAR COMO TOMADO", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onPosponer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, BorderGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("⏰ Posponer 10 minutos", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MutedText)
            }
        }
    }
}

// PANTALLA 3: REGISTRO - PASO 1 (DATOS DEL MEDICAMENTO)
@Composable
fun PantallaRegistroPaso1(
    nombre: String,
    onNombreChange: (String) -> Unit,
    formaSeleccionada: String,
    onFormaChange: (String) -> Unit,
    dosis: String,
    onDosisChange: (String) -> Unit,
    colorSeleccionado: Color,
    onColorChange: (Color) -> Unit,
    onCerrar: () -> Unit,
    onContinuar: () -> Unit
) {
    var avisoReposicion by remember { mutableStateOf(false) }
    val formas = listOf("Pastilla", "Cápsula", "Gotas", "Jarabe")
    val colores = listOf(Color(0xFFEF4444), PrimaryBlue, SuccessGreen, Color(0xFFF59E0B), Color(0xFF8B5CF6))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Cabecera
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCerrar) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MutedText)
                }
                Text(
                    "Paso 1 de 2: Medicamento",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // Nombre
            Column {
                Text("NOMBRE DEL MEDICAMENTO", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = nombre,
                    onValueChange = onNombreChange,
                    placeholder = { Text("Ej. Ibuprofeno, Amoxicilina...", color = MutedText) },
                    trailingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = "Escanear", tint = MutedText) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Forma o presentación (Grid 4x1)
            Column {
                Text("FORMA O PRESENTACIÓN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    formas.forEach { forma ->
                        val activo = forma == formaSeleccionada
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (activo) LightBlueBg else Color.White,
                            border = BorderStroke(if (activo) 2.dp else 1.dp, if (activo) PrimaryBlue else BorderGray),
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .clickable { onFormaChange(forma) }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = obtenerIconoForma(forma),
                                    contentDescription = forma,
                                    tint = if (activo) PrimaryBlue else MutedText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    forma,
                                    fontSize = 11.sp,
                                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                                    color = if (activo) PrimaryBlue else MutedText
                                )
                            }
                        }
                    }
                }
            }

            // Dosis por toma
            Column {
                Text("DOSIS POR TOMA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dosis,
                        onValueChange = onDosisChange,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = "pastilla(s)",
                        onValueChange = {},
                        readOnly = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }

            // Color del icono
            Column {
                Text("COLOR DEL ICONO", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    colores.forEach { color ->
                        val seleccionado = color == colorSeleccionado
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(if (seleccionado) 3.dp else 0.dp, DarkText, CircleShape)
                                .clickable { onColorChange(color) }
                        )
                    }
                }
            }

            // Switch de reposición
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Aviso de Reposición", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkText)
                        Text("Avisar cuando queden menos de 5 dosis", fontSize = 12.sp, color = MutedText)
                    }
                    Switch(checked = avisoReposicion, onCheckedChange = { avisoReposicion = it })
                }
            }
        }

        // Botón inferior
        Button(
            onClick = onContinuar,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DarkText),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
        ) {
            Text("Continuar a Horarios ➔", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// PANTALLA 4: REGISTRO - PASO 2 (HORARIOS Y RECORDATORIOS)
@Composable
fun PantallaRegistroPaso2(
    onVolver: () -> Unit,
    onGuardar: (String, String) -> Unit
) {
    var horaSeleccionada by remember { mutableStateOf("08:00 AM") }
    var instruccion by remember { mutableStateOf("") }
    val horariosRapidos = listOf("08:00 AM", "02:00 PM", "08:00 PM")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Cabecera
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Volver", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
                Text("Paso 2 de 2: Horarios", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
            }

            // Frecuencia
            Column {
                Text("¿CON QUÉ FRECUENCIA LO TOMAS?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = "Cada 8 horas (3 veces al día)",
                    onValueChange = {},
                    readOnly = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Selector de Primera Toma
            Column {
                Text("HORA DE LA PRIMERA TOMA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    horariosRapidos.forEach { hora ->
                        val activa = hora == horaSeleccionada
                        FilterChip(
                            selected = activa,
                            onClick = { horaSeleccionada = hora },
                            label = { Text(hora, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Tomas calculadas automáticamente
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("TOMAS PROGRAMADAS PARA HOY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                listOf("Toma 1: $horaSeleccionada (Mañana)", "Toma 2: 04:00 PM (Tarde)", "Toma 3: 12:00 AM (Noche)").forEach { toma ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CardBg,
                        border = BorderStroke(1.dp, BorderGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "⏰ $toma",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Instrucción adicional
            Column {
                Text("INSTRUCCIÓN O ALIMENTOS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = instruccion,
                    onValueChange = { instruccion = it },
                    placeholder = { Text("Ej. Tomar con abundante agua / después de comer", color = MutedText) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        // Botón final de guardar
        Button(
            onClick = { onGuardar(horaSeleccionada, instruccion) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DarkText),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
        ) {
            Text("✔️ GUARDAR MEDICAMENTO", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

fun obtenerIconoForma(forma: String): ImageVector {
    return when (forma) {
        "Gotas" -> Icons.Default.WaterDrop
        "Jarabe" -> Icons.Default.LocalDrink
        "Cápsula" -> Icons.Default.Vaccines
        else -> Icons.Default.Medication
    }
}