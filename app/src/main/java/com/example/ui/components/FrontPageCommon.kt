package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.FrontPageDocument
import com.example.data.model.HeadlineFontStyle
import com.example.data.model.PaperTemplate
import com.example.data.model.SecondaryBadge
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BlickRed
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.TwentyMinBreakingRed
import com.example.ui.theme.TwentyMinVideoPurple
import com.example.util.ImageStorageHelper

fun resolveHeadlineFont(style: HeadlineFontStyle): FontFamily = when (style) {
    HeadlineFontStyle.MODERN_SANS -> InterFontFamily
    HeadlineFontStyle.TABLOID_CONDENSED -> BarlowCondensedFontFamily
    HeadlineFontStyle.IMPACT -> OswaldFontFamily
    HeadlineFontStyle.CLASSIC_SERIF -> PlayfairDisplayFontFamily
}

@Composable
fun StoryImage(
    imageSource: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val model = ImageStorageHelper.resolveModel(imageSource)
    val previewRes = if (imageSource.startsWith("preset:")) {
        ImageStorageHelper.presetDrawableRes(imageSource.removePrefix("preset:"))
    } else {
        ImageStorageHelper.presetDrawableRes("zurich")
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(previewRes) else null

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun PulsingLiveDot(color: Color = Color.White, sizeDp: Int = 7) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .alpha(pulse)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun NewsBadgeChip(
    badge: SecondaryBadge,
    accentColor: Color,
    rounded: Boolean,
    compact: Boolean = false
) {
    if (badge == SecondaryBadge.NONE) return

    val bg = when (badge) {
        SecondaryBadge.LIVE -> TwentyMinBreakingRed
        SecondaryBadge.VIDEO -> TwentyMinVideoPurple
        SecondaryBadge.EXKLUSIV -> accentColor
        SecondaryBadge.UPDATE -> Color(0xFF1E293B)
        SecondaryBadge.PLUS -> Color(0xFFD97706)
        SecondaryBadge.NONE -> Color.Transparent
    }
    val shape = if (rounded) RoundedCornerShape(6.dp) else RoundedCornerShape(2.dp)
    val padH = if (compact) 5.dp else 7.dp
    val padV = if (compact) 2.dp else 3.dp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .padding(horizontal = padH, vertical = padV)
    ) {
        if (badge == SecondaryBadge.LIVE) {
            PulsingLiveDot(color = Color.White, sizeDp = if (compact) 5 else 6)
        } else if (badge == SecondaryBadge.VIDEO) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
        }
        Text(
            text = badge.label,
            color = Color.White,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (compact) 9.sp else 10.sp,
            letterSpacing = 0.5.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderSheet(
    doc: FrontPageDocument,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = doc.darkEdition
    val bg = if (isDark) Color(0xFF111317) else Color.White
    val ink = if (isDark) Color(0xFFF3F4F6) else Color(0xFF111318)
    val muted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF5B6472)
    val accent = doc.accentColor
    val displayFont = resolveHeadlineFont(doc.headlineFont)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = bg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(if (doc.template == PaperTemplate.TWENTY_MIN) 6.dp else 2.dp)
                    ) {
                        Text(
                            text = if (doc.template == PaperTemplate.TWENTY_MIN) {
                                "${doc.badgeText} ${doc.mastheadTitle}"
                            } else {
                                doc.mastheadTitle
                            },
                            color = Color.White,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (doc.showSatireBadge) {
                        Text(
                            text = doc.satireBadgeText,
                            color = muted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Artikel schliessen",
                        tint = ink
                    )
                }
            }

            StoryImage(
                imageSource = doc.heroImageSource,
                contentDescription = doc.heroHeadline,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(doc.imageAspect.ratio)
            )
            if (doc.heroImageCredit.isNotBlank()) {
                Text(
                    text = doc.heroImageCredit,
                    color = muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = doc.heroKicker.uppercase(),
                    color = accent,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    letterSpacing = 0.6.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (doc.headlineUppercase) doc.heroHeadline.uppercase() else doc.heroHeadline,
                    color = ink,
                    fontFamily = displayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (26f * doc.headlineScale.coerceAtMost(1.15f)).sp,
                    lineHeight = (30f * doc.headlineScale.coerceAtMost(1.15f)).sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = doc.heroLead,
                    color = ink.copy(alpha = 0.88f),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 23.sp
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = doc.heroAuthor,
                        color = muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(text = doc.heroTimestamp, color = muted, fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(text = doc.heroComments.toString(), color = muted, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = if (isDark) Color(0xFF272B35) else BlickRed.copy(alpha = 0.16f))
                Spacer(Modifier.height(14.dp))
                doc.heroBody.split("\n\n").forEach { paragraph ->
                    if (paragraph.isNotBlank()) {
                        Text(
                            text = paragraph.trim(),
                            color = ink.copy(alpha = 0.9f),
                            fontFamily = InterFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 24.sp
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
