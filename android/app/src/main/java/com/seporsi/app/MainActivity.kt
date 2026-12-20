package com.seporsi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.SeporsiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SeporsiTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Krem50)
                )
            }
        }
    }
}
