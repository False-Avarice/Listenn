package de.clio.features.folderPicker.selectType

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.clio.core.ui.icons.ClioIcons
import de.clio.core.strings.R as StringsR

@Composable
internal fun AddingFab(
  addButtonVisible: Boolean,
  onAddClick: () -> Unit,
) {
  val density = LocalDensity.current
  AnimatedVisibility(
    visible = addButtonVisible,
    enter = slideInVertically {
      with(density) { 40.dp.roundToPx() }
    },
    exit = slideOutVertically(),
  ) {
    ExtendedFloatingActionButton(
      onClick = { if (addButtonVisible) onAddClick() },
      text = {
        Text(text = stringResource(id = StringsR.string.common_action_add))
      },
      icon = {
        Icon(
          imageVector = ClioIcons.Check,
          contentDescription = stringResource(id = StringsR.string.common_action_add),
        )
      },
    )
  }
}
