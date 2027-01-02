package com.frametune.optimizer

import android.app.ActivityManager
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val Obsidian = Color(0xFF070A12)
private val CardColor = Color(0xFF0D1422)
private val BorderColor = Color(0xFF20334F)
private val Cyan = Color(0xFF65D8FF)
private val Indigo = Color(0xFFA69BFF)
private val Ice = Color(0xFFF2F7FF)
private val Muted = Color(0xFF9AAFC9)
private const val PROFILE_PREFERENCES = "safe_gaming_profile"
private val profileSettings = listOf(
    "low_power",
    "window_animation_scale",
    "transition_animation_scale",
    "animator_duration_scale"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FrameTuneApp() }
    }
}

@Composable
private fun FrameTuneApp() {
    val appContext = LocalContext.current
    var page by remember { mutableStateOf("Resumen") }
    var status by remember { mutableStateOf("Listo. Conecta Shizuku para aplicar ajustes.") }
    var busy by remember { mutableStateOf(false) }
    var profileActive by remember {
        mutableStateOf(appContext.getSharedPreferences(PROFILE_PREFERENCES, 0).getBoolean("active", false))
    }
    val scope = rememberCoroutineScope()

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan, secondary = Indigo, background = Obsidian,
            surface = CardColor, onBackground = Ice, onSurface = Ice,
            surfaceVariant = Color(0xFF152238), onSurfaceVariant = Muted
        )
    ) {
        Scaffold(
            containerColor = Obsidian,
            bottomBar = {
                NavigationBar(
                    containerColor = CardColor,
                    tonalElevation = 0.dp
                ) {
                    listOf("Resumen", "Resolución", "Juegos", "Opciones").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Cyan,
                                selectedTextColor = Cyan,
                                indicatorColor = Color(0xFF173047),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            ),
                            icon = {
                                Icon(
                                    when (item) {
                                        "Resumen" -> Icons.Default.Dashboard
                                        "Resolución" -> Icons.Default.AspectRatio
                                        "Juegos" -> Icons.Default.SportsEsports
                                        else -> Icons.Default.Tune
                                    }, contentDescription = item
                                )
                            },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Obsidian, Color(0xFF0A1020), Obsidian)
                        )
                    )
                    .padding(padding)
                    .padding(horizontal = 18.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .background(
                                Brush.linearGradient(listOf(Cyan, Indigo)),
                                RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Obsidian)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("FrameTune", color = Ice, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("DEVICE PERFORMANCE LAB", color = Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.1f.sp)
                    }
                    AssistChip(
                        onClick = { status = ShizukuBridge.status(appContext) },
                        label = { Text(if (ShizukuBridge.hasPermission()) "Online" else "Shizuku") },
                        leadingIcon = { Icon(if (ShizukuBridge.hasPermission()) Icons.Default.CheckCircle else Icons.Default.Link, null) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0xFF111D30),
                            labelColor = if (ShizukuBridge.hasPermission()) Cyan else Muted,
                            leadingIconContentColor = if (ShizukuBridge.hasPermission()) Cyan else Muted
                        )
                    )
                }
                StatusCard(status, busy)
                Spacer(Modifier.height(12.dp))
                when (page) {
                    "Resumen" -> SummaryScreen(
                        profileActive = profileActive,
                        onProfileClick = {
                            scope.launch {
                                busy = true
                                val result = if (profileActive) {
                                    restoreSafeGamingProfile(appContext)
                                } else {
                                    applySafeGamingProfile(appContext)
                                }
                                profileActive = appContext.getSharedPreferences(PROFILE_PREFERENCES, 0)
                                    .getBoolean("active", false)
                                status = result
                                busy = false
                            }
                        },
                        onRun = { command ->
                            scope.launch {
                                busy = true
                                val result = ShizukuBridge.execute(command)
                                status = formatResult(result)
                                busy = false
                            }
                        },
                        onPermission = {
                            ShizukuBridge.requestPermission()
                            status = ShizukuBridge.status(appContext)
                        }
                    )
                    "Resolución" -> ResolutionScreen(
                        onRun = { command ->
                            scope.launch {
                                busy = true
                                status = formatResult(ShizukuBridge.execute(command))
                                busy = false
                            }
                        }
                    )
                    "Juegos" -> GamesScreen(
                        onRun = { command ->
                            scope.launch {
                                busy = true
                                status = formatResult(ShizukuBridge.execute(command))
                                busy = false
                            }
                        }
                    )
                    else -> OptionsScreen(
                        onRun = { command ->
                            scope.launch {
                                busy = true
                                status = formatResult(ShizukuBridge.execute(command))
                                busy = false
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun formatResult(result: ShellResult): String {
    val detail = listOf(result.stdout, result.stderr).filter { it.isNotBlank() }.joinToString("\n")
    return (if (result.success) "Correcto · código ${result.exitCode}" else "No se pudo aplicar · código ${result.exitCode}") +
        if (detail.isBlank()) "" else "\n$detail"
}

private suspend fun applySafeGamingProfile(context: android.content.Context): String {
    val preferences = context.getSharedPreferences(PROFILE_PREFERENCES, 0)
    if (preferences.getBoolean("active", false)) {
        return "El perfil ya está activo. Usa Restaurar para recuperar los valores previos."
    }

    val readResult = ShizukuBridge.execute(profileSettings.joinToString("; ") {
        "settings get global $it"
    })
    if (!readResult.success) return formatResult(readResult)

    val values = readResult.stdout.lines()
    if (values.size != profileSettings.size || values.withIndex().any { (index, value) ->
            value != "null" && if (index == 0) value !in setOf("0", "1") else {
                val number = value.toFloatOrNull()
                number == null || !number.isFinite() || number < 0f || number > 1000f
            }
        }) {
        return "No pude leer con seguridad los valores actuales. No se aplicó el perfil."
    }

    val editor = preferences.edit().putBoolean("active", true)
    profileSettings.forEachIndexed { index, key -> editor.putString(key, values[index]) }
    if (!editor.commit()) return "No se pudo guardar la copia de seguridad. No se aplicó el perfil."

    val command = listOf(
        "settings put global low_power 0",
        "settings put global window_animation_scale 0.5",
        "settings put global transition_animation_scale 0.5",
        "settings put global animator_duration_scale 0.5"
    ).joinToString(" && ")
    val result = ShizukuBridge.execute(command)
    return if (result.success) {
        "Perfil de juego seguro activo. Valores originales guardados para restaurarlos."
    } else {
        "El perfil se aplicó parcialmente o no se pudo completar. Usa Restaurar para recuperar los valores guardados.\n${formatResult(result)}"
    }
}

private suspend fun restoreSafeGamingProfile(context: android.content.Context): String {
    val preferences = context.getSharedPreferences(PROFILE_PREFERENCES, 0)
    if (!preferences.getBoolean("active", false)) return "No hay un perfil guardado para restaurar."

    val restoreCommands = profileSettings.map { key ->
        val value = preferences.getString(key, null)
            ?: return "Falta el valor original de $key. No se borró la copia de seguridad."
        if (value == "null") "settings delete global $key"
        else "settings put global $key $value"
    }
    val result = ShizukuBridge.execute(restoreCommands.joinToString(" && "))
    if (!result.success) return "No se pudo restaurar todo. La copia sigue guardada para volver a intentarlo.\n${formatResult(result)}"

    if (!preferences.edit().clear().commit()) {
        return "Valores restaurados, pero no se pudo limpiar el estado guardado de la app."
    }
    return "Valores originales restaurados correctamente."
}

@Composable
private fun StatusCard(status: String, busy: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101B2B)),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(34.dp)
                    .background(Color(0xFF19334A), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.Info, null, tint = Cyan, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text(if (busy) "APLICANDO AJUSTE" else "ESTADO DEL SISTEMA", color = Cyan, style = MaterialTheme.typography.labelSmall, letterSpacing = 0.8f.sp)
                Text(status, color = Muted, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
        }
    }
}

@Composable
private fun SummaryScreen(
    profileActive: Boolean,
    onProfileClick: () -> Unit,
    onRun: (String) -> Unit,
    onPermission: () -> Unit
) {
    val context = LocalContext.current
    val memoryInfo = remember {
        val manager = context.getSystemService(ActivityManager::class.java)
        ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
    }
    val memory = memoryInfo.totalMem / (1024.0 * 1024 * 1024)
    val brand = remember {
        val m = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        when {
            listOf("xiaomi", "poco", "redmi").any { m.contains(it) } -> "Xiaomi / POCO / Redmi"
            m.contains("samsung") -> "Samsung"
            m.contains("oppo") || m.contains("realme") -> "Realme / OPPO"
            m.contains("motorola") -> "Motorola"
            else -> Build.MANUFACTURER.ifBlank { "Genérico" }
        }
    }
    val recommendations = remember(memory, brand, Build.VERSION.SDK_INT) {
        buildList {
            if (memory <= 4.5) {
                add("RAM limitada (${String.format("%.1f", memory)} GB): cierra manualmente apps que no uses; evita limpiadores de RAM.")
            } else {
                add("RAM detectada: ${String.format("%.1f", memory)} GB. Android gestiona memoria; no hace falta forzar cierres en segundo plano.")
            }
            add(
                when {
                    brand.contains("Xiaomi") -> "Comprueba Game Turbo en Seguridad o en los ajustes del sistema; sus opciones varían por modelo."
                    brand == "Samsung" -> "Comprueba Game Booster / Game Plugins; el soporte y las opciones cambian según el modelo."
                    brand.contains("Realme") -> "Comprueba Game Space o las herramientas de juego del fabricante."
                    brand == "Motorola" -> "Comprueba Gametime y los ajustes de pantalla disponibles para tu modelo."
                    else -> "Comprueba si tu fabricante ofrece un modo de juego integrado para este modelo."
                }
            )
            add("Android ${Build.VERSION.RELEASE}: los modos de juego y límites de FPS dependen del sistema, el fabricante y cada juego.")
            add("Un refresco alto puede gastar más batería y no garantiza más FPS; usa el ajuste admitido por tu pantalla.")
        }
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { OverviewHero() }
        item {
            CardPanel {
                Text("Diagnóstico y recomendaciones", color = Cyan, fontWeight = FontWeight.Bold)
                recommendations.forEach { recommendation ->
                    Text("• $recommendation", color = Ice, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        item {
            SectionTitle("Tu dispositivo")
            InfoCard("Marca", brand)
            InfoCard("Modelo", "${Build.MANUFACTURER} ${Build.MODEL}")
            InfoCard("Memoria RAM", String.format("%.1f GB", memory))
            InfoCard("Android", "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
            InfoCard("FPS", "Estimado · depende del juego y del dispositivo")
            InfoCard("Temperatura", "Estimación no disponible sin sensor compatible")
            InfoCard("Reducción de píxeles", "Se calcula en la pantalla Resolución")
        }
        item {
            Button(onClick = onPermission, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Link, null)
                Spacer(Modifier.width(8.dp))
                Text("Conectar / pedir permiso de Shizuku")
            }
        }
        item { SectionTitle("Ajustes rápidos") }
        item {
            CardPanel {
                Text("Modo juego seguro", color = Ice, fontWeight = FontWeight.SemiBold)
                Text(
                    "Desactiva el ahorro de batería y ajusta animaciones a 0.5×. Guarda tus valores actuales para restaurarlos después. No modifica frecuencias de CPU/GPU ni garantiza más FPS.",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onProfileClick, modifier = Modifier.fillMaxWidth()) {
                    Text(if (profileActive) "Restaurar valores originales" else "Activar perfil seguro")
                }
            }
        }
        item { ActionButton("Activar recomendados", "Animaciones 0.5× y ajustes de red opcionales.", onRun = { onRun("settings put global window_animation_scale 0.5 && settings put global transition_animation_scale 0.5 && settings put global animator_duration_scale 0.5") }) }
        item { ActionButton("Equilibrado", "Restaura animaciones normales y no fuerza la CPU.", onRun = { onRun("settings put global window_animation_scale 1 && settings put global transition_animation_scale 1 && settings put global animator_duration_scale 1") }) }
        item { ActionButton("Desactivar todo (restauración básica)", "Restaura los ajustes que FrameTune controla de forma conocida.", onRun = { onRun(ResolutionScaler.restoreCommand() + " && settings put global window_animation_scale 1 && settings put global transition_animation_scale 1 && settings put global animator_duration_scale 1 && settings put global wifi_scan_always_enabled 1 && settings put global ble_scan_always_enabled 1 && settings put global mobile_data_always_on 1") }) }
        item {
            Text("Nota: Android y cada fabricante pueden ignorar algunos ajustes. La restauración básica no puede recuperar valores personalizados que existían antes de usar la app.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun OverviewHero() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.32f))
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF142C47), Color(0xFF17213C), Color(0xFF251D45))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Cyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "CONTROL TOTAL · AJUSTES REVERSIBLES",
                        color = Cyan,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.75f.sp
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Tu dispositivo.\nTus reglas.",
                    color = Ice,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 34.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Ajusta con precisión. Revierte cuando quieras.",
                    color = Color(0xFFC0D0E5),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, null, tint = Indigo, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sin trucos térmicos ni promesas de FPS", color = Color(0xFFD8DDF7), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ResolutionScreen(onRun: (String) -> Unit) {
    var selected by remember { mutableIntStateOf(0) }
    var scale by remember { mutableFloatStateOf(100f) }
    var refresh by remember { mutableStateOf("Auto") }
    val preset = ResolutionScaler.presets[selected]
    val value = ResolutionScaler.calculate(preset, scale.roundToInt())
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { SectionTitle("Resolución de pantalla") }
        item {
            CardPanel {
                Text("Resolución de referencia", color = Muted)
                ResolutionScaler.presets.forEachIndexed { index, item ->
                    Row(Modifier.fillMaxWidth().clickable { selected = index }.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected == index, onClick = { selected = index })
                        Text(item.label, color = Ice)
                    }
                }
            }
        }
        item {
            CardPanel {
                Text("Escala: ${scale.roundToInt()}%", color = Ice, fontWeight = FontWeight.SemiBold)
                Slider(value = scale, onValueChange = { scale = it }, valueRange = 50f..100f, steps = 49)
                Text("Resultado: ${value.width} × ${value.height} · densidad ${value.density}", color = Muted)
                Text("Reducción estimada de píxeles: ${value.pixelReductionPercent}%", color = Cyan)
            }
        }
        item {
            CardPanel {
                Text("Tasa de refresco", color = Ice)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Auto", "60", "90", "120").forEach { hz ->
                        FilterChip(selected = refresh == hz, onClick = { refresh = hz }, label = { Text(if (hz == "Auto") hz else "$hz Hz") })
                    }
                }
                Text("La tasa disponible depende de la pantalla y del fabricante.", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Button(
                onClick = {
                    val rate = if (refresh == "Auto") "settings delete system peak_refresh_rate && settings delete system min_refresh_rate"
                    else "settings put system peak_refresh_rate $refresh && settings put system min_refresh_rate $refresh"
                    onRun("${ResolutionScaler.applyCommand(value)} && $rate")
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Aplicar resolución") }
        }
        item {
            OutlinedButton(onClick = { onRun(ResolutionScaler.restoreCommand()) }, modifier = Modifier.fillMaxWidth()) {
                Text("Restaurar resolución original")
            }
        }
        item { Text("Consejo: si la pantalla se ve extraña, usa Restaurar resolución original. La escala de píxeles no garantiza más FPS.", color = Muted) }
    }
}

private data class GameApp(val label: String, val packageName: String)

@Composable
private fun GamesScreen(onRun: (String) -> Unit) {
    val context = LocalContext.current
    val apps = remember {
        context.packageManager.getInstalledApplications(0)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 && it.packageName != context.packageName }
            .map { GameApp(context.packageManager.getApplicationLabel(it).toString(), it.packageName) }
            .sortedBy { it.label.lowercase() }
    }
    var selected by remember { mutableStateOf<GameApp?>(null) }
    var factor by remember { mutableFloatStateOf(0.8f) }
    var mode by remember { mutableStateOf("2") }
    var fps by remember { mutableStateOf("60") }
    var angle by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { SectionTitle("Aplicaciones instaladas") }
        item { Text("Selecciona una app. Android puede ignorar los ajustes si el fabricante no los admite.", color = Muted) }
        items(apps) { app ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { selected = app },
                colors = CardDefaults.cardColors(containerColor = if (selected == app) Color(0xFF14263A) else CardColor),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected == app) Cyan else BorderColor)
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Apps, null, tint = Cyan)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(app.label, color = Ice, fontWeight = FontWeight.SemiBold)
                        Text(app.packageName, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    if (selected == app) Icon(Icons.Default.CheckCircle, null, tint = Cyan)
                }
            }
        }
        if (selected != null) {
            item {
                CardPanel {
                    Text("Ajustes para ${selected!!.label}", color = Ice, fontWeight = FontWeight.Bold)
                    Text("Escala gráfica: ${(factor * 100).roundToInt()}%", color = Muted)
                    Slider(value = factor, onValueChange = { factor = it }, valueRange = 0.3f..1f)
                    Text("Modo de juego", color = Ice)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("2" to "Rendimiento", "1" to "Normal", "3" to "Ahorro").forEach { (v, label) ->
                            FilterChip(selected = mode == v, onClick = { mode = v }, label = { Text(label) })
                        }
                    }
                    Text("Límite de FPS", color = Ice)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("24", "30", "45", "60", "0").forEach { v ->
                            FilterChip(selected = fps == v, onClick = { fps = v }, label = { Text(if (v == "0") "Libre" else v) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Usar ANGLE", Modifier.weight(1f), color = Ice)
                        Switch(checked = angle, onCheckedChange = { angle = it })
                    }
                    Button(onClick = {
                        val pkg = selected!!.packageName
                        val fpsValue = if (fps == "0") "0" else fps
                        val angleValue = if (angle) "angle" else "GLES"
                        val factorText = String.format(java.util.Locale.US, "%.2f", factor)
                        val overlayMode = if (mode == "2") "2" else mode
                        onRun("cmd game mode $mode $pkg; cmd game downscale $factorText $pkg; device_config put game_overlay $pkg mode=$overlayMode,downscaleFactor=$factorText,fps=$fpsValue,angle=$angleValue; cmd package compile -m speed-profile $pkg")
                    }, modifier = Modifier.fillMaxWidth()) { Text("Aplicar a esta app") }
                    OutlinedButton(onClick = {
                        val pkg = selected!!.packageName
                        onRun("cmd game mode 1 $pkg; cmd game downscale 1.0 $pkg; device_config delete game_overlay $pkg")
                    }, modifier = Modifier.fillMaxWidth()) { Text("Quitar ajustes de esta app") }
                }
            }
        }
    }
}

@Composable
private fun OptionsScreen(onRun: (String) -> Unit) {
    val enabled = remember { mutableStateMapOf<String, Boolean>() }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { SectionTitle("Ajustes individuales") }
        TweaksCatalog.categories.forEach { category ->
            item {
                CardPanel {
                    Text(category, color = Cyan, fontWeight = FontWeight.Bold)
                    val categoryItems = TweaksCatalog.items.filter { it.category == category }
                    categoryItems.forEach { tweak ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(vertical = 7.dp)) {
                                Text(tweak.title, color = Ice)
                                Text(tweak.description, color = Muted, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = enabled[tweak.id] == true,
                                onCheckedChange = { checked ->
                                    enabled[tweak.id] = checked
                                    onRun(if (checked) tweak.commandOn else tweak.commandOff)
                                }
                            )
                        }
                    }
                    if (categoryItems.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                val turnOn = categoryItems.any { enabled[it.id] != true }
                                categoryItems.forEach { enabled[it.id] = turnOn }
                                onRun(categoryItems.joinToString(" && ") { if (turnOn) it.commandOn else it.commandOff })
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Alternar todo el grupo") }
                    }
                }
            }
        }
        item {
            CardPanel {
                Text("Temperatura y cuidado", color = Cyan, fontWeight = FontWeight.Bold)
                Text("Si el teléfono se calienta, pausa el juego, quita la funda si es seguro y evita cargarlo mientras juegas. Mantén el brillo en un nivel cómodo.", color = Ice)
                Text("FrameTune no desactiva Joyose ni otros controles térmicos: hacerlo puede elevar el riesgo de sobrecalentamiento.", color = Muted)
            }
        }
        item {
            CardPanel {
                Text("Ajustes que no recomendamos", color = Cyan, fontWeight = FontWeight.Bold)
                TweaksCatalog.myths.forEach { Text("• $it", color = Muted, modifier = Modifier.padding(vertical = 3.dp)) }
            }
        }
        item {
            CardPanel {
                Text("Protecciones", color = Cyan, fontWeight = FontWeight.Bold)
                TweaksCatalog.safetyNotes.forEach { Text("• $it", color = Muted, modifier = Modifier.padding(vertical = 3.dp)) }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Ice, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun InfoCard(label: String, value: String) {
    CardPanel {
        Text(label, color = Muted, style = MaterialTheme.typography.labelMedium)
        Text(value, color = Ice, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CardPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

@Composable
private fun ActionButton(title: String, subtitle: String, onRun: () -> Unit) {
    CardPanel {
        Text(title, color = Ice, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRun, modifier = Modifier.fillMaxWidth()) { Text("Aplicar") }
    }
}
