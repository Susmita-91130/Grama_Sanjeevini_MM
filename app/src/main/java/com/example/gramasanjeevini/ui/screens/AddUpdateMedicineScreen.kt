package com.example.gramasanjeevini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gramasanjeevini.viewmodel.PharmacistViewModel
import java.time.LocalDate

@Composable
fun AddUpdateMedicineScreen(
    viewModel: PharmacistViewModel,
    medicineId: String?,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val existing = remember(medicineId, state.medicines) { viewModel.getMedicine(medicineId) }

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var quantity by remember(existing) { mutableStateOf(existing?.quantity?.toString().orEmpty()) }
    var isLifeSaving by remember(existing) { mutableStateOf(existing?.isLifeSaving ?: false) }
    var expiryDate by remember(existing) { mutableStateOf(existing?.expiryDate?.toString() ?: LocalDate.now().plusMonths(6).toString()) }
    var pharmacyId by remember(existing, state.pharmacies) {
        mutableStateOf(existing?.pharmacyId ?: state.pharmacies.firstOrNull()?.id.orEmpty())
    }

    LaunchedEffect(Unit) {
        viewModel.clearMessage()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onBack) { Text("Back") }
        ScreenHeader(
            title = if (existing == null) "Add Medicine" else "Update Medicine",
            subtitle = "Use date format YYYY-MM-DD for expiry."
        )

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medicine name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it.filter(Char::isDigit) },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text("Expiry date") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Switch(checked = isLifeSaving, onCheckedChange = { isLifeSaving = it })
                    Text("Mark as Life Saving", style = MaterialTheme.typography.bodyLarge)
                }

                Text("Select pharmacy", style = MaterialTheme.typography.titleLarge)
                state.pharmacies.forEach { pharmacy ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = pharmacy.id == pharmacyId,
                                onClick = { pharmacyId = pharmacy.id },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = pharmacy.id == pharmacyId, onClick = { pharmacyId = pharmacy.id })
                        Column(Modifier.padding(start = 8.dp)) {
                            Text(pharmacy.name, style = MaterialTheme.typography.bodyLarge)
                            Text(pharmacy.village, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                state.saveMessage?.let {
                    Text(it, color = if (it.contains("success", true)) AvailableGreen else MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = {
                        val saved = viewModel.saveMedicine(medicineId, name, quantity, isLifeSaving, expiryDate, pharmacyId)
                        if (saved) onSaved()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Stock")
                }
            }
        }
    }
}
