package com.example.gramasanjeevini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gramasanjeevini.data.MedicineSearchResult
import com.example.gramasanjeevini.viewmodel.SearchViewModel

@Composable
fun SearchResultsScreen(
    viewModel: SearchViewModel,
    query: String,
    radiusKm: Double,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(query, radiusKm) {
        viewModel.runSearch(query, radiusKm)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onBack) { Text("Back") }
        ScreenHeader(
            title = "Search Results",
            subtitle = if (query.isBlank()) "Showing all medicines within ${radiusKm.toInt()} km"
            else "Results for \"$query\" within ${radiusKm.toInt()} km"
        )

        if (state.results.isEmpty()) {
            Text("No matching stock found nearby.", style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.results, key = { it.medicine.id }) { result ->
                    SearchResultCard(result)
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(result: MedicineSearchResult, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(result.medicine.name, style = MaterialTheme.typography.titleLarge)
                    Text("${result.pharmacy.name}, ${result.pharmacy.village}", style = MaterialTheme.typography.bodyLarge)
                }
                if (result.isNearest) {
                    StatusBadge("Nearest", MaterialTheme.colorScheme.secondary)
                }
            }
            LabelValue("Distance", "%.1f km".format(result.distanceKm))
            LabelValue("Stock", "${result.medicine.quantity} units")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val statusColor = if (result.isAvailable) AvailableGreen else OutOfStockGrey
                StatusBadge(if (result.isAvailable) "Available" else "Out of stock", statusColor)
                if (result.medicine.isLifeSaving) {
                    StatusBadge("Life Saving", LifeSavingRed)
                }
            }
            if (result.medicine.isDiscountSale) {
                Text("Discount sale active", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
