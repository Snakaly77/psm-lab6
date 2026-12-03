package com.example.lab6

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lab6.ui.theme.Lab6Theme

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
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Wybrane strefy (${receivedZones.size}):",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        if (receivedZones.isEmpty()) {
                            Text("Brak przekazanych stref (uruchomiono bez dodatków)")
                        } else {
                            receivedZones.forEach { zone ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = zone,
                                        modifier = Modifier.padding(16.dp),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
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