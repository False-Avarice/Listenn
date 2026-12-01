package de.clio.features.playbackScreen.view

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.clio.core.ui.icons.ClioIcons
import kotlin.time.Duration

@Composable
internal fun ChapterTitleHeader(
  chapterName: String?,
  hasChapters: Boolean,
  isChaptersOpen: Boolean,
  isCustomBackground: Boolean,
  enabled: Boolean,
  onToggleChapters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (chapterName != null) {
    val arrowRotation by animateFloatAsState(
      targetValue = if (isChaptersOpen) 180f else 0f,
      animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
      label = "chapter_arrow_rotation",
    )

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = modifier
        .padding(horizontal = 16.dp)
        .clip(MaterialTheme.shapes.small)
        .then(
          if (hasChapters && enabled) {
            Modifier.clickable { onToggleChapters() }
          } else {
            Modifier
          },
        )
        .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
      Text(
        text = chapterName,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = if (isCustomBackground) Color.White else MaterialTheme.colorScheme.onSurface,
      )
      if (hasChapters) {
        Spacer(modifier = Modifier.size(4.dp))
        Icon(
          imageVector = ClioIcons.ExpandMore,
          contentDescription = null,
          tint = if (isCustomBackground) Color.White else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier
            .size(20.dp)
            .graphicsLayer {
              alpha = if (enabled) 1f else 0.38f
            }
            .rotate(arrowRotation),
        )
      }
    }
  }
}

@Composable
internal fun ChapterSliderRow(
  chapterName: String?,
  duration: Duration,
  playedTime: Duration,
  isCustomBackground: Boolean,
  enabled: Boolean,
  onSeek: (Duration) -> Unit,
  playbackSpeed: Float = 1F,
  hasChapters: Boolean = false,
  isChaptersOpen: Boolean = false,
  onToggleChapters: () -> Unit = {},
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(0.dp),
  ) {
    ChapterTitleHeader(
      chapterName = chapterName,
      hasChapters = hasChapters,
      isChaptersOpen = isChaptersOpen,
      isCustomBackground = isCustomBackground,
      enabled = enabled,
      onToggleChapters = onToggleChapters,
    )
    SliderRow(
      duration = duration,
      playedTime = playedTime,
      isCustomBackground = isCustomBackground,
      enabled = enabled,
      onSeek = onSeek,
      playbackSpeed = playbackSpeed,
      allowDurationToggle = false,
    )
  }
}
