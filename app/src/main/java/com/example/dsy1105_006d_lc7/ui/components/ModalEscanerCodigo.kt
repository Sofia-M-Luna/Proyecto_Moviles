package com.example.dsy1105_006d_lc7.ui.components

import androidx.compose.runtime.Composable
import com.example.dsy1105_006d_lc7.ui.components.qr.ModalLectorQr

/**
 * Componente modal de escáner de códigos de barra / QR automotriz.
 * Delega al motor unificado CameraX + Google ML Kit (ModalLectorQr) adaptado de camara2026.
 */
@Composable
fun ModalEscanerCodigo(
    onDismiss: () -> Unit,
    onCodeScanned: (String) -> Unit
) {
    ModalLectorQr(
        onDismiss = onDismiss,
        onQrCodeScanned = onCodeScanned
    )
}
