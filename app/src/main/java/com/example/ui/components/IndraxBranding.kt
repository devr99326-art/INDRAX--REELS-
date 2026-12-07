package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.IndraGold
import com.example.ui.theme.IndraGoldLight
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SaffronIndia
import com.example.ui.theme.SilverMuted

@Composable
fun IndraxLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Image(
        painter = painterResource(id = R.drawable.ic_indrax_mark),
        contentDescription = stringResource(R.string.cd_indrax_logo),
        modifier = modifier.size(size),
    )
}

@Composable
fun IndraxWordmark(
    fontSize: TextUnit = 22.sp,
    modifier: Modifier = Modifier,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = PearlWhite, fontWeight = FontWeight.ExtraBold)) {
                append("INDRA")
            }
            withStyle(SpanStyle(color = IndraGold, fontWeight = FontWeight.ExtraBold)) {
                append("X")
            }
        },
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = fontSize,
            letterSpacing = 1.2.sp,
        ),
        modifier = modifier,
    )
}

@Composable
fun CosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CosmicVoid,
                        CosmicNavy,
                        Color(0xFF07112B),
                        CosmicVoid,
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyberBlue.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.65f,
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.width * 0.65f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(IndraGold.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.35f),
                    radius = size.width * 0.55f,
                ),
                center = Offset(size.width * 0.12f, size.height * 0.35f),
                radius = size.width * 0.55f,
            )
        }
        content()
    }
}

@Composable
fun CosmicHorizonCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Glowing Earth/Horizon curve at bottom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CyberCyan.copy(alpha = 0.45f),
                    CyberBlue.copy(alpha = 0.25f),
                    IndraGold.copy(alpha = 0.12f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.5f, h * 1.45f),
                radius = w * 1.15f,
            ),
            center = Offset(w * 0.5f, h * 1.45f),
            radius = w * 1.15f,
        )
        // Golden skyline silhouette (Taj dome & minarets inspired by IndraX art)
        val silhouette = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.72f)
            lineTo(w * 0.08f, h * 0.72f)
            lineTo(w * 0.09f, h * 0.42f)
            lineTo(w * 0.11f, h * 0.42f)
            lineTo(w * 0.12f, h * 0.72f)
            lineTo(w * 0.24f, h * 0.72f)
            lineTo(w * 0.26f, h * 0.54f)
            lineTo(w * 0.31f, h * 0.54f)
            lineTo(w * 0.33f, h * 0.68f)
            lineTo(w * 0.39f, h * 0.68f)
            // Center grand dome
            cubicTo(w * 0.41f, h * 0.34f, w * 0.59f, h * 0.34f, w * 0.61f, h * 0.68f)
            lineTo(w * 0.67f, h * 0.68f)
            lineTo(w * 0.69f, h * 0.54f)
            lineTo(w * 0.74f, h * 0.54f)
            lineTo(w * 0.76f, h * 0.72f)
            lineTo(w * 0.88f, h * 0.72f)
            lineTo(w * 0.89f, h * 0.42f)
            lineTo(w * 0.91f, h * 0.42f)
            lineTo(w * 0.92f, h * 0.72f)
            lineTo(w, h * 0.72f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = silhouette,
            brush = Brush.verticalGradient(
                colors = listOf(
                    IndraGold.copy(alpha = 0.55f),
                    IndraGoldLight.copy(alpha = 0.20f),
                    CosmicVoid.copy(alpha = 0.95f),
                )
            )
        )
    }
}

@Composable
fun MadeInIndiaBadge(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, IndraGold.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Column(
            modifier = Modifier
                .size(width = 18.dp, height = 12.dp)
                .clip(RoundedCornerShape(2.dp))
        ) {
            Box(Modifier.fillMaxWidth().height(4.dp).background(SaffronIndia))
            Box(Modifier.fillMaxWidth().height(4.dp).background(Color.White))
            Box(Modifier.fillMaxWidth().height(4.dp).background(IndiaGreen))
        }
        Text(
            text = stringResource(R.string.brand_origin),
            style = MaterialTheme.typography.labelMedium,
            color = PearlWhite,
        )
    }
}

fun formatCompactCount(count: Long): String {
    return when {
        count >= 1_000_000L -> String.format("%.1fM", count / 1_000_000.0)
        count >= 1_000L -> String.format("%.0fK", count / 1_000.0)
        else -> count.toString()
    }
}

fun parseColorSafe(hex: String, fallback: Color = IndraGold): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
