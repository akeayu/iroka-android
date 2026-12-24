package org.iroka.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IrokaTheme {
                IrokaConsole()
            }
        }
    }
}

private enum class ConsoleScreen(val title: String, val shortLabel: String) {
    DASHBOARD("Neural Dashboard", "Home"),
    LANGUAGE("Language Lab", "Language"),
    CIRCUITS("Neural Circuits", "Circuits"),
    TESTS("Test Center", "Tests"),
    GOVERNANCE("Security & Governance", "Security")
}

private enum class CapabilityState(val label: String) {
    VERIFIED_AVAILABLE("VERIFIED AVAILABLE"),
    PARTIAL("PARTIAL"),
    UNAVAILABLE("UNAVAILABLE"),
    DENIED("DENIED"),
    OFFLINE_ONLY("OFFLINE ONLY"),
    STALE("STALE"),
    UNVERIFIED("UNVERIFIED")
}

private data class Capability(
    val name: String,
    val detail: String,
    val state: CapabilityState
)

private val initialCapabilities = listOf(
    Capability(
        name = "Android console",
        detail = "Local interface and navigation are present.",
        state = CapabilityState.VERIFIED_AVAILABLE
    ),
    Capability(
        name = "Rust engine bridge",
        detail = "No Android native binding is connected in this shell.",
        state = CapabilityState.UNAVAILABLE
    ),
    Capability(
        name = "Local language inference",
        detail = "No approved on-device model/runtime is packaged.",
        state = CapabilityState.UNAVAILABLE
    ),
    Capability(
        name = "INGA circuit execution",
        detail = "Requires a verified engine adapter and execution evidence.",
        state = CapabilityState.UNVERIFIED
    ),
    Capability(
        name = "Owner and governance session",
        detail = "No Android authentication or authority session is established.",
        state = CapabilityState.UNAVAILABLE
    )
)

@Composable
private fun IrokaTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = Color(0xFF9BAEFF),
        secondary = Color(0xFF70D7C3),
        background = Color(0xFF10131B),
        surface = Color(0xFF191E2A),
        onBackground = Color(0xFFE8ECF7),
        onSurface = Color(0xFFE8ECF7)
    )
    MaterialTheme(colorScheme = colors, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IrokaConsole() {
    var selectedName by rememberSaveable { mutableStateOf(ConsoleScreen.DASHBOARD.name) }
    val selected = ConsoleScreen.valueOf(selectedName)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("IROKA", fontWeight = FontWeight.Bold)
                        Text(
                            text = "LOCAL INTELLIGENCE CONSOLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                ConsoleScreen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = selected == screen,
                        onClick = { selectedName = screen.name },
                        icon = { Text(screen.shortLabel.take(1)) },
                        label = { Text(screen.shortLabel) }
                    )
                }
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selected) {
                ConsoleScreen.DASHBOARD -> DashboardScreen()
                ConsoleScreen.LANGUAGE -> ModuleScreen(
                    title = "Language Lab",
                    description = "Amharic and English language tooling will appear here when backed by verified local engine capabilities.",
                    state = CapabilityState.UNAVAILABLE
                )
                ConsoleScreen.CIRCUITS -> ModuleScreen(
                    title = "Neural Circuit Lab",
                    description = "Circuit inspection and execution require a connected, bounded Rust engine adapter. No circuit is simulated by this screen.",
                    state = CapabilityState.UNVERIFIED
                )
                ConsoleScreen.TESTS -> ModuleScreen(
                    title = "Test Center",
                    description = "This area will display actual test runs and source-linked evidence. No test result is fabricated.",
                    state = CapabilityState.UNAVAILABLE
                )
                ConsoleScreen.GOVERNANCE -> ModuleScreen(
                    title = "Security & Governance",
                    description = "Read-only governance visibility is planned. This client does not issue identities, grant authority, or approve protected effects.",
                    state = CapabilityState.UNAVAILABLE
                )
            }
        }
    }
}

@Composable
private fun DashboardScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("System overview", style = MaterialTheme.typography.headlineSmall)
        Text(
            "A transparent view of what is implemented, connected, and still unavailable.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                value = "LOCAL",
                label = "Console mode"
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                value = "0",
                label = "Active engine links"
            )
        }
        Text("Capability registry", style = MaterialTheme.typography.titleLarge)
        initialCapabilities.forEach { capability ->
            CapabilityCard(capability)
        }
        Text(
            "No live neural activity is shown until a real runtime source is connected.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CapabilityCard(capability: Capability) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(capability.name, fontWeight = FontWeight.SemiBold)
                StateLabel(capability.state)
            }
            Text(
                capability.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StateLabel(state: CapabilityState) {
    Surface(
        color = when (state) {
            CapabilityState.VERIFIED_AVAILABLE -> Color(0xFF174A40)
            CapabilityState.PARTIAL, CapabilityState.OFFLINE_ONLY -> Color(0xFF493D20)
            CapabilityState.DENIED, CapabilityState.UNAVAILABLE -> Color(0xFF482B35)
            CapabilityState.STALE, CapabilityState.UNVERIFIED -> Color(0xFF34394A)
        },
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = state.label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE8ECF7)
        )
    }
}

@Composable
private fun ModuleScreen(
    title: String,
    description: String,
    state: CapabilityState
) {
    Text(title, style = MaterialTheme.typography.headlineSmall)
    CapabilityCard(
        Capability(
            name = title,
            detail = description,
            state = state
        )
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        "This module remains gated until its backend contract, permissions, and runtime evidence are verified.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
