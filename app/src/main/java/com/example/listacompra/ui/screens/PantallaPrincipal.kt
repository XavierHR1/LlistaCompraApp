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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.listacompra.ui.clases.ListaCompra
import com.example.listacompra.ui.clases.RepositorioCompra

// Pantalla principal donde se listan todas las compras creadas
@Composable
fun PantallaPrincipal(
    repositorio: RepositorioCompra,
    onAbrirLista: (ListaCompra) -> Unit
) {
    // Control de los diálogos emergentes
    var dialogoCrear by remember { mutableStateOf(false) }
    var textoLista by remember { mutableStateOf("") }

    var listaACompartir by remember { mutableStateOf<ListaCompra?>(null) }
    var emailAmigo by remember { mutableStateOf("") }

    val colorLila = Color(0xFF7E57C2)

    Scaffold(
        floatingActionButton = {
            // Botón flotante para añadir nuevas listas
            FloatingActionButton(
                onClick = { dialogoCrear = true },
                containerColor = colorLila,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir lista")
            }
        }
    ) { paddingVal ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVal)
                .padding(16.dp)
        ) {
            // Encabezado de la pantalla
            Text(
                text = "Mis Listas",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = colorLila
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Si la lista está vacía mostramos un mensaje centrado
            if (repositorio.listas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CREA ALGUNA LISTA",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.alpha(0.4f)
                    )
                }
            } else {
                // Listado desplegable de las listas del usuario
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(repositorio.listas) { lista ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAbrirLista(lista) },
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lista.nombre,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row {
                                    // Botón para compartir la lista con otro correo
                                    IconButton(onClick = { listaACompartir = lista }) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Compartir",
                                            tint = colorLila
                                        )
                                    }

                                    // Botón para eliminar la lista
                                    IconButton(onClick = { repositorio.borrarLista(lista.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Borrar",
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
    }

    // Diálogo para ingresar el nombre de la nueva lista
    if (dialogoCrear) {
        AlertDialog(
            onDismissRequest = { dialogoCrear = false },
            title = { Text("Nueva lista") },
            text = {
                OutlinedTextField(
                    value = textoLista,
                    onValueChange = { textoLista = it },
                    label = { Text("Nombre Lista") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        repositorio.crearLista(textoLista)
                        textoLista = ""
                        dialogoCrear = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogoCrear = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para invitar a un amigo a la lista
    if (listaACompartir != null) {
        AlertDialog(
            onDismissRequest = { listaACompartir = null },
            title = { Text("Compartir '${listaACompartir?.nombre}'") },
            text = {
                OutlinedTextField(
                    value = emailAmigo,
                    onValueChange = { emailAmigo = it },
                    label = { Text("Email usuario") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        repositorio.compartirLista(listaACompartir!!.id, emailAmigo)
                        emailAmigo = ""
                        listaACompartir = null
                    }
                ) {
                    Text("Compartir")
                }
            },
            dismissButton = {
                TextButton(onClick = { listaACompartir = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}