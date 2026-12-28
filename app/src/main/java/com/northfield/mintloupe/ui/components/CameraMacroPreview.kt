package com.northfield.mintloupe.ui.components

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun CameraMacroPreview(
    hasCameraPermission: Boolean,
    zoomLevel: Float,
    torchEnabled: Boolean,
    onCameraAvailabilityChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    if (!hasCameraPermission) {
        LaunchedEffect(Unit) { onCameraAvailabilityChanged(false) }
        Box(modifier = modifier.background(Color(0xFF0C100F)))
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner, hasCameraPermission) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var activeProvider: ProcessCameraProvider? = null
        var isDisposed = false

        providerFuture.addListener(
            {
                if (isDisposed) return@addListener
                runCatching {
                    val provider = providerFuture.get()
                    activeProvider = provider
                    val hasBackCamera = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                    if (!hasBackCamera) {
                        onCameraAvailabilityChanged(false)
                        return@runCatching
                    }
                    val preview = Preview.Builder().build().apply {
                        surfaceProvider = previewView.surfaceProvider
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    provider.unbindAll()
                    val cam = provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capture,
                    )
                    boundCamera = cam
                    onCameraAvailabilityChanged(true)
                }.onFailure {
                    onCameraAvailabilityChanged(false)
                }
            },
            executor,
        )

        onDispose {
            isDisposed = true
            runCatching { activeProvider?.unbindAll() }
            boundCamera = null
        }
    }

    LaunchedEffect(boundCamera, zoomLevel) {
        boundCamera?.let { cam ->
            val maxZoom = cam.cameraInfo.zoomState.value?.maxZoomRatio ?: 8f
            val target = zoomLevel.coerceIn(1f, maxZoom)
            cam.cameraControl.setZoomRatio(target)
        }
    }

    LaunchedEffect(boundCamera, torchEnabled) {
        boundCamera?.let { cam ->
            if (cam.cameraInfo.hasFlashUnit()) {
                cam.cameraControl.enableTorch(torchEnabled)
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier.fillMaxSize(),
    )
}
