# Grama-Sanjeevini

Grama-Sanjeevini is a Kotlin Android application built with Jetpack Compose. It connects rural medical stores into a shared mock network so users can search medicine availability across nearby villages and pharmacists can manage stock, emergency drugs and expiry risk.

## Features

- Splash screen and simple home search flow
- Medicine search across 4 mock rural pharmacies
- Location filtering with mock GPS coordinates and a 10 to 20 km radius
- Nearest shop badge
- Green availability badges, grey out-of-stock badges and red life-saving badges
- Mock pharmacist login
- Add or update medicine stock
- Life Saving Drugs screen with Insulin, Anti-venom, Oxygen Cylinder and Salbutamol Inhaler
- Expiry Watch list sorted by closest expiry date
- Discount Sale marker for near-expiry medicines
- MVVM structure with ViewModel, StateFlow and repository abstraction
- Firebase repository placeholder showing where Firestore can be connected later

## Mock Login

- Username: `pharmacist`
- Password: `1234`

## Project Structure

```text
Grama-Sanjeevini/
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  app/
    build.gradle.kts
    src/main/
      AndroidManifest.xml
      java/com/example/gramasanjeevini/
        MainActivity.kt
        data/
          Models.kt
          PharmacyRepository.kt
          MockPharmacyRepository.kt
          FirebasePharmacyRepository.kt
        navigation/
          Routes.kt
          GramaSanjeeviniApp.kt
        ui/
          screens/
            SplashScreen.kt
            HomeScreen.kt
            SearchResultsScreen.kt
            PharmacistDashboardScreen.kt
            AddUpdateMedicineScreen.kt
            EmergencyStockScreen.kt
            ExpiryWatchScreen.kt
            SharedComponents.kt
          theme/
            Theme.kt
            Type.kt
        viewmodel/
          AppViewModelFactory.kt
          SearchViewModel.kt
          PharmacistViewModel.kt
      res/
        drawable/ic_launcher.xml
        values/colors.xml
        values/styles.xml
```

## Run Instructions

1. Open this folder in Android Studio.
2. Let Android Studio sync Gradle.
3. Select the `app` run configuration.
4. Run on an Android emulator or physical device with Android 8.0 or newer.

The app uses a mock repository by default, so Firebase setup is not required to run it.

## Firebase Upgrade Path

To use Firestore instead of mock data:

1. Create a Firebase Android app for package `com.example.gramasanjeevini`.
2. Add `google-services.json` to `app/`.
3. Add the Google Services plugin and Firebase Firestore dependency.
4. Replace `MockPharmacyRepository()` in `MainActivity.kt` with a Firestore-backed implementation of `PharmacyRepository`.
