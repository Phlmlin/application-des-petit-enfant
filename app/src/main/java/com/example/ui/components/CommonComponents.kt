package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MintTeal
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.PrimaryVioletLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarGold
import kotlin.math.cos
import kotlin.math.sin

fun resolveTopicIcon(key: String): ImageVector = when (key) {
    "numbers" -> Icons.Rounded.Numbers
    "letters" -> Icons.Rounded.AutoStories
    "animals" -> Icons.Rounded.Pets
    "languages" -> Icons.Rounded.Translate
    "space" -> Icons.Rounded.RocketLaunch
    "city" -> Icons.Rounded.LocationCity
    "africa", "globe" -> Icons.Rounded.Public
    "calc" -> Icons.Rounded.Calculate
    "practical" -> Icons.Rounded.School
    "logic" -> Icons.Rounded.Psychology
    "culture" -> Icons.AutoMirrored.Rounded.MenuBook
    "apple" -> Icons.Rounded.Eco
    "plus" -> Icons.Rounded.Add
    "minus" -> Icons.Rounded.Remove
    "compare" -> Icons.Rounded.Balance
    "book" -> Icons.AutoMirrored.Rounded.MenuBook
    "puzzle" -> Icons.Rounded.Extension
    "food" -> Icons.Rounded.Restaurant
    "heart" -> Icons.Rounded.Favorite
    "leaf" -> Icons.Rounded.Eco
    "work" -> Icons.Rounded.Work
    "train" -> Icons.Rounded.DirectionsTransit
    "bolt" -> Icons.Rounded.Bolt
    "chart" -> Icons.Rounded.ShowChart
    "bulb" -> Icons.Rounded.Lightbulb
    "search" -> Icons.Rounded.Search
    "history" -> Icons.Rounded.HistoryEdu
    "science" -> Icons.Rounded.Science
    "edit" -> Icons.Rounded.Edit
    "swap" -> Icons.Rounded.SwapHoriz
    "computer" -> Icons.Rounded.Computer
    "steps" -> Icons.Rounded.Explore
    "perfect" -> Icons.Rounded.CheckCircle
    "compass" -> Icons.Rounded.Explore
    else -> Icons.Rounded.Star
}

