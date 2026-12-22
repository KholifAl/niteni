package com.niteni.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.niteni.app.ui.navigation.NiteniAppRoot
import com.niteni.app.ui.theme.NiteniTheme
import com.niteni.app.ui.viewmodel.NiteniViewModel
import com.niteni.app.ui.viewmodel.NiteniViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        val repository = (application as NiteniApplication).repository

        setContent {
            NiteniTheme {
                val niteniViewModel: NiteniViewModel = viewModel(
                    factory = NiteniViewModelFactory(repository)
                )
                NiteniAppRoot(viewModel = niteniViewModel)
            }
        }
    }
}
