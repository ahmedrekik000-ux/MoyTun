package tn.tunimoyenne.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.tunimoyenne.app.ui.MainScreen
import tn.tunimoyenne.app.ui.MainViewModel
import tn.tunimoyenne.app.ui.theme.TuniMoyenneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            TuniMoyenneTheme(themeMode = state.themeMode) {
                MainScreen(viewModel = vm)
            }
        }
    }
}
