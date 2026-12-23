package com.cemkude2.wowrir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cemkude2.wowrir.core.di.ServiceLocator
import com.cemkude2.wowrir.core.theme.AppTheme
import com.cemkude2.wowrir.presentation.app.AppRoot

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ServiceLocator.initialise(applicationContext)
        setContent {
            AppTheme {
                AppRoot()
            }
        }
    }
}