@Composable
fun Soft3DCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .shadow(
            elevation = 8.dp,
            shape = shape,
            ambientColor = PrimaryViolet.copy(alpha = 0.14f),
            spotColor = PrimaryViolet.copy(alpha = 0.14f)
        )
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, BorderSoft.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun TopicIconBadge(
    iconKey: String,
    accentColor: Color,
    softColor: Color,
    size: Dp = 54.dp,
    iconSize: Dp = 28.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = accentColor.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(softColor, accentColor.copy(alpha = 0.28f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = resolveTopicIcon(iconKey),
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..maxStars) {
            Icon(
                imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = null,
                tint = if (i <= stars) StarGold else BorderSoft,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun CurrencyPill(
    stars: Int? = null,
    coins: Int? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BorderSoft),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (stars != null) {
                Icon(Icons.Rounded.Star, contentDescription = "Étoiles", tint = StarGold, modifier = Modifier.size(18.dp))
                Text(
                    text = stars.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (stars != null && coins != null) {
                Spacer(Modifier.width(4.dp))
            }
            if (coins != null) {
                Icon(Icons.Rounded.MonetizationOn, contentDescription = "Pièces", tint = CoralOrange, modifier = Modifier.size(18.dp))
                Text(
                    text = coins.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun SmilingStarGraphic(modifier: Modifier = Modifier, size: Dp = 68.dp) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.48f
        val innerR = outerR * 0.50f
        val starPath = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians((-90 + i * 36).toDouble())
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        drawPath(starPath, color = StarGold)
        // Soft highlight
        drawCircle(
            color = Color(0xFFFFEC99),
            radius = outerR * 0.25f,
            center = Offset(cx - outerR * 0.14f, cy - outerR * 0.16f)
        )
        // Cute eyes & smile
        val ink = Color(0xFF4A3300)
        drawCircle(ink, outerR * 0.08f, Offset(cx - outerR * 0.16f, cy - outerR * 0.02f))
        drawCircle(ink, outerR * 0.08f, Offset(cx + outerR * 0.16f, cy - outerR * 0.02f))
        val smile = Path().apply {
            moveTo(cx - outerR * 0.14f, cy + outerR * 0.12f)
            quadraticTo(cx, cy + outerR * 0.26f, cx + outerR * 0.14f, cy + outerR * 0.12f)
        }
        drawPath(smile, ink, style = Stroke(width = outerR * 0.08f, cap = StrokeCap.Round))
    }
}

@Composable
fun AppleGraphic(
    eaten: Boolean = false,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val bodyColor = if (eaten) Color(0xFFD5D2E4) else Color(0xFFFF5A5F)
        val leafColor = if (eaten) Color(0xFFB5B2C6) else EmeraldGreen

        // Apple body
        drawCircle(bodyColor, radius = w * 0.34f, center = Offset(w * 0.40f, h * 0.58f))
        drawCircle(bodyColor, radius = w * 0.34f, center = Offset(w * 0.60f, h * 0.58f))
        // Shine
        if (!eaten) {
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = w * 0.08f,
                center = Offset(w * 0.34f, h * 0.46f)
            )
        }
        // Stem
        drawLine(
            color = Color(0xFF7A4E33),
            start = Offset(w * 0.50f, h * 0.30f),
            end = Offset(w * 0.53f, h * 0.14f),
            strokeWidth = w * 0.07f,
            cap = StrokeCap.Round
        )
        // Leaf
        val leaf = Path().apply {
            moveTo(w * 0.52f, h * 0.24f)
            quadraticTo(w * 0.72f, h * 0.10f, w * 0.74f, h * 0.28f)
            quadraticTo(w * 0.60f, h * 0.32f, w * 0.52f, h * 0.24f)
            close()
        }
        drawPath(leaf, leafColor)
    }
}

@Composable
fun ConfettiOverlay(trigger: Int, modifier: Modifier = Modifier) {
    if (trigger <= 0) return
    val progress = remember(trigger) { Animatable(0f) }
    val particles = remember(trigger) {
        val colors = listOf(PrimaryViolet, StarGold, MintTeal, CoralOrange, BerryPink, EmeraldGreen, SkyBlue)
        List(26) { idx ->
            Triple(
                (idx * 37 % 100) / 100f,
                colors[idx % colors.size],
                6f + (idx % 5) * 2.5f
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(1400, easing = LinearEasing))
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val p = progress.value
            particles.forEachIndexed { idx, (xFrac, color, radius) ->
                val drift = sin((p * 6f + idx).toDouble()).toFloat() * 24f
                val x = size.width * xFrac + drift
                val startY = -30f - (idx % 4) * 40f
                val y = startY + (size.height + 120f) * p
                val alpha = (1f - p * 0.85f).coerceIn(0f, 1f)
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y)
                )
            }
        }
    }
}

enum class MainTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val tag: String
) {
    HOME("home", "Accueil", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    LEARN("learn", "Apprendre", Icons.Rounded.School, Icons.Outlined.School, "nav_learn"),
    GAMES("games", "Jeux", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
    REWARDS("rewards", "Succès", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_rewards"),
    PROFILE("profile", "Profil", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun AcademyBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 6.dp)
                        .testTag(tab.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) PrimaryViolet.copy(alpha = 0.14f) else Color.Transparent
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label,
                            tint = if (selected) PrimaryViolet else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) PrimaryViolet else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GradientPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    startColor: Color = PrimaryViolet,
    endColor: Color = PrimaryVioletLight
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .height(54.dp)
            .shadow(
                elevation = if (enabled) 6.dp else 0.dp,
                shape = shape,
                ambientColor = startColor.copy(alpha = 0.35f),
                spotColor = startColor.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(
                if (enabled) Brush.horizontalGradient(listOf(startColor, endColor))
                else Brush.horizontalGradient(listOf(BorderSoft, BorderSoft))
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
