package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SereneTheme
import kotlin.math.PI
import kotlin.math.sin

private const val OLIVE_VINE_WORDMARK_ASPECT = 1024f / 453f

/**
 * Official Olive & Vine company and app horizontal wordmark logo (calligraphy "Olive" & "Vine"
 * flanking the watercolor dove, golden olive oil drop, and olive branch).
 *
 * On Warm Cream light themes it rests directly on the canvas like fine editorial stationery;
 * on Nocturnal Plum dark themes it is gently cradled in a Warm Cream parchment plaque trimmed
 * with Honey Gold so the dark olive calligraphy and watercolor brushwork retain crisp AA+ clarity.
 */
@Composable
fun OliveVineBrandWordmark(
    modifier: Modifier = Modifier,
    height: Dp = 42.dp,
    contentDescription: String? = stringResource(R.string.app_name),
) {
    val colors = SereneTheme.colors
    if (colors.isDarkCanvas) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(50),
            color = colors.cream,
            border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.62f)),
            shadowElevation = 0.dp,
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.boneWhite,
                                colors.cream,
                            ),
                        ),
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.olive_vine_logo),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(height)
                        .aspectRatio(OLIVE_VINE_WORDMARK_ASPECT),
                )
            }
        }
    } else {
        Image(
            painter = painterResource(id = R.drawable.olive_vine_logo),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier
                .height(height)
                .aspectRatio(OLIVE_VINE_WORDMARK_ASPECT),
        )
    }
}

/**
 * Official Olive & Vine emblem (watercolor dove, lavender sprig, golden olive oil drop, and
 * arching olive branch) cropped cleanly for circular medallions, hero badges, chat avatars,
 * and the primary navigation center action.
 */
@Composable
fun OliveVineBrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    showMedallion: Boolean = true,
    animateFloat: Boolean = false,
    contentDescription: String? = null,
) {
    val colors = SereneTheme.colors
    val floatOffsetPx = if (animateFloat) {
        val infinite = rememberInfiniteTransition(label = "olive_vine_emblem_float")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "olive_vine_emblem_phase",
        )
        sin(phase.toDouble()).toFloat() * 3.5f
    } else {
        0f
    }

    if (showMedallion) {
        Surface(
            modifier = modifier.size(size),
            shape = CircleShape,
            color = colors.cream,
            border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.82f)),
            shadowElevation = 0.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                colors.boneWhite,
                                colors.cream,
                                colors.softLilac.copy(alpha = 0.16f),
                            ),
                        ),
                    )
                    .padding((size * 0.11f).coerceAtLeast(3.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.olive_vine_emblem),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationY = floatOffsetPx },
                )
            }
        }
    } else {
        Image(
            painter = painterResource(id = R.drawable.olive_vine_emblem),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .graphicsLayer { translationY = floatOffsetPx },
        )
    }
}
