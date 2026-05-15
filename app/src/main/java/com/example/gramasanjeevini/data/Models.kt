package com.example.gramasanjeevini.data

import java.time.LocalDate

data class Pharmacy(
    val id: String,
    val name: String,
    val village: String,
    val latitude: Double,
    val longitude: Double
)

data class Medicine(
    val id: String,
    val name: String,
    val quantity: Int,
    val isLifeSaving: Boolean,
    val expiryDate: LocalDate,
    val pharmacyId: String,
    val isDiscountSale: Boolean = false
)

data class MedicineSearchResult(
    val medicine: Medicine,
    val pharmacy: Pharmacy,
    val distanceKm: Double,
    val isNearest: Boolean
) {
    val isAvailable: Boolean = medicine.quantity > 0
}
