package de.clio.features.playbackScreen.view

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import de.clio.core.data.PlaybackBackgroundStyle
import de.clio.features.playbackScreen.BookPlayViewState

@Composable
internal fun BookPlayAppBar(
  viewState: BookPlayViewState,
  onQueueClick: () -> Unit,
  onSleepTimerClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onAddBookmarkClick: () -> Unit,
  onSpeedChangeClick: () -> Unit,
  onSkipSilenceClick: () -> Unit,
  onVolumeBoostClick: () -> Unit,
  onEqualizerClick: () -> Unit,
  onLockClick: () -> Unit,
  onCloseClick: () -> Unit,
  useLandscapeLayout: Boolean,
) {
  val isCustomBackground = viewState.backgroundStyle != PlaybackBackgroundStyle.Solid
  val contentColor = if (isCustomBackground) Color.White else MaterialTheme.colorScheme.onSurface

  val appBarActions: @Composable RowScope.() -> Unit = {
    PlaybackMenu(
      viewState = viewState,
      onQueueClick = onQueueClick,
      onSleepTimerClick = onSleepTimerClick,
      onBookmarkClick = onBookmarkClick,
      onAddBookmarkClick = onAddBookmarkClick,
      onSpeedChangeClick = onSpeedChangeClick,
      onSkipSilenceClick = onSkipSilenceClick,
      onVolumeBoostClick = onVolumeBoostClick,
      onEqualizerClick = onEqualizerClick,
      onLockClick = onLockClick,
      tint = contentColor,
    )
  }

  val appBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    scrolledContainerColor = Color.Transparent,
    navigationIconContentColor = contentColor,
    titleContentColor = contentColor,
    actionIconContentColor = contentColor,
  )

  if (useLandscapeLayout) {
    TopAppBar(
      colors = appBarColors,
      navigationIcon = {
        CloseIcon(onCloseClick, tint = contentColor)
      },
      actions = appBarActions,
      title = {
        AppBarTitle(viewState.title, maxLines = 1)
      },
    )
  } else {
    LargeTopAppBar(
      colors = appBarColors,
      navigationIcon = {
        CloseIcon(onCloseClick, tint = contentColor)
      },
      actions = appBarActions,
      title = {
        AppBarTitle(viewState.title)
      },
    )
  }
}
