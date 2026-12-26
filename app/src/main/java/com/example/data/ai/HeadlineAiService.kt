package com.example.data.ai

import android.util.Log
import com.example.data.model.PaperTemplate
import com.example.data.model.SecondaryBadge
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HeadlineAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedFrontPageCopy(
    val kicker: String,
    val headline: String,
    val lead: String,
    val body: String,
    val tickerText: String,
    val badge: SecondaryBadge
)

class HeadlineAiService {
    private val headlineSchema = Schema.obj(
        properties = mapOf(
            "kicker" to Schema.string(description = "Kurze, prägnante Dachzeile (2-4 Wörter, ohne Punkt)"),
            "headline" to Schema.string(description = "Packende, reisserische Hauptschlagzeile (max 14 Wörter)"),
            "lead" to Schema.string(description = "Knackiger Teaser/Lead (2 kurze Sätze)"),
            "body" to Schema.string(description = "Vollständiger kurzer Zeitungsartikel (3 kurze Absätze getrennt durch \\n\\n)"),
            "tickerText" to Schema.string(description = "Kurze Eilmeldung für den News-Ticker (1 Satz)"),
            "badge" to Schema.enumeration(
                values = listOf("EXKLUSIV", "LIVE", "UPDATE", "VIDEO", "NONE"),
                description = "Passendes News-Badge"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = headlineSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary Gemini model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateHeadline(
        topic: String,
        style: PaperTemplate,
        extraSensational: Boolean,
        mastheadTitle: String
    ): GeneratedFrontPageCopy {
        val cleanTopic = topic.trim().ifBlank {
            "Überraschendes Ereignis in der Schweiz sorgt für grosse Aufregung"
        }
        val styleGuide = when (style) {
            PaperTemplate.BLICK -> """
                Stil: Typischer Schweizer Boulevard im Stil von Blick.ch.
                - Emotional, direkt, packend, hohe Dringlichkeit («Jetzt spricht...», «Knall!», «Wahnsinn!», «Paukenschlag!», «Alle rätseln...»).
                - Dachzeile GROSSBUCHSTABEN, kurz und reisserisch (z.B. «EXKLUSIV IN ZÜRICH», «SCHOCK-NACHRICHT»).
                - Kurze, knackige Sätze mit Schweizer Rechtschreibung (immer «ss» statt «ß»).
                - Keine erfundenen realen Verleumdungen gegen echte lebende Prominente; halte es unterhaltsam und kreativ.
            """.trimIndent()
            PaperTemplate.TWENTY_MIN -> """
                Stil: Modernes Schweizer Online-Portal im Stil von 20min.ch.
                - Schnell, neugierig machend, alltagsnah, ideal für Pendlerinnen und Pendler.
                - Dachzeile kurz als Rubrik/Ort (z.B. «Zürich», «Schweiz», «Viral», «Sport»).
                - Klare, klickstarke Schlagzeile mit Frage- oder Konfliktspannung, sachlicher als klassischer Boulevard aber trotzdem fesselnd.
                - Immer Schweizer Rechtschreibung («ss» statt «ß»).
                - Keine Verleumdung echter Personen.
            """.trimIndent()
        }
        val intensityNote = if (extraSensational) {
            "Intensität: Extra reisserisch, maximale Neugier, dramatische Wortwahl (trotzdem satirisch/harmlos)."
        } else {
            "Intensität: Typisch authentischer Redaktionsstil, ausgewogen aber sehr aufmerksamkeitsstark."
        }

        val prompt = """
            Du bist Chefredaktor der Zeitung «$mastheadTitle».
            Schreibe eine komplette Titelseiten-Hauptstory auf Schweizer Hochdeutsch zum folgenden Thema oder Stichwort:
            «$cleanTopic»

            $styleGuide
            $intensityNote

            Antworte ausschliesslich im vorgegebenen JSON-Schema.
        """.trimIndent()

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            error("Die KI hat eine leere Antwort zurückgegeben.")
        }

        val json = JSONObject(rawJson)
        val badgeRaw = json.optString("badge", "EXKLUSIV")
        return GeneratedFrontPageCopy(
            kicker = json.optString("kicker", "EXKLUSIV").trim(),
            headline = json.optString("headline", cleanTopic).trim(),
            lead = json.optString("lead", "").trim(),
            body = json.optString("body", "").trim(),
            tickerText = json.optString("tickerText", "").trim(),
            badge = SecondaryBadge.fromId(badgeRaw)
        )
    }
}
