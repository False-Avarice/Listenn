package de.clio.features.playbackScreen.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import de.clio.core.data.PlaybackBackgroundStyle
import de.clio.core.ui.FrostedArtwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val PlayerBackdrop = Color(0xFF0B101C)

@Composable
internal fun PlaybackBackground(
  cover: String?,
  style: PlaybackBackgroundStyle,
) {
  val base = when (style) {
    PlaybackBackgroundStyle.Solid -> MaterialTheme.colorScheme.background
    PlaybackBackgroundStyle.AmoledBlack -> Color.Black
    else -> PlayerBackdrop
  }

  Box(modifier = Modifier.fillMaxSize().background(base)) {
    when (style) {
      PlaybackBackgroundStyle.BlurredCover, PlaybackBackgroundStyle.DimmedCover, PlaybackBackgroundStyle.Glassmorphism -> {
        if (cover != null) {
          val radius = when (style) {
            PlaybackBackgroundStyle.DimmedCover -> 0.dp
            PlaybackBackgroundStyle.Glassmorphism -> 46.dp
            else -> 64.dp
          }
          val tint = when (style) {
            PlaybackBackgroundStyle.DimmedCover -> 0.80f
            PlaybackBackgroundStyle.Glassmorphism -> 0.55f
            else -> 0.65f
          }

          FrostedArtwork(cover = cover, modifier = Modifier.matchParentSize(), radius = radius)
          Box(
            modifier = Modifier.matchParentSize().background(
              Brush.verticalGradient(
                0f to PlayerBackdrop.copy(alpha = maxOf(0.78f, tint)),
                0.42f to PlayerBackdrop.copy(alpha = tint),
                1f to PlayerBackdrop.copy(alpha = maxOf(0.86f, tint)),
              ),
            ),
          )
        }
      }
      PlaybackBackgroundStyle.DynamicGradient, PlaybackBackgroundStyle.AmbientColors -> {
        PaletteBackdrop(cover, radial = style == PlaybackBackgroundStyle.AmbientColors)
      }
      PlaybackBackgroundStyle.Solid, PlaybackBackgroundStyle.AmoledBlack -> Unit
    }
  }
}

@Composable
private fun PaletteBackdrop(
  cover: String?,
  radial: Boolean,
) {
  val context = LocalContext.current
  var colors by remember(cover) { mutableStateOf(emptyList<Color>()) }
  LaunchedEffect(cover) {
    if (cover == null) return@LaunchedEffect
    val request = ImageRequest.Builder(context).data(cover).size(96, 96).allowHardware(false).build()
    val drawable = context.imageLoader.execute(request).drawable ?: return@LaunchedEffect
    colors = withContext(Dispatchers.Default) {
      val palette = Palette.from(drawable.toBitmap()).generate()
      listOfNotNull(palette.vibrantSwatch, palette.mutedSwatch, palette.darkVibrantSwatch)
        .sortedByDescending { it.population }
        .map { PlayerBackdrop.copy(alpha = 0.72f).compositeOver(Color(it.rgb)) }
    }
  }
  val start by animateColorAsState(colors.getOrElse(0) { PlayerBackdrop }, tween(450), label = "Artwork highlight")
  val end by animateColorAsState(colors.getOrElse(1) { PlayerBackdrop }, tween(450), label = "Artwork shadow")
  val gradient = if (radial) {
    Brush.radialGradient(listOf(start, end, PlayerBackdrop))
  } else {
    Brush.verticalGradient(listOf(start, end, PlayerBackdrop))
  }
  Box(modifier = Modifier.fillMaxSize().background(gradient))
}
