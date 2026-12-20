package com.ironkey.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.ironkey.app.R
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

enum class QrScanOutcome {
    COMPLETED,
    CONTINUE_BATCH,
    IGNORED,
}

private val ScannerSuccessGreen = Color(0xFF2EBD85)

@Composable
fun QrScannerScreen(
    onQrDetected: (String) -> QrScanOutcome,
    onSuccessAnimationFinished: () -> Unit,
    onPickImage: () -> Unit,
    onBack: () -> Unit,
    progressText: String? = null,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        if (!hasCameraPermission) {
            CameraPermissionPrompt(
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onPickImage = onPickImage,
                onBack = onBack,
            )
        } else {
            CameraQrScannerContent(
                onQrDetected = onQrDetected,
                onSuccessAnimationFinished = onSuccessAnimationFinished,
                onPickImage = onPickImage,
                onBack = onBack,
                progressText = progressText,
            )
        }
    }
}

@Composable
private fun CameraPermissionPrompt(
    onRequestPermission: () -> Unit,
    onPickImage: () -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.navigate_back),
            )
        }

        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_qr_code_scanner),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.camera_permission_title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.camera_permission_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onRequestPermission,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.grant_camera_permission))
                }
                FilledTonalButton(
                    onClick = onPickImage,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_photo_library),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.pick_image))
                }
            }
        }
    }
}

