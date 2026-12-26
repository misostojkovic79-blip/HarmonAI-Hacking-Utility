package com.example.util

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri

object ClipboardHelper {
    /**
     * Reads text from Android's system clipboard using coerceToText() so both plain text
     * and rich HTML/URI text copied from browsers or desktop apps convert cleanly.
     */
    fun readText(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return null
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount <= 0) return null

        val parts = buildList {
            for (i in 0 until clip.itemCount) {
                val coerced = clip.getItemAt(i)?.coerceToText(context)?.toString()
                if (!coerced.isNullOrBlank()) {
                    add(coerced)
                }
            }
        }
        return parts.joinToString("\n").takeIf { it.isNotBlank() }
    }

    /**
     * Reads an image URI from the system clipboard if present (e.g. copied screenshot or photo).
     */
    fun readImageUri(context: Context): Uri? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return null
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount <= 0) return null

        val desc = clip.description
        val hasImageMime = desc?.hasMimeType("image/*") == true ||
            desc?.hasMimeType("image/png") == true ||
            desc?.hasMimeType("image/jpeg") == true ||
            desc?.hasMimeType("image/webp") == true

        for (i in 0 until clip.itemCount) {
            val uri = clip.getItemAt(i)?.uri ?: continue
            val resolvedType = context.contentResolver.getType(uri)
            if (hasImageMime || resolvedType?.startsWith("image/") == true) {
                return uri
            }
        }
        return null
    }
}
