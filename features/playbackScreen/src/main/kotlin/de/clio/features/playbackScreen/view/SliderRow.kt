package de.clio.features.playbackScreen.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.clio.core.ui.formatTime
import kotlin.time.Duration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SliderRow(
  duration: Duration,
  playedTime: Duration,
  isCustomBackground: Boolean,
  enabled: Boolean,
  onSeek: (Duration) -> Unit,
  isCompact: Boolean = false,
  allowDurationToggle: Boolean = true,
  playbackSpeed: Float = 1F,
) {
  val surfaceColor = MaterialTheme.colorScheme.surface
  val isDark = isCustomBackground || (0.299f * surfaceColor.red + 0.587f * surfaceColor.green + 0.114f * surfaceColor.blue) < 0.5f

  val labelColor = (if (isDark) Color.White else MaterialTheme.colorScheme.onSurface).copy(
    alpha = if (isCompact) 0.75f else 0.85f,
  )
  val trackBackgroundColor = if (isDark) {
    Color.White.copy(alpha = if (isCompact) 0.18f else 0.22f)
  } else {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isCompact) 0.6f else 0.7f)
  }
  val activeProgressColor = if (isDark) {
    Color.White.copy(alpha = if (isCompact) 0.88f else 1f)
  } else {
    MaterialTheme.colorScheme.primary.copy(alpha = if (isCompact) 0.85f else 1f)
  }

  var showTotalDuration by remember { mutableStateOf(false) }
  val playbackAdjustedDuration = duration.atPlaybackSpeed(playbackSpeed)
  val trackHeight = if (isCompact) 6.dp else 10.dp
  val trackRadius = if (isCompact) 3.dp else 5.dp
  val sliderHeight = if (isCompact) 18.dp else 22.dp

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
  ) {
    var localValue by remember { mutableFloatStateOf(0F) }
    val interactionSource = remember { MutableInteractionSource() }
    val dragging by interactionSource.collectIsDraggedAsState()

    val currentDisplayTime = if (dragging) {
      duration * localValue.toDouble()
    } else {
      playedTime
    }

    val sliderValue = if (dragging) {
      localValue
    } else {
      (playedTime / duration).toFloat()
        .coerceIn(0F, 1F)
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(sliderHeight),
      contentAlignment = Alignment.Center,
    ) {
      // Custom full-width track background
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(trackHeight)
          .background(
            color = trackBackgroundColor,
            shape = RoundedCornerShape(trackRadius),
          ),
      )

      // Custom progress track
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(trackHeight),
        contentAlignment = Alignment.CenterStart,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(sliderValue)
            .fillMaxHeight()
            .background(
              color = activeProgressColor,
              shape = RoundedCornerShape(
                topStart = trackRadius,
                bottomStart = trackRadius,
                topEnd = 0.dp,
                bottomEnd = 0.dp,
              ),
            ),
        )
      }

      // The actual slider on top, with transparent tracks and NO thumb
      Slider(
        modifier = Modifier.fillMaxWidth(),
        interactionSource = interactionSource,
        enabled = enabled,
        value = sliderValue,
        onValueChange = {
          localValue = it
        },
        onValueChangeFinished = {
          onSeek(duration * localValue.toDouble())
        },
        colors = SliderDefaults.colors(
          activeTrackColor = Color.Transparent,
          inactiveTrackColor = Color.Transparent,
          disabledActiveTrackColor = Color.Transparent,
          disabledInactiveTrackColor = Color.Transparent,
          thumbColor = Color.Transparent, // Make default thumb transparent
        ),
        thumb = {}, // Remove the thumb entirely
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      // Left: Total elapsed
      Text(
        text = formatTime(currentDisplayTime.inWholeMilliseconds, duration.inWholeMilliseconds),
        style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
        fontWeight = if (isCompact) FontWeight.Medium else FontWeight.SemiBold,
        color = labelColor,
      )

      // Right: Remaining OR Total duration (Toggleable)
      Text(
        modifier = Modifier.clickable(enabled = allowDurationToggle) {
          showTotalDuration = !showTotalDuration
        },
        text = if (allowDurationToggle && showTotalDuration) {
          formatTime(
            playbackAdjustedDuration.inWholeMilliseconds,
            playbackAdjustedDuration.inWholeMilliseconds,
          )
        } else {
          val remainingTime = (duration - currentDisplayTime).atPlaybackSpeed(playbackSpeed)
          "-${formatTime(remainingTime.inWholeMilliseconds, playbackAdjustedDuration.inWholeMilliseconds)}"
        },
        style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
        fontWeight = if (isCompact) FontWeight.Medium else FontWeight.SemiBold,
        color = labelColor,
      )
    }
  }
}

internal fun Duration.atPlaybackSpeed(playbackSpeed: Float): Duration {
  require(playbackSpeed > 0F) {
    "Playback speed must be positive"
  }
  return this / playbackSpeed.toDouble()
}
