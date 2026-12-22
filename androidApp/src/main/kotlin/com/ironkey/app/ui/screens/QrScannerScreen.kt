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
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.toShape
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
import com.ironkey.app.ui.components.MorphButton
import com.ironkey.app.ui.components.ShapedIcon
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

private val ScannerSuccessGreen = Color(0xFF2EBD85)
private val OnScannerSuccess = Color(0xFF00210F)

/** How far the viewfinder sits above the vertical centre, leaving room for the controls. */
private val ViewfinderLift = 28.dp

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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
        FilledTonalIconButton(
            onClick = onBack,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.navigate_back),
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            shape = MaterialTheme.shapes.extraLargeIncreased,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ShapedIcon(iconRes = R.drawable.ic_qr_code_scanner, size = 96.dp)
                Text(
                    text = stringResource(R.string.camera_permission_title),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.camera_permission_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                MorphButton(
                    text = stringResource(R.string.grant_camera_permission),
                    onClick = onRequestPermission,
                    height = ButtonDefaults.MediumContainerHeight,
                    modifier = Modifier.fillMaxWidth(),
                )
                MorphButton(
                    text = stringResource(R.string.pick_image),
                    onClick = onPickImage,
                    iconRes = R.drawable.ic_photo_library,
                    height = ButtonDefaults.MediumContainerHeight,
                    colors = ButtonDefaults.filledTonalButtonColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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

    val successScale = remember { Animatable(0f) }
    val motion = MaterialTheme.motionScheme

    LaunchedEffect(scanSucceeded) {
        if (scanSucceeded) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            successScale.animateTo(
                targetValue = 1f,
                animationSpec = motion.defaultSpatialSpec(),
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
            modifier = Modifier.fillMaxSize(),
        )

        if (scanSucceeded) {
            Surface(
                shape = MaterialShapes.Cookie9Sided.toShape(),
                color = ScannerSuccessGreen,
                contentColor = OnScannerSuccess,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = -ViewfinderLift)
                    .size(88.dp)
                    .graphicsLayer {
                        scaleX = successScale.value
                        scaleY = successScale.value
                        rotationZ = (1f - successScale.value) * -90f
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.padding(20.dp),
                )
            }
        }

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
            FilledTonalIconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.navigate_back),
                )
            }

            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    text = stringResource(R.string.scanner_title),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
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
                enter = fadeIn(motion.defaultEffectsSpec()) + scaleIn(
                    initialScale = 0.85f,
                    animationSpec = motion.defaultSpatialSpec(),
                ),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = CircleShape,
                    color = ScannerSuccessGreen,
                    contentColor = OnScannerSuccess,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.scanner_success),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                        )
                    }
                }
            }

            if (!scanSucceeded) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.scanner_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                        if (!progressText.isNullOrBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Torch + Gallery floating toolbar
            HorizontalFloatingToolbar(
                expanded = true,
                colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
            ) {
                if (hasTorch) {
                    ToggleButton(
                        checked = torchEnabled,
                        onCheckedChange = { next ->
                            torchEnabled = next
                            camera?.cameraControl?.enableTorch(next)
                        },
                    ) {
                        Icon(
                            painter = painterResource(
                                if (torchEnabled) R.drawable.ic_flashlight_on else R.drawable.ic_flashlight_off,
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                        Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                        Text(
                            stringResource(
                                if (torchEnabled) R.string.scanner_torch_on else R.string.scanner_torch_off,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                MorphButton(
                    text = stringResource(R.string.scanner_gallery),
                    onClick = onPickImage,
                    iconRes = R.drawable.ic_photo_library,
                )
            }
        }
    }
}

@Composable
private fun ScannerViewfinderOverlay(
    scanSucceeded: Boolean,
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
        val top = (size.height - frameSide) / 2f - ViewfinderLift.toPx()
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
            // Success tint inside viewfinder; the check badge is composed on top
            drawRoundRect(
                color = ScannerSuccessGreen.copy(alpha = 0.16f),
                topLeft = rect.topLeft,
                size = rect.size,
                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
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
