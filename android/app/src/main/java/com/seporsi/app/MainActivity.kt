package com.seporsi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.seporsi.app.core.ui.theme.SeporsiTheme
import com.seporsi.app.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as SeporsiApp).container
        setContent {
            SeporsiTheme {
                AppNavGraph(container = container)
            }
        }
    }
}
