package de.clio.features.bookOverview.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.clio.core.data.BookId
import de.clio.core.strings.R as StringsR

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BookCard(
  bookId: BookId,
  onBookClick: (BookId) -> Unit,
  modifier: Modifier = Modifier,
  onBookLongClick: ((BookId) -> Unit)? = null,
  isSelected: Boolean = false,
  clickable: Boolean = true,
  content: @Composable () -> Unit,
) {
  val containerColor = if (isSelected) {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
  } else {
    MaterialTheme.colorScheme.surfaceContainer
  }
  val border = if (isSelected) {
    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
  } else {
    null
  }

  val cardModifier = if (clickable) {
    modifier
      .fillMaxWidth()
      .combinedClickable(
        onClick = { onBookClick(bookId) },
        onLongClick = onBookLongClick?.let { { it(bookId) } },
      )
  } else {
    modifier.fillMaxWidth()
  }

  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(
      containerColor = containerColor,
    ),
    border = border,
    modifier = cardModifier,
  ) {
    content()
  }
}

@Composable
internal fun NewBadge(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .clip(MaterialTheme.shapes.extraSmall)
      .background(MaterialTheme.colorScheme.tertiaryContainer)
      .padding(horizontal = 6.dp, vertical = 2.dp),
  ) {
    Text(
      text = stringResource(StringsR.string.book_badge_new),
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.3.sp,
      ),
      color = MaterialTheme.colorScheme.onTertiaryContainer,
    )
  }
}

@Composable
internal fun BookRemainingProgressRow(
  remainingTime: String,
  progress: Float,
  modifier: Modifier = Modifier,
  remainingTimeMaxLines: Int = Int.MAX_VALUE,
  progressMaxLines: Int = Int.MAX_VALUE,
  textStyle: TextStyle = MaterialTheme.typography.labelMedium,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = remainingTime,
      style = textStyle,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = remainingTimeMaxLines,
    )
    Text(
      text = "${(progress * 100).toInt()}%",
      style = textStyle,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = progressMaxLines,
    )
  }
}

@Composable
internal fun BookProgressIndicator(
  progress: Float,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.primary,
  trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
  showTrackWhenEmpty: Boolean = false,
) {
  if (progress > 0f || showTrackWhenEmpty) {
    LinearProgressIndicator(
      progress = { progress.coerceIn(0f, 1f) },
      modifier = modifier,
      color = color,
      trackColor = trackColor,
      strokeCap = StrokeCap.Round,
      gapSize = 0.dp,
      drawStopIndicator = {},
    )
  }
}
