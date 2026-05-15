package com.example.gramasanjeevini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.gramasanjeevini.data.MockPharmacyRepository
import com.example.gramasanjeevini.navigation.GramaSanjeeviniApp
import com.example.gramasanjeevini.ui.theme.GramaSanjeeviniTheme

class MainActivity : ComponentActivity() {
    private val repository = MockPharmacyRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GramaSanjeeviniTheme {
                GramaSanjeeviniApp(repository = repository)
            }
        }
    }
}
