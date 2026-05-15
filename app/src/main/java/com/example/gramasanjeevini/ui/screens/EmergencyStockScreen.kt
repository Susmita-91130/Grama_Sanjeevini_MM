package com.example.gramasanjeevini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gramasanjeevini.viewmodel.SearchViewModel

@Composable
fun EmergencyStockScreen(
    viewModel: SearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refreshEmergencyStock()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onBack) { Text("Back") }
        ScreenHeader(
            title = "Life Saving Drugs",
            subtitle = "Red badges show emergency stock across nearby villages."
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.emergencyStock, key = { it.medicine.id }) { result ->
                SearchResultCard(result)
            }
        }
    }
}
