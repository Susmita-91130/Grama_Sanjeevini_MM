package com.example.gramasanjeevini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gramasanjeevini.viewmodel.PharmacistViewModel

@Composable
fun PharmacistDashboardScreen(
    viewModel: PharmacistViewModel,
    onAddMedicine: () -> Unit,
    onEditMedicine: (String) -> Unit,
    onExpiryWatch: () -> Unit,
    onEmergency: () -> Unit,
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
        if (!state.isLoggedIn) {
            PharmacistLoginCard(
                error = state.loginError,
                onLogin = viewModel::login
            )
        } else {
            ScreenHeader("Pharmacist Dashboard", "Manage stock, expiry and emergency medicines.")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onAddMedicine, modifier = Modifier.weight(1f)) { Text("Add Stock") }
                OutlinedButton(onClick = onExpiryWatch, modifier = Modifier.weight(1f)) { Text("Expiry Watch") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onEmergency, modifier = Modifier.weight(1f)) { Text("Emergency") }
                OutlinedButton(onClick = viewModel::logout, modifier = Modifier.weight(1f)) { Text("Logout") }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.medicines, key = { it.id }) { medicine ->
                    val pharmacy = state.pharmacies.firstOrNull { it.id == medicine.pharmacyId }
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(medicine.name, style = MaterialTheme.typography.titleLarge)
                            Text(pharmacy?.let { "${it.name}, ${it.village}" }.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                            LabelValue("Stock", "${medicine.quantity} units")
                            LabelValue("Expiry", medicine.expiryDate.toString())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(
                                    if (medicine.quantity > 0) "Available" else "Out of stock",
                                    if (medicine.quantity > 0) AvailableGreen else OutOfStockGrey
                                )
                                if (medicine.isLifeSaving) StatusBadge("Life Saving", LifeSavingRed)
                            }
                            OutlinedButton(onClick = { onEditMedicine(medicine.id) }) {
                                Text("Update")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PharmacistLoginCard(
    error: String?,
    onLogin: (String, String) -> Unit
) {
    var username by remember { mutableStateOf("pharmacist") }
    var password by remember { mutableStateOf("1234") }

    ScreenHeader("Pharmacist Login", "Mock login for rural medical store staff.")
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
            }
            Button(onClick = { onLogin(username, password) }, modifier = Modifier.fillMaxWidth()) {
                Text("Login")
            }
        }
    }
}
