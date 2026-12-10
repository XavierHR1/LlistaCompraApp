package com.example.listacompra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.listacompra.ui.clases.ListaCompra
import com.example.listacompra.ui.clases.RepositorioCompra
import com.example.listacompra.ui.screens.PantallaLista
import com.example.listacompra.ui.screens.PantallaLogin
import com.example.listacompra.ui.screens.PantallaPrincipal

// Actividad principal que controla el flujo entre pantallas
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Estado para saber si el usuario ha iniciado sesión
            var estaLogueado by remember { mutableStateOf(false) }

            // Estado para guardar la lista seleccionada actualmente
            var listaSeleccionada by remember { mutableStateOf<ListaCompra?>(null) }

            // Si está logueado mostramos la app, si no, la pantalla de login
            if (estaLogueado) {
                // Instanciamos el repositorio solo cuando ya tenemos la sesión iniciada
                val repositorio = remember { RepositorioCompra() }

                if (listaSeleccionada == null) {
                    // Pantalla con todas las listas
                    PantallaPrincipal(
                        repositorio = repositorio,
                        onAbrirLista = { listaPulsada ->
                            listaSeleccionada = listaPulsada
                        }
                    )
                } else {
                    // Pantalla con el detalle de los productos de la lista
                    val listaActual = listaSeleccionada!!
                    PantallaLista(
                        idLista = listaActual.id,
                        nombreLista = listaActual.nombre,
                        repositorio = repositorio,
                        onVolverAtras = {
                            listaSeleccionada = null
                        }
                    )
                }
            } else {
                // Pantalla de inicio de sesión con Google
                PantallaLogin(
                    onLoginSuccess = { estaLogueado = true }
                )
            }
        }
    }
}