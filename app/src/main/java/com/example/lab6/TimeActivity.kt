package com.example.lab6

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.lab6.ui.theme.Lab6Theme
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

class TimeActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ZONES = "com.example.lab6.EXTRA_ZONES"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("LIFECYCLE_LOG", "TimeActivity: onCreate")
        enableEdgeToEdge()

        val receivedZones = intent.getStringArrayListExtra(EXTRA_ZONES) ?: emptyList()

        setContent {
            Lab6Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ClocksScreen(
                        zoneIds = receivedZones,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() { super.onStart(); Log.d("LIFECYCLE_LOG", "TimeActivity: onStart") }
    override fun onResume() { super.onResume(); Log.d("LIFECYCLE_LOG", "TimeActivity: onResume") }
    override fun onPause() { super.onPause(); Log.d("LIFECYCLE_LOG", "TimeActivity: onPause") }
    override fun onStop() { super.onStop(); Log.d("LIFECYCLE_LOG", "TimeActivity: onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d("LIFECYCLE_LOG", "TimeActivity: onDestroy") }
}

@Composable
fun ClocksScreen(
    zoneIds: List<String>,
    modifier: Modifier = Modifier
) {
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }
    val dateFormatter = remember {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.getDefault())
    }

    var currentTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isScreenVisible by remember { mutableStateOf(true) }

    LifecycleEventEffect(Lifecycle.Event.ON_START) { isScreenVisible = true }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { isScreenVisible = false }

    LaunchedEffect(isScreenVisible) {
        while (isScreenVisible) {
            currentTick = System.currentTimeMillis()
            Log.d("CLOCK_TICK", "Odświeżenie zegara: $currentTick")
            val delayToNextSecond = 1000L - (System.currentTimeMillis() % 1000L)
            delay(delayToNextSecond)
        }
    }

    val localZone = ZoneId.systemDefault()
    val localNow = remember(currentTick) { ZonedDateTime.now(localZone) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Czas lokalny", style = MaterialTheme.typography.labelLarge)
        Text(
            text = localNow.format(timeFormatter),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = localNow.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(zoneIds) { id ->
                val targetZone = runCatching { ZoneId.of(id) }.getOrDefault(localZone)
                val targetNow = localNow.withZoneSameInstant(targetZone)

                val diffHours = (targetNow.offset.totalSeconds - localNow.offset.totalSeconds) / 3600.0
                val diffText = when {
                    diffHours == 0.0 -> "ten sam czas"
                    diffHours > 0 -> "+${formatOffset(diffHours)}h"
                    else -> "${formatOffset(diffHours)}h"
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = id.substringAfter('/').replace('_', ' '),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = id,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = targetNow.format(timeFormatter),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = diffText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatOffset(hours: Double): String {
    return if (hours % 1.0 == 0.0) hours.toInt().toString() else hours.toString()
}