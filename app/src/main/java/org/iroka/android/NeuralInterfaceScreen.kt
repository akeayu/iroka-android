package org.iroka.android

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executor

@Composable
internal fun NeuralInterfaceScreen() {
    val context = LocalContext.current
    val snapshot = remember(context) { readDeviceComputeSnapshot(context) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Neural I/O", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Local device interface. Camera and microphone start only after an explicit action and Android permission.",
            style = MaterialTheme.typography.bodyMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("DEVICE COMPUTE", style = MaterialTheme.typography.labelLarge)
                Text(snapshot.model, style = MaterialTheme.typography.titleMedium)
                Text("Logical CPU cores: ${snapshot.processorCount}")
                Text("App heap: ${snapshot.availableHeapMb} MB free / ${snapshot.maxHeapMb} MB max")
                Text("Device RAM available: ${snapshot.availableDeviceMemoryMb ?: "Unavailable"} MB")
                Text("Device RAM total: ${snapshot.totalDeviceMemoryMb ?: "Unavailable"} MB")
                Text(
                    "These are device/runtime measurements, not proof of neural inference or accelerator use.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        VoiceInputPanel()
        CameraVisionPanel()
        SensorMonitorPanel()
    }
}

@Composable
private fun VoiceInputPanel() {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var listening by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("No voice input captured.") }
    var status by remember { mutableStateOf("Microphone idle") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) listening = true else status = "Microphone permission denied"
    }

    DisposableEffect(listening) {
        var recognizer: SpeechRecognizer? = null
        if (listening) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                !SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            ) {
                status = "On-device speech recognition unavailable on this device"
                listening = false
            } else {
                val activeRecognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                recognizer = activeRecognizer
                activeRecognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: android.os.Bundle?) {
                        status = "Listening locally"
                    }
                    override fun onBeginningOfSpeech() {
                        status = "Voice detected"
                    }
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() {
                        status = "Processing on device"
                    }
                    override fun onError(error: Int) {
                        status = "Recognition ended (code $error)"
                        listening = false
                    }
                    override fun onResults(results: android.os.Bundle?) {
                        transcript = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?: "No speech result returned"
                        status = "Local recognition complete"
                        listening = false
                    }
                    override fun onPartialResults(partialResults: android.os.Bundle?) {
                        transcript = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?: transcript
                    }
                    override fun onEvent(eventType: Int, params: android.os.Bundle?) = Unit
                })
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                }
                activeRecognizer.startListening(intent)
            }
        }
        onDispose {
            recognizer?.cancel()
            recognizer?.destroy()
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("VOICE INPUT", style = MaterialTheme.typography.labelLarge)
            Text(status, color = MaterialTheme.colorScheme.secondary)
            Text(transcript, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (hasPermission) listening = true
                        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    enabled = !listening
                ) { Text(if (hasPermission) "Start listening" else "Allow microphone") }
                OutlinedButton(
                    onClick = { listening = false; status = "Microphone stopped" },
                    enabled = listening
                ) { Text("Stop") }
            }
            Text(
                "Uses Android's on-device recognizer only. There is no network-recognition fallback and no audio recording is saved by this screen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CameraVisionPanel() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var status by remember { mutableStateOf("Camera inactive") }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        status = if (granted) "Camera permission granted" else "Camera permission denied"
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(hasPermission, lifecycleOwner, previewView) {
        var provider: ProcessCameraProvider? = null
        if (hasPermission) {
            val future = ProcessCameraProvider.getInstance(context)
            val executor: Executor = ContextCompat.getMainExecutor(context)
            future.addListener({
                try {
                    val activeProvider = future.get()
                    provider = activeProvider
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    activeProvider.unbindAll()
                    activeProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                    status = "Live camera preview active"
                } catch (error: Exception) {
                    status = "Camera unavailable: ${error.javaClass.simpleName}"
                }
            }, executor)
        }
        onDispose { provider?.unbindAll() }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("CAMERA VISION", style = MaterialTheme.typography.labelLarge)
            Text(status, color = MaterialTheme.colorScheme.secondary)
            if (hasPermission) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                )
            } else {
                Text(
                    "Camera is off until you grant permission.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Allow camera")
                }
            }
            Text(
                "This phase provides a live local preview. Image understanding is not claimed until an approved on-device vision model is integrated.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SensorMonitorPanel() {
    val context = LocalContext.current
    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val readings = remember { mutableStateMapOf<String, String>() }
    val sensorTypes = listOf(
        Sensor.TYPE_ACCELEROMETER,
        Sensor.TYPE_GYROSCOPE,
        Sensor.TYPE_PROXIMITY,
        Sensor.TYPE_LIGHT,
        Sensor.TYPE_MAGNETIC_FIELD,
        Sensor.TYPE_ROTATION_VECTOR
    )
    val sensors = remember(sensorManager) {
        sensorTypes.mapNotNull { type -> sensorManager.getDefaultSensor(type) }
    }

    DisposableEffect(sensorManager, sensors) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                readings[event.sensor.name] = formatSensorValues(event.values)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensors.forEach { sensor ->
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SENSOR ARRAY", style = MaterialTheme.typography.labelLarge)
            Text(
                if (sensors.isEmpty()) "No supported sensors detected" else "${sensors.size} available sensor types",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            sensors.forEach { sensor ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(sensor.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        readings[sensor.name] ?: "Waiting for sensor data…",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Text(
                "Sensor listeners run only while this screen is composed and are unregistered when you leave it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
