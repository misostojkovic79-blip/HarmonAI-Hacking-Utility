package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.FrontPageDocument
import com.example.data.model.HeadlineFontStyle
import com.example.data.model.HeroLayoutStyle
import com.example.data.model.ImageAspectOption
import com.example.data.model.PaperTemplate
import com.example.data.model.SecondaryBadge
import com.example.data.model.StoryJsonCodec

@Entity(tableName = "front_pages")
data class FrontPageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val templateId: String,
    val mastheadTitle: String,
    val badgeText: String,
    val editionSubtitle: String,
    val dateLine: String,
    val weatherText: String,
    val cityLabel: String,
    val navTabsCsv: String,
    val accentHex: String,
    val tickerEnabled: Boolean,
    val tickerLabel: String,
    val tickerText: String,
    val darkEdition: Boolean,
    val showSatireBadge: Boolean,
    val satireBadgeText: String,
    val headlineFontId: String,
    val headlineScale: Float,
    val headlineUppercase: Boolean,
    val heroLayoutStyleId: String,
    val imageAspectId: String,
    val roundedCorners: Boolean,
    val heroKicker: String,
    val heroKickerAlert: Boolean,
    val heroHeadline: String,
    val heroLead: String,
    val heroBody: String,
    val heroAuthor: String,
    val heroTimestamp: String,
    val heroComments: Int,
    val heroImageSource: String,
    val heroImageCredit: String,
    val heroBadgeId: String,
    val secondaryStoriesJson: String,
    val mostReadJson: String,
    val updatedAt: Long
) {
    fun toDocument(): FrontPageDocument = FrontPageDocument(
        id = id,
        template = PaperTemplate.fromId(templateId),
        mastheadTitle = mastheadTitle,
        badgeText = badgeText,
        editionSubtitle = editionSubtitle,
        dateLine = dateLine,
        weatherText = weatherText,
        cityLabel = cityLabel,
        navTabsCsv = navTabsCsv,
        accentHex = accentHex,
        tickerEnabled = tickerEnabled,
        tickerLabel = tickerLabel,
        tickerText = tickerText,
        darkEdition = darkEdition,
        showSatireBadge = showSatireBadge,
        satireBadgeText = satireBadgeText,
        headlineFont = HeadlineFontStyle.fromId(headlineFontId),
        headlineScale = headlineScale,
        headlineUppercase = headlineUppercase,
        heroLayoutStyle = HeroLayoutStyle.fromId(heroLayoutStyleId),
        imageAspect = ImageAspectOption.fromId(imageAspectId),
        roundedCorners = roundedCorners,
        heroKicker = heroKicker,
        heroKickerAlert = heroKickerAlert,
        heroHeadline = heroHeadline,
        heroLead = heroLead,
        heroBody = heroBody,
        heroAuthor = heroAuthor,
        heroTimestamp = heroTimestamp,
        heroComments = heroComments,
        heroImageSource = heroImageSource,
        heroImageCredit = heroImageCredit,
        heroBadge = SecondaryBadge.fromId(heroBadgeId),
        secondaryStories = StoryJsonCodec.decodeStories(secondaryStoriesJson),
        mostReadTitles = StoryJsonCodec.decodeStringList(mostReadJson),
        updatedAt = updatedAt
    )

    companion object {
        fun fromDocument(doc: FrontPageDocument): FrontPageEntity = FrontPageEntity(
            id = doc.id,
            templateId = doc.template.id,
            mastheadTitle = doc.mastheadTitle,
            badgeText = doc.badgeText,
            editionSubtitle = doc.editionSubtitle,
            dateLine = doc.dateLine,
            weatherText = doc.weatherText,
            cityLabel = doc.cityLabel,
            navTabsCsv = doc.navTabsCsv,
            accentHex = doc.accentHex,
            tickerEnabled = doc.tickerEnabled,
            tickerLabel = doc.tickerLabel,
            tickerText = doc.tickerText,
            darkEdition = doc.darkEdition,
            showSatireBadge = doc.showSatireBadge,
            satireBadgeText = doc.satireBadgeText,
            headlineFontId = doc.headlineFont.id,
            headlineScale = doc.headlineScale,
            headlineUppercase = doc.headlineUppercase,
            heroLayoutStyleId = doc.heroLayoutStyle.id,
            imageAspectId = doc.imageAspect.id,
            roundedCorners = doc.roundedCorners,
            heroKicker = doc.heroKicker,
            heroKickerAlert = doc.heroKickerAlert,
            heroHeadline = doc.heroHeadline,
            heroLead = doc.heroLead,
            heroBody = doc.heroBody,
            heroAuthor = doc.heroAuthor,
            heroTimestamp = doc.heroTimestamp,
            heroComments = doc.heroComments,
            heroImageSource = doc.heroImageSource,
            heroImageCredit = doc.heroImageCredit,
            heroBadgeId = doc.heroBadge.id,
            secondaryStoriesJson = StoryJsonCodec.encodeStories(doc.secondaryStories),
            mostReadJson = StoryJsonCodec.encodeStringList(doc.mostReadTitles),
            updatedAt = System.currentTimeMillis()
        )
    }
}
