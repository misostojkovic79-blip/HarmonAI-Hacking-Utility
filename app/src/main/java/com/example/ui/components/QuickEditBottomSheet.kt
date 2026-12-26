package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.util.ClipboardHelper
import com.example.data.model.BundledPresetPhotos
import com.example.data.model.FrontPageDocument
import com.example.data.model.PaperTemplate
import com.example.data.model.SecondaryBadge
import com.example.data.model.StudioAccentPresets
import com.example.data.model.parseHexColor
import com.example.viewmodel.EditTarget
import com.example.viewmodel.TitelseiteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickEditBottomSheet(
    target: EditTarget,
    doc: FrontPageDocument,
    viewModel: TitelseiteViewModel,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val onEmptyClip = { viewModel.emitToast("Zwischenablage ist leer") }

    val heroPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.pickImageForHero(uri)
    }

    val secondaryIndex = when (target) {
        EditTarget.SECONDARY_0 -> 0
        EditTarget.SECONDARY_1 -> 1
        EditTarget.SECONDARY_2 -> 2
        else -> -1
    }

    val secondaryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && secondaryIndex >= 0) {
            viewModel.pickImageForSecondary(secondaryIndex, uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (target) {
                        EditTarget.MASTHEAD -> "Zeitungskopf & Branding"
                        EditTarget.TICKER -> "Eilmeldung / Ticker"
                        EditTarget.HERO_STORY -> "Hauptstory bearbeiten"
                        EditTarget.HERO_STYLE -> "Layout & Schrift"
                        EditTarget.SECONDARY_0 -> "Neben-Story 1 bearbeiten"
                        EditTarget.SECONDARY_1 -> "Neben-Story 2 bearbeiten"
                        EditTarget.SECONDARY_2 -> "Neben-Story 3 bearbeiten"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Schliessen")
                }
            }

            when (target) {
                EditTarget.MASTHEAD -> {
                    PasteableTextField(
                        value = doc.mastheadTitle,
                        onValueChange = { viewModel.updateMasthead(mastheadTitle = it) },
                        label = "Zeitungstitel",
                        singleLine = true,
                        onEmptyClipboard = onEmptyClip,
                        modifier = Modifier.fillMaxWidth().testTag("masthead_title_input")
                    )
                    if (doc.template == PaperTemplate.TWENTY_MIN) {
                        OutlinedTextField(
                            value = doc.badgeText,
                            onValueChange = { viewModel.updateMasthead(badgeText = it.take(3)) },
                            label = { Text("Badge-Kürzel (z. B. 20)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = doc.weatherText,
                            onValueChange = { viewModel.updateMasthead(weatherText = it) },
                            label = { Text("Wetter") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = doc.dateLine,
                            onValueChange = { viewModel.updateMasthead(dateLine = it) },
                            label = { Text("Datum / Ort") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = doc.navTabsCsv,
                        onValueChange = { viewModel.updateMasthead(navTabsCsv = it) },
                        label = { Text("Ressorts (mit Komma getrennt)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Akzentfarbe", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioAccentPresets.forEach { preset ->
                            val selected = doc.accentHex.equals(preset.hex, ignoreCase = true)
                            val color = parseHexColor(preset.hex)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Black.copy(alpha = 0.12f),
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateMasthead(accentHex = preset.hex) }
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = preset.name, tint = Color.White)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dunkle Ausgabe (Dark Mode)")
                        Switch(
                            checked = doc.darkEdition,
                            onCheckedChange = { viewModel.updateMasthead(darkEdition = it) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hinweis-Badge anzeigen")
                        Switch(
                            checked = doc.showSatireBadge,
                            onCheckedChange = { viewModel.updateMasthead(showSatireBadge = it) }
                        )
                    }
                }

                EditTarget.TICKER -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ticker / Eilmeldung anzeigen", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = doc.tickerEnabled,
                            onCheckedChange = {
                                viewModel.updateTicker(it, doc.tickerLabel, doc.tickerText)
                            }
                        )
                    }
                    OutlinedTextField(
                        value = doc.tickerLabel,
                        onValueChange = { viewModel.updateTicker(doc.tickerEnabled, it, doc.tickerText) },
                        label = { Text("Badge-Text (z. B. NEWS-TICKER / EILMELDUNG)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PasteableTextField(
                        value = doc.tickerText,
                        onValueChange = { viewModel.updateTicker(doc.tickerEnabled, doc.tickerLabel, it) },
                        label = "Lauftext / Meldung",
                        minLines = 2,
                        maxLines = 4,
                        onEmptyClipboard = onEmptyClip,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EditTarget.HERO_STORY, EditTarget.HERO_STYLE -> {
                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                            viewModel.openAiSheet()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = doc.accentColor.copy(alpha = 0.12f),
                            contentColor = doc.accentColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("quick_open_ai_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Schlagzeile & Teaser mit KI schreiben")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                heroPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f).testTag("quick_upload_hero_photo")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto wählen", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val uri = ClipboardHelper.readImageUri(context)
                                if (uri != null) {
                                    viewModel.pickImageForHero(uri)
                                } else {
                                    viewModel.emitToast("Kein Bild in der Zwischenablage gefunden")
                                }
                            },
                            modifier = Modifier.testTag("quick_paste_hero_photo")
                        ) {
                            Icon(Icons.Outlined.ContentPaste, contentDescription = "Bild einfügen", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Einfügen", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BundledPresetPhotos.forEach { preset ->
                            val source = "preset:${preset.key}"
                            val selected = doc.heroImageSource == source
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(84.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) doc.accentColor else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.updateHeroStory(imageSource = source) }
                                    .padding(4.dp)
                            ) {
                                StoryImage(
                                    imageSource = source,
                                    contentDescription = preset.label,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    PasteableTextField(
                        value = doc.heroKicker,
                        onValueChange = { viewModel.updateHeroStory(kicker = it) },
                        label = "Dachzeile / Kicker",
                        singleLine = true,
                        onEmptyClipboard = onEmptyClip,
                        modifier = Modifier.fillMaxWidth().testTag("quick_hero_kicker_input")
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SecondaryBadge.entries.forEach { badge ->
                            FilterChip(
                                selected = doc.heroBadge == badge,
                                onClick = { viewModel.updateHeroStory(badge = badge) },
                                label = { Text(badge.label) }
                            )
                        }
                    }
                    PasteableTextField(
                        value = doc.heroHeadline,
                        onValueChange = { viewModel.updateHeroStory(headline = it) },
                        label = "Hauptschlagzeile",
                        minLines = 2,
                        maxLines = 4,
                        onEmptyClipboard = onEmptyClip,
                        modifier = Modifier.fillMaxWidth().testTag("quick_hero_headline_input")
                    )
                    PasteableTextField(
                        value = doc.heroLead,
                        onValueChange = { viewModel.updateHeroStory(lead = it) },
                        label = "Lead / Teasertext",
                        minLines = 2,
                        maxLines = 4,
                        onEmptyClipboard = onEmptyClip,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PasteableTextField(
                        value = doc.heroBody,
                        onValueChange = { viewModel.updateHeroStory(body = it) },
                        label = "Ganze Hauptnews-Story",
                        minLines = 4,
                        maxLines = 10,
                        onEmptyClipboard = onEmptyClip,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = doc.heroAuthor,
                            onValueChange = { viewModel.updateHeroStory(author = it) },
                            label = { Text("Autor / Redaktion") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = doc.heroTimestamp,
                            onValueChange = { viewModel.updateHeroStory(timestamp = it) },
                            label = { Text("Zeitstempel") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                EditTarget.SECONDARY_0, EditTarget.SECONDARY_1, EditTarget.SECONDARY_2 -> {
                    val story = doc.secondaryStories.getOrNull(secondaryIndex)
                    if (story != null) {
                        Button(
                            onClick = {
                                secondaryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Eigenes Foto wählen")
                        }
                        PasteableTextField(
                            value = story.kicker,
                            onValueChange = { value ->
                                viewModel.updateSecondaryStory(secondaryIndex) { it.copy(kicker = value) }
                            },
                            label = "Dachzeile / Rubrik",
                            singleLine = true,
                            onEmptyClipboard = onEmptyClip,
                            modifier = Modifier.fillMaxWidth()
                        )
                        PasteableTextField(
                            value = story.headline,
                            onValueChange = { value ->
                                viewModel.updateSecondaryStory(secondaryIndex) { it.copy(headline = value) }
                            },
                            label = "Schlagzeile",
                            minLines = 2,
                            maxLines = 3,
                            onEmptyClipboard = onEmptyClip,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SecondaryBadge.entries.forEach { badge ->
                                FilterChip(
                                    selected = story.badge == badge,
                                    onClick = {
                                        viewModel.updateSecondaryStory(secondaryIndex) { it.copy(badge = badge) }
                                    },
                                    label = { Text(badge.label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = story.category,
                                onValueChange = { value ->
                                    viewModel.updateSecondaryStory(secondaryIndex) { it.copy(category = value) }
                                },
                                label = { Text("Ressort") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = story.timestamp,
                                onValueChange = { value ->
                                    viewModel.updateSecondaryStory(secondaryIndex) { it.copy(timestamp = value) }
                                },
                                label = { Text("Zeit") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            ) {
                Text("Übernehmen", fontWeight = FontWeight.Bold)
            }
        }
    }
}
