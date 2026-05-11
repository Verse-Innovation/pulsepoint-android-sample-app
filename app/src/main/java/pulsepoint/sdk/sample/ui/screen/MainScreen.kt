package pulsepoint.sdk.sample.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import pulsepoint.sdk.sample.InMemoryLogReceivedRepo
import pulsepoint.sdk.sample.ui.AppRoute
import pulsepoint.sdk.sample.ui.NEWS_LIST
import pulsepoint.sdk.sample.ui.component.EventsTab
import pulsepoint.sdk.sample.ui.component.HomeTab
import pulsepoint.sdk.sample.ui.component.MainBottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val backStack = rememberNavBackStack(AppRoute.Main)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key: NavKey ->
            when (key) {
                AppRoute.Main -> NavEntry(key) { _ ->
                    var selectedTab by remember { mutableStateOf("home") }
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = when (selectedTab) {
                                            "home" -> "For You - Daily News"
                                            "events" -> "SDK Event Simulator"
                                            "logs" -> "In-App Event Logs"
                                            "about" -> "About PulsePoint SDK"
                                            else -> "For You - Daily News"
                                        },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color(0xFFE65100)
                                )
                            )
                        },
                        bottomBar = { MainBottomBar(selectedTab) { selectedTab = it } }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (selectedTab) {
                                "home" -> HomeTab(
                                    onNavigateToDetail = { index ->
                                        backStack.add(AppRoute.Detail(index))
                                    }
                                )

                                "events" -> EventsTab()
                                "logs" -> LogsScreen(InMemoryLogReceivedRepo.getAllLogs())
                                "about" -> AboutScreen(html)
                            }
                        }
                    }
                }

                is AppRoute.Detail -> {
                    val safeIndex = key.index.coerceIn(0, NEWS_LIST.lastIndex)
                    val newsData = NEWS_LIST[safeIndex]
                    NavEntry(key) { _ ->
                        ArticleDetailScreen(
                            newsData = newsData,
                            index = safeIndex,
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                }

                else -> NavEntry(key) { _ -> }
            }
        }
    )
}

val html = """
    <html>
        <head>
            <style>
                body { font-family: sans-serif; padding: 16px; color: #333; }
                h1 { color: #000; }
                .highlight { font-weight: bold; }
            </style>
        </head>
        <body>
            <h1>Pulsepoint SDK Information</h1>
            <p>This demo application showcases the integration points for the Pulsepoint SDK, enabling publishers to capture comprehensive, high-fidelity user engagement data.</p>
            <h2>SDK Details</h2>
            <p>Version: 30501<br>App ID: 69e948ae-f...</p>
            <h2>Core Value Proposition</h2>
            <ul>
                <li>Real-time capture of <span class="highlight">App Lifecycle</span> events.</li>
                <li>Detailed content affinity tracking (page_view, card_view).</li>
                <li>Robust <span class="highlight">Notification Loop</span> measurement (delivered & clicked).</li>
            </ul>
        </body>
    </html>
""".trimIndent()
