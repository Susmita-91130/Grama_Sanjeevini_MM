package com.example.gramasanjeevini.navigation

object Routes {
    const val Splash = "splash"
    const val Home = "home"
    const val Results = "results?query={query}&radius={radius}"
    const val Dashboard = "dashboard"
    const val AddMedicine = "add_medicine?medicineId={medicineId}"
    const val Emergency = "emergency"
    const val Expiry = "expiry"

    fun results(query: String, radius: Double) = "results?query=$query&radius=$radius"
    fun addMedicine(medicineId: String? = null) = "add_medicine?medicineId=${medicineId.orEmpty()}"
}
