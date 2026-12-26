package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FrontPageDocument
import com.example.data.model.PaperTemplate
import com.example.ui.components.StoryImage
import com.example.ui.theme.BlickRed
import com.example.ui.theme.TwentyMinBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ArchiveScreen(
    drafts: List<FrontPageDocument>,
    onOpenDraft: (FrontPageDocument) -> Unit,
    onDuplicateDraft: (FrontPageDocument) -> Unit,
    onDeleteDraft: (FrontPageDocument) -> Unit,
    onCreateFromTemplate: (PaperTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<FrontPageDocument?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.GERMAN) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Meine Entwürfe", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Starte eine neue Titelseite oder lade gespeicherte Ausgaben",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onCreateFromTemplate(PaperTemplate.BLICK) },
                            modifier = Modifier.weight(1f).testTag("new_blick_draft_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = BlickRed, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Blick-Stil", color = BlickRed, fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(
                            onClick = { onCreateFromTemplate(PaperTemplate.TWENTY_MIN) },
                            modifier = Modifier.weight(1f).testTag("new_twentymin_draft_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = TwentyMinBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("20min-Stil", color = TwentyMinBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (drafts.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Newspaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Noch keine Entwürfe gespeichert",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tippe auf «Sichern» oder «Speichern», um deine gestalteten Titelseiten hier jederzeit wieder zu öffnen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(drafts, key = { it.id }) { draft ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDraft(draft) }
                            .testTag("draft_item_card_${draft.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StoryImage(
                                imageSource = draft.heroImageSource,
                                contentDescription = draft.heroHeadline,
                                modifier = Modifier
                                    .size(width = 88.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = draft.accentColor,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = draft.template.shortLabel.uppercase(),
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = draft.mastheadTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = draft.heroHeadline,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = dateFormat.format(Date(draft.updatedAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column {
                                IconButton(onClick = { onDuplicateDraft(draft) }) {
                                    Icon(
                                        Icons.Outlined.ContentCopy,
                                        contentDescription = "Duplizieren"
                                    )
                                }
                                IconButton(onClick = { pendingDelete = draft }) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Löschen",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    pendingDelete?.let { draftToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Entwurf löschen?") },
            text = { Text("«${draftToDelete.heroHeadline}» wird dauerhaft vom Gerät entfernt.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDraft(draftToDelete)
                        pendingDelete = null
                    }
                ) {
                    Text("Löschen", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
