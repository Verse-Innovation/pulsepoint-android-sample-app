package pulsepoint.sdk.sample.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import pulsepoint.sdk.core.api.PulsePointFactory
import pulsepoint.sdk.core.api.ViewEventParams

class DeeplinkHandlingActivity : ComponentActivity() {

    private val deeplinkUrl = mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        deeplinkUrl.value = intent.data?.toString() ?: ""

        val pageParams = ViewEventParams.Builder()
            .genre("demo_page")
            .formatType("list")
            .build()
        PulsePointFactory.getPulsePointInstance().logPageViewEvent(pageParams)

        setContent {
            val url by deeplinkUrl

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = url,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF009688),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deeplinkUrl.value = intent.data?.toString() ?: deeplinkUrl.value
        PulsePointFactory.getPulsePointInstance().onNewIntentReceived(intent)
    }
}