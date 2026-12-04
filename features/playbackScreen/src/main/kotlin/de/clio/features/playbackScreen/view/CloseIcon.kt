package de.clio.features.playbackScreen.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import de.clio.core.strings.R
import de.clio.core.ui.icons.ClioIcons

@Composable
internal fun CloseIcon(
  onCloseClick: () -> Unit,
  tint: Color = MaterialTheme.colorScheme.onSurface,
) {
  PlaybackIconButton(
    imageVector = ClioIcons.ArrowBack,
    contentDescription = stringResource(id = R.string.common_action_close),
    tint = tint,
    onClick = onCloseClick,
  )
}
