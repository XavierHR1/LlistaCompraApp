package com.example.listacompra.ui.clases

import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

// Modelo para representar una lista de compra en Firestore
data class ListaCompra(
    val id: String = "",
    val nombre: String = "",
    val usuariosPermitidos: List<String> = emptyList()
)

// Modelo para representar un producto dentro de una lista.
// Se incluye el campo 'completado' para almacenar si ha sido marcado como comprado sin eliminarlo de la lista.
data class ProductoCompra(
    val id: String = "",
    val nombre: String = "",
    val completado: Boolean = false
)

// Clase que gestiona todas las operaciones con la base de datos Firestore
class RepositorioCompra {

    private val db = FirebaseFirestore.getInstance()
    private val coleccionListas = db.collection("listas")
    private val auth = FirebaseAuth.getInstance()

    // Obtiene el email del usuario logueado actualmente
    val emailUsuarioActual: String
        get() = auth.currentUser?.email?.lowercase() ?: ""

    // Listas observables en tiempo real para Jetpack Compose
    val listas = mutableStateListOf<ListaCompra>()
    val productosDeLaLista = mutableStateListOf<ProductoCompra>()

    init {
        // Al instanciar se comienzan a escuchar las listas asociadas al usuario
        escucharListas()
    }

    // Escucha en tiempo real las listas donde el email del usuario esté incluido
    private fun escucharListas() {
        if (emailUsuarioActual.isBlank()) return

        coleccionListas
            .whereArrayContains("usuariosPermitidos", emailUsuarioActual)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    listas.clear()
                    for (doc in snapshot.documents) {
                        val usuarios = doc.get("usuariosPermitidos") as? List<String> ?: emptyList()
                        val lista = ListaCompra(
                            id = doc.id,
                            nombre = doc.getString("nombre") ?: "",
                            usuariosPermitidos = usuarios
                        )
                        listas.add(lista)
                    }
                }
            }
    }

    // Crea una lista nueva asignando como único usuario al creador
    fun crearLista(nombreLista: String) {
        if (nombreLista.isNotBlank() && emailUsuarioActual.isNotBlank()) {
            val datosLista = hashMapOf(
                "nombre" to nombreLista,
                "usuariosPermitidos" to listOf(emailUsuarioActual)
            )
            coleccionListas.add(datosLista)
        }
    }

    // Permite añadir a otro usuario a la lista existente
    fun compartirLista(idLista: String, emailAmigo: String) {
        val correo = emailAmigo.trim().lowercase()
        if (correo.isNotBlank()) {
            coleccionListas.document(idLista)
                .update("usuariosPermitidos", FieldValue.arrayUnion(correo))
        }
    }

    // Elimina una lista por su identificador
    fun borrarLista(idLista: String) {
        coleccionListas.document(idLista).delete()
    }

    // Escucha los productos contenidos en la subcolección de una lista.
    // Extrae también el estado 'completado' para poder reflejarlo en la interfaz de usuario en tiempo real.
    fun escucharProductosDeLista(idLista: String) {
        coleccionListas.document(idLista).collection("productos")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    productosDeLaLista.clear()
                    for (doc in snapshot.documents) {
                        val prod = ProductoCompra(
                            id = doc.id,
                            nombre = doc.getString("nombre") ?: "",
                            completado = doc.getBoolean("completado") ?: false
                        )
                        productosDeLaLista.add(prod)
                    }
                }
            }
    }

    // Registra un nuevo producto en la subcolección de la lista.
    // Por defecto, se asigna 'completado = false' puesto que se acaba de añadir como pendiente.
    fun anadirProductoALista(idLista: String, nombreProducto: String) {
        if (nombreProducto.isNotBlank()) {
            coleccionListas.document(idLista)
                .collection("productos")
                .add(
                    hashMapOf(
                        "nombre" to nombreProducto,
                        "completado" to false
                    )
                )
        }
    }

    /**
     * Actualiza el estado de completado de un producto existente en Firestore.
     *
     * @param idLista Identificador de la lista de la compra.
     * @param idProducto Identificador único del producto.
     * @param completado Booleano que indica si el producto pasa a estar completado (true) o pendiente (false).
     *
     * ¿Por qué lo hacemos así? Se hace un update puntual a nivel de documento en Firestore.
     * Al estar suscrito mediante addSnapshotListener en escucharProductosDeLista(), cualquier cambio
     * en la nube se notificará de forma reactiva y actualizará la UI en todos los dispositivos al instante.
     */
    fun cambiarEstadoProducto(idLista: String, idProducto: String, completado: Boolean) {
        coleccionListas.document(idLista)
            .collection("productos")
            .document(idProducto)
            .update("completado", completado)
    }

    // Elimina un producto específico dentro de una lista
    fun borrarProductoDeLista(idLista: String, idProducto: String) {
        coleccionListas.document(idLista)
            .collection("productos")
            .document(idProducto)
            .delete()
    }
}