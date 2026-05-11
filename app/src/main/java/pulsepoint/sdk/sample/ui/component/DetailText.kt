package pulsepoint.sdk.sample.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DetailText(label: String, value: String) {
    Row {
        Text(text = "$label ", style = MaterialTheme.typography.bodyMedium.copy(color = Color.Black))
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E88E5)))
    }
}

@Preview(showBackground = true)
@Composable
fun DetailTextPreview() {
    DetailText(label = "Category:", value = "TECH")
}
