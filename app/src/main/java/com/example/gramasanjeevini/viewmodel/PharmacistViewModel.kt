package com.example.gramasanjeevini.viewmodel

import androidx.lifecycle.ViewModel
import com.example.gramasanjeevini.data.Medicine
import com.example.gramasanjeevini.data.Pharmacy
import com.example.gramasanjeevini.data.PharmacyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class PharmacistUiState(
    val isLoggedIn: Boolean = false,
    val loginError: String? = null,
    val pharmacies: List<Pharmacy> = emptyList(),
    val medicines: List<Medicine> = emptyList(),
    val expiryWatch: List<Medicine> = emptyList(),
    val saveMessage: String? = null
)

class PharmacistViewModel(
    private val repository: PharmacyRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        PharmacistUiState(
            pharmacies = repository.pharmacies.value,
            medicines = repository.medicines.value,
            expiryWatch = repository.getExpiryWatchList()
        )
    )
    val uiState: StateFlow<PharmacistUiState> = _uiState.asStateFlow()

    fun login(username: String, password: String) {
        val isValid = username.trim().equals("pharmacist", true) && password == "1234"
        _uiState.update {
            it.copy(
                isLoggedIn = isValid,
                loginError = if (isValid) null else "Use pharmacist / 1234 for mock login"
            )
        }
    }

    fun logout() {
        _uiState.update { it.copy(isLoggedIn = false) }
    }

    fun getMedicine(id: String?): Medicine? = id?.let { repository.getMedicine(it) }

    fun saveMedicine(
        medicineId: String?,
        name: String,
        quantityText: String,
        isLifeSaving: Boolean,
        expiryText: String,
        pharmacyId: String
    ): Boolean {
        val quantity = quantityText.toIntOrNull()
        val expiryDate = runCatching { LocalDate.parse(expiryText) }.getOrNull()
        if (name.isBlank() || quantity == null || quantity < 0 || expiryDate == null || pharmacyId.isBlank()) {
            _uiState.update { it.copy(saveMessage = "Check name, stock, pharmacy and date") }
            return false
        }

        repository.upsertMedicine(medicineId, name, quantity, isLifeSaving, expiryDate, pharmacyId)
        refresh()
        _uiState.update { it.copy(saveMessage = "Stock saved successfully") }
        return true
    }

    fun markDiscountSale(medicineId: String, value: Boolean) {
        repository.markDiscountSale(medicineId, value)
        refresh()
    }

    fun clearMessage() {
        _uiState.update { it.copy(saveMessage = null) }
    }

    private fun refresh() {
        _uiState.update {
            it.copy(
                pharmacies = repository.pharmacies.value,
                medicines = repository.medicines.value,
                expiryWatch = repository.getExpiryWatchList()
            )
        }
    }
}
