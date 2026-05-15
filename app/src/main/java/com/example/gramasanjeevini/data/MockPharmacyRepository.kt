package com.example.gramasanjeevini.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class MockPharmacyRepository : PharmacyRepository {
    private val userLatitude = 12.5211
    private val userLongitude = 76.8958

    private val _pharmacies = MutableStateFlow(
        listOf(
            Pharmacy("p1", "Sri Lakshmi Medicals", "Hulikere", 12.5250, 76.9010),
            Pharmacy("p2", "Janatha Pharmacy", "Kallahalli", 12.5830, 76.9290),
            Pharmacy("p3", "Sanjeevini Drug House", "Maddur Rural", 12.6020, 76.9950),
            Pharmacy("p4", "Namma Arogya Stores", "Bharathinagara", 12.5470, 76.8200)
        )
    )
    override val pharmacies: StateFlow<List<Pharmacy>> = _pharmacies.asStateFlow()

    private val _medicines = MutableStateFlow(
        listOf(
            Medicine("m1", "Paracetamol 500 mg", 42, false, LocalDate.now().plusMonths(9), "p1"),
            Medicine("m2", "Insulin", 6, true, LocalDate.now().plusDays(24), "p1"),
            Medicine("m3", "ORS Sachet", 0, false, LocalDate.now().plusMonths(13), "p1"),
            Medicine("m4", "Anti-venom", 2, true, LocalDate.now().plusDays(40), "p2"),
            Medicine("m5", "Amoxicillin", 18, false, LocalDate.now().plusDays(70), "p2"),
            Medicine("m6", "Oxygen Cylinder", 3, true, LocalDate.now().plusMonths(5), "p2"),
            Medicine("m7", "Insulin", 0, true, LocalDate.now().plusDays(15), "p3"),
            Medicine("m8", "Cetirizine", 25, false, LocalDate.now().plusMonths(8), "p3"),
            Medicine("m9", "Salbutamol Inhaler", 4, true, LocalDate.now().plusDays(55), "p3"),
            Medicine("m10", "Paracetamol 500 mg", 16, false, LocalDate.now().plusDays(32), "p4"),
            Medicine("m11", "Oxygen Cylinder", 0, true, LocalDate.now().plusMonths(6), "p4"),
            Medicine("m12", "Iron Tablets", 34, false, LocalDate.now().plusDays(20), "p4")
        )
    )
    override val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()

    override fun searchMedicines(query: String, radiusKm: Double): List<MedicineSearchResult> {
        val normalizedQuery = query.trim().lowercase()
        val matches = medicines.value.filter {
            normalizedQuery.isBlank() || it.name.lowercase().contains(normalizedQuery)
        }
        return buildResults(matches, radiusKm)
    }

    override fun getLifeSavingDrugs(radiusKm: Double): List<MedicineSearchResult> {
        return buildResults(medicines.value.filter { it.isLifeSaving }, radiusKm)
            .sortedWith(compareByDescending<MedicineSearchResult> { it.isAvailable }.thenBy { it.distanceKm })
    }

    override fun getExpiryWatchList(): List<Medicine> {
        val watchLimit = LocalDate.now().plusDays(90)
        return medicines.value
            .filter { !it.expiryDate.isAfter(watchLimit) }
            .sortedBy { it.expiryDate }
    }

    override fun getMedicine(id: String): Medicine? = medicines.value.firstOrNull { it.id == id }

    override fun upsertMedicine(
        medicineId: String?,
        name: String,
        quantity: Int,
        isLifeSaving: Boolean,
        expiryDate: LocalDate,
        pharmacyId: String
    ) {
        val current = medicines.value.toMutableList()
        val existingIndex = current.indexOfFirst {
            it.id == medicineId || (medicineId == null && it.name.equals(name, true) && it.pharmacyId == pharmacyId)
        }
        val id = medicineId ?: "m${System.currentTimeMillis()}"
        val updated = Medicine(id, name.trim(), quantity, isLifeSaving, expiryDate, pharmacyId)
        if (existingIndex >= 0) current[existingIndex] = updated else current.add(updated)
        _medicines.value = current
    }

    override fun markDiscountSale(medicineId: String, isDiscountSale: Boolean) {
        _medicines.value = medicines.value.map {
            if (it.id == medicineId) it.copy(isDiscountSale = isDiscountSale) else it
        }
    }

    private fun buildResults(items: List<Medicine>, radiusKm: Double): List<MedicineSearchResult> {
        val byId = pharmacies.value.associateBy { it.id }
        val rawResults = items.mapNotNull { medicine ->
            val pharmacy = byId[medicine.pharmacyId] ?: return@mapNotNull null
            val distance = distanceKm(userLatitude, userLongitude, pharmacy.latitude, pharmacy.longitude)
            if (distance <= radiusKm) MedicineSearchResult(medicine, pharmacy, distance, false) else null
        }.sortedBy { it.distanceKm }

        val nearestAvailableId = rawResults.firstOrNull { it.isAvailable }?.medicine?.id
            ?: rawResults.firstOrNull()?.medicine?.id
        return rawResults.map { it.copy(isNearest = it.medicine.id == nearestAvailableId) }
    }

    private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return earthRadiusKm * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
