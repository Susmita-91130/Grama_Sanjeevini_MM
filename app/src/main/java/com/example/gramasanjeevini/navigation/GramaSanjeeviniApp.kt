package com.example.gramasanjeevini.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gramasanjeevini.data.PharmacyRepository
import com.example.gramasanjeevini.ui.screens.AddUpdateMedicineScreen
import com.example.gramasanjeevini.ui.screens.EmergencyStockScreen
import com.example.gramasanjeevini.ui.screens.ExpiryWatchScreen
import com.example.gramasanjeevini.ui.screens.HomeScreen
import com.example.gramasanjeevini.ui.screens.PharmacistDashboardScreen
import com.example.gramasanjeevini.ui.screens.SearchResultsScreen
import com.example.gramasanjeevini.ui.screens.SplashScreen
import com.example.gramasanjeevini.viewmodel.AppViewModelFactory
import com.example.gramasanjeevini.viewmodel.PharmacistViewModel
import com.example.gramasanjeevini.viewmodel.SearchViewModel

@Composable
fun GramaSanjeeviniApp(repository: PharmacyRepository) {
    val navController = rememberNavController()
    val factory = AppViewModelFactory(repository)
    val searchViewModel: SearchViewModel = viewModel(factory = factory)
    val pharmacistViewModel: PharmacistViewModel = viewModel(factory = factory)

    NavHost(navController = navController, startDestination = Routes.Splash) {
        composable(Routes.Splash) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.Home) {
                    popUpTo(Routes.Splash) { inclusive = true }
                }
            })
        }
        composable(Routes.Home) {
            HomeScreen(
                viewModel = searchViewModel,
                onSearch = { query, radius ->
                    navController.navigate(Routes.results(Uri.encode(query), radius))
                },
                onEmergency = { navController.navigate(Routes.Emergency) },
                onPharmacist = { navController.navigate(Routes.Dashboard) }
            )
        }
        composable(
            route = Routes.Results,
            arguments = listOf(
                navArgument("query") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("radius") {
                    type = NavType.StringType
                    defaultValue = "20.0"
                }
            )
        ) { entry ->
            val query = Uri.decode(entry.arguments?.getString("query").orEmpty())
            val radius = entry.arguments?.getString("radius")?.toDoubleOrNull() ?: 20.0
            SearchResultsScreen(
                viewModel = searchViewModel,
                query = query,
                radiusKm = radius,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Dashboard) {
            PharmacistDashboardScreen(
                viewModel = pharmacistViewModel,
                onAddMedicine = { navController.navigate(Routes.addMedicine()) },
                onEditMedicine = { navController.navigate(Routes.addMedicine(it)) },
                onExpiryWatch = { navController.navigate(Routes.Expiry) },
                onEmergency = { navController.navigate(Routes.Emergency) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.AddMedicine,
            arguments = listOf(navArgument("medicineId") {
                type = NavType.StringType
                defaultValue = ""
            })
        ) { entry ->
            AddUpdateMedicineScreen(
                viewModel = pharmacistViewModel,
                medicineId = entry.arguments?.getString("medicineId")?.ifBlank { null },
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Emergency) {
            EmergencyStockScreen(
                viewModel = searchViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Expiry) {
            ExpiryWatchScreen(
                viewModel = pharmacistViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
