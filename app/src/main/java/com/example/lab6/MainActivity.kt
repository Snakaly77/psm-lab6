package com.example.lab6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab6.ui.theme.Lab6Theme
import kotlinx.serialization.Serializable

// Klucze opisujące ekrany na stosie nawigacji (Navigation 3)
@Serializable
data object SelectionRoute : NavKey

@Serializable
data class ClocksRoute(val zones: List<String>) : NavKey

data class TimeZoneOption(val city: String, val zoneId: String)

val availableZones = listOf(
    TimeZoneOption("Warsaw", "Europe/Warsaw"),
    TimeZoneOption("New York", "America/New_York"),
    TimeZoneOption("Tokyo", "Asia/Tokyo"),
    TimeZoneOption("Sydney", "Australia/Sydney"),
    TimeZoneOption("São Paulo", "America/Sao_Paulo"),
    TimeZoneOption("Cairo", "Africa/Cairo")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab6Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val backStack = rememberNavBackStack(SelectionRoute)

                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
                        modifier = Modifier.padding(innerPadding),
                        entryProvider = entryProvider {
                            entry<SelectionRoute> {
                                ZoneSelectionScreen(
                                    onShowTimeClick = { selectedZones ->
                                        backStack.add(ClocksRoute(selectedZones))
                                    }
                                )
                            }
                            entry<ClocksRoute> { route ->
                                ClocksScreen(zoneIds = route.zones)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ZoneSelectionScreen(
    onShowTimeClick: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedZones by rememberSaveable {
        mutableStateOf(listOf("Europe/Warsaw", "America/New_York", "Asia/Tokyo"))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Strefy czasowe",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Wybierz strefy do pokazania",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(availableZones) { option ->
                val isChecked = option.zoneId in selectedZones
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedZones = if (isChecked) {
                                selectedZones - option.zoneId
                            } else {
                                selectedZones + option.zoneId
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                selectedZones = if (checked) {
                                    selectedZones + option.zoneId
                                } else {
                                    selectedZones - option.zoneId
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = option.city, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = option.zoneId,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onShowTimeClick(selectedZones) },
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedZones.isNotEmpty()
        ) {
            Text("Pokaż czas")
        }
    }
}