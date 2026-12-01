package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.AcademyCatalog

@Composable
fun AvatarCharacter(
    skinIndex: Int,
    hairIndex: Int,
    shirtIndex: Int,
    accessoryId: String,
    modifier: Modifier = Modifier,
    size: Dp = 110.dp
) {
    val skin = AcademyCatalog.skinColors[skinIndex.coerceIn(0, AcademyCatalog.skinColors.lastIndex)]
    val hair = AcademyCatalog.hairColors[hairIndex.coerceIn(0, AcademyCatalog.hairColors.lastIndex)]
    val shirt = AcademyCatalog.shirtColors[shirtIndex.coerceIn(0, AcademyCatalog.shirtColors.lastIndex)]

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Avatar personnalisé de l’enfant" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val sx = w / 120f
        val sy = h / 145f

        // Soft circular backdrop glow
        drawCircle(
            color = Color(0xFFECE7FF),
            radius = 52f * sx,
            center = Offset(60f * sx, 80f * sy)
        )

        // Shirt / Torso
        drawRoundRect(
            color = shirt,
            topLeft = Offset(30f * sx, 92f * sy),
            size = Size(60f * sx, 46f * sy),
            cornerRadius = CornerRadius(20f * sx, 20f * sy)
        )
        // Collar detail
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = 12f * sx,
            center = Offset(60f * sx, 94f * sy)
        )

        // Neck
        drawRoundRect(
            color = skin,
            topLeft = Offset(52f * sx, 76f * sy),
            size = Size(16f * sx, 20f * sy),
            cornerRadius = CornerRadius(6f * sx, 6f * sy)
        )

        // Ears
        drawCircle(color = skin, radius = 7f * sx, center = Offset(28f * sx, 64f * sy))
        drawCircle(color = skin, radius = 7f * sx, center = Offset(92f * sx, 64f * sy))

        // Head
        drawCircle(
            color = skin,
            radius = 33f * sx,
            center = Offset(60f * sx, 62f * sy)
        )

        // Hair cap & swoop
        val hairPath = Path().apply {
            moveTo(26f * sx, 62f * sy)
            cubicTo(24f * sx, 22f * sy, 96f * sx, 22f * sy, 94f * sx, 62f * sy)
            quadraticTo(82f * sx, 41f * sy, 60f * sx, 44f * sy)
            quadraticTo(38f * sx, 41f * sy, 26f * sx, 62f * sy)
            close()
        }
        drawPath(path = hairPath, color = hair)

        // Rosy cheeks
        drawCircle(color = Color(0xFFFF8FA3).copy(alpha = 0.45f), radius = 6f * sx, center = Offset(40f * sx, 73f * sy))
        drawCircle(color = Color(0xFFFF8FA3).copy(alpha = 0.45f), radius = 6f * sx, center = Offset(80f * sx, 73f * sy))

        // Eyes with sparkle
        val eyeColor = Color(0xFF2B1B12)
        drawCircle(color = eyeColor, radius = 4.4f * sx, center = Offset(48f * sx, 64f * sy))
        drawCircle(color = eyeColor, radius = 4.4f * sx, center = Offset(72f * sx, 64f * sy))
        drawCircle(color = Color.White, radius = 1.6f * sx, center = Offset(49.5f * sx, 62.5f * sy))
        drawCircle(color = Color.White, radius = 1.6f * sx, center = Offset(73.5f * sx, 62.5f * sy))

        // Warm smile
        val smilePath = Path().apply {
            moveTo(49f * sx, 76f * sy)
            quadraticTo(60f * sx, 86f * sy, 71f * sx, 76f * sy)
        }
        drawPath(
            path = smilePath,
            color = eyeColor,
            style = Stroke(width = 3.2f * sx, cap = StrokeCap.Round)
        )

        // Accessories (pure vector!)
        when (accessoryId) {
            "chapeau" -> {
                // Top hat brim
                drawRoundRect(
                    color = Color(0xFF2B2748),
                    topLeft = Offset(30f * sx, 27f * sy),
                    size = Size(60f * sx, 7f * sy),
                    cornerRadius = CornerRadius(4f * sx, 4f * sy)
                )
                // Top hat crown
                drawRoundRect(
                    color = Color(0xFF2B2748),
                    topLeft = Offset(40f * sx, 6f * sy),
                    size = Size(40f * sx, 24f * sy),
                    cornerRadius = CornerRadius(6f * sx, 6f * sy)
                )
                // Gold ribbon
                drawRect(
                    color = Color(0xFFFFC83D),
                    topLeft = Offset(40f * sx, 22f * sy),
                    size = Size(40f * sx, 5f * sy)
                )
            }
            "couronne" -> {
                val crown = Path().apply {
                    moveTo(37f * sx, 31f * sy)
                    lineTo(34f * sx, 11f * sy)
                    lineTo(48f * sx, 21f * sy)
                    lineTo(60f * sx, 7f * sy)
                    lineTo(72f * sx, 21f * sy)
                    lineTo(86f * sx, 11f * sy)
                    lineTo(83f * sx, 31f * sy)
                    close()
                }
                drawPath(crown, Color(0xFFFFC83D))
                drawCircle(Color(0xFFFF6F91), 3f * sx, Offset(60f * sx, 23f * sy))
                drawCircle(Color(0xFF4ECDC4), 2.4f * sx, Offset(47f * sx, 24f * sy))
                drawCircle(Color(0xFF4ECDC4), 2.4f * sx, Offset(73f * sx, 24f * sy))
            }
            "diplome" -> {
                // Graduation cap mortarboard
                val capTop = Path().apply {
                    moveTo(60f * sx, 6f * sy)
                    lineTo(95f * sx, 19f * sy)
                    lineTo(60f * sx, 30f * sy)
                    lineTo(25f * sx, 19f * sy)
                    close()
                }
                drawPath(capTop, Color(0xFF332D59))
                drawRoundRect(
                    color = Color(0xFF453D78),
                    topLeft = Offset(44f * sx, 23f * sy),
                    size = Size(32f * sx, 10f * sy),
                    cornerRadius = CornerRadius(4f * sx, 4f * sy)
                )
                // Gold tassel
                drawLine(
                    color = Color(0xFFFFC83D),
                    start = Offset(60f * sx, 18f * sy),
                    end = Offset(87f * sx, 34f * sy),
                    strokeWidth = 2.6f * sx,
                    cap = StrokeCap.Round
                )
                drawCircle(Color(0xFFFFC83D), 3.2f * sx, Offset(87f * sx, 36f * sy))
            }
            "lunettes" -> {
                // Cool sunglasses
                drawRoundRect(
                    color = Color(0xFF23203A),
                    topLeft = Offset(34f * sx, 56f * sy),
                    size = Size(22f * sx, 15f * sy),
                    cornerRadius = CornerRadius(5f * sx, 5f * sy)
                )
                drawRoundRect(
                    color = Color(0xFF23203A),
                    topLeft = Offset(64f * sx, 56f * sy),
                    size = Size(22f * sx, 15f * sy),
                    cornerRadius = CornerRadius(5f * sx, 5f * sy)
                )
                drawLine(
                    color = Color(0xFF23203A),
                    start = Offset(55f * sx, 62f * sy),
                    end = Offset(65f * sx, 62f * sy),
                    strokeWidth = 3f * sx
                )
                // Lens shine
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(38f * sx, 60f * sy),
                    end = Offset(44f * sx, 67f * sy),
                    strokeWidth = 2.2f * sx,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(68f * sx, 60f * sy),
                    end = Offset(74f * sx, 67f * sy),
                    strokeWidth = 2.2f * sx,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
