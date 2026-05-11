package pulsepoint.sdk.sample.ui.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import pulsepoint.sdk.core.api.PulsePointFactory
import pulsepoint.sdk.core.api.ViewEventParams
import pulsepoint.sdk.sample.ui.NEWS_LIST

@Composable
fun HomeTab(onNavigateToDetail: (Int) -> Unit) {
    // Persist seen cards even when coming back from detail
    val seenCards = rememberSaveable { mutableStateListOf<Int>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        itemsIndexed(NEWS_LIST) { index, news ->
            // Fire cardView only once per card — never again even after navigation back
            LaunchedEffect(index) {
                if (!seenCards.contains(index)) {
                    seenCards.add(index)
                    val cardParams = ViewEventParams.Builder()
                        .itemId("id_$index")
                        .genre(news.category)
                        .formatType("news_card")
                        .cardPosition(index)
                        .build()
                    PulsePointFactory.getPulsePointInstance().logCardViewEvent(cardParams)
                }
            }

            NewsCard(
                bgColor = news.bgColor,
                category = news.category,
                title = news.title,
                meta = news.meta,
                likes = news.likes,
                shares = news.shares,
                onClick = {
                    // ✅ Navigate only, page_view handled inside detail
                    onNavigateToDetail(index)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeTabPreview() {
    HomeTab(onNavigateToDetail = {})
}

