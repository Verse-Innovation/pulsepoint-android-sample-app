package pulsepoint.sdk.sample

import android.content.Context

object CommonHelper {
    private var applicationContext: Context? = null

    fun setApplicationContext(appContext: Context) {
        applicationContext = appContext
    }

    fun getApplicationContext(): Context {
        return applicationContext ?: throw IllegalStateException("Application not set. Please call setApplication() first.")
    }
}