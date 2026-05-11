package pulsepoint.sdk.sample.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pulsepoint.sdk.core.api.PulsePointFactory
import pulsepoint.sdk.core.api.ViewEventParams
import pulsepoint.sdk.sample.NewsData


@Composable
fun ArticleDetailScreen(newsData: NewsData, index: Int, onBack: () -> Unit) {
    // 🔹 Fire page view event every time screen is entered
    LaunchedEffect(index) {
        val pageParams = ViewEventParams.Builder()
            .itemId("id_$index")
            .genre(newsData.category)
            .formatType("article_detail")
            .cardPosition(index)
            .build()
        PulsePointFactory.getPulsePointInstance().logPageViewEvent(pageParams)
    }

    val gradient = Brush.horizontalGradient(listOf(newsData.bgColor, Color(0xFFE65100)))

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(brush = gradient),
            contentAlignment = Alignment.BottomStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = newsData.category,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // Scrollable article content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // Article title
            Text(
                text = newsData.title,
                color = Color(0xFF111827),
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp
            )

            Spacer(Modifier.height(16.dp))

            // Dark preview box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1724))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Content View for ITEM_ID: ART-${(index + 1).toString().padStart(3, '0')}",
                        color = Color(0xFFB0BEC5),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Dummy category-based content
            val bodyText = when (newsData.category) {
                "POLITICS" -> """In an electrifying final day of campaigning..."""
                "ENTERTAINMENT" -> """Star X opened up in an exclusive interview..."""
                "TECH" -> """The latest smartphone launch brings..."""
                "HEALTH" -> """Simple dietary adjustments can improve immunity..."""
                "TRAVEL" -> """From coastal escapes to mountain retreats..."""
                "SPORTS" -> """The local team clinched the championship..."""
                "FINANCE" -> """Financial planners suggest small, regular investments..."""
                "LIFESTYLE" -> """A consistent morning routine can anchor your day..."""
                "SCIENCE" -> """Recent breakthroughs in renewable tech show promise..."""
                "CULTURE" -> """Festivals around the world showcase rich traditions..."""
                else -> "Full story and details."
            }

            Text(
                text = bodyText,
                color = Color(0xFF212121),
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tracking Context box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Tracking Context",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A), // blue tone
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Item ID: ART-${(index + 1).toString().padStart(3, '0')}", color = Color.Gray)
                    Text(text = "Category: ${newsData.category}", color = Color.Gray)
                    Text(text = "Read time: ${newsData.meta}", color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ArticleDetailScreenPreview() {
    ArticleDetailScreen(
        newsData = NewsData(
            bgColor = Color(0xFF4DB6AC),
            category = "TECH",
            title = "New Smartphone Released with Amazing Features",
            meta = "8 min read",
            likes = "❤️ 3K",
            shares = "🔗 45"
        ),
        index = 2,
        onBack = {}
    )
}
