package com.dam.aplicacionqr.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dam.aplicacionqr.model.UsuarioDNI
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRScreen(usuario: UsuarioDNI, onBack: () -> Unit) {
    val bitmapQR = remember { generarBitmapQR(usuario) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi DNI Digital", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Código QR Generado",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Escanea este código con la cámara de tu móvil para ver los datos",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier.padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bitmapQR.asImageBitmap(),
                        contentDescription = "Código QR",
                        modifier = Modifier.size(230.dp)
                    )
                }
            }
        }
    }
}

private fun generarBitmapQR(usuario: UsuarioDNI): Bitmap {
    val datos = buildString {
        appendLine("Nombre: ${usuario.nombreCompleto}")
        appendLine("DNI: ${usuario.dni}")
        appendLine("Fecha Nacimiento: ${usuario.fechaNacimiento}")
        appendLine("Dirección: ${usuario.direccion}")
    }

    val escritor = QRCodeWriter()
    val tamanio = 512
    val matrizBits = escritor.encode(datos, BarcodeFormat.QR_CODE, tamanio, tamanio)
    val pixeles = IntArray(tamanio * tamanio)

    for (fila in 0 until tamanio) {
        for (columna in 0 until tamanio) {
            pixeles[fila * tamanio + columna] = if (matrizBits[columna, fila]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }
    }

    val mapaBits = Bitmap.createBitmap(tamanio, tamanio, Bitmap.Config.RGB_565)
    mapaBits.setPixels(pixeles, 0, tamanio, 0, 0, tamanio, tamanio)
    return mapaBits
}

@Preview(showBackground = true)
@Composable
fun QRScreenPreview() {
    val usuario = UsuarioDNI("Daniel García López", "12345678Z", "15/03/1990", "Calle Mayor 45, 28001 Madrid")
    QRScreen(usuario = usuario, onBack = {})
}
