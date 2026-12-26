package org.iroka.android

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun AdminConsoleScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Admin console", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Administrative access is restricted to a verified admin identity. This client has no configured authentication endpoint yet.",
            style = MaterialTheme.typography.bodyMedium
        )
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
                    "No credentials are stored or transmitted. Login will be enabled only after the real admin API, TLS policy, session expiry, and authorization response are integrated.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text("Admin-only communication", style = MaterialTheme.typography.titleLarge)
        Text(
            "Outbound messages and incoming admin commands are disabled until the authenticated session is verified. No public or ordinary-user channel is exposed.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
