package pulsepoint.sdk.sample

import android.app.Application
import androidx.core.app.NotificationManagerCompat
import pulsepoint.sdk.core.api.Langs
import pulsepoint.sdk.core.api.PulsePointFactory

class PulsePointApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CommonHelper.setApplicationContext(this)
        PrefsUtil.init(this)
        PulsePointFactory.getPulsePointInstance().initialize(
            applicationContext = this,
            apiKey = BuildConfig.PULSEPOINT_API_KEY,
            notificationEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled(),
            notificationLanguage = Langs.ENGLISH,
            loggingEnabled = true
        )
    }
}