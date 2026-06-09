package com.dam.aplicacionqr.ui.screens

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.dam.aplicacionqr.model.UsuarioDNI
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onBack: () -> Unit,
    permisoConcedido: Boolean
) {
    val contexto = LocalContext.current
    var qrDetectado by remember { mutableStateOf(false) }
    var usuarioEscaneado by remember { mutableStateOf<UsuarioDNI?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear QR", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        if (permisoConcedido && usuarioEscaneado == null) {
            val futuroProveedorCamara = remember { ProcessCameraProvider.getInstance(contexto) }
            val ejecutor = remember { Executors.newSingleThreadExecutor() }
            val escanerBarcode = remember { BarcodeScanning.getClient() }

            DisposableEffect(Unit) {
                onDispose {
                    escanerBarcode.close()
                    ejecutor.shutdown()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AndroidView(
                    factory = { ctx ->
                        val vistaPreviaCamara = PreviewView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }

                        futuroProveedorCamara.addListener({
                            val proveedorCamara = futuroProveedorCamara.get()

                            val vistaPrevia = Preview.Builder()
                                .build()
                                .also { it.surfaceProvider = vistaPreviaCamara.surfaceProvider }

                            val analisisImagen = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also {
                                    it.setAnalyzer(ejecutor) { proxyImagen ->
                                        if (!qrDetectado) {
                                            proxyImagen.image?.let { imagen ->
                                                val imagenEntrada = InputImage.fromMediaImage(
                                                    imagen,
                                                    proxyImagen.imageInfo.rotationDegrees
                                                )
                                                escanerBarcode.process(imagenEntrada)
                                                    .addOnSuccessListener { codigos ->
                                                        for (codigo in codigos) {
                                                            codigo.rawValue?.let { valorCrudo ->
                                                                if (!qrDetectado) {
                                                                    qrDetectado = true
                                                                    try {
                                                                        val lineas = valorCrudo.lines()
                                                                            .filter { it.isNotBlank() }
                                                                        usuarioEscaneado = UsuarioDNI(
                                                                            lineas.getOrElse(0) { "" }
                                                                                .removePrefix("Nombre: "),
                                                                            lineas.getOrElse(1) { "" }
                                                                                .removePrefix("DNI: "),
                                                                            lineas.getOrElse(2) { "" }
                                                                                .removePrefix("Fecha Nacimiento: "),
                                                                            lineas.getOrElse(3) { "" }
                                                                                .removePrefix("Dirección: ")
                                                                        )
                                                                    } catch (_: Exception) {
                                                                        qrDetectado = false
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                    .addOnCompleteListener { proxyImagen.close() }
                                            } ?: proxyImagen.close()
                                        } else {
                                            proxyImagen.close()
                                        }
                                    }
                                }

                            proveedorCamara.unbindAll()
                            proveedorCamara.bindToLifecycle(
                                ctx as androidx.lifecycle.LifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                vistaPrevia,
                                analisisImagen
                            )
                        }, ContextCompat.getMainExecutor(ctx))

                        vistaPreviaCamara
                    },
                    modifier = Modifier.fillMaxSize()
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val esquina = 60.dp.toPx()
                    val anchoTrazo = 5.dp.toPx()
                    val margen = 80.dp.toPx()
                    val color = Color.White.copy(alpha = 0.8f)

                    drawPath(
                        path = Path().apply {
                            moveTo(margen, margen + esquina)
                            lineTo(margen, margen)
                            lineTo(margen + esquina, margen)
                        },
                        style = Stroke(width = anchoTrazo),
                        color = color
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(w - margen, margen + esquina)
                            lineTo(w - margen, margen)
                            lineTo(w - margen - esquina, margen)
                        },
                        style = Stroke(width = anchoTrazo),
                        color = color
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(margen, h - margen - esquina)
                            lineTo(margen, h - margen)
                            lineTo(margen + esquina, h - margen)
                        },
                        style = Stroke(width = anchoTrazo),
                        color = color
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(w - margen, h - margen - esquina)
                            lineTo(w - margen, h - margen)
                            lineTo(w - margen - esquina, h - margen)
                        },
                        style = Stroke(width = anchoTrazo),
                        color = color
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = "Apunta el código QR en el centro",
                        color = Color.White,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .background(
                                Color.Black.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        } else if (usuarioEscaneado != null) {
            usuarioEscaneado?.let { usuario ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            val rojoBandera = Color(0xFFC60B1E)
                            val amarilloBandera = Color(0xFFFFC100)

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(100.dp)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        MaterialTheme.colorScheme.primary,
                                                        MaterialTheme.colorScheme.primary.copy(
                                                            alpha = 0.7f
                                                        )
                                                    ),
                                                    start = Offset.Zero,
                                                    end = Offset.Infinite
                                                )
                                            )
                                    ) {
                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(top = 16.dp)
                                        ) {
                                            val anchoBarra = size.width / 20
                                            drawRect(
                                                color = rojoBandera,
                                                size = size.copy(height = 6.dp.toPx())
                                            )
                                            drawRect(
                                                color = amarilloBandera,
                                                topLeft = Offset(0f, 6.dp.toPx()),
                                                size = size.copy(height = 6.dp.toPx())
                                            )
                                            drawRect(
                                                color = rojoBandera,
                                                topLeft = Offset(0f, 12.dp.toPx()),
                                                size = size.copy(height = 6.dp.toPx())
                                            )
                                        }

                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 24.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "DOCUMENTO NACIONAL",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Light,
                                                letterSpacing = 3.sp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                                    .copy(alpha = 0.8f)
                                            )
                                            Text(
                                                text = "DE IDENTIDAD",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Light,
                                                letterSpacing = 3.sp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                                    .copy(alpha = 0.8f)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                MaterialTheme.colorScheme.surface
                                            )
                                            .padding(horizontal = 24.dp, vertical = 20.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(70.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(
                                                        MaterialTheme.colorScheme.primary.copy(
                                                            alpha = 0.08f
                                                        )
                                                    )
                                                    .border(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.primary.copy(
                                                            alpha = 0.15f
                                                        ),
                                                        RoundedCornerShape(16.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Person,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Column {
                                                Text(
                                                    text = usuario.dni,
                                                    fontSize = 26.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    letterSpacing = 2.sp
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = usuario.nombreCompleto,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.8f
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "DATOS PERSONALES",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            TarjetaDatoLectura(
                                icono = Icons.Filled.Person,
                                etiqueta = "Nombre y apellidos",
                                valor = usuario.nombreCompleto
                            )
                            TarjetaDatoLectura(
                                icono = Icons.Filled.Info,
                                etiqueta = "DNI",
                                valor = usuario.dni
                            )
                            TarjetaDatoLectura(
                                icono = Icons.Filled.DateRange,
                                etiqueta = "Fecha de Nacimiento",
                                valor = usuario.fechaNacimiento
                            )
                            TarjetaDatoLectura(
                                icono = Icons.Filled.Home,
                                etiqueta = "Dirección",
                                valor = usuario.direccion
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = "Volver",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Permiso de cámara no concedido",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TarjetaDatoLectura(
    icono: ImageVector,
    etiqueta: String,
    valor: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = etiqueta,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = valor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
