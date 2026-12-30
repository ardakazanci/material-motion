package io.github.ardakazanci.materialmotion.sample

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.ardakazanci.materialmotion.rememberMaterialMotion
import kotlinx.coroutines.launch

private const val ArticleCount = 30

/** A list with a floating action button, which enters once the list is scrolled down. */
@Composable
fun FadeScreen(modifier: Modifier = Modifier) {
    val motion = rememberMaterialMotion()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val isScrolledDown by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    Box(modifier.fillMaxSize()) {
        ArticleList(listState)
        AnimatedVisibility(
            visible = isScrolledDown,
            enter = motion.fadeEnter(),
            exit = motion.fadeExit(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding(),
        ) {
            ScrollToTopButton(
                onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
                // Inside AnimatedVisibility, so that the shadow isn't clipped during the fade.
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Composable
private fun ArticleList(state: LazyListState, modifier: Modifier = Modifier) {
    LazyColumn(
        state = state,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        items(ArticleCount) { index ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.article, index + 1), Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
private fun ScrollToTopButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_upward),
            contentDescription = stringResource(R.string.scroll_to_top),
        )
    }
}