@Composable
private fun CameraQrScannerContent(
    onQrDetected: (String) -> QrScanOutcome,
    onSuccessAnimationFinished: () -> Unit,
    onPickImage: () -> Unit,
    onBack: () -> Unit,
    progressText: String?,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val lastResult = remember { AtomicReference<String?>(null) }
    val lastResultAt = remember { AtomicLong(0L) }

    var camera by remember { mutableStateOf<Camera?>(null) }
    var hasTorch by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var scanSucceeded by remember { mutableStateOf(false) }
    var batchPulseCount by remember { mutableIntStateOf(0) }

    val checkmarkProgress = remember { Animatable(0f) }

    LaunchedEffect(scanSucceeded) {
        if (scanSucceeded) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            checkmarkProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
            )
            delay(260L)
            onSuccessAnimationFinished()
        }
    }

    LaunchedEffect(batchPulseCount) {
        if (batchPulseCount > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            camera?.cameraControl?.enableTorch(false)
            analyzerExecutor.shutdown()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                    {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().apply {
                            surfaceProvider = previewView.surfaceProvider
                        }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .apply {
                                setAnalyzer(analyzerExecutor) { proxy ->
                                    if (!scanSucceeded) {
                                        val text = decodeQrFromImageProxy(proxy)
                                        val now = System.currentTimeMillis()
                                        if (text != null &&
                                            (text != lastResult.get() || now - lastResultAt.get() > 1_800L)
                                        ) {
                                            lastResult.set(text)
                                            lastResultAt.set(now)
                                            previewView.post {
                                                when (onQrDetected(text)) {
                                                    QrScanOutcome.COMPLETED -> scanSucceeded = true
                                                    QrScanOutcome.CONTINUE_BATCH -> batchPulseCount += 1
                                                    QrScanOutcome.IGNORED -> Unit
                                                }
                                            }
                                        }
                                    }
                                    proxy.close()
                                }
                            }
                        cameraProvider.unbindAll()
                        val bound = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            analysis,
                        )
                        camera = bound
                        hasTorch = bound.cameraInfo.hasFlashUnit()
                    },
                    ContextCompat.getMainExecutor(ctx),
                )
                previewView
            },
        )

        ScannerViewfinderOverlay(
            scanSucceeded = scanSucceeded,
            checkmarkProgress = checkmarkProgress.value,
            modifier = Modifier.fillMaxSize(),
        )

        // Top floating M3 bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.52f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.navigate_back),
                        tint = Color.White,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.52f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            ) {
                Text(
                    text = stringResource(R.string.scanner_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }

            Spacer(modifier = Modifier.size(48.dp))
        }

        // Bottom floating M3 status & controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AnimatedVisibility(
                visible = scanSucceeded,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.85f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                ),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = CircleShape,
                    color = ScannerSuccessGreen,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.scanner_success),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }

            if (!scanSucceeded) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.58f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.scanner_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                        )
                        if (!progressText.isNullOrBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Torch + Gallery floating M3 pill toolbar
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (hasTorch) {
                        FilledTonalButton(
                            onClick = {
                                val next = !torchEnabled
                                torchEnabled = next
                                camera?.cameraControl?.enableTorch(next)
                            },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (torchEnabled) R.drawable.ic_flashlight_on else R.drawable.ic_flashlight_off,
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    if (torchEnabled) R.string.scanner_torch_on else R.string.scanner_torch_off,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onPickImage,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_photo_library),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.scanner_gallery),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerViewfinderOverlay(
    scanSucceeded: Boolean,
    checkmarkProgress: Float,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "scanner")
    val scanLineFraction by infinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scanLine",
    )
    val bracketBreath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bracketBreath",
    )

    val accentColor by animateColorAsState(
        targetValue = if (scanSucceeded) ScannerSuccessGreen else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = 240),
        label = "scannerAccent",
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        },
    ) {
        val frameSide = (minOf(size.width, size.height) * 0.70f).coerceAtMost(284.dp.toPx())
        val left = (size.width - frameSide) / 2f
        val top = (size.height - frameSide) / 2f - 28.dp.toPx()
        val rect = Rect(left, top, left + frameSide, top + frameSide)
        val cornerRadius = 28.dp.toPx()

        // Dimmed scrim outside the viewfinder
        drawRect(color = Color.Black.copy(alpha = 0.64f))

        // Highlighted transparent rounded-square cutout
        drawRoundRect(
            color = Color.Transparent,
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            blendMode = BlendMode.Clear,
        )

        // Subtle rim glow around viewfinder
        drawRoundRect(
            color = accentColor.copy(alpha = if (scanSucceeded) 0.75f else 0.28f),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = if (scanSucceeded) 3.dp.toPx() else 1.5.dp.toPx()),
        )

        // Animated corner brackets
        val insetOffset = if (scanSucceeded) 0f else (bracketBreath * 3.dp.toPx())
        drawCornerBrackets(
            rect = rect.inflate(insetOffset),
            cornerRadius = cornerRadius,
            color = accentColor,
            strokeWidth = 4.dp.toPx(),
            armLength = 26.dp.toPx(),
        )

        // Animated scan line while actively scanning
        if (!scanSucceeded) {
            val lineY = rect.top + rect.height * scanLineFraction
            val horizontalPad = 14.dp.toPx()
            val beamHeight = 28.dp.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentColor.copy(alpha = 0.28f),
                        accentColor.copy(alpha = 0.04f),
                    ),
                    startY = lineY - beamHeight,
                    endY = lineY + 4.dp.toPx(),
                ),
                topLeft = Offset(rect.left + horizontalPad, lineY - beamHeight),
                size = Size(rect.width - horizontalPad * 2, beamHeight + 4.dp.toPx()),
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentColor,
                        Color.White.copy(alpha = 0.9f),
                        accentColor,
                        Color.Transparent,
                    ),
                    startX = rect.left + horizontalPad,
                    endX = rect.right - horizontalPad,
                ),
                start = Offset(rect.left + horizontalPad, lineY),
                end = Offset(rect.right - horizontalPad, lineY),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        } else {
            // Success tint & animated checkmark inside viewfinder
            drawRoundRect(
                color = ScannerSuccessGreen.copy(alpha = 0.16f),
                topLeft = rect.topLeft,
                size = rect.size,
                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            )
            drawSuccessBadge(
                center = rect.center,
                radius = 36.dp.toPx(),
                progress = checkmarkProgress,
            )
        }
    }
}

