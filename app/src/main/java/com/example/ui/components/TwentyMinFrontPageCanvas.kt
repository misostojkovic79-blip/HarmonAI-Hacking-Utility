package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FrontPageDocument
import com.example.data.model.HeroLayoutStyle
import com.example.data.model.SecondaryBadge
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.TwentyMinBorder
import com.example.ui.theme.TwentyMinBreakingRed
import com.example.ui.theme.TwentyMinDarkBorder
import com.example.ui.theme.TwentyMinDarkCard
import com.example.ui.theme.TwentyMinDarkSurface
import com.example.ui.theme.TwentyMinMutedText
import com.example.ui.theme.TwentyMinNavy
import com.example.ui.theme.TwentyMinSkyTint
import com.example.viewmodel.EditTarget

@Composable
fun TwentyMinFrontPageCanvas(
    doc: FrontPageDocument,
    interactive: Boolean,
    onEditTarget: (EditTarget) -> Unit,
    onReadArticle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = doc.darkEdition
    val bg = if (isDark) TwentyMinDarkSurface else Color.White
    val cardBg = if (isDark) TwentyMinDarkCard else Color.White
    val softTint = if (isDark) Color(0xFF142033) else TwentyMinSkyTint.copy(alpha = 0.65f)
    val dividerColor = if (isDark) TwentyMinDarkBorder else TwentyMinBorder
    val ink = if (isDark) Color(0xFFF1F5F9) else TwentyMinNavy
    val muted = if (isDark) Color(0xFF94A3B8) else TwentyMinMutedText
    val accent = doc.accentColor
    val headlineFont = resolveHeadlineFont(doc.headlineFont)
    val mediaCorner = if (doc.roundedCorners) RoundedCornerShape(14.dp) else RoundedCornerShape(2.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
    ) {
        // 1. Modernized 20min.ch Top Header: Rounded Geometric "20" Badge separated cleanly beside Wordmark
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) TwentyMinDarkCard else Color.White)
                .then(
                    if (interactive) Modifier.clickable { onEditTarget(EditTarget.MASTHEAD) } else Modifier
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 40.dp, height = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent)
                ) {
                    Text(
                        text = doc.badgeText.ifBlank { "20" }.take(3),
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 19.sp,
                        letterSpacing = (-1.0).sp
                    )
                }
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = doc.mastheadTitle.ifBlank { "Minuten" },
                        color = ink,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.5).sp,
                        maxLines = 1
                    )
                    if (doc.editionSubtitle.isNotBlank()) {
                        Text(
                            text = doc.editionSubtitle,
                            color = accent,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        )
                    }
                }
                if (doc.showSatireBadge) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(softTint)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = doc.satireBadgeText,
                            color = accent,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = softTint,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = doc.weatherText,
                            color = ink,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Outlined.NotificationsNone,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(19.dp)
                )
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 2. Clean Airy Horizontal Navigation Pills ("Front", "Schweiz", "Sport"...)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) TwentyMinDarkCard else Color.White)
                .then(
                    if (interactive) Modifier.clickable { onEditTarget(EditTarget.MASTHEAD) } else Modifier
                )
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            doc.navTabs.forEachIndexed { index, tab ->
                val isActive = index == 0
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isActive) accent else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (isActive) accent else dividerColor,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (isActive) Color.White else ink.copy(alpha = 0.85f),
                        fontFamily = InterFontFamily,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
        }
        HorizontalDivider(color = dividerColor, thickness = 1.dp)

        // 3. Modern 20min Breaking News Alert Pill Banner
        if (doc.tickerEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDark) Color(0xFF3A141D) else Color(0xFFFFF1F2))
                    .border(
                        1.dp,
                        TwentyMinBreakingRed.copy(alpha = 0.25f),
                        RoundedCornerShape(10.dp)
                    )
                    .then(
                        if (interactive) Modifier.clickable { onEditTarget(EditTarget.TICKER) } else Modifier
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(TwentyMinBreakingRed)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    PulsingLiveDot(color = Color.White, sizeDp = 5)
                    Text(
                        text = doc.tickerLabel.ifBlank { "EILMELDUNG" }.uppercase(),
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.4.sp
                    )
                }
                Text(
                    text = doc.tickerText,
                    color = if (isDark) Color(0xFFFFD6DC) else Color(0xFF7F1D1D),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Airy Hero Card with Generous Whitespace & Modern Typography
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg)
                .then(
                    if (interactive) Modifier.clickable { onEditTarget(EditTarget.HERO_STORY) } else Modifier
                )
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(mediaCorner)
            ) {
                StoryImage(
                    imageSource = doc.heroImageSource,
                    contentDescription = doc.heroHeadline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(doc.imageAspect.ratio)
                )

                if (doc.heroLayoutStyle == HeroLayoutStyle.OVERLAY) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.15f),
                                        Color(0xFF0A192F).copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                }

                if (doc.heroBadge != SecondaryBadge.NONE) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        NewsBadgeChip(doc.heroBadge, accent, rounded = true)
                    }
                }

                if (doc.heroLayoutStyle == HeroLayoutStyle.OVERLAY) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        if (doc.heroKicker.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (doc.heroKickerAlert) TwentyMinBreakingRed else accent)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = doc.heroKicker,
                                    color = Color.White,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            text = if (doc.headlineUppercase) doc.heroHeadline.uppercase() else doc.heroHeadline,
                            color = Color.White,
                            fontFamily = headlineFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (24f * doc.headlineScale).sp,
                            lineHeight = (28f * doc.headlineScale).sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (doc.heroLayoutStyle == HeroLayoutStyle.STACKED) {
                if (doc.heroKicker.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (doc.heroKickerAlert) TwentyMinBreakingRed.copy(alpha = 0.12f) else softTint)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = doc.heroKicker,
                                color = if (doc.heroKickerAlert) TwentyMinBreakingRed else accent,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                        if (doc.heroImageCredit.isNotBlank()) {
                            Text(
                                text = doc.heroImageCredit,
                                color = muted,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    text = if (doc.headlineUppercase) doc.heroHeadline.uppercase() else doc.heroHeadline,
                    color = ink,
                    fontFamily = headlineFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (24f * doc.headlineScale).sp,
                    lineHeight = (28f * doc.headlineScale).sp,
                    letterSpacing = (-0.5).sp
                )
                Spacer(Modifier.height(7.dp))
            }

            Text(
                text = doc.heroLead,
                color = ink.copy(alpha = 0.78f),
                fontFamily = InterFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(text = doc.heroTimestamp, color = muted, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${doc.heroComments}",
                            color = accent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (interactive) {
                        Text(
                            text = "Artikel lesen",
                            color = accent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(softTint)
                                .clickable { onReadArticle() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 5. Signature 20min "Meistgelesen" Soft-Blue Numbered Card Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(softTint)
                .padding(14.dp)
        ) {
            Text(
                text = "Meistgelesen",
                color = accent,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(8.dp))
            doc.mostReadTitles.take(3).forEachIndexed { idx, title ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accent)
                    ) {
                        Text(
                            text = "${idx + 1}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = title,
                        color = ink,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (idx < 2) {
                    HorizontalDivider(
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier.padding(start = 32.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 6. Authentic 20min.ch Horizontal Teasers (Text Left, Rounded Thumbnail Right)
        Text(
            text = "Aktuell im Feed",
            color = ink,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )
        doc.secondaryStories.take(3).forEachIndexed { idx, story ->
            val target = when (idx) {
                0 -> EditTarget.SECONDARY_0
                1 -> EditTarget.SECONDARY_1
                else -> EditTarget.SECONDARY_2
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (interactive) Modifier.clickable { onEditTarget(target) } else Modifier
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = story.kicker.ifBlank { story.category },
                            color = accent,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        if (story.badge != SecondaryBadge.NONE) {
                            NewsBadgeChip(story.badge, accent, rounded = true, compact = true)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = story.headline,
                        color = ink,
                        fontFamily = headlineFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = story.timestamp, color = muted, fontSize = 10.5.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = muted,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(text = "${story.comments}", color = muted, fontSize = 10.5.sp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 82.dp)
                        .clip(RoundedCornerShape(if (doc.roundedCorners) 12.dp else 4.dp))
                ) {
                    StoryImage(
                        imageSource = story.imageSource,
                        contentDescription = story.headline,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            if (idx < doc.secondaryStories.lastIndex) {
                HorizontalDivider(
                    color = dividerColor,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }

        // Clean Airy Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(softTint)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${doc.badgeText} ${doc.mastheadTitle} • ${doc.dateLine}",
                color = ink.copy(alpha = 0.75f),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (doc.showSatireBadge) doc.satireBadgeText else doc.cityLabel,
                color = accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
