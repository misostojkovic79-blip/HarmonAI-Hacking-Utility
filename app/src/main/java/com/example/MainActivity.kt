package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AiHeadlineSheet
import com.example.ui.components.ArticleReaderSheet
import com.example.ui.components.QuickEditBottomSheet
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.FrontPageScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.TitelseiteTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.TitelseiteViewModel
import com.example.viewmodel.UiMessage

enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PREVIEW("Titelseite", Icons.Filled.Newspaper, Icons.Outlined.Newspaper, "nav_tab_preview"),
    STUDIO("Anpassen", Icons.Filled.Tune, Icons.Outlined.Tune, "nav_tab_studio"),
    ARCHIVE("Entwürfe", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, "nav_tab_archive")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            TitelseiteTheme {
                TitelseiteApp()
            }
        }
    }
}

@Composable
fun TitelseiteApp(viewModel: TitelseiteViewModel = viewModel()) {
    val doc by viewModel.document.collectAsStateWithLifecycle()
    val drafts by viewModel.savedDrafts.collectAsStateWithLifecycle()
    val activeEditTarget by viewModel.activeEditTarget.collectAsStateWithLifecycle()
    val showReader by viewModel.showArticleReader.collectAsStateWithLifecycle()
    val showAiSheet by viewModel.showAiSheet.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.PREVIEW) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Return to main FrontPage preview on system back press from secondary tabs
    if (currentDestination != AppDestination.PREVIEW) {
        BackHandler { currentDestination = AppDestination.PREVIEW }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            when (message) {
                is UiMessage.Toast -> snackbarHostState.showSnackbar(message.text)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = currentDestination, label = "destination_fade") { dest ->
                        when (dest) {
                            AppDestination.PREVIEW -> FrontPageScreen(
                                doc = doc,
                                viewModel = viewModel
                            )
                            AppDestination.STUDIO -> StudioScreen(
                                doc = doc,
                                viewModel = viewModel,
                                onJumpToPreview = { currentDestination = AppDestination.PREVIEW }
                            )
                            AppDestination.ARCHIVE -> ArchiveScreen(
                                drafts = drafts,
                                onOpenDraft = { draft ->
                                    viewModel.loadDraft(draft)
                                    currentDestination = AppDestination.PREVIEW
                                },
                                onDuplicateDraft = { viewModel.duplicateDraft(it) },
                                onDeleteDraft = { viewModel.deleteDraft(it) },
                                onCreateFromTemplate = { tpl ->
                                    viewModel.loadNewPreset(tpl)
                                    currentDestination = AppDestination.PREVIEW
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    activeEditTarget?.let { target ->
        QuickEditBottomSheet(
            target = target,
            doc = doc,
            viewModel = viewModel,
            onDismiss = { viewModel.dismissEditTarget() }
        )
    }

    if (showReader) {
        ArticleReaderSheet(
            doc = doc,
            onDismiss = { viewModel.dismissArticleReader() }
        )
    }

    if (showAiSheet) {
        AiHeadlineSheet(
            doc = doc,
            aiState = aiState,
            onGenerate = { topic, style, sensational ->
                viewModel.generateAiHeadline(topic, style, sensational)
            },
            onApply = { copy, style ->
                viewModel.applyGeneratedHeadline(copy, style)
            },
            onDismiss = { viewModel.dismissAiSheet() }
        )
    }
}
