package org.insbaixcamp.llistadelacompra.ui.lists

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.insbaixcamp.llistadelacompra.data.ListRepository
import org.insbaixcamp.llistadelacompra.data.model.ShoppingList
import org.insbaixcamp.llistadelacompra.data.model.hasDuplicateListName
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListsViewModel : ViewModel() {

    private val repo = ListRepository()

    val lists: StateFlow<List<ShoppingList>> = repo.observeMyLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var isCreating by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun createList(name: String, onResult: (newId: String?, error: String?) -> Unit) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            onResult(null, "Escriu un nom per a la llista.")
            return
        }
        if (lists.value.hasDuplicateListName(trimmed)) {
            onResult(null, "Ja tens una llista anomenada \"$trimmed\". Tria un nom diferent.")
            return
        }
        isCreating = true
        viewModelScope.launch {
            runCatching { repo.createList(trimmed) }
                .onSuccess { onResult(it, null) }
                .onFailure { onResult(null, it.localizedMessage ?: "No s'ha pogut crear la llista.") }
            isCreating = false
        }
    }

    fun renameList(listId: String, name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            message = "El nom no pot estar buit."
            return
        }
        if (lists.value.hasDuplicateListName(trimmed, excludingListId = listId)) {
            message = "Ja tens una llista anomenada \"$trimmed\". Tria un nom diferent."
            return
        }
        viewModelScope.launch {
            runCatching { repo.renameList(listId, trimmed) }
                .onFailure { message = it.localizedMessage ?: "No s'ha pogut renombrar." }
        }
    }

    fun deleteList(listId: String) {
        viewModelScope.launch {
            runCatching { repo.deleteList(listId) }
                .onFailure { message = it.localizedMessage ?: "No s'ha pogut eliminar." }
        }
    }

    fun consumeMessage() {
        message = null
    }
}
