package com.example.gramasanjeevini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gramasanjeevini.data.PharmacyRepository

class AppViewModelFactory(
    private val repository: PharmacyRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(SearchViewModel::class.java) -> SearchViewModel(repository) as T
            modelClass.isAssignableFrom(PharmacistViewModel::class.java) -> PharmacistViewModel(repository) as T
            else -> error("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
