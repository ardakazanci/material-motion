package io.github.ardakazanci.materialmotion.sample

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.ardakazanci.materialmotion.rememberMaterialMotion

@Composable
fun SampleApp() {
    var expressive by rememberSaveable { mutableStateOf(false) }
    var screen by rememberSaveable { mutableStateOf(Screen.Catalog) }

    SampleTheme(
        motionScheme = if (expressive) MotionScheme.expressive() else MotionScheme.standard(),
    ) {
        SampleScaffold(
            screen = screen,
            onScreenChange = { screen = it },
            expressive = expressive,
            onExpressiveChange = { expressive = it },
        )
    }
}

@Composable
private fun SampleScaffold(
    screen: Screen,
    onScreenChange: (Screen) -> Unit,
    expressive: Boolean,
    onExpressiveChange: (Boolean) -> Unit,
) {
    val motion = rememberMaterialMotion()
    val goBack = { onScreenChange(Screen.Catalog) }

    BackHandler(enabled = screen != Screen.Catalog, onBack = goBack)

    Scaffold(
        topBar = {
            SampleTopBar(
                title = stringResource(screen.title),
                onBack = goBack.takeIf { screen != Screen.Catalog },
                expressive = expressive,
                onExpressiveChange = onExpressiveChange,
            )
        },
        // Each screen handles the bottom inset, so that a navigation bar can draw behind it.
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets
            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        AnimatedContent(
            targetState = screen,
            transitionSpec = { motion.sharedAxisZ(forward = initialState == Screen.Catalog) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "Screen",
        ) { target ->
            when (target) {
                Screen.Catalog -> CatalogScreen(onScreenClick = onScreenChange)
                Screen.SharedAxis -> SharedAxisScreen()
                Screen.FadeThrough -> FadeThroughScreen()
                Screen.Fade -> FadeScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SampleTopBar(
    title: String,
    onBack: (() -> Unit)?,
    expressive: Boolean,
    onExpressiveChange: (Boolean) -> Unit,
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                    )
                }
            }
        },
        actions = { ExpressiveSwitch(checked = expressive, onCheckedChange = onExpressiveChange) },
    )
}

@Composable
private fun ExpressiveSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.expressive),
            style = MaterialTheme.typography.labelLarge,
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}

@PreviewLightDark
@Composable
private fun SampleAppPreview() {
    SampleApp()
}
