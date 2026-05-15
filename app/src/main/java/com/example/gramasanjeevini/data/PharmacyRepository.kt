package com.example.gramasanjeevini.data

import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

interface PharmacyRepository {
    val pharmacies: StateFlow<List<Pharmacy>>
    val medicines: StateFlow<List<Medicine>>

    fun searchMedicines(query: String, radiusKm: Double): List<MedicineSearchResult>
    fun getLifeSavingDrugs(radiusKm: Double = 20.0): List<MedicineSearchResult>
    fun getExpiryWatchList(): List<Medicine>
    fun getMedicine(id: String): Medicine?
    fun upsertMedicine(
        medicineId: String?,
        name: String,
        quantity: Int,
        isLifeSaving: Boolean,
        expiryDate: LocalDate,
        pharmacyId: String
    )
    fun markDiscountSale(medicineId: String, isDiscountSale: Boolean)
}
