package it.argosoft.didup.famiglia.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.argosoft.didup.famiglia.data.DemoData
import it.argosoft.didup.famiglia.ui.components.AccentIcon
import it.argosoft.didup.famiglia.ui.components.AppIcons

/**
 * Profilo: dati dello studente, foto (evidenze: "profilo/camera-profilo.svg",
 * "profilo/gallery.svg", "profilo/edit.svg", "profilo/trash_foto_profilo.svg").
 */
@Composable
fun ProfiloScreen(onBack: () -> Unit, onLogout: () -> Unit) {
    DetailScaffold(titolo = "Profilo", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier.size(110.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    DemoData.studente.iniziali,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(DemoData.studente.nomeCompleto, style = MaterialTheme.typography.titleLarge)
            Text(
                "${DemoData.studente.classe} — ${DemoData.studente.istituto}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            // Azioni foto profilo
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FotoAction(icon = Icons.Default.Person, label = "Scatta") {}
                FotoAction(icon = AppIcons.FileText, label = "Galleria") {}
                FotoAction(icon = Icons.Default.Edit, label = "Modifica") {}
                FotoAction(icon = AppIcons.Logout, label = "Rimuovi") {}
            }

            Spacer(Modifier.height(24.dp))
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DatoRiga("Nome utente", "sofia.bianchi")
                    DatoRiga("Codice fiscale", "BNCSFA04C48F912X")
                    DatoRiga("Anno scolastico", "2026/2027")
                    DatoRiga("Classe", DemoData.studente.classe)
                    DatoRiga("Istituto", DemoData.studente.istituto)
                }
            }

            Spacer(Modifier.height(24.dp))
            ExtendedFloatingActionButton(
                onClick = onLogout,
                icon = { Icon(AppIcons.Logout, contentDescription = null) },
                text = { Text("Esci") },
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FotoAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AccentIcon(icon = icon, accent = MaterialTheme.colorScheme.primary, size = 52)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DatoRiga(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.4f))
    }
}
