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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FrontPageDocument
import com.example.data.model.HeroLayoutStyle
import com.example.data.model.SecondaryBadge
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BlickBlack
import com.example.ui.theme.BlickBorder
import com.example.ui.theme.BlickDarkBorder
import com.example.ui.theme.BlickDarkCard
import com.example.ui.theme.BlickDarkSurface
import com.example.ui.theme.BlickGrayBg
import com.example.ui.theme.BlickMutedText
import com.example.ui.theme.BlickTickerBg
import com.example.ui.theme.InterFontFamily
import com.example.viewmodel.EditTarget

@Composable
fun BlickFrontPageCanvas(
    doc: FrontPageDocument,
    interactive: Boolean,
    onEditTarget: (EditTarget) -> Unit,
    onReadArticle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = doc.darkEdition
    val bg = if (isDark) BlickDarkSurface else Color.White
    val cardBg = if (isDark) BlickDarkCard else Color.White
    val dividerColor = if (isDark) BlickDarkBorder else BlickBorder
    val stripBg = if (isDark) Color(0xFF0A0A0A) else BlickGrayBg
    val ink = if (isDark) Color(0xFFF5F5F5) else BlickBlack
    val muted = if (isDark) Color(0xFFA8A8A8) else BlickMutedText
    val accent = doc.accentColor
    val headlineFont = resolveHeadlineFont(doc.headlineFont)
    val cornerShape = if (doc.roundedCorners) RoundedCornerShape(8.dp) else RoundedCornerShape(0.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
    ) {
        // 1. Authentic Blick.ch Top Header Bar with Iconic Red Rectangular Wordmark Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) BlickDarkCard else Color.White)
                .then(
                    if (interactive) Modifier.clickable { onEditTarget(EditTarget.MASTHEAD) } else Modifier
                )
                .padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (doc.roundedCorners) 4.dp else 0.dp))
                        .background(accent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = doc.mastheadTitle.ifBlank { "Blick" },
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        letterSpacing = (-1.1).sp,
                        maxLines = 1
                    )
                }
                if (doc.showSatireBadge) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .border(1.dp, accent, RoundedCornerShape(2.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = doc.satireBadgeText,
                            color = accent,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = doc.weatherText,
                        color = ink,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "FR",
                    color = muted,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(18.dp)
                )
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(18.dp)
                )
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 2. Crisp Horizontal Navigation Bar with Signature Red Bottom Active Rule
        HorizontalDivider(color = dividerColor, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) BlickDarkCard else Color.White)
                .then(
                    if (interactive) Modifier.clickable { onEditTarget(EditTarget.MASTHEAD) } else Modifier
                )
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            doc.navTabs.forEachIndexed { index, tab ->
                val isActive = index == 0
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = tab.uppercase(),
                        color = if (isActive) accent else ink,
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(3.dp)
                            .background(if (isActive) accent else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = dividerColor, thickness = 1.dp)

        // 3. Dark High-Contrast Breaking News Ticker Strip
        if (doc.tickerEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlickTickerBg)
                    .then(
                        if (interactive) Modifier.clickable { onEditTarget(EditTarget.TICKER) } else Modifier
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .background(accent)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    PulsingLiveDot(color = Color.White, sizeDp = 5)
                    Text(
                        text = doc.tickerLabel.ifBlank { "NEWS-TICKER" }.uppercase(),
                        color = Color.White,
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp
                    )
                }
                Text(
                    text = doc.tickerText,
                    color = Color.White,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Main Lead Story (Hero)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg)
                .then(
                    if (interactive) Modifier.clickable { onEditTarget(EditTarget.HERO_STORY) } else Modifier
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (doc.roundedCorners) 10.dp else 0.dp, vertical = if (doc.roundedCorners) 8.dp else 0.dp)
                    .clip(cornerShape)
            ) {
                StoryImage(
                    imageSource = doc.heroImageSource,
                    contentDescription = doc.heroHeadline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(doc.imageAspect.ratio)
                )

                // Dark scrim for overlay layout or subtle legibility
                if (doc.heroLayoutStyle == HeroLayoutStyle.OVERLAY) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.2f),
                                        Color.Black.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                }

                // Corner Badge
                if (doc.heroBadge != SecondaryBadge.NONE) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        NewsBadgeChip(
                            badge = doc.heroBadge,
                            accentColor = accent,
                            rounded = doc.roundedCorners
                        )
                    }
                }

                // Photo Credit
                if (doc.heroImageCredit.isNotBlank() && doc.heroLayoutStyle == HeroLayoutStyle.STACKED) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .background(Color.Black.copy(alpha = 0.58f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = doc.heroImageCredit,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontFamily = InterFontFamily
                        )
                    }
                }

                // Overlay Headline Mode
                if (doc.heroLayoutStyle == HeroLayoutStyle.OVERLAY) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        if (doc.heroKicker.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .background(if (doc.heroKickerAlert) accent else Color.Black.copy(alpha = 0.82f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = doc.heroKicker.uppercase(),
                                    color = Color.White,
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.6.sp
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            text = if (doc.headlineUppercase) doc.heroHeadline.uppercase() else doc.heroHeadline,
                            color = Color.White,
                            fontFamily = headlineFont,
                            fontWeight = FontWeight.Black,
                            fontSize = (26f * doc.headlineScale).sp,
                            lineHeight = (29f * doc.headlineScale).sp
                        )
                    }
                }
            }

            // Stacked Headline Mode (Signature Blick.ch Look)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                if (doc.heroLayoutStyle == HeroLayoutStyle.STACKED) {
                    if (doc.heroKicker.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(14.dp)
                                    .background(accent)
                            )
                            Text(
                                text = doc.heroKicker.uppercase(),
                                color = if (doc.heroKickerAlert) accent else ink,
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 0.6.sp
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                    }
                    Text(
                        text = if (doc.headlineUppercase) doc.heroHeadline.uppercase() else doc.heroHeadline,
                        color = ink,
                        fontFamily = headlineFont,
                        fontWeight = FontWeight.Black,
                        fontSize = (27f * doc.headlineScale).sp,
                        lineHeight = (30f * doc.headlineScale).sp,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Text(
                    text = doc.heroLead,
                    color = ink.copy(alpha = 0.85f),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(10.dp))

                // Author, Timestamp, Comments & Read Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = doc.heroAuthor,
                            color = muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Normal
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = muted,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(text = doc.heroTimestamp, color = muted, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = doc.heroComments.toString(),
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (interactive) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onReadArticle() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Lesen",
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        // 5. Bold Section Bar + Secondary Stories Grid (Authentic Blick Rhythm)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(stripBg)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(16.dp)
                    .background(accent)
            )
            Text(
                text = "WEITERE TOP-NEWS",
                color = ink,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = doc.dateLine,
                color = muted,
                fontSize = 10.5.sp
            )
        }

        val stories = doc.secondaryStories
        if (stories.isNotEmpty()) {
            val first = stories[0]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg)
                    .then(
                        if (interactive) Modifier.clickable { onEditTarget(EditTarget.SECONDARY_0) } else Modifier
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .aspectRatio(4f / 3f)
                        .clip(cornerShape)
                ) {
                    StoryImage(
                        imageSource = first.imageSource,
                        contentDescription = first.headline,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (first.badge != SecondaryBadge.NONE) {
                        Box(modifier = Modifier.align(Alignment.TopStart).padding(5.dp)) {
                            NewsBadgeChip(first.badge, accent, doc.roundedCorners, compact = true)
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = first.kicker.uppercase(),
                        color = accent,
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = first.headline,
                        color = ink,
                        fontFamily = headlineFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        lineHeight = 18.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = first.timestamp, color = muted, fontSize = 10.5.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = muted,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(text = first.comments.toString(), color = muted, fontSize = 10.5.sp)
                        }
                    }
                }
            }
            HorizontalDivider(
                color = dividerColor,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }

        if (stories.size >= 3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(1, 2).forEach { idx ->
                    val item = stories[idx]
                    val target = if (idx == 1) EditTarget.SECONDARY_1 else EditTarget.SECONDARY_2
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (interactive) Modifier.clickable { onEditTarget(target) } else Modifier
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                                .clip(cornerShape)
                        ) {
                            StoryImage(
                                imageSource = item.imageSource,
                                contentDescription = item.headline,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (item.badge != SecondaryBadge.NONE) {
                                Box(modifier = Modifier.align(Alignment.TopStart).padding(5.dp)) {
                                    NewsBadgeChip(item.badge, accent, doc.roundedCorners, compact = true)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.kicker.uppercase(),
                            color = accent,
                            fontFamily = BarlowCondensedFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.headline,
                            color = ink,
                            fontFamily = headlineFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            lineHeight = 16.5.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${item.category} • ${item.timestamp}",
                            color = muted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Clean Edition Footer Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${doc.mastheadTitle} • ${doc.editionSubtitle}".uppercase(),
                color = Color.White,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp
            )
            Text(
                text = if (doc.showSatireBadge) doc.satireBadgeText else doc.cityLabel,
                color = Color.White.copy(alpha = 0.9f),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp
            )
        }
    }
}
