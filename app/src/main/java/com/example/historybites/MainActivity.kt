package com.example.historybites

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.historybites.ui.theme.HistoryBitesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                0
            )
        }
        setContent {
            HistoryBitesTheme {
                val viewModel: FactViewModel = viewModel()
                val facts by viewModel.facts.collectAsState()

                FactFeedScreen(
                    facts = facts,
                    errors = viewModel.errors,
                    onFetchFact = { viewModel.fetchAndSave() }
                )
            }
        }
    }
}
