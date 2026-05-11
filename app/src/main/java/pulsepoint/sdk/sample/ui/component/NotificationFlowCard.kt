package pulsepoint.sdk.sample.ui.component

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.RemoteMessage
import pulsepoint.sdk.core.api.PulsePointFactory
import pulsepoint.sdk.core.api.PulsePointFirebaseMessagingService
import pulsepoint.sdk.sample.CommonHelper
import pulsepoint.sdk.sample.PrefKeys
import pulsepoint.sdk.sample.PrefsUtil
import pulsepoint.sdk.sample.PrefsUtil.booleanPrefFlow
import androidx.compose.ui.tooling.preview.Preview
import kotlin.random.Random

private const val TAG = "NotificationFlowCard"


@Composable
fun NotificationFlowCard() {
    val context = LocalContext.current
    var showOptInDialog by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("") }
    var isPermissionDenied by remember { mutableStateOf(false) }
    var permissionGranted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val status = PrefsUtil.getString(PrefKeys.NOTIFICATION_PERMISSION_STATUS)
        isPermissionDenied = (status == "DENIED")
        permissionGranted = (status != "DENIED")
    }

    val optInGranted by context
        .booleanPrefFlow(PrefKeys.NOTIFICATION_OPT_IN_ENABLED, false)
        .collectAsState(initial = false)
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(4.dp, Color(0xFFE65100)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Notification Flow Testing", fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Row {
                Text(text = "Current Permission Status:", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (permissionGranted) "ALLOWED" else "DENIED",
                    color = if (permissionGranted) Color(0xFF2E7D32) else Color(0xFFCC0000),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    Log.e(TAG, "permissionGranted: $permissionGranted optInGranted: $optInGranted")
                    if (permissionGranted && optInGranted) {
                        statusText = "Notification permission simulated as **ALLOWED**. The user_registration event has been tracked."
                        showStatusDialog = true
                    } else if (!permissionGranted && isPermissionDenied) {
                        //show notification system prompt or app info
                        openAppNotificationSettings(context)
                    } else {
                        showOptInDialog = true
                    }
                },
                colors = ButtonDefaults.buttonColors(Color(0xFF4CAF50)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("1.  Trigger Opt-in Request", color = Color.White)
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { simulatePushNotification() },
                colors = ButtonDefaults.buttonColors(Color(0xFF4C52E2)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("2.  Simulate Push Notification", color = Color.White)
            }
        }
    }

    // Opt-in dialog
    if (showOptInDialog) {
        Dialog(onDismissRequest = { showOptInDialog = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Do you want to enable push notifications?", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                    Spacer(Modifier.height(8.dp))
                    Text(text = "Receive real-time alerts about breaking news and content tailored for you.", color = Color.Gray)
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        OutlinedButton(
                            onClick = {
                                showOptInDialog = false
                                PrefsUtil.saveBoolean(PrefKeys.NOTIFICATION_OPT_IN_ENABLED, false)
                                statusText = "Notification permission simulated as **DENIED**. The user_registration event has been tracked."
                                showStatusDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("No, maybe later", fontSize = 14.sp)
                        }
                        Button(
                            onClick = {
                                PulsePointFactory.getPulsePointInstance().setNotificationState(
                                    NotificationManagerCompat.from(context).areNotificationsEnabled()
                                )
                                showOptInDialog = false
                                PrefsUtil.saveBoolean(PrefKeys.NOTIFICATION_OPT_IN_ENABLED, true)
                                Log.e(TAG, "save optInGranted")
                                statusText = "Notification permission simulated as **ALLOWED**. The user_registration event has been tracked."
                                showStatusDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(Color(0xFFD32F2F)),
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Yes, I want alerts", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }

    // Status dialog
    if (showStatusDialog) {
        Dialog(onDismissRequest = { showStatusDialog = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(0.92f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SDK Status Update",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(text = statusText, color = Color.Gray, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFF7043),
                                        Color(0xFFF44336)
                                    )
                                )
                            )
                            .clickable { showStatusDialog = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Close", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

fun simulatePushNotification() {
    if (NotificationManagerCompat.from(CommonHelper.getApplicationContext())
            .areNotificationsEnabled() && PrefsUtil.getBoolean(PrefKeys.NOTIFICATION_OPT_IN_ENABLED, false)
    ) {
        val samples = listOf(
            mapOf(
                "id" to "wanted1",
                "title" to "🔥 Hot Deal Alert!",
                "body" to "Get 50% off on your next purchase.",
                "deeplink" to "app://ppsampleapp/details/HotDeal",
                "image" to "https://picsum.photos/200/200",
                "big_image" to "https://picsum.photos/800/400"
            ),
            mapOf(
                "id" to "wanted2",
                "title" to "📢 Breaking News",
                "body" to "Compose 1.7 released — check what's new!",
                "deeplink" to "app://ppsampleapp/news/ComposeUpdate",
                "image" to "https://picsum.photos/300/200",
                "big_image" to "https://picsum.photos/900/500"
            ),
            mapOf(
                "id" to "wanted3",
                "title" to "🚀 Hello from FCM",
                "body" to "Tap to open details screen",
                "deeplink" to "app://ppsampleapp/details/HelloFromHomeButton8",
                "image" to "https://picsum.photos/200/200",
                "big_image" to "https://picsum.photos/800/400"
            )
        )

        val data = samples.random()

        val remoteMessage = RemoteMessage.Builder("test_sender_id@fcm.googleapis.com")
            .setMessageId(System.currentTimeMillis().toString())
            .addData("id", data["id"] ?: "")
            .addData("tag", "pp_v_n")
            .addData("dedupeKey", "dk${Random.nextInt(100)}")
            .addData("title", data["title"] ?: "")
            .addData("body", data["body"] ?: "")
            .addData("deeplink", data["deeplink"] ?: "")
            .addData("image", data["image"] ?: "")
            .addData("big_image", data["big_image"] ?: "")
            .addData("channelId", "def")
            .addData("timeStamp", System.currentTimeMillis().toString())
            .addData("expiryTime", (System.currentTimeMillis() + 3600000).toString()) // +1 hour
            .addData("type", "DEEPLINK")
            .addData(
                "meta",
                """{"temp1":"2","temp2":"3","temp10":"11","temp20":"21"}"""
            )
            .build()

        val service = PulsePointFirebaseMessagingService()
        service.onMessageReceived(remoteMessage)
    }
}

fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    context.startActivity(intent)
}

@Preview(showBackground = true)
@Composable
fun NotificationFlowCardPreview() {
    NotificationFlowCard()
}

