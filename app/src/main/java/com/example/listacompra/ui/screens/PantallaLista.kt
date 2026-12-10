package com.example.listacompra.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.listacompra.ui.clases.RepositorioCompra

// Pantalla interior que muestra los productos guardados en una lista específica
@Composable
fun PantallaLista(
    idLista: String,
    nombreLista: String,
    repositorio: RepositorioCompra,
    onVolverAtras: () -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }
    var textoProducto by remember { mutableStateOf("") }

    val colorLila = Color(0xFF7E57C2)

    // Carga los productos en tiempo real al entrar en la lista
    LaunchedEffect(idLista) {
        repositorio.escucharProductosDeLista(idLista)
    }

    Scaffold(
        floatingActionButton = {
            // Botón flotante para añadir un nuevo producto
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = colorLila,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir producto")
            }
        }
    ) { paddingValores ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores)
                .padding(16.dp)
        ) {
            // Barra superior con botón de retorno y nombre de la lista
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onVolverAtras() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = colorLila
                    )
                }
                Text(
                    text = nombreLista,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorLila
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mensaje informativo si la lista aún no tiene productos
            if (repositorio.productosDeLaLista.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "NO HAY PRODUCTOS AÑADIDOS",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.alpha(0.4f)
                    )
                }
            } else {
                // Listado de productos
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(repositorio.productosDeLaLista) { producto ->
                        // Tarjeta interactiva para cada producto.
                        // Al pulsar la tarjeta se conmuta el estado de completado del producto.
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Cambiamos el estado al opuesto actual (true <-> false) al pulsar sobre la tarjeta.
                                    // Se diseña así para mejorar la usabilidad sin requerir la precisión de acertar en el Checkbox.
                                    repositorio.cambiarEstadoProducto(
                                        idLista = idLista,
                                        idProducto = producto.id,
                                        completado = !producto.completado
                                    )
                                },
                            shape = RoundedCornerShape(10.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Casilla de verificación para marcar el producto como comprado o pendiente.
                                    Checkbox(
                                        checked = producto.completado,
                                        onCheckedChange = { nuevoEstado ->
                                            // Se ejecuta cuando el usuario pulsa directamente sobre el Checkbox.
                                            repositorio.cambiarEstadoProducto(
                                                idLista = idLista,
                                                idProducto = producto.id,
                                                completado = nuevoEstado
                                            )
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = colorLila)
                                    )

                                    // Nombre del producto. Si está completado, se le aplica un efecto visual de tachado y opacidad reducida.
                                    // Esto permite ver claramente qué artículos faltan por comprar en la lista.
                                    Text(
                                        text = producto.nombre,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = if (producto.completado) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.alpha(if (producto.completado) 0.5f else 1.0f)
                                    )
                                }

                                // Botón para borrar el producto permanentemente de la lista
                                IconButton(
                                    onClick = { repositorio.borrarProductoDeLista(idLista, producto.id) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Borrar producto",
                                        tint = Color(0xFFE57373)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo para añadir producto a la lista
    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Nuevo Producto") },
            text = {
                OutlinedTextField(
                    value = textoProducto,
                    onValueChange = { textoProducto = it },
                    label = { Text("Nombre del producto") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        repositorio.anadirProductoALista(idLista, textoProducto)
                        textoProducto = ""
                        mostrarDialogo = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}