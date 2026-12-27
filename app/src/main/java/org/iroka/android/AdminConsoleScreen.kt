package org.iroka.android

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun AdminConsoleScreen() {
    var health by remember { mutableStateOf<ApiHealth?>(null) }
    var checking by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Admin console", style = MaterialTheme.typography.headlineSmall)
        Text(
            "The local API is configured on this Android device. Administrative access still requires a verified admin identity.",
            style = MaterialTheme.typography.bodyMedium
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("LOCAL API", fontWeight = FontWeight.Bold)
                Text(LocalApiClient.BASE_URL, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        checking = true
                        Thread {
                            val result = LocalApiClient.checkHealth()
                            Handler(Looper.getMainLooper()).post {
                                health = result
                                checking = false
                            }
                        }.start()
                    },
                    enabled = !checking,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (checking) "Checking local API…" else "Check local API")
                }
                Text(
                    when (health) {
                        ApiHealth.ONLINE -> "API health endpoint responded successfully."
                        ApiHealth.UNHEALTHY -> "API responded, but its health endpoint returned an unsuccessful status."
                        ApiHealth.UNREACHABLE -> "Local API is unreachable. Confirm that the on-device service is running on port 8765."
                        null -> "Connection has not been checked."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("AUTHENTICATION LOCKED", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Admin account") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                    Text("Sign in unavailable")
                }
                Text(
                    "No credentials are stored or transmitted. Login remains disabled until the API authentication contract, password handling, session expiry, and admin authorization response are verified.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text("Admin-only communication", style = MaterialTheme.typography.titleLarge)
        Text(
            "Messages and commands remain disabled until an authenticated admin session is established. No public or ordinary-user channel is exposed.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
