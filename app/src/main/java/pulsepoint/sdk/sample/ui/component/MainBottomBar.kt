package pulsepoint.sdk.sample.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import pulsepoint.sdk.sample.R

@Composable
fun MainBottomBar(selectedTab: String, onSelected: (String) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == "home",
            onClick = { onSelected("home") },
            icon = { Icon(painterResource(R.drawable.ic_home), contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = selectedTab == "events",
            onClick = { onSelected("events") },
            icon = { Icon(painterResource(R.drawable.ic_event), contentDescription = "Events") },
            label = { Text("Events") }
        )
        NavigationBarItem(
            selected = selectedTab == "logs",
            onClick = { onSelected("logs") },
            icon = { Icon(painterResource(R.drawable.ic_logs), contentDescription = "Logs") },
            label = { Text("Logs") }
        )
        NavigationBarItem(
            selected = selectedTab == "about",
            onClick = { onSelected("about") },
            icon = { Icon(painterResource(R.drawable.ic_info), contentDescription = "About") },
            label = { Text("About") }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainBottomBarPreview() {
    MainBottomBar(selectedTab = "home", onSelected = {})
}

@Preview(showBackground = true, name = "Events Tab Selected")
@Composable
fun MainBottomBarEventsPreview() {
    MainBottomBar(selectedTab = "events", onSelected = {})
}
