package it.argosoft.didup.famiglia.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.argosoft.didup.famiglia.data.CategoriaMenu
import it.argosoft.didup.famiglia.data.DemoData
import it.argosoft.didup.famiglia.data.MenuVoce
import it.argosoft.didup.famiglia.ui.components.AccentIcon
import it.argosoft.didup.famiglia.ui.components.AppIcons

private fun iconFor(id: String): ImageVector = when (id) {
    "orario" -> AppIcons.Clock
    "voti_giornalieri", "voti_scrutinio" -> AppIcons.BarChart
    "pagella" -> AppIcons.ClipboardCheck
    "compiti" -> AppIcons.ClipboardCheck
    "bacheca", "bacheca_alunno", "comunicazioni", "promemoria_classe" -> AppIcons.Megaphone
    "note" -> AppIcons.BadgeCheck
    "condivisione_documenti", "documenti_alunno", "curriculum" -> AppIcons.FileText
    "tasse" -> AppIcons.Receipt
    "mensa" -> AppIcons.Bowl
    "ricevimento" -> AppIcons.School
    "calendario" -> AppIcons.Calendar
    "appello" -> AppIcons.ShieldPrivacy
    "profilo" -> AppIcons.Wallet
    "note_personali", "attivita_svolta" -> AppIcons.Filter
    else -> AppIcons.School
}

/**
 * Menu completo delle funzionalità (dalle icone "menu/" dell'APK originale),
 * raggruppato per categoria come nella struttura dell'app di Argo.
 */
@Composable
fun MenuScreen(onOpen: (String) -> Unit) {
    val voci = DemoData.menu
    val categorie = listOf(
        CategoriaMenu.DIDATTICA to "Didattica",
        CategoriaMenu.COMUNICAZIONE to "Comunicazione",
        CategoriaMenu.SERVIZI to "Servizi",
        CategoriaMenu.PERSONALE to "Area personale",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text("Menu", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Tutte le funzionalità di didUP Famiglia",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        categorie.forEach { (categoria, titolo) ->
            item {
                Text(
                    text = titolo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
            items(voci.filter { it.categoria == categoria }) { voce ->
                MenuRow(voce = voce, onClick = { onOpen(voce.id) })
            }
        }
    }
}

@Composable
private fun MenuRow(voce: MenuVoce, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AccentIcon(icon = iconFor(voce.id), accent = voce.coloreAccento)
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(voce.titolo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    voce.sottotitolo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!voce.disponibile) {
                Text(
                    "In arrivo",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}

/**
 * Schermata generica per le voci di menu senza dettaglio dedicato.
 */
@Composable
fun PlaceholderScreen(titolo: String, onBack: () -> Unit) {
    DetailScaffold(titolo = titolo, onBack = onBack) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(32.dp),
            ) {
                AccentIcon(icon = AppIcons.School, accent = MaterialTheme.colorScheme.primary, size = 72)
                Text(titolo, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Questa sezione riproduce la struttura dell'app originale.\nI dati dimostrativi sono disponibili nelle sezioni principali.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}
