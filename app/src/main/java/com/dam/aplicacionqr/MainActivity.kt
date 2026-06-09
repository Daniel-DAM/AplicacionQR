package com.dam.aplicacionqr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.dam.aplicacionqr.model.UsuarioDNI
import com.dam.aplicacionqr.ui.screens.EditorScreen
import com.dam.aplicacionqr.ui.screens.QRScreen
import com.dam.aplicacionqr.ui.screens.ScannerScreen
import com.dam.aplicacionqr.ui.theme.AplicacionQRTheme

private enum class Pantalla {
    EDITOR, QR, ESCANER
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AplicacionQRTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    var pantallaActual by remember { mutableStateOf(Pantalla.EDITOR) }
                    var usuario by remember {
                        mutableStateOf(
                            UsuarioDNI(
                                "Daniel García López",
                                "12345678Z",
                                "15/03/1990",
                                "Calle Mayor 45, 28001 Madrid"
                            )
                        )
                    }
                    var permisoCamara by remember { mutableStateOf(false) }

                    val lanzadorPermiso = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { concedido ->
                        permisoCamara = concedido
                        if (concedido) {
                            pantallaActual = Pantalla.ESCANER
                        }
                    }

                    when (pantallaActual) {
                        Pantalla.EDITOR -> EditorScreen(
                            onGenerarQR = { editado ->
                                usuario = editado
                                pantallaActual = Pantalla.QR
                            },
                            onEscanear = {
                                if (permisoCamara) {
                                    pantallaActual = Pantalla.ESCANER
                                } else {
                                    lanzadorPermiso.launch(android.Manifest.permission.CAMERA)
                                }
                            }
                        )

                        Pantalla.QR -> QRScreen(
                            usuario = usuario,
                            onBack = { pantallaActual = Pantalla.EDITOR }
                        )

                        Pantalla.ESCANER -> ScannerScreen(
                            onBack = { pantallaActual = Pantalla.EDITOR },
                            permisoConcedido = permisoCamara
                        )
                    }
                }
            }
        }
    }
}
