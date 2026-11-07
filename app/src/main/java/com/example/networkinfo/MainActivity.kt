package com.example.networkinfo

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.networkinfo.ui.navigation.NavGraph
import com.example.networkinfo.ui.screens.AppSplashScreen
import com.example.networkinfo.ui.theme.NetworkInfoTheme
import com.example.networkinfo.viewmodel.CellularViewModel

class MainActivity : ComponentActivity() {

    private var viewModelRef: CellularViewModel? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModelRef?.restartLocation()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setContent {
            NetworkInfoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LaunchedEffect(Unit) {
                        try {
                            requestPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.READ_PHONE_STATE
                                )
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    var showSplash by remember { mutableStateOf(true) }
                    if (showSplash) {
                        AppSplashScreen(onTimeout = { showSplash = false })
                    } else {
                        val viewModel: CellularViewModel = viewModel()
                        viewModelRef = viewModel
                        NavGraph(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
