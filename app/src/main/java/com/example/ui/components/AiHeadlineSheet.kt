package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.GeneratedFrontPageCopy
import com.example.data.model.FrontPageDocument
import com.example.data.model.PaperTemplate
import com.example.viewmodel.AiHeadlineUiState

private val TopicInspirations = listOf(
    "Überraschung im Tram Zürich",
    "Drama in der Nachspielzeit",
    "Rekord-Wetter in den Alpen",
    "Lotto-Glück im Freundeskreis",
    "Geheime Party im Quartier",
    "Tech-Panne legt App lahm"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiHeadlineSheet(
    doc: FrontPageDocument,
    aiState: AiHeadlineUiState,
    onGenerate: (topic: String, style: PaperTemplate, extraSensational: Boolean) -> Unit,
    onApply: (GeneratedFrontPageCopy, PaperTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var topic by rememberSaveable { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf(doc.template) }
    var extraSensational by rememberSaveable { mutableStateOf(true) }

    val accentColor = doc.accentColor

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "KI-Schlagzeilen-Generator",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Boulevard-Headlines & Teaser per Gemini AI",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Schliessen")
                }
            }

            PasteableTextField(
                value = topic,
                onValueChange = { topic = it },
                label = "Thema oder Stichwort",
                placeholder = "z. B. Katze blockiert Tram am Bellevue",
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_topic_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopicInspirations.forEach { idea ->
                    FilterChip(
                        selected = topic == idea,
                        onClick = { topic = idea },
                        label = { Text(idea) }
                    )
                }
            }

            Text(
                text = "Schreibstil",
                style = MaterialTheme.typography.labelLarge
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                PaperTemplate.entries.forEachIndexed { idx, style ->
                    SegmentedButton(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        shape = SegmentedButtonDefaults.itemShape(idx, PaperTemplate.entries.size),
                        label = {
                            Text(
                                text = if (style == PaperTemplate.BLICK) "Blick-Boulevard" else "20min-Portal",
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Extra reisserisch", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Maximale Boulevard-Spannung & Dramatik",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = extraSensational,
                    onCheckedChange = { extraSensational = it }
                )
            }

            Button(
                onClick = { onGenerate(topic, selectedStyle, extraSensational) },
                enabled = aiState !is AiHeadlineUiState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_generate_button")
            ) {
                if (aiState is AiHeadlineUiState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Redaktion schreibt...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = if (aiState is AiHeadlineUiState.Success) Icons.Rounded.Refresh else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (aiState is AiHeadlineUiState.Success) "Neu generieren" else "Schlagzeile generieren",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            when (aiState) {
                is AiHeadlineUiState.Error -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = aiState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                is AiHeadlineUiState.Success -> {
                    val copy = aiState.copy
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                accentColor.copy(alpha = 0.35f),
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = copy.kicker.uppercase(),
                                    color = accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                                NewsBadgeChip(
                                    badge = copy.badge,
                                    accentColor = accentColor,
                                    rounded = selectedStyle == PaperTemplate.TWENTY_MIN,
                                    compact = true
                                )
                            }
                            Text(
                                text = copy.headline,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                lineHeight = 23.sp
                            )
                            Text(
                                text = copy.lead,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                            if (copy.tickerText.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Ticker: ${copy.tickerText}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onApply(copy, selectedStyle) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ai_apply_button")
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Übernehmen", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onDismiss
                                ) {
                                    Text("Verwerfen")
                                }
                            }
                        }
                    }
                }

                AiHeadlineUiState.Idle, AiHeadlineUiState.Loading -> Unit
            }
        }
    }
}
