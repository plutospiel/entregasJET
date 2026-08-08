package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.Screen1
import com.example.ui.Screen2
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()

    val rawText by viewModel.rawText.collectAsStateWithLifecycle()
    val driverSummaries by viewModel.driverSummaries.collectAsStateWithLifecycle()
    val overallSummary by viewModel.overallSummary.collectAsStateWithLifecycle()
    val customMappings by viewModel.customMappings.collectAsStateWithLifecycle()

    // Listen for toast messages from ViewModel
    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    NavHost(
        navController = navController,
        startDestination = "screen1"
    ) {
        composable("screen1") {
            Screen1(
                rawText = rawText,
                parsedDrivers = driverSummaries,
                customMappings = customMappings,
                onRawTextChange = { viewModel.updateRawText(it) },
                onPasteClicked = { viewModel.pasteFromClipboard(context) },
                onClearClicked = { viewModel.clearText() },
                onLoadSampleClicked = { viewModel.loadSampleData() },
                onNavigateToScreen2 = {
                    viewModel.processData()
                    navController.navigate("screen2")
                },
                onAddMapping = { driver, vulgo -> viewModel.addCustomMapping(driver, vulgo) },
                onRemoveMapping = { driver -> viewModel.removeCustomMapping(driver) }
            )
        }

        composable("screen2") {
            Screen2(
                driverSummaries = driverSummaries,
                overallSummary = overallSummary,
                onBackToScreen1 = { navController.popBackStack("screen1", false) },
                onCopyResults = { viewModel.copyResultsToClipboard(context) }
            )
        }
    }
}
