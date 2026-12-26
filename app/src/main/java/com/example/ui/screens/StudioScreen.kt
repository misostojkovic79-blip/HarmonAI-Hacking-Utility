package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.util.ClipboardHelper
import com.example.ui.components.PasteableTextField
import com.example.data.model.BundledPresetPhotos
import com.example.data.model.FrontPageDocument
import com.example.data.model.HeadlineFontStyle
import com.example.data.model.HeroLayoutStyle
import com.example.data.model.ImageAspectOption
import com.example.data.model.PaperTemplate
import com.example.data.model.SecondaryBadge
import com.example.data.model.StudioAccentPresets
import com.example.data.model.parseHexColor
import com.example.ui.components.StoryImage
import com.example.ui.components.resolveHeadlineFont
import com.example.viewmodel.TitelseiteViewModel

@Composable
fun StudioScreen(
    doc: FrontPageDocument,
    viewModel: TitelseiteViewModel,
    onJumpToPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by rememberSaveable { mutableIntStateOf(1) } // Default to Hauptstory
    val sectionLabels = listOf("Zeitung", "Story", "Feed", "Design")

    val heroPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.pickImageForHero(uri)
    }

    var activeSecondaryPickerIndex by rememberSaveable { mutableIntStateOf(0) }
    val secondaryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.pickImageForSecondary(activeSecondaryPickerIndex, uri)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Redaktions-Studio", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Passe Titel, Story, Fotos & Layout frei an",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { viewModel.saveCurrentDraft() },
                    modifier = Modifier.testTag("studio_save_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sichern")
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                sectionLabels.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = sectionLabels.size),
                        label = { Text(label) }
                    )
                }
            }

            when (selectedSection) {
                0 -> ZeitungSection(doc, viewModel)
                1 -> HauptstorySection(doc, viewModel) {
                    heroPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                2 -> FeedSection(doc, viewModel) { index ->
                    activeSecondaryPickerIndex = index
                    secondaryPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                3 -> DesignSection(doc, viewModel)
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onJumpToPreview,
                modifier = Modifier.fillMaxWidth().testTag("studio_preview_button")
            ) {
                Text("Zur Live-Titelseite", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ZeitungSection(doc: FrontPageDocument, viewModel: TitelseiteViewModel) {
    StudioCard(title = "Vorlage & Markenstil") {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            PaperTemplate.entries.forEachIndexed { idx, tpl ->
                SegmentedButton(
                    selected = doc.template == tpl,
                    onClick = { viewModel.switchTemplate(tpl) },
                    shape = SegmentedButtonDefaults.itemShape(idx, PaperTemplate.entries.size),
                    label = { Text(tpl.label) }
                )
            }
        }
        PasteableTextField(
            value = doc.mastheadTitle,
            onValueChange = { viewModel.updateMasthead(mastheadTitle = it) },
            label = "Zeitungstitel / Logo-Text",
            singleLine = true,
            onEmptyClipboard = { viewModel.emitToast("Zwischenablage ist leer") },
            modifier = Modifier.fillMaxWidth().testTag("studio_masthead_input")
        )
        if (doc.template == PaperTemplate.TWENTY_MIN) {
            OutlinedTextField(
                value = doc.badgeText,
                onValueChange = { viewModel.updateMasthead(badgeText = it.take(3)) },
                label = { Text("Logo-Zahl / Kürzel (z. B. 20)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = doc.editionSubtitle,
                onValueChange = { viewModel.updateMasthead(editionSubtitle = it) },
                label = { Text("Ausgabe") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = doc.weatherText,
                onValueChange = { viewModel.updateMasthead(weatherText = it) },
                label = { Text("Wetter-Widget") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = doc.dateLine,
            onValueChange = { viewModel.updateMasthead(dateLine = it) },
            label = { Text("Datumzeile") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = doc.navTabsCsv,
            onValueChange = { viewModel.updateMasthead(navTabsCsv = it) },
            label = { Text("Navigation / Ressorts (kommagetrennt)") },
            modifier = Modifier.fillMaxWidth()
        )
    }

    StudioCard(title = "Farbe & Ausgabe") {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StudioAccentPresets.forEach { preset ->
                val selected = doc.accentHex.equals(preset.hex, ignoreCase = true)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(preset.hex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Black.copy(alpha = 0.14f),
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
        ToggleRow("Dunkle Edition (Dark Mode)", doc.darkEdition) {
            viewModel.updateMasthead(darkEdition = it)
        }
        ToggleRow("Eigenkreation-/Satire-Badge", doc.showSatireBadge) {
            viewModel.updateMasthead(showSatireBadge = it)
        }
        if (doc.showSatireBadge) {
            OutlinedTextField(
                value = doc.satireBadgeText,
                onValueChange = { viewModel.updateMasthead(satireBadgeText = it) },
                label = { Text("Badge-Beschriftung") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    StudioCard(title = "Ticker / Eilmeldung") {
        ToggleRow("Ticker-Balken anzeigen", doc.tickerEnabled) {
            viewModel.updateTicker(it, doc.tickerLabel, doc.tickerText)
        }
        OutlinedTextField(
            value = doc.tickerLabel,
            onValueChange = { viewModel.updateTicker(doc.tickerEnabled, it, doc.tickerText) },
            label = { Text("Label (z. B. NEWS-TICKER)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        PasteableTextField(
            value = doc.tickerText,
            onValueChange = { viewModel.updateTicker(doc.tickerEnabled, doc.tickerLabel, it) },
            label = "Ticker-Meldung",
            minLines = 2,
            onEmptyClipboard = { viewModel.emitToast("Zwischenablage ist leer") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HauptstorySection(
    doc: FrontPageDocument,
    viewModel: TitelseiteViewModel,
    onPickPhoto: () -> Unit
) {
    val context = LocalContext.current
    val onEmptyClip = { viewModel.emitToast("Zwischenablage ist leer") }
    StudioCard(title = "Titelbild") {
        StoryImage(
            imageSource = doc.heroImageSource,
            contentDescription = "Aktuelles Titelbild",
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPickPhoto,
                modifier = Modifier.weight(1f).testTag("studio_upload_hero_photo")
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
                modifier = Modifier.testTag("studio_paste_hero_photo")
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
                        .width(90.dp)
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
                            .height(50.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(preset.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
        OutlinedTextField(
            value = doc.heroImageCredit,
            onValueChange = { viewModel.updateHeroStory(imageCredit = it) },
            label = { Text("Bildnachweis / Foto-Credit") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }

    StudioCard(title = "Hauptnews schreiben") {
        FilledTonalButton(
            onClick = { viewModel.openAiSheet() },
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = doc.accentColor.copy(alpha = 0.12f),
                contentColor = doc.accentColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_ai_headline_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Mit KI Schlagzeile & Teaser generieren", fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(
            value = doc.heroKicker,
            onValueChange = { viewModel.updateHeroStory(kicker = it) },
            label = { Text("Dachzeile / Kicker") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("EXKLUSIV", "EILMELDUNG", "SCHWEIZ", "SPORT", "PEOPLE", "UPDATE").forEach { chip ->
                FilterChip(
                    selected = doc.heroKicker.equals(chip, ignoreCase = true),
                    onClick = { viewModel.updateHeroStory(kicker = chip) },
                    label = { Text(chip) }
                )
            }
        }
        ToggleRow("Kicker in Alarmfarbe hervorheben", doc.heroKickerAlert) {
            viewModel.updateHeroStory(kickerAlert = it)
        }
        Text("Bild-Badge", style = MaterialTheme.typography.labelLarge)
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
            onEmptyClipboard = onEmptyClip,
            modifier = Modifier.fillMaxWidth().testTag("studio_hero_headline_input")
        )
        PasteableTextField(
            value = doc.heroLead,
            onValueChange = { viewModel.updateHeroStory(lead = it) },
            label = "Lead / Teaser",
            minLines = 2,
            onEmptyClipboard = onEmptyClip,
            modifier = Modifier.fillMaxWidth()
        )
        PasteableTextField(
            value = doc.heroBody,
            onValueChange = { viewModel.updateHeroStory(body = it) },
            label = "Vollständiger Artikeltext",
            minLines = 6,
            onEmptyClipboard = onEmptyClip,
            modifier = Modifier.fillMaxWidth().testTag("studio_hero_body_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = doc.heroAuthor,
                onValueChange = { viewModel.updateHeroStory(author = it) },
                label = { Text("Autor / Byline") },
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
        OutlinedTextField(
            value = doc.heroComments.toString(),
            onValueChange = { raw ->
                raw.filter { it.isDigit() }.toIntOrNull()?.let { viewModel.updateHeroStory(comments = it) }
            },
            label = { Text("Anzahl Kommentare") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FeedSection(
    doc: FrontPageDocument,
    viewModel: TitelseiteViewModel,
    onPickSecondaryPhoto: (Int) -> Unit
) {
    doc.secondaryStories.forEachIndexed { idx, story ->
        StudioCard(title = "Weitere Story ${idx + 1}") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StoryImage(
                    imageSource = story.imageSource,
                    contentDescription = story.headline,
                    modifier = Modifier
                        .size(width = 92.dp, height = 64.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Button(
                    onClick = { onPickSecondaryPhoto(idx) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Foto ändern")
                }
            }
            OutlinedTextField(
                value = story.kicker,
                onValueChange = { value ->
                    viewModel.updateSecondaryStory(idx) { it.copy(kicker = value) }
                },
                label = { Text("Kicker") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = story.headline,
                onValueChange = { value ->
                    viewModel.updateSecondaryStory(idx) { it.copy(headline = value) }
                },
                label = { Text("Schlagzeile") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SecondaryBadge.entries.forEach { badge ->
                    FilterChip(
                        selected = story.badge == badge,
                        onClick = { viewModel.updateSecondaryStory(idx) { it.copy(badge = badge) } },
                        label = { Text(badge.label) }
                    )
                }
            }
        }
    }

    StudioCard(title = "Meistgelesen (20min-Box)") {
        doc.mostReadTitles.forEachIndexed { idx, title ->
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.updateMostRead(idx, it) },
                label = { Text("Platz ${idx + 1}") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DesignSection(doc: FrontPageDocument, viewModel: TitelseiteViewModel) {
    StudioCard(title = "Schriftart für Schlagzeilen") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HeadlineFontStyle.entries.forEach { font ->
                val selected = doc.headlineFont == font
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) doc.accentColor.copy(alpha = 0.1f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        )
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) doc.accentColor else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.updateDesign(fontStyle = font) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = font.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) doc.accentColor else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Eilmeldung aus Zürich",
                            fontFamily = resolveHeadlineFont(font),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = doc.accentColor)
                    }
                }
            }
        }
    }

    StudioCard(title = "Typografie & Bildaufbau") {
        Text(
            text = "Schriftgrösse Schlagzeile: ${(doc.headlineScale * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge
        )
        Slider(
            value = doc.headlineScale,
            onValueChange = { viewModel.updateDesign(headlineScale = it) },
            valueRange = 0.8f..1.3f
        )
        ToggleRow("Nur Grossbuchstaben (VERSALIEN)", doc.headlineUppercase) {
            viewModel.updateDesign(uppercase = it)
        }
        ToggleRow("Abgerundete Karten & Fotos", doc.roundedCorners) {
            viewModel.updateDesign(roundedCorners = it)
        }
        Text("Hero-Position", style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            HeroLayoutStyle.entries.forEachIndexed { idx, style ->
                SegmentedButton(
                    selected = doc.heroLayoutStyle == style,
                    onClick = { viewModel.updateDesign(heroLayoutStyle = style) },
                    shape = SegmentedButtonDefaults.itemShape(idx, HeroLayoutStyle.entries.size),
                    label = { Text(style.label) }
                )
            }
        }
        Text("Bildformat", style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ImageAspectOption.entries.forEachIndexed { idx, ratio ->
                SegmentedButton(
                    selected = doc.imageAspect == ratio,
                    onClick = { viewModel.updateDesign(imageAspect = ratio) },
                    shape = SegmentedButtonDefaults.itemShape(idx, ImageAspectOption.entries.size),
                    label = { Text(ratio.label) }
                )
            }
        }
    }
}

@Composable
private fun StudioCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
