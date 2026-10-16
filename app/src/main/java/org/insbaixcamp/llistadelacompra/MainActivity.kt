package org.insbaixcamp.llistadelacompra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import org.insbaixcamp.llistadelacompra.ui.AppRoot
import org.insbaixcamp.llistadelacompra.ui.theme.LlistaCompraTheme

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
