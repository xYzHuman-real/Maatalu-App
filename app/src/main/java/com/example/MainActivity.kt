package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.ui.MaataluApp
import com.example.ui.theme.MaataluTheme
import com.example.ui.theme.WarmWhiteBackground

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                WarmWhiteBackground.toArgb(),
                WarmWhiteBackground.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                WarmWhiteBackground.toArgb(),
                WarmWhiteBackground.toArgb()
            )
        )
        setContent {
            MaataluTheme {
                MaataluApp()
            }
        }
    }
}
