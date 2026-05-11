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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun EventRow(title: String) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = title, color = Color(0xFF1A1A1A))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.rotate(if (expanded) 90f else 0f)
            )
        }

        if (expanded) {
            Spacer(Modifier.height(8.dp))

            val contextDescription = when (title) {
                "app_installed" -> "Recorded when a user installs the application."
                "app_launched" -> "Recorded every time a user launches the application.\n" +
                        "1. Fresh app launch from a killed state.\n" +
                        "2. When the app is brought to the foreground after > X minutes of inactivity in the background."

                "app_upgrade" -> "Recorded when the current app version differs from the previous version."
                "app_uninstalled" -> "Recorded when a user uninstalls the application - (Derived based on NRE error)."
                "user_registration" -> "Recorded as soon as the app obtains FCM or APNs IDs from the user."
                "notification_sent" -> "Recorded when a campaign message is sent to a user from Pulsepoint."
                "notification_delivered" -> "Recorded when a push notification sent from PulsePoint is successfully delivered to the user’s device."
                "notification_clicked" -> "Recorded when a user clicks on a delivered notification."
                "page_view" -> "Predefined event recorded whenever a  user completes a detailed page. Mandatory for personalization and affinity segment creation. Publishers should pass this event through SDK functions."
                "card_view" -> "Predefined event recorded whenever a  user viewed a story card . Mandatory for personalization and affinity segment creation. Publishers should pass this event through SDK functions."
                "session_duration" -> "Captures the total time spent in the foreground for each app launch."
                "custom_event" -> "Custom Events are events you define and track with our SDK. "
                else -> "Trigger context not available for this event."
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF0F0F0), shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(text = "Trigger Context:", color = Color.Gray, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(text = contextDescription, color = Color(0xFF444444), fontSize = 13.sp, lineHeight = 18.sp)
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f), thickness = 1.dp)
    }
}

@Preview(showBackground = true)
@Composable
fun EventRowCollapsedPreview() {
    EventRow(title = "app_launched")
}
