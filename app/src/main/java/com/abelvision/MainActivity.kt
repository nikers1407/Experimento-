package com.abelvision

import android.net.Uri
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import androidx.core.content.ContextCompat
import com.abelvision.capture.ScreenCaptureService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    private val capturePermission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                action = ScreenCaptureService.ACTION_START
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, result.data)
            }
            ContextCompat.startForegroundService(this, serviceIntent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { AbelVisionApp() } }
    }
}

enum class EngineMode { CLASSIC, LOCAL_AI, BOTH }

data class VisionSettings(
    val detectionSensitivity: Float = 55f,
    val confidence: Float = 60f,
    val trackingSmoothness: Float = 50f,
    val persistence: Float = 65f,
    val motionFilter: Float = 50f,
    val minObjectSize: Float = 15f
)

class VisionViewModel : ViewModel() {
    var mode by mutableStateOf(EngineMode.BOTH)
    var settings by mutableStateOf(VisionSettings())
    var selectedVideo by mutableStateOf<Uri?>(null)
    var status by mutableStateOf("Selecciona una grabación para analizar.")
    var overlayPreview by mutableStateOf(true)
    fun update(transform: (VisionSettings) -> VisionSettings) { settings = transform(settings) }
}

@Composable
fun AbelVisionApp(vm: VisionViewModel = viewModel()) {
    val context = LocalContext.current
    val capturePermission = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val serviceIntent = Intent(context, ScreenCaptureService::class.java).apply {
                action = ScreenCaptureService.ACTION_START
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, result.data)
            }
            ContextCompat.startForegroundService(context, serviceIntent)
            vm.status = "Captura de pantalla autorizada e iniciada."
        } else {
            vm.status = "Captura cancelada: no se concedió permiso."
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        vm.selectedVideo = uri
        vm.status = if (uri == null) "No se seleccionó ningún archivo." else "Archivo cargado. Motor de análisis listo para integrar."
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF090D14)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("ABEL VISION", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF65D6C2))
            Text("Computer vision • Local research build 0.1.0", color = Color.LightGray)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151E2A))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FUENTE DE ANÁLISIS", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { picker.launch(arrayOf("video/*", "image/*")) }) {
                        Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("Abrir vídeo o imagen")
                    }
                    Text(vm.selectedVideo?.lastPathSegment ?: "Ningún archivo seleccionado", color = Color.LightGray)
                    Text(vm.status, color = Color(0xFF65D6C2))
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151E2A))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CAPTURA DE PANTALLA EN TIEMPO REAL", color = Color.White,
                        style = MaterialTheme.typography.titleMedium)
                    Text("Android pedirá autorización antes de capturar. Esta función analiza fotogramas; no mueve la mira ni genera toques.",
                        color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Button(onClick = {
                        val manager = context.getSystemService(android.content.Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                        capturePermission.launch(manager.createScreenCaptureIntent())
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Autorizar e iniciar captura")
                    }
                    OutlinedButton(onClick = {
                        context.startService(Intent(context, ScreenCaptureService::class.java).apply {
                            action = ScreenCaptureService.ACTION_STOP
                        })
                        vm.status = "Solicitud de detener captura enviada."
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Detener captura")
                    }
                }
            }
        }
        item {
            Text("MOTOR DE VISIÓN", color = Color.White, style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Clásico", "IA local", "Ambos").forEachIndexed { i, label ->
                    SegmentedButton(
                        selected = vm.mode.ordinal == i,
                        onClick = { vm.mode = EngineMode.entries[i] },
                        shape = SegmentedButtonDefaults.itemShape(i, 3)
                    ) { Text(label) }
                }
            }
            Text("Clásico: movimiento/flujo óptico. IA: detector ONNX local (requiere modelo compatible).",
                color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
        }
        item {
            Text("PANEL FLOTANTE DE PREVISUALIZACIÓN", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Mostrar retícula de análisis", color = Color.White, modifier = Modifier.weight(1f))
                Switch(checked = vm.overlayPreview, onCheckedChange = { vm.overlayPreview = it })
            }
            if (vm.overlayPreview) {
                Canvas(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFF101925), RoundedCornerShape(12.dp))) {
                    val w = size.width; val h = size.height
                    drawRect(Color(0xFF65D6C2), topLeft = Offset(w*.22f,h*.20f), size = Size(w*.26f,h*.48f), style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                    drawLine(Color(0xFF65D6C2), Offset(w*.35f,h*.44f), Offset(w*.72f,h*.44f), 1.dp.toPx())
                }
                Text("Vista demostrativa: la retícula no representa detecciones reales.", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }
        item {
            Text("PARÁMETROS 0–100", color = Color.White, style = MaterialTheme.typography.titleMedium)
            SettingSlider("Sensibilidad de detección", vm.settings.detectionSensitivity) { v -> vm.update { it.copy(detectionSensitivity=v) } }
            SettingSlider("Confianza mínima", vm.settings.confidence) { v -> vm.update { it.copy(confidence=v) } }
            SettingSlider("Suavizado de seguimiento", vm.settings.trackingSmoothness) { v -> vm.update { it.copy(trackingSmoothness=v) } }
            SettingSlider("Persistencia", vm.settings.persistence) { v -> vm.update { it.copy(persistence=v) } }
            SettingSlider("Filtro de movimiento", vm.settings.motionFilter) { v -> vm.update { it.copy(motionFilter=v) } }
            SettingSlider("Tamaño mínimo", vm.settings.minObjectSize) { v -> vm.update { it.copy(minObjectSize=v) } }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151E2A))) {
                Column(Modifier.padding(16.dp)) {
                    Text("ESTADO DEL PROYECTO", color = Color.White)
                    Text("Interfaz Android: implementada", color = Color(0xFF65D6C2))
                    Text("Importación SAF: implementada", color = Color(0xFF65D6C2))
                    Text("Detector ONNX: integración pendiente", color = Color(0xFFFFC66D))
                    Text("Seguimiento real: pendiente de integrar el motor de vídeo", color = Color(0xFFFFC66D))
                    Text("Sin control de apuntado, automatización de entrada ni interacción con partidas.",
                        color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun SettingSlider(label: String, value: Float, onValue: (Float) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color.White, modifier = Modifier.weight(1f))
            Text("${value.toInt()}%", color = Color(0xFF65D6C2))
        }
        Slider(value = value, onValueChange = onValue, valueRange = 0f..100f)
    }
}
