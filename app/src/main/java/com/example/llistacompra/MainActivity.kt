package com.example.llistacompra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.llistacompra.ui.AppRoot
import com.example.llistacompra.ui.theme.LlistaCompraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LlistaCompraTheme {
                AppRoot()
            }
        }
    }
}
