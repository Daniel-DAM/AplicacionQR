package com.dam.aplicacionqr.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dam.aplicacionqr.model.UsuarioDNI
import com.dam.aplicacionqr.ui.theme.CardWhite
import com.dam.aplicacionqr.ui.theme.TextSecondary
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(onGenerarQR: (UsuarioDNI) -> Unit, onEscanear: () -> Unit) {
    val datosAleatorios = remember { generarDatosAleatorios() }
    var nombre by remember { mutableStateOf(datosAleatorios.primero) }
    var dni by remember { mutableStateOf(datosAleatorios.segundo) }
    var fechaNac by remember { mutableStateOf(datosAleatorios.tercero) }
    var direccion by remember { mutableStateOf(datosAleatorios.cuarto) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi DNI Digital", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Editar Datos",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Modifica tus datos personales",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(24.dp))

                TarjetaCampo(
                    icono = Icons.Filled.Person,
                    etiqueta = "Nombre y apellidos",
                    valor = nombre,
                    alCambiar = { nombre = it },
                    capitalizacion = KeyboardCapitalization.Words
                )
                Spacer(modifier = Modifier.height(12.dp))
                TarjetaCampo(
                    icono = Icons.Filled.Info,
                    etiqueta = "DNI",
                    valor = dni,
                    alCambiar = { dni = it },
                    unaLinea = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                TarjetaCampo(
                    icono = Icons.Filled.DateRange,
                    etiqueta = "Fecha de Nacimiento",
                    valor = fechaNac,
                    alCambiar = { fechaNac = it },
                    unaLinea = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                TarjetaCampo(
                    icono = Icons.Filled.Place,
                    etiqueta = "Dirección",
                    valor = direccion,
                    alCambiar = { direccion = it },
                    lineasMin = 2
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onGenerarQR(UsuarioDNI(nombre, dni, fechaNac, direccion)) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(text = "Generar QR", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onEscanear,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(text = "Escanear QR", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TarjetaCampo(
    icono: ImageVector,
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    unaLinea: Boolean = false,
    lineasMin: Int = 1,
    capitalizacion: KeyboardCapitalization = KeyboardCapitalization.None
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.Top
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
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedTextField(
                value = valor,
                onValueChange = alCambiar,
                label = { Text(etiqueta, fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
                singleLine = unaLinea,
                minLines = lineasMin,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = capitalizacion
                )
            )
        }
    }
}

private fun generarDatosAleatorios(): Cuarteto<String, String, String, String> {
    val nombres = listOf(
        "Carlos", "María", "José", "Ana", "Antonio", "Laura", "Manuel", "Isabel",
        "Javier", "Sara", "Francisco", "Elena", "David", "Carmen", "Miguel", "Cristina"
    )
    val apellidos = listOf(
        "García", "Martínez", "López", "Fernández", "González", "Rodríguez",
        "Sánchez", "Pérez", "Ruiz", "Díaz", "Alonso", "Jiménez", "Moreno", "Muñoz"
    )
    val calles = listOf(
        "Calle Mayor", "Calle Gran Vía", "Calle Alcalá", "Avenida Diagonal",
        "Calle Serrano", "Paseo de la Castellana", "Calle Velázquez",
        "Avenida de la Constitución", "Rambla de Cataluña", "Calle San Miguel"
    )
    val ciudades = listOf(
        "28001 Madrid", "08001 Barcelona", "41001 Sevilla", "46001 Valencia",
        "50001 Zaragoza", "29001 Málaga", "30001 Murcia", "35001 Las Palmas"
    )

    val aleatorio = Random
    val nombreCompleto = "${nombres.random(aleatorio)} ${apellidos.random(aleatorio)} ${apellidos.random(aleatorio)}"

    val dniNum = (10000000 + aleatorio.nextInt(80000000)).toString()
    val letras = "TRWAGMYFPDXBNJZSQVHLCKE"
    val letra = letras[dniNum.toInt() % 23]
    val dni = "$dniNum$letra"

    val dia = (1 + aleatorio.nextInt(28)).toString().padStart(2, '0')
    val mes = (1 + aleatorio.nextInt(12)).toString().padStart(2, '0')
    val anio = (1950 + aleatorio.nextInt(50)).toString()
    val fechaNac = "$dia/$mes/$anio"

    val direccion = "${calles.random(aleatorio)} ${aleatorio.nextInt(100)}, ${ciudades.random(aleatorio)}"

    return Cuarteto(nombreCompleto, dni, fechaNac, direccion)
}

private data class Cuarteto<A, B, C, D>(val primero: A, val segundo: B, val tercero: C, val cuarto: D)

@Preview(showBackground = true)
@Composable
fun EditorScreenPreview() {
    EditorScreen(onGenerarQR = {}, onEscanear = {})
}
