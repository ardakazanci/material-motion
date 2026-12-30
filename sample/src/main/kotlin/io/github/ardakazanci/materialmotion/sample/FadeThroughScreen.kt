package io.github.ardakazanci.materialmotion.sample

import androidx.annotation.ArrayRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.ardakazanci.materialmotion.rememberMaterialMotion

/** An app with a bottom navigation bar, whose destinations fade through. */
@Composable
fun FadeThroughScreen(modifier: Modifier = Modifier) {
    val motion = rememberMaterialMotion()
    var destination by rememberSaveable { mutableStateOf(Destination.Home) }

    Column(modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = destination,
            transitionSpec = { motion.fadeThrough() },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "Destination",
        ) { target ->
            DestinationContent(target)
        }
        DestinationBar(selected = destination, onSelect = { destination = it })
    }
}

private enum class Destination(
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:ArrayRes val items: Int,
) {
    Home(R.string.home, R.drawable.ic_home, R.array.home_items),
    Search(R.string.search, R.drawable.ic_search, R.array.search_items),
    Profile(R.string.profile, R.drawable.ic_person, R.array.profile_items),
}

@Composable
private fun DestinationContent(destination: Destination, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(destination.label),
            style = MaterialTheme.typography.headlineMedium,
        )
        stringArrayResource(destination.items).forEach { item ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Text(item, Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
private fun DestinationBar(selected: Destination, onSelect: (Destination) -> Unit) {
    NavigationBar {
        Destination.entries.forEach { destination ->
            NavigationBarItem(
                selected = destination == selected,
                onClick = { onSelect(destination) },
                icon = {
                    Icon(
                        painter = painterResource(destination.icon),
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(destination.label)) },
            )
        }
    }
}
