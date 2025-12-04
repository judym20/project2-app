package com.example.project2app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class CameraCaptureActivity : ComponentActivity() {

    private lateinit var imageCapture: ImageCapture

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // The camera UI handles starting itself
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CameraScreen()
                }
            }
        }

        requestPermission.launch(Manifest.permission.CAMERA)
    }

    // ----------------------------------------------------------
    //   CAMERA SCREEN UI
    // ----------------------------------------------------------
    @Composable
    fun CameraScreen() {
        val context = LocalContext.current
        var previewView by remember { mutableStateOf<PreviewView?>(null) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.BottomCenter
        ) {

            // Camera Preview filling entire screen
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).also { previewView = it }
                }
            )

            // --- SHUTTER BUTTON ---
            ShutterButton(
                modifier = Modifier
                    .padding(bottom = 40.dp),
                onClick = { takePhoto(context) }
            )
        }

        // Start camera once the preview view becomes available
        LaunchedEffect(previewView) {
            previewView?.let { startCamera(it) }
        }
    }

    // ----------------------------------------------------------
    //   CAMERA START
    // ----------------------------------------------------------
    private fun startCamera(previewView: PreviewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            imageCapture = ImageCapture.Builder()
                .setTargetRotation(previewView.display.rotation)
                .build()

            val selector = CameraSelector.DEFAULT_FRONT_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    selector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e("CAMERA", "Start camera failed", e)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    // ----------------------------------------------------------
    //   TAKE PHOTO
    // ----------------------------------------------------------
    private fun takePhoto(context: Context) {
        if (!::imageCapture.isInitialized) return

        val file = File(
            externalMediaDirs.firstOrNull(),
            "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("CAMERA", "Take photo failed", exc)
                }

                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                    val uri = Uri.fromFile(file)

                    // Prevent empty file (emulator bug)
                    if (file.length() == 0L) {
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            launchConfirm(uri, file.absolutePath)
                        }, 150)
                    } else {
                        launchConfirm(uri, file.absolutePath)
                    }
                }
            }
        )
    }

    private fun launchConfirm(uri: Uri, path: String) {
        val intent = Intent(this, ConfirmPhotoActivity::class.java)
        intent.putExtra("photoUri", uri.toString())
        intent.putExtra("photoPath", path)
        startActivity(intent)
    }
}

//////////////////////////////////////////////////////////////////
//   SHUTTER BUTTON COMPOSABLE (with subtle press animation)
//////////////////////////////////////////////////////////////////

@Composable
fun ShutterButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // smooth shrink animation
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = tween(120),
        label = ""
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(90.dp)
            .scale(scale)
            .clickable {
                pressed = true
                onClick()

                // instead of LaunchedEffect → use coroutine here
                scope.launch {
                    kotlinx.coroutines.delay(120)
                    pressed = false
                }
            }
    ) {
        // Outer ring
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(Color.Transparent)
                .border(
                    width = 6.dp,
                    color = Color.White,
                    shape = CircleShape
                )
        )

        // Middle ring
        Box(
            modifier = Modifier
                .size(74.dp)
                .border(
                    width = 6.dp,
                    color = Color.White,
                    shape = CircleShape
                )
        )

        // Inner filled shutter circle
        Box(
            modifier = Modifier
                .size(62.dp)
                .background(Color.White, CircleShape)
        )
    }
}