package com.example.data.model

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

enum class PaperTemplate(val id: String, val label: String, val shortLabel: String) {
    BLICK("BLICK", "Blick-Stil", "Blick"),
    TWENTY_MIN("TWENTY_MIN", "20min-Stil", "20min");

    companion object {
        fun fromId(id: String): PaperTemplate = entries.find { it.id == id } ?: BLICK
    }
}

enum class HeadlineFontStyle(val id: String, val label: String) {
    MODERN_SANS("MODERN_SANS", "Modern Sans"),
    TABLOID_CONDENSED("TABLOID_CONDENSED", "Boulevard"),
    IMPACT("IMPACT", "Impact"),
    CLASSIC_SERIF("CLASSIC_SERIF", "Klassisch Serif");

    companion object {
        fun fromId(id: String): HeadlineFontStyle = entries.find { it.id == id } ?: MODERN_SANS
    }
}

enum class ImageAspectOption(val id: String, val label: String, val ratio: Float) {
    WIDE_16_9("16_9", "16:9", 16f / 9f),
    CLASSIC_4_3("4_3", "4:3", 4f / 3f),
    SQUARE_1_1("1_1", "1:1", 1f);

    companion object {
        fun fromId(id: String): ImageAspectOption = entries.find { it.id == id } ?: WIDE_16_9
    }
}

enum class HeroLayoutStyle(val id: String, val label: String) {
    STACKED("STACKED", "Klassisch darunter"),
    OVERLAY("OVERLAY", "Text im Bild");

    companion object {
        fun fromId(id: String): HeroLayoutStyle = entries.find { it.id == id } ?: STACKED
    }
}

enum class SecondaryBadge(val id: String, val label: String) {
    NONE("NONE", "Keines"),
    LIVE("LIVE", "LIVE"),
    VIDEO("VIDEO", "VIDEO"),
    EXKLUSIV("EXKLUSIV", "EXKLUSIV"),
    UPDATE("UPDATE", "UPDATE"),
    PLUS("PLUS", "PLUS");

    companion object {
        fun fromId(id: String): SecondaryBadge = entries.find { it.id == id } ?: NONE
    }
}

data class SecondaryStory(
    val id: String,
    val kicker: String,
    val headline: String,
    val summary: String,
    val category: String,
    val timestamp: String,
    val comments: Int,
    val badge: SecondaryBadge = SecondaryBadge.NONE,
    val imageSource: String // "preset:<key>" or "file:<absolutePath>"
)

data class FrontPageDocument(
    val id: Long = 0L,
    val template: PaperTemplate = PaperTemplate.BLICK,
    val mastheadTitle: String = "Blick",
    val badgeText: String = "20",
    val editionSubtitle: String = "Schweiz",
    val dateLine: String = "Freitag, 25. Dezember 2026",
    val weatherText: String = "Zürich 6°",
    val cityLabel: String = "Zürich",
    val navTabsCsv: String = "News,Sport,Video,People,Wirtschaft,Life,Schweiz",
    val accentHex: String = "#E2001A",
    val tickerEnabled: Boolean = true,
    val tickerLabel: String = "NEWS-TICKER",
    val tickerText: String = "SBB meldet neue Rekordpünktlichkeit über die Feiertage  •  Nati-Aufgebot sorgt für Überraschung  •  Wetter: Sonnig in den Alpen",
    val darkEdition: Boolean = false,
    val showSatireBadge: Boolean = false,
    val satireBadgeText: String = "EIGENKREATION",
    val headlineFont: HeadlineFontStyle = HeadlineFontStyle.MODERN_SANS,
    val headlineScale: Float = 1.0f,
    val headlineUppercase: Boolean = false,
    val heroLayoutStyle: HeroLayoutStyle = HeroLayoutStyle.STACKED,
    val imageAspect: ImageAspectOption = ImageAspectOption.WIDE_16_9,
    val roundedCorners: Boolean = false,
    // Main hero story
    val heroKicker: String = "EXKLUSIV IN ZÜRICH",
    val heroKickerAlert: Boolean = true,
    val heroHeadline: String = "Jetzt spricht der geheimnisvolle Weihnachts-Gönner vom Bellevue",
    val heroLead: String = "Mitten im Zürcher Abendverkehr sorgt eine überraschende Aktion für leuchtende Augen. Ein Insider verrät jetzt, wer wirklich hinter der Geste steckt.",
    val heroBody: String = "Zürich – Am frühen Abend stockte den Pendlerinnen und Pendlern am Bellevue plötzlich der Atem. Dutzende Passanten blieben stehen, zückten ihre Smartphones und konnten kaum fassen, was sie sahen.\n\n«Ich dachte zuerst, das sei ein Film-Dreh», sagt eine Augenzeugin gegenüber unserer Redaktion. Doch innerhalb weniger Minuten bestätigte sich: Die Aktion war echt – und komplett anonym geplant worden.\n\nLaut einem Vertrauten aus dem Umfeld des Initianten wurde die Idee bereits im Herbst bei einem Kaffee an der Limmat geboren. «Es ging nie um Schlagzeilen, sondern darum, den Leuten in einer hektischen Zeit wieder ein Lächeln ins Gesicht zu zaubern», erklärt er.\n\nDie Stadt Zürich zeigt sich erfreut über die friedliche Aktion und prüft bereits, ob es im nächsten Jahr eine offizielle Fortsetzung geben könnte.",
    val heroAuthor: String = "Von Redaktion Zürich",
    val heroTimestamp: String = "vor 12 Min.",
    val heroComments: Int = 184,
    val heroImageSource: String = "preset:zurich",
    val heroImageCredit: String = "Foto: Archiv / Eigenaufnahme",
    val heroBadge: SecondaryBadge = SecondaryBadge.EXKLUSIV,
    // Secondary stories
    val secondaryStories: List<SecondaryStory> = defaultBlickSecondaryStories(),
    val mostReadTitles: List<String> = listOf(
        "Überraschung im Bundesrat: Diese Neuerung gilt ab Januar",
        "Warum alle Pendler jetzt über diesen Fahrplan-Trick sprechen",
        "Skistar gibt emotionales Update nach Trainingssturz"
    ),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val navTabs: List<String>
        get() = navTabsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val accentColor: Color
        get() = parseHexColor(accentHex, if (template == PaperTemplate.BLICK) Color(0xFFE2001A) else Color(0xFF0052B4))
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFFE2001A)): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}

fun defaultBlickSecondaryStories(): List<SecondaryStory> = listOf(
    SecondaryStory(
        id = "s1",
        kicker = "SUPER LEAGUE KRIMI",
        headline = "Wahnsinn in der 94. Minute! Dieses Traumtor stellt die Liga auf den Kopf",
        summary = "Vor ausverkaufter Kulisse dreht der Aussenseiter in der Nachspielzeit ein verloren geglaubtes Spiel.",
        category = "Sport",
        timestamp = "vor 28 Min.",
        comments = 96,
        badge = SecondaryBadge.LIVE,
        imageSource = "preset:stadium"
    ),
    SecondaryStory(
        id = "s2",
        kicker = "MEDIENKONFERENZ IN BERN",
        headline = "Paukenschlag am Podium: Neue Regeln für den Schweizer Winterverkehr",
        summary = "Nach intensiven Gesprächen stellen die Verantwortlichen den Massnahmenplan für die kommenden Wochen vor.",
        category = "Schweiz",
        timestamp = "vor 1 Std.",
        comments = 241,
        badge = SecondaryBadge.UPDATE,
        imageSource = "preset:breaking"
    ),
    SecondaryStory(
        id = "s3",
        kicker = "GRAUBÜNDEN REPORTAGE",
        headline = "Traumwetter auf 2000 Metern: Hier herrscht jetzt absoluter Ausnahmezustand",
        summary = "Die Züge ins Engadin sind voll besetzt, Bergbahnen melden den besten Saisonstart seit Jahren.",
        category = "Life",
        timestamp = "vor 2 Std.",
        comments = 54,
        badge = SecondaryBadge.VIDEO,
        imageSource = "preset:alpine"
    )
)

fun defaultTwentyMinSecondaryStories(): List<SecondaryStory> = listOf(
    SecondaryStory(
        id = "s1",
        kicker = "Sport",
        headline = "Last-Minute-Drama im Stadion: Fans stürmen vor Jubel auf die Ränge",
        summary = "Mit einem präzisen Distanzschuss fällt die Entscheidung tief in der Nachspielzeit.",
        category = "Sport",
        timestamp = "vor 18 Min.",
        comments = 132,
        badge = SecondaryBadge.VIDEO,
        imageSource = "preset:stadium"
    ),
    SecondaryStory(
        id = "s2",
        kicker = "Schweiz",
        headline = "Das entscheidet sich heute bei der Medienkonferenz in Bern",
        summary = "Alle wichtigen Punkte und Reaktionen live im Überblick für Pendlerinnen und Pendler.",
        category = "Schweiz",
        timestamp = "vor 45 Min.",
        comments = 289,
        badge = SecondaryBadge.LIVE,
        imageSource = "preset:breaking"
    ),
    SecondaryStory(
        id = "s3",
        kicker = "Reisen",
        headline = "Ansturm auf die Alpen: So umgehst du den grössten Rückreise-Stau",
        summary = "Wer clever plant, spart auf der Fahrt durch Graubünden bis zu zwei Stunden Zeit.",
        category = "Schweiz",
        timestamp = "vor 2 Std.",
        comments = 74,
        badge = SecondaryBadge.NONE,
        imageSource = "preset:alpine"
    )
)

object PresetFactory {
    fun blickDefault(): FrontPageDocument = FrontPageDocument(
        template = PaperTemplate.BLICK,
        mastheadTitle = "Blick",
        badgeText = "B",
        editionSubtitle = "Schweiz",
        dateLine = "Freitag, 25. Dezember 2026",
        weatherText = "Zürich 6°",
        cityLabel = "Zürich",
        navTabsCsv = "News,Sport,Video,People,Wirtschaft,Life,Schweiz",
        accentHex = "#E2001A",
        tickerEnabled = true,
        tickerLabel = "NEWS-TICKER",
        tickerText = "SBB meldet neue Rekordpünktlichkeit über die Feiertage  •  Nati-Aufgebot sorgt für Überraschung  •  Kaiserwetter in den Alpen",
        headlineFont = HeadlineFontStyle.MODERN_SANS,
        headlineScale = 1.0f,
        headlineUppercase = false,
        heroLayoutStyle = HeroLayoutStyle.STACKED,
        roundedCorners = false,
        heroKicker = "EXKLUSIV IN ZÜRICH",
        heroKickerAlert = true,
        heroBadge = SecondaryBadge.EXKLUSIV,
        heroHeadline = "Jetzt spricht der geheimnisvolle Weihnachts-Gönner vom Bellevue",
        heroLead = "Mitten im Zürcher Abendverkehr sorgt eine überraschende Aktion für leuchtende Augen. Ein Insider verrät jetzt, wer wirklich hinter der Geste steckt.",
        heroImageSource = "preset:zurich",
        secondaryStories = defaultBlickSecondaryStories()
    )

    fun twentyMinDefault(): FrontPageDocument = FrontPageDocument(
        template = PaperTemplate.TWENTY_MIN,
        mastheadTitle = "Minuten",
        badgeText = "20",
        editionSubtitle = "News",
        dateLine = "25. Dezember 2026",
        weatherText = "6° Zürich",
        cityLabel = "Zürich",
        navTabsCsv = "Front,Schweiz,Ausland,Sport,People,Digital,Wissen",
        accentHex = "#0052B4",
        tickerEnabled = true,
        tickerLabel = "EILMELDUNG",
        tickerText = "Ausnahmezustand im Winter-Reiseverkehr: Zusatzzüge Richtung Graubünden im Einsatz",
        headlineFont = HeadlineFontStyle.MODERN_SANS,
        headlineScale = 1.0f,
        headlineUppercase = false,
        heroLayoutStyle = HeroLayoutStyle.STACKED,
        roundedCorners = true,
        heroKicker = "Zürich",
        heroKickerAlert = false,
        heroBadge = SecondaryBadge.UPDATE,
        heroHeadline = "Geheim-Aktion am Bellevue: Jetzt äussert sich der Initiant selbst",
        heroLead = "Die überraschende Geste an der Limmat geht viral. Auf Social Media überschlagen sich die Reaktionen der Community.",
        heroAuthor = "Redaktion 20min",
        heroTimestamp = "vor 8 Min.",
        heroComments = 318,
        heroImageSource = "preset:zurich",
        secondaryStories = defaultTwentyMinSecondaryStories()
    )

    fun switchTemplate(current: FrontPageDocument, target: PaperTemplate): FrontPageDocument {
        val isDefaultMasthead = current.mastheadTitle.equals("Blick", ignoreCase = true) ||
            current.mastheadTitle.equals("Minuten", ignoreCase = true) ||
            current.mastheadTitle.equals("20 Minuten", ignoreCase = true)
        return when (target) {
            PaperTemplate.BLICK -> current.copy(
                template = PaperTemplate.BLICK,
                mastheadTitle = if (isDefaultMasthead) "Blick" else current.mastheadTitle,
                badgeText = "B",
                accentHex = "#E2001A",
                tickerLabel = if (current.tickerLabel == "EILMELDUNG") "NEWS-TICKER" else current.tickerLabel,
                navTabsCsv = "News,Sport,Video,People,Wirtschaft,Life,Schweiz",
                roundedCorners = false
            )
            PaperTemplate.TWENTY_MIN -> current.copy(
                template = PaperTemplate.TWENTY_MIN,
                mastheadTitle = if (isDefaultMasthead) "Minuten" else current.mastheadTitle,
                badgeText = if (current.badgeText == "B") "20" else current.badgeText,
                accentHex = "#0052B4",
                tickerLabel = if (current.tickerLabel == "NEWS-TICKER") "EILMELDUNG" else current.tickerLabel,
                navTabsCsv = "Front,Schweiz,Ausland,Sport,People,Digital,Wissen",
                roundedCorners = true
            )
        }
    }
}

object StoryJsonCodec {
    fun encodeStories(stories: List<SecondaryStory>): String {
        val array = JSONArray()
        stories.forEach { s ->
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("kicker", s.kicker)
            obj.put("headline", s.headline)
            obj.put("summary", s.summary)
            obj.put("category", s.category)
            obj.put("timestamp", s.timestamp)
            obj.put("comments", s.comments)
            obj.put("badge", s.badge.id)
            obj.put("imageSource", s.imageSource)
            array.put(obj)
        }
        return array.toString()
    }

    fun decodeStories(json: String): List<SecondaryStory> {
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        SecondaryStory(
                            id = obj.optString("id", "s$i"),
                            kicker = obj.optString("kicker", ""),
                            headline = obj.optString("headline", ""),
                            summary = obj.optString("summary", ""),
                            category = obj.optString("category", "News"),
                            timestamp = obj.optString("timestamp", "vor 1 Std."),
                            comments = obj.optInt("comments", 0),
                            badge = SecondaryBadge.fromId(obj.optString("badge", "NONE")),
                            imageSource = obj.optString("imageSource", "preset:zurich")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            defaultBlickSecondaryStories()
        }
    }

    fun encodeStringList(list: List<String>): String {
        val array = JSONArray()
        list.forEach { array.put(it) }
        return array.toString()
    }

    fun decodeStringList(json: String): List<String> {
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getString(i))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

data class AccentPreset(val name: String, val hex: String)

val StudioAccentPresets = listOf(
    AccentPreset("Blick Rot", "#E2001A"),
    AccentPreset("20min Blau", "#0052B4"),
    AccentPreset("Royal Blau", "#0B6EFD"),
    AccentPreset("Navy", "#0A2540"),
    AccentPreset("Smaragd", "#0D7A5F"),
    AccentPreset("Bernstein", "#D97706"),
    AccentPreset("Weinrot", "#9F1239"),
    AccentPreset("Noir", "#18181B")
)

data class PresetPhoto(val key: String, val label: String)

val BundledPresetPhotos = listOf(
    PresetPhoto("zurich", "Zürich Abend"),
    PresetPhoto("stadium", "Stadion"),
    PresetPhoto("breaking", "Medienkonferenz"),
    PresetPhoto("alpine", "Alpenzug")
)
