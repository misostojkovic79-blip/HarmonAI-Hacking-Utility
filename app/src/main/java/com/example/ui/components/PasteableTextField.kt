package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPasteGo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.util.ClipboardHelper

/**
 * OutlinedTextField wrapper that ensures copy-paste works reliably both with hardware keyboards
 * (Ctrl+V / Cmd+V in desktop browsers/emulators) and via a one-tap Paste button.
 */
@Composable
fun PasteableTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    appendOnPaste: Boolean = false,
    onEmptyClipboard: (() -> Unit)? = null,
    onPasted: (() -> Unit)? = null
) {
    val context = LocalContext.current

    fun performPaste() {
        val clipText = ClipboardHelper.readText(context)
        if (clipText != null) {
            val cleaned = if (singleLine) clipText.replace(Regex("[\\r\\n]+"), " ").trim() else clipText
            val updated = if (appendOnPaste && value.isNotBlank()) {
                "$value $cleaned"
            } else {
                cleaned
            }
            onValueChange(updated)
            onPasted?.invoke()
        } else {
            onEmptyClipboard?.invoke()
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { hint -> { Text(hint) } },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        trailingIcon = {
            IconButton(onClick = { performPaste() }) {
                Icon(
                    imageVector = Icons.Outlined.ContentPasteGo,
                    contentDescription = "Aus Zwischenablage einfügen",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        modifier = modifier.onPreviewKeyEvent { keyEvent ->
            if (keyEvent.type == KeyEventType.KeyDown &&
                keyEvent.key == Key.V &&
                (keyEvent.isCtrlPressed || keyEvent.isMetaPressed)
            ) {
                val clipText = ClipboardHelper.readText(context)
                if (clipText != null) {
                    val cleaned = if (singleLine) clipText.replace(Regex("[\\r\\n]+"), " ").trim() else clipText
                    onValueChange(cleaned)
                    onPasted?.invoke()
                    true
                } else {
                    false
                }
            } else {
                false
            }
        }
    )
}