private fun DrawScope.drawCornerBrackets(
    rect: Rect,
    cornerRadius: Float,
    color: Color,
    strokeWidth: Float,
    armLength: Float,
) {
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val r = cornerRadius
    val corners = listOf(
        // Top-left
        Path().apply {
            moveTo(rect.left, rect.top + r + armLength)
            lineTo(rect.left, rect.top + r)
            quadraticTo(rect.left, rect.top, rect.left + r, rect.top)
            lineTo(rect.left + r + armLength, rect.top)
        },
        // Top-right
        Path().apply {
            moveTo(rect.right - r - armLength, rect.top)
            lineTo(rect.right - r, rect.top)
            quadraticTo(rect.right, rect.top, rect.right, rect.top + r)
            lineTo(rect.right, rect.top + r + armLength)
        },
        // Bottom-right
        Path().apply {
            moveTo(rect.right, rect.bottom - r - armLength)
            lineTo(rect.right, rect.bottom - r)
            quadraticTo(rect.right, rect.bottom, rect.right - r, rect.bottom)
            lineTo(rect.right - r - armLength, rect.bottom)
        },
        // Bottom-left
        Path().apply {
            moveTo(rect.left + r + armLength, rect.bottom)
            lineTo(rect.left + r, rect.bottom)
            quadraticTo(rect.left, rect.bottom, rect.left, rect.bottom - r)
            lineTo(rect.left, rect.bottom - r - armLength)
        },
    )
    corners.forEach { path ->
        drawPath(path = path, color = color, style = stroke)
    }
}

private fun DrawScope.drawSuccessBadge(
    center: Offset,
    radius: Float,
    progress: Float,
) {
    val badgeScale = (0.6f + 0.4f * progress).coerceIn(0f, 1f)
    drawCircle(
        color = ScannerSuccessGreen,
        radius = radius * badgeScale,
        center = center,
    )
    val p1 = Offset(center.x - radius * 0.36f, center.y + radius * 0.02f)
    val p2 = Offset(center.x - radius * 0.08f, center.y + radius * 0.30f)
    val p3 = Offset(center.x + radius * 0.40f, center.y - radius * 0.24f)

    val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val firstSeg = (progress / 0.45f).coerceIn(0f, 1f)
    val secondSeg = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
    if (firstSeg > 0f) {
        val mid = Offset(
            p1.x + (p2.x - p1.x) * firstSeg,
            p1.y + (p2.y - p1.y) * firstSeg,
        )
        drawLine(color = Color.White, start = p1, end = mid, strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
    if (secondSeg > 0f) {
        val end = Offset(
            p2.x + (p3.x - p2.x) * secondSeg,
            p2.y + (p3.y - p2.y) * secondSeg,
        )
        drawLine(color = Color.White, start = p2, end = end, strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

private val qrReader = MultiFormatReader().apply {
    setHints(
        mapOf(
            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
            DecodeHintType.TRY_HARDER to true,
        ),
    )
}

private fun decodeQrFromImageProxy(proxy: ImageProxy): String? {
    val plane = proxy.planes.firstOrNull() ?: return null
    val width = proxy.width
    val height = proxy.height
    val rowStride = plane.rowStride
    val buffer = plane.buffer
    val data = ByteArray(width * height)
    if (rowStride == width) {
        buffer.get(data, 0, data.size)
    } else {
        val row = ByteArray(rowStride)
        for (y in 0 until height) {
            val remaining = buffer.remaining()
            if (remaining <= 0) break
            val toRead = minOf(rowStride, remaining)
            buffer.get(row, 0, toRead)
            row.copyInto(data, destinationOffset = y * width, startIndex = 0, endIndex = minOf(width, toRead))
        }
    }
    val source = PlanarYUVLuminanceSource(data, width, height, 0, 0, width, height, false)
    return runCatching {
        qrReader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    }.also {
        qrReader.reset()
    }.getOrNull()
}

fun decodeQrFromBitmap(bitmap: Bitmap): String? {
    val width = bitmap.width
    val height = bitmap.height
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
    val source = RGBLuminanceSource(width, height, pixels)
    return runCatching {
        qrReader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    }.also {
        qrReader.reset()
    }.getOrNull()
}
