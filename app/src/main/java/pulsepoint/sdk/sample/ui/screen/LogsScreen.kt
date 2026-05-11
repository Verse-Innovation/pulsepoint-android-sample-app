package pulsepoint.sdk.sample.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import pulsepoint.sdk.core.api.EventDataReceived
import pulsepoint.sdk.sample.InMemoryLogReceivedRepo
import pulsepoint.sdk.sample.ui.component.LogItem

@Composable
fun LogsScreen(logs: List<EventDataReceived>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0B0F23), shape = RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Total Events: ${logs.size}", color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = "Clear All", color = Color(0xFFFF5252), fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable {
                    InMemoryLogReceivedRepo.clearLogs()
                })
            }

            HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f), thickness = 1.dp)
            Spacer(Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(logs) { _, log ->
                    LogItem(log)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LogsScreenPreview() {
    LogsScreen(
        logs = listOf(
            EventDataReceived("app_launched", System.currentTimeMillis() / 1000, "{\"session_id\":\"abc123\"}"),
            EventDataReceived("card_view", System.currentTimeMillis() / 1000, "{\"item_id\":\"id_1\",\"genre\":\"TECH\"}")
        )
    )
}

@Preview(showBackground = true, name = "Logs Screen Empty")
@Composable
fun LogsScreenEmptyPreview() {
    LogsScreen(logs = emptyList())
}

