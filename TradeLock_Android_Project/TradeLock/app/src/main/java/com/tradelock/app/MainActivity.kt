package com.tradelock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tradelock.app.ui.navigation.TradeLockNavHost
import com.tradelock.app.ui.theme.TradeLockTheme
import com.tradelock.app.ui.viewmodel.TradeLockViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TradeLockApp
        setContent {
            TradeLockTheme {
                val vm: TradeLockViewModel = viewModel(
                    factory = TradeLockViewModel.Factory(app.repository, app.lockEngine)
                )
                TradeLockNavHost(viewModel = vm)
            }
        }
    }
}
