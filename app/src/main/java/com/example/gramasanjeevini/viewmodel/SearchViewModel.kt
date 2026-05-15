package com.example.gramasanjeevini.viewmodel

import androidx.lifecycle.ViewModel
import com.example.gramasanjeevini.data.MedicineSearchResult
import com.example.gramasanjeevini.data.PharmacyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SearchUiState(
    val query: String = "",
    val radiusKm: Double = 20.0,
    val results: List<MedicineSearchResult> = emptyList(),
    val emergencyStock: List<MedicineSearchResult> = emptyList()
)

class SearchViewModel(
    private val repository: PharmacyRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SearchUiState(emergencyStock = repository.getLifeSavingDrugs())
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun updateQuery(value: String) {
        _uiState.update { it.copy(query = value) }
    }

    fun updateRadius(value: Double) {
        _uiState.update { it.copy(radiusKm = value) }
    }

    fun runSearch(query: String = uiState.value.query, radiusKm: Double = uiState.value.radiusKm) {
        _uiState.update {
            it.copy(
                query = query,
                radiusKm = radiusKm,
                results = repository.searchMedicines(query, radiusKm)
            )
        }
    }

    fun refreshEmergencyStock(radiusKm: Double = uiState.value.radiusKm) {
        _uiState.update { it.copy(emergencyStock = repository.getLifeSavingDrugs(radiusKm)) }
    }
}
