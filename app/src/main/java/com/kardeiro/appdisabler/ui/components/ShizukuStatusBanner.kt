package com.kardeiro.appdisabler.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun ShizukuStatusBanner(
    isAvailable: Boolean,
    isPermissionGranted: Boolean,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit
) {
    val containerColor: Color
    val icon: ImageVector
    val title: String
    val message: String

    when {
        !isAvailable -> {
            containerColor = MaterialTheme.colorScheme.errorContainer
            icon = Icons.Default.Error
            title = "Shizuku não está rodando"
            message = "Instale o Shizuku pela Play Store e inicie-o via ADB wireless ou root. Depois toque em atualizar."
        }
        !isPermissionGranted -> {
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
            icon = Icons.Default.Error
            title = "Permissão não concedida"
            message = "O Shizuku está rodando, mas a permissão não foi concedida. Toque abaixo para solicitar."
        }
        else -> {
            containerColor = MaterialTheme.colorScheme.primaryContainer
            icon = Icons.Default.CheckCircle
            title = "Shizuku conectado"
            message = "Tudo pronto! Você pode ativar e desativar aplicativos."
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(message, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Atualizar")
                }
            }
            if (isAvailable && !isPermissionGranted) {
                TextButton(onClick = onRequestPermission) {
                    Text("Conceder permissão")
                }
            }
        }
    }
}
