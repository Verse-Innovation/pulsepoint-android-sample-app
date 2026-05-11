package pulsepoint.sdk.sample.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import pulsepoint.sdk.core.api.EventDataReceived
import androidx.compose.ui.tooling.preview.Preview
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LogItem(log: EventDataReceived) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = log.eventName, color = Color(0xFF69F0AE), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = getTimeStamp(log.timeStamp), color = Color(0xFF9E9E9E), fontSize = 12.sp)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.rotate(if (expanded) 90f else 0f)
            )
        }

        if (expanded) {
            Spacer(Modifier.height(8.dp))
            Text(text = "Full Payload (JSON):", color = Color(0xFF9E9E9E), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1C2239), shape = RoundedCornerShape(6.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = prettyPrintJson(log.eventString),
                    color = Color(0xFFB0BEC5),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f), thickness = 1.dp)
    }
}

fun prettyPrintJson(rawJson: String): String {
    return try {
        val cleaned = rawJson.trim().removePrefix("\"").removeSuffix("\"")
            .replace("\\\"", "\"") // unescape quotes

        val jsonObject = JSONObject(cleaned)
        jsonObject.toString(4) // 4 = indentation spaces
    } catch (_: Exception) {
        rawJson // fallback if parsing fails
    }
}

fun getTimeStamp(timeStamp: Long): String {
    val formatter = SimpleDateFormat("HH:mm:ss (dd/MM/yyyy)", Locale.getDefault())
    return formatter.format(timeStamp * 1000L)
}

@Preview(showBackground = true)
@Composable
fun LogItemPreview() {
    LogItem(
        log = EventDataReceived(
            eventName = "app_launched",
            timeStamp = System.currentTimeMillis() / 1000,
            eventString = "{\"session_id\":\"abc123\",\"source\":\"direct\"}"
        )
    )
}

