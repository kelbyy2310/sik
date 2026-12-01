package app.rork.pi4p0ftgwcfak8339hhip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import app.rork.pi4p0ftgwcfak8339hhip.ui.TapeApp
import app.rork.pi4p0ftgwcfak8339hhip.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                val viewModel: PlayerViewModel = viewModel()
                TapeApp(viewModel)
            }
        }
    }
}
