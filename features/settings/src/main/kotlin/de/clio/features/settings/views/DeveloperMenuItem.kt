package de.clio.features.settings.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import de.clio.core.ui.GlassListItem
import de.clio.core.ui.icons.ClioIcons

@Composable
internal fun DeveloperMenuItem(onClick: () -> Unit) {
  GlassListItem(
    onClick = {
      onClick()
    },
    leadingContent = {
      Icon(
        imageVector = ClioIcons.Laptop,
        contentDescription = null,
      )
    },
  ) {
    Text(
      text = "Developer Menu",
    )
  }
}
