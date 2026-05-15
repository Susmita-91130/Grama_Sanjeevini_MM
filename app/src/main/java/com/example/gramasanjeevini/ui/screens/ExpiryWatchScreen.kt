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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gramasanjeevini.viewmodel.PharmacistViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun ExpiryWatchScreen(
    viewModel: PharmacistViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onBack) { Text("Back") }
        ScreenHeader(
            title = "Expiry Watch",
            subtitle = "Medicines expiring in the next 90 days, sorted by closest date."
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.expiryWatch, key = { it.id }) { medicine ->
                val pharmacy = state.pharmacies.firstOrNull { it.id == medicine.pharmacyId }
                val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), medicine.expiryDate)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(medicine.name, style = MaterialTheme.typography.titleLarge)
                        Text(pharmacy?.let { "${it.name}, ${it.village}" }.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                        LabelValue("Expiry", medicine.expiryDate.toString())
                        LabelValue("Days left", daysLeft.toString())
                        LabelValue("Stock", "${medicine.quantity} units")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Discount Sale", style = MaterialTheme.typography.bodyLarge)
                            Checkbox(
                                checked = medicine.isDiscountSale,
                                onCheckedChange = { viewModel.markDiscountSale(medicine.id, it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
