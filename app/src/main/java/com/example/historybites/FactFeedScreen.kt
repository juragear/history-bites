package com.example.historybites

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow

@Composable
fun FactFeedScreen(
    facts: List<HistoryFact>,
    errors: Flow<String>,
    onFetchFact: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errors) {
        errors.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Button(
                onClick = onFetchFact,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Fetch New Fact")
            }

            if (facts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Your first fact arrives tomorrow morning!")
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(facts) { fact ->
                        FactCard(
                            fact = fact,
                            onSourceClick = {
                                val url = Uri.Builder()
                                    .scheme("https")
                                    .authority("en.wikipedia.org")
                                    .path("/w/index.php")
                                    .appendQueryParameter("search", fact.searchQuery)
                                    .build()
                                context.startActivity(Intent(Intent.ACTION_VIEW, url))
                            }
                        )
                    }
                }
            }
        }
    }
}
