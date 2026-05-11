package pulsepoint.sdk.sample.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import pulsepoint.sdk.core.api.EventDataReceived
import pulsepoint.sdk.core.api.EventListener
import pulsepoint.sdk.core.api.PulsePointFactory
import pulsepoint.sdk.sample.InMemoryLogReceivedRepo
import pulsepoint.sdk.sample.NewsData
import pulsepoint.sdk.sample.PrefKeys
import pulsepoint.sdk.sample.PrefsUtil
import pulsepoint.sdk.sample.ui.screen.MainScreen


val NEWS_LIST = listOf(
    NewsData(Color(0xFFE57373), "POLITICS", "State Elections: Key Candidates Deliver Final Speeches", "5 min read", "❤️ 2.5K", "🔗 75"),
    NewsData(Color(0xFF7E57C2), "ENTERTAINMENT", "Bollywood Insider: Exclusive Interview with Star X!", "12 min video", "❤️ 5.1K", "🔗 120"),
    NewsData(Color(0xFF4DB6AC), "TECH", "New Smartphone Released with Amazing Features", "8 min read", "❤️ 3K", "🔗 45"),
    NewsData(Color(0xFFFFB74D), "HEALTH", "5 Ways to Boost Immunity Naturally", "7 min read", "❤️ 1.2K", "🔗 20"),
    NewsData(Color(0xFF64B5F6), "TRAVEL", "Top 10 Destinations This Year", "15 min read", "❤️ 4K", "🔗 90"),
    NewsData(Color(0xFFA1887F), "SPORTS", "Local Team Wins Championship", "10 min read", "❤️ 6K", "🔗 110"),
    NewsData(Color(0xFFFF8A65), "FINANCE", "How to Save Smartly and Invest Wisely", "6 min read", "❤️ 2K", "🔗 35"),
    NewsData(Color(0xFF81C784), "LIFESTYLE", "Morning Routine Ideas for Productivity", "5 min read", "❤️ 1.5K", "🔗 25"),
    NewsData(Color(0xFFBA68C8), "SCIENCE", "Breakthrough in Renewable Energy", "12 min read", "❤️ 3.5K", "🔗 50"),
    NewsData(Color(0xFFFFD54F), "CULTURE", "Festival Celebrations Around the World", "9 min read", "❤️ 2.8K", "🔗 40"),
)

val PULSEPOINT_EVENTS = linkedMapOf(
    "LIFECYCLE" to listOf("app_installed", "app_launched", "app_upgrade", "app_uninstalled"),
    "USER" to listOf("user_registration"),
    "NOTIFICATION" to listOf("notification_sent", "notification_delivered", "notification_clicked"),
    "ENGAGEMENT" to listOf("page_view", "card_view", "session_duration"),
    "CUSTOM" to listOf("custom_event")
)

var optInRequested = false
var permissionGranted by mutableStateOf(false)

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            PrefsUtil.saveString(
                PrefKeys.NOTIFICATION_PERMISSION_STATUS,
                if (isGranted) "GRANTED" else "DENIED"
            )
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PulsePointFactory.getPulsePointInstance().registerEventListener(
            eventListener = object : EventListener {
                override fun onEventReceived(event: EventDataReceived?) {
                    event?.let {
                        InMemoryLogReceivedRepo.addLog(it)
                    }
                }
            }
        )
        // Request notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            MainScreen()
        }
    }


    override fun onResume() {
        super.onResume()

        val granted = NotificationManagerCompat.from(this).areNotificationsEnabled()
        permissionGranted = granted

        PrefsUtil.saveString(
            PrefKeys.NOTIFICATION_PERMISSION_STATUS,
            if (granted) "GRANTED" else "DENIED"
        )
        if (PrefsUtil.getBoolean(PrefKeys.NOTIFICATION_OPT_IN_ENABLED, false)) {
            PulsePointFactory.getPulsePointInstance().setNotificationState(
                NotificationManagerCompat.from(this@MainActivity).areNotificationsEnabled()
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        PulsePointFactory.getPulsePointInstance().unregisterEventListener()
    }

}



