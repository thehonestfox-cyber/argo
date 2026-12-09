package it.argosoft.didup.famiglia.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.argosoft.didup.famiglia.data.DemoData
import it.argosoft.didup.famiglia.data.VoceBacheca
import it.argosoft.didup.famiglia.ui.components.AccentIcon
import it.argosoft.didup.famiglia.ui.components.AppIcons
import it.argosoft.didup.famiglia.ui.components.SectionHeader
import it.argosoft.didup.famiglia.ui.components.StatBlob
import it.argosoft.didup.famiglia.ui.components.StatusPill
import it.argosoft.didup.famiglia.ui.theme.BlobShape
import it.argosoft.didup.famiglia.ui.theme.BrandGreen
import it.argosoft.didup.famiglia.ui.theme.BrandRed
import it.argosoft.didup.famiglia.ui.theme.BrandSky
import it.argosoft.didup.famiglia.ui.theme.BrandTeal
import it.argosoft.didup.famiglia.ui.theme.BrandYellow
import java.util.Locale

@Composable
fun PanoramicaScreen(
    onOpen: (String) -> Unit,
    onLogoutShortcut: () -> Unit,
) {
    var mediaVisible by remember { mutableStateOf(true) }
    var fabOpen by remember { mutableStateOf(false) }
    val (assenze, ritardi, uscite) = DemoData.conteggiAppello()
    val media = DemoData.mediaGenerale()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 120.dp),
        ) {
            // Intestazione con studente
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = "Buongiorno, ${DemoData.studente.nome}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = DemoData.studente.iniziali,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Column {
                            Text(
                                text = DemoData.studente.nomeCompleto,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${DemoData.studente.classe} — ${DemoData.studente.istituto}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Appello: assenze / ritardi / uscite (icone appello dell'app originale)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatBlob(assenze.toString(), "Assenze", BrandRed, Modifier.weight(1f).clickable { onOpen("appello") })
                    StatBlob(ritardi.toString(), "Ritardi", BrandYellow, Modifier.weight(1f).clickable { onOpen("appello") })
                    StatBlob(uscite.toString(), "Uscite", BrandSky, Modifier.weight(1f).clickable { onOpen("appello") })
                }
            }

            // Media voti con privacy toggle (mostra/nascondi media — come nell'originale)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .clickable { onOpen("voti") },
                    shape = BlobShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AccentIcon(
                            icon = AppIcons.BarChart,
                            accent = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.background(Color.White.copy(alpha = 0.18f), CircleShape),
                            size = 48,
                        )
                        Spacer(Modifier.size(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Media voti",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            )
                            AnimatedVisibility(
                                visible = mediaVisible,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                Text(
                                    text = String.format(Locale.ITALY, "%.2f", media),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                            AnimatedVisibility(!mediaVisible) {
                                Text(
                                    text = "••••",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        TextButton2(onClick = { mediaVisible = !mediaVisible }) {
                            Text(
                                text = if (mediaVisible) "Nascondi" else "Mostra",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            item { SectionHeader("In evidenza", subtitle = "Le ultime novità dalla scuola") }

            // Bacheca in evidenza
            items(3) { index ->
                val voce = DemoData.bacheca[index]
                BachecaPreview(voce = voce, onClick = { onOpen("bacheca") })
            }

            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Accesso rapido")
            }

            // Griglia accesso rapido — le "macchie" colorate dell'app originale
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickCard("Compiti", AppIcons.ClipboardCheck, BrandTeal, Modifier.weight(1f)) { onOpen("compiti") }
                    QuickCard("Orario", AppIcons.Clock, BrandYellow, Modifier.weight(1f)) { onOpen("orario") }
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickCard("Note", AppIcons.Megaphone, BrandRed, Modifier.weight(1f)) { onOpen("note") }
                    QuickCard("Mensa", AppIcons.Bowl, BrandGreen, Modifier.weight(1f)) { onOpen("mensa") }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickCard("Ricevimento", AppIcons.School, BrandSky, Modifier.weight(1f)) { onOpen("ricevimento") }
                    QuickCard("Tasse", AppIcons.Receipt, BrandTeal, Modifier.weight(1f)) { onOpen("tasse") }
                }
            }
        }

        // FAB expressivo con azioni rapide
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedVisibility(visible = fabOpen, enter = fadeIn(), exit = fadeOut()) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MiniFabAction("Nuova prenotazione ricevimento") { onOpen("ricevimento") }
                    MiniFabAction("Vai ai compiti") { onOpen("compiti") }
                    MiniFabAction("Segnala assenza") { onLogoutShortcut() }
                }
            }
            val rotation by animateFloatAsState(
                targetValue = if (fabOpen) 45f else 0f,
                animationSpec = tween(240),
                label = "fabRotation",
            )
            FloatingActionButton(
                onClick = { fabOpen = !fabOpen },
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Azioni rapide",
                    modifier = Modifier.rotate(rotation),
                )
            }
        }
    }
}

@Composable
private fun MiniFabAction(label: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
            Text(
                text = label,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelMedium,
            )
        }
        SmallFloatingActionButton(onClick = onClick, shape = CircleShape) {
            Icon(Icons.Default.Add, contentDescription = label)
        }
    }
}

@Composable
private fun QuickCard(
    titolo: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.13f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentIcon(icon = icon, accent = accent)
            Text(text = titolo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BachecaPreview(voce: VoceBacheca, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable(onClick = onClick)
            .animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AccentIcon(icon = AppIcons.Megaphone, accent = BrandTeal)
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = voce.titolo, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(
                    text = voce.testo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!voce.presaVisione) {
                        StatusPill(
                            text = "Da leggere",
                            container = BrandYellow.copy(alpha = 0.25f),
                            content = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    StatusPill(
                        text = voce.data,
                        container = MaterialTheme.colorScheme.surfaceContainerHigh,
                        content = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// TextButton compatto senza import ciclici
@Composable
private fun TextButton2(onClick: () -> Unit, content: @Composable () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) { content() }
}
