package pulsepoint.sdk.sample

import androidx.compose.runtime.mutableStateListOf
import pulsepoint.sdk.core.api.EventDataReceived

object InMemoryLogReceivedRepo {
    private val logList = mutableStateListOf<EventDataReceived>()

    fun addLog(log: EventDataReceived) {
        logList.add(log)
    }

    fun getAllLogs(): List<EventDataReceived> {
        return logList.sortedByDescending { it.timeStamp }
    }

    fun clearLogs() {
        logList.clear()
    }
}