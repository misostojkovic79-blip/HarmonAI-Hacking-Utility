package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FrontPageDocument
import com.example.data.model.PaperTemplate
import com.example.ui.components.BlickFrontPageCanvas
import com.example.ui.components.ExportBottomSheet
import com.example.ui.components.TwentyMinFrontPageCanvas
import com.example.util.FrontPageExporter
import com.example.viewmodel.EditTarget
import com.example.viewmodel.TitelseiteViewModel
import kotlinx.coroutines.launch

@Composable
fun FrontPageScreen(
    doc: FrontPageDocument,
    viewModel: TitelseiteViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    var isExporting by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }

    fun captureAndRun(action: suspend (android.graphics.Bitmap) -> Unit) {
        if (isExporting) return
        scope.launch {
            isExporting = true
            try {
                val imageBitmap = graphicsLayer.toImageBitmap()
                action(imageBitmap.asAndroidBitmap())
            } catch (_: Exception) {
                viewModel.emitToast("Export fehlgeschlagen – bitte erneut versuchen")
            } finally {
                isExporting = false
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Studio Toolbar: Template Switcher + Save / Export Sheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                        PaperTemplate.entries.forEachIndexed { idx, tpl ->
                            SegmentedButton(
                                selected = doc.template == tpl,
                                onClick = { viewModel.switchTemplate(tpl) },
                                shape = SegmentedButtonDefaults.itemShape(idx, PaperTemplate.entries.size),
                                modifier = Modifier.testTag("switch_template_${tpl.id.lowercase()}"),
                                label = {
                                    Text(
                                        text = tpl.label,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.saveCurrentDraft() },
                            modifier = Modifier.testTag("action_save_draft")
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = "Entwurf speichern")
                        }
                        IconButton(
                            onClick = { showExportSheet = true },
                            modifier = Modifier.testTag("action_open_export")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "Exportieren & Teilen")
                        }
                    }
                }

                // Quick Action Row: Gemini AI Headline Generator + HD Export/PDF Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { viewModel.openAiSheet() },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = doc.accentColor.copy(alpha = 0.12f),
                            contentColor = doc.accentColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_ai_headline_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("KI-Schlagzeile", fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = { showExportSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_export_pdf_png_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("HD-Bild / PDF", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                // Subtle Tap-to-Edit Guidance Pill
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = doc.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Tippe direkt auf Titel, Ticker, Bild oder Schlagzeile zum Bearbeiten.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Capturable Authentic Front-Page Canvas Frame
            Card(
                shape = RoundedCornerShape(if (doc.template == PaperTemplate.TWENTY_MIN) 12.dp else 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 10.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(if (doc.template == PaperTemplate.TWENTY_MIN) 12.dp else 4.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .drawWithContent {
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(graphicsLayer)
                        }
                ) {
                    when (doc.template) {
                        PaperTemplate.BLICK -> BlickFrontPageCanvas(
                            doc = doc,
                            interactive = true,
                            onEditTarget = { viewModel.openEditTarget(it) },
                            onReadArticle = { viewModel.openArticleReader() }
                        )
                        PaperTemplate.TWENTY_MIN -> TwentyMinFrontPageCanvas(
                            doc = doc,
                            interactive = true,
                            onEditTarget = { viewModel.openEditTarget(it) },
                            onReadArticle = { viewModel.openArticleReader() }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Primary Action FAB: Quick Edit Hero Story & Photo
        FloatingActionButton(
            onClick = { viewModel.openEditTarget(EditTarget.HERO_STORY) },
            containerColor = doc.accentColor,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .testTag("fab_edit_hero")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Story", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showExportSheet) {
        val slug = "${doc.mastheadTitle}_${doc.heroHeadline}"
        ExportBottomSheet(
            accentColor = doc.accentColor,
            isExporting = isExporting,
            onSavePng = {
                captureAndRun { bitmap ->
                    val res = FrontPageExporter.saveHighResPngToGallery(context, bitmap, slug)
                    res.onSuccess {
                        showExportSheet = false
                        viewModel.emitToast("HD-PNG (2160 px) in Galerie gespeichert")
                    }.onFailure {
                        viewModel.emitToast("PNG-Export fehlgeschlagen")
                    }
                }
            },
            onSavePdf = {
                captureAndRun { bitmap ->
                    val res = FrontPageExporter.savePdfToDownloads(context, bitmap, slug)
                    res.onSuccess {
                        showExportSheet = false
                        viewModel.emitToast("PDF in Downloads/Titelseite gespeichert")
                    }.onFailure {
                        viewModel.emitToast("PDF-Export fehlgeschlagen")
                    }
                }
            },
            onSharePng = {
                captureAndRun { bitmap ->
                    val res = FrontPageExporter.createHighResPngShareUri(
                        context,
                        bitmap,
                        doc.template.shortLabel.lowercase()
                    )
                    res.onSuccess { uri ->
                        showExportSheet = false
                        FrontPageExporter.launchShareIntent(
                            context,
                            uri,
                            "image/png",
                            doc.heroHeadline
                        )
                    }.onFailure {
                        viewModel.emitToast("Teilen fehlgeschlagen")
                    }
                }
            },
            onSharePdf = {
                captureAndRun { bitmap ->
                    val res = FrontPageExporter.createPdfShareUri(
                        context,
                        bitmap,
                        doc.template.shortLabel.lowercase()
                    )
                    res.onSuccess { uri ->
                        showExportSheet = false
                        FrontPageExporter.launchShareIntent(
                            context,
                            uri,
                            "application/pdf",
                            doc.heroHeadline
                        )
                    }.onFailure {
                        viewModel.emitToast("PDF-Teilen fehlgeschlagen")
                    }
                }
            },
            onDismiss = { showExportSheet = false }
        )
    }
}
