package de.clio.features.bookOverview.views

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import de.clio.core.ui.PlayButton
import de.clio.features.bookOverview.overview.BookOverviewItemViewState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import de.clio.core.strings.R as StringsR
import de.clio.core.ui.R as UiR

@Composable
internal fun NowPlayingSection(
  book: BookOverviewItemViewState,
  onClick: () -> Unit,
  isPlaying: Boolean,
  onPlayPause: () -> Unit,
  modifier: Modifier = Modifier,
  actions: (@Composable () -> Unit)? = null,
) {
  val progress = book.progress.takeUnless { it.isNaN() }?.coerceIn(0f, 1f) ?: 0f
  val context = LocalContext.current
  var coverColor by remember(book.cover) { mutableStateOf<Color?>(null) }
  LaunchedEffect(book.cover) {
    val cover = book.cover ?: return@LaunchedEffect
    val result = context.imageLoader.execute(
      ImageRequest.Builder(context)
        .data(cover)
        .allowHardware(false)
        .build(),
    )
    val bitmap = result.drawable?.toBitmap()
    coverColor = bitmap?.let {
      withContext(Dispatchers.Default) {
        val palette = Palette.from(it).generate()
        val swatch = palette.vibrantSwatch
          ?: palette.dominantSwatch
          ?: palette.mutedSwatch
        swatch?.rgb?.let(::Color)
      }
    }
  }
  val targetContainerColor = coverColor?.let {
    lerp(MaterialTheme.colorScheme.surfaceContainerLow, it, 0.28f)
  } ?: MaterialTheme.colorScheme.surfaceContainerLow
  val containerColor by animateColorAsState(
    targetValue = targetContainerColor,
    animationSpec = tween(500),
    label = "nowPlayingContainerColor",
  )

  Column(
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(StringsR.string.queue_now_playing).uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 2.dp),
      )
      if (actions != null) {
        actions()
      }
    }

    Surface(
      onClick = onClick,
      shape = MaterialTheme.shapes.large,
      color = containerColor,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = book.cover,
              contentDescription = null,
              modifier = Modifier.matchParentSize(),
              contentScale = ContentScale.Crop,
              fallback = painterResource(id = UiR.drawable.album_art),
              error = painterResource(id = UiR.drawable.album_art),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = book.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            val subtitle = listOfNotNull(
              book.author?.takeIf { it.isNotBlank() },
              book.remainingTime.takeIf { it.isNotEmpty() },
            ).joinToString(" • ")
            if (subtitle.isNotEmpty()) {
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          PlayButton(playing = isPlaying, fabSize = 48.dp, iconSize = 24.dp, onPlayClick = onPlayPause)
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          BookProgressIndicator(
            progress = progress,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            modifier = Modifier.weight(1f).height(6.dp),
            showTrackWhenEmpty = true,
          )
          Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    HorizontalDivider(modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
  }
}
