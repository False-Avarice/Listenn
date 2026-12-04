package de.clio.features.onboarding.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.clio.core.common.rootGraphAs
import de.clio.core.ui.GlassActionButton
import de.clio.core.ui.GlassScaffold
import de.clio.core.ui.ListennTheme
import de.clio.core.ui.glassSurface
import de.clio.core.strings.R as StringsR
import de.clio.core.ui.R as UiR

@Composable
fun OnboardingWelcome(modifier: Modifier = Modifier) {
  val viewModel = retain<OnboardingWelcomeViewModel> {
    rootGraphAs<OnboardingWelcomeProvider>()
      .onboardingWelcomeViewModel
  }
  OnboardingWelcome(modifier = modifier, onNext = viewModel::next)
}

@Composable
private fun OnboardingWelcome(
  onNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  GlassScaffold(
    modifier = modifier,
    bottomBar = {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
      ) {
        GlassActionButton(onClick = onNext, modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth()) {
          Text(text = stringResource(StringsR.string.onboarding_action_next))
        }
      }
    },
  ) { contentPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(contentPadding),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 28.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        val minHeightForLogo = with(LocalDensity.current) { 440.dp.toPx() }
        if (LocalWindowInfo.current.containerSize.height > minHeightForLogo) {
          Box(
            modifier = Modifier
              .size(150.dp)
              .glassSurface(shape = CircleShape, elevation = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              modifier = Modifier
                .size(118.dp)
                .clip(CircleShape)
                .background(colorResource(UiR.color.listenn_icon_background))
                .scale(1.45f),
              painter = painterResource(UiR.drawable.ic_launcher_foreground),
              contentDescription = null,
            )
          }
        }
        Text(
          text = stringResource(StringsR.string.onboarding_welcome_title),
          style = MaterialTheme.typography.displayMedium,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(StringsR.string.onboarding_welcome_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
@Preview
private fun OnboardingWelcomePreview() {
  ListennTheme {
    OnboardingWelcome(onNext = {})
  }
}
