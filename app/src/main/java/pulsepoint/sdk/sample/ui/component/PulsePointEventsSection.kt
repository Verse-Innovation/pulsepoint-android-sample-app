package pulsepoint.sdk.sample.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import pulsepoint.sdk.sample.ui.PULSEPOINT_EVENTS

@Composable
fun PulsePointEventsSection() {
    Card(elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Pulsepoint Tracked Events (Reference)", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1A1A1A))
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f), thickness = 1.dp)
            Spacer(Modifier.height(20.dp))

            // Use the same categories & ordering as original
            PULSEPOINT_EVENTS.forEach { (section, events) ->
                Text(section, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Gray)
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f), thickness = 1.dp)
                Spacer(Modifier.height(8.dp))
                events.forEach { EventRow(it) }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PulsePointEventsSectionPreview() {
    PulsePointEventsSection()
}
