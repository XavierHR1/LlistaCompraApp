package org.insbaixcamp.llistadelacompra.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import org.insbaixcamp.llistadelacompra.data.ListRepository
import org.insbaixcamp.llistadelacompra.data.model.Category
import org.insbaixcamp.llistadelacompra.data.model.Member
import org.insbaixcamp.llistadelacompra.data.model.Product
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.insbaixcamp.llistadelacompra.data.model.ShoppingList

class ListDetailViewModel(
    private val listId: String,
    private val repo: ListRepository = ListRepository(),
) : ViewModel() {

    val list: StateFlow<ShoppingList?> = repo.observeList(listId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val categories: StateFlow<List<Category>> = repo.observeCategories(listId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val products: StateFlow<List<Product>> = repo.observeProducts(listId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val members: StateFlow<List<Member>> = repo.observeMembers(listId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val currentUserId: String get() = repo.currentUserId

    var message by mutableStateOf<String?>(null)
        private set

    private fun run(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }.onFailure { message = it.localizedMessage }
        }
    }

    fun renameList(name: String, onResult: (String?) -> Unit) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            onResult("El nom de la llista no pot estar buit.")
            return
        }
        viewModelScope.launch {
            runCatching { repo.renameList(listId, trimmed) }
                .onSuccess { onResult(null) }
                .onFailure { onResult(it.localizedMessage ?: "No s'ha pogut renombrar.") }
        }
    }

    fun deleteList(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { repo.deleteList(listId) }
                .onSuccess { onDone() }
                .onFailure { message = it.localizedMessage }
        }
    }

    fun addCategory(name: String, emoji: String) {
        if (name.isBlank()) {
            message = "El nom de la categoria no pot estar buit."
            return
        }
        val order = categories.value.size
        run { repo.addCategory(listId, name, emoji, order) }
    }

    fun updateCategory(category: Category, name: String, emoji: String) {
        if (name.isBlank()) {
            message = "El nom de la categoria no pot estar buit."
            return
        }
        run { repo.updateCategory(listId, category.id, name, emoji) }
    }

    fun deleteCategory(categoryId: String) {
        run { repo.deleteCategory(listId, categoryId) }
    }

    fun saveProduct(product: Product) {
        if (product.name.isBlank()) {
            message = "El nom del producte no pot estar buit."
            return
        }
        run {
            if (product.id.isBlank()) repo.addProduct(listId, product)
            else repo.updateProduct(listId, product)
        }
    }

    fun toggleCompleted(product: Product) {
        run { repo.setProductCompleted(listId, product.id, !product.completed) }
    }

    fun deleteProduct(productId: String) {
        run { repo.deleteProduct(listId, productId) }
    }

    fun share(email: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            repo.shareListByEmail(listId, email)
                .onSuccess { onResult("Llista compartida amb $email.") }
                .onFailure { onResult(it.localizedMessage ?: "No s'ha pogut compartir.") }
        }
    }

    fun removeMember(memberUid: String) {
        run { repo.removeMember(listId, memberUid) }
    }

    fun leaveList(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { repo.leaveList(listId) }
                .onSuccess { onDone() }
                .onFailure { message = it.localizedMessage }
        }
    }

    fun consumeMessage() {
        message = null
    }

    class Factory(private val listId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ListDetailViewModel(listId) as T
    }
}
