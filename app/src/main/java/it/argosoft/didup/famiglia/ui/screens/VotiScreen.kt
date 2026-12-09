package it.argosoft.didup.famiglia.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.argosoft.didup.famiglia.data.DemoData
import it.argosoft.didup.famiglia.data.Materia
import it.argosoft.didup.famiglia.ui.components.AccentIcon
import it.argosoft.didup.famiglia.ui.components.AppIcons
import it.argosoft.didup.famiglia.ui.components.StatusPill
import it.argosoft.didup.famiglia.ui.theme.BrandGreen
import it.argosoft.didup.famiglia.ui.theme.BrandRed
import it.argosoft.didup.famiglia.ui.theme.BrandTeal
import it.argosoft.didup.famiglia.ui.theme.BrandYellow
import java.util.Locale

/**
 * Voti giornalieri / scrutinio con grafico dell'andamento
 * (evidenze: "voti/", "grafico-voti", "voti-giornalieri", "voti-scrutinio" nell'APK).
 */
@Composable
fun VotiScreen(onBack: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val materie = DemoData.materie

    DetailScaffold(titolo = "Voti", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    SegmentedButton(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text("Giornalieri") }
                    SegmentedButton(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) { Text("Scrutinio") }
                }
            }

            if (tab == 0) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Andamento generale", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(12.dp))
                            GradeChart(
                                values = materie.mapNotNull { it.media }.map { it.toFloat() },
                                lineColor = BrandTeal,
                                modifier = Modifier.fillMaxWidth().height(140.dp),
                            )
                        }
                    }
                }

                items(materie) { materia ->
                    MateriaVotiCard(materia = materia)
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Primo quadrimestre", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Scrutinio del 31/01/2027 — in corso",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                String.format(Locale.ITALY, "Media complessiva: %.2f", DemoData.mediaGenerale()),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                items(materie) { materia ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(materia.nome, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(materia.docente, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                materia.media?.let { String.format(Locale.ITALY, "%.1f", it) } ?: "—",
                                style = MaterialTheme.typography.headlineSmall,
                                color = votoColor(materia.media ?: 0.0),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MateriaVotiCard(materia: Materia) {
    var espansa by remember { mutableIntStateOf(0) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clickable { espansa = if (espansa == 0) 1 else 0 },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccentIcon(icon = AppIcons.BarChart, accent = BrandTeal, size = 40)
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(materia.nome, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(materia.docente, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        String.format(Locale.ITALY, "%.2f", materia.media ?: 0.0),
                        style = MaterialTheme.typography.titleLarge,
                        color = votoColor(materia.media ?: 0.0),
                    )
                    Text("media", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (espansa == 1) {
                Spacer(Modifier.height(12.dp))
                materia.voti.forEach { voto ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = voto.voto,
                            container = votoColor(voto.voto.replace(',', '.').toDoubleOrNull() ?: 0.0).copy(alpha = 0.18f),
                            content = votoColor(voto.voto.replace(',', '.').toDoubleOrNull() ?: 0.0),
                        )
                        Spacer(Modifier.size(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(voto.tipo.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium)
                            if (voto.note.isNotEmpty()) {
                                Text(voto.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(voto.data, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun votoColor(v: Double): Color = when {
    v >= 7 -> BrandGreen
    v >= 6 -> BrandYellow
    v > 0 -> BrandRed
    else -> MaterialTheme.colorScheme.outline
}

/** Grafico a linee disegnato su Canvas (equivalente di "grafico-voti.svg"). */
@Composable
fun GradeChart(values: List<Float>, lineColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val maxV = 10f
        val minV = 4f
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = stepX * i
            val y = size.height * (1f - (v - minV) / (maxV - minV))
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
        values.forEachIndexed { i, v ->
            val x = stepX * i
            val y = size.height * (1f - (v - minV) / (maxV - minV))
            drawCircle(color = Color.White, radius = 10f, center = Offset(x, y))
            drawCircle(color = lineColor, radius = 10f, center = Offset(x, y), style = Stroke(width = 5f))
        }
    }
}
