package org.insbaixcamp.llistadelacompra.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import org.insbaixcamp.llistadelacompra.data.model.Category
import org.insbaixcamp.llistadelacompra.data.model.Product
import org.insbaixcamp.llistadelacompra.data.model.ShoppingList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailScreen(
    viewModel: ListDetailViewModel,
    onBack: () -> Unit,
) {
    val list by viewModel.list.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val products by viewModel.products.collectAsState()
    val members by viewModel.members.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var menuExpanded by remember { mutableStateOf(false) }

    var showAddCategory by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var productInitial by remember { mutableStateOf(Product()) }
    var showShare by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showLeaveConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.message) {
        viewModel.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val isOwner = list?.ownerId == viewModel.currentUserId
    val grouped = remember(categories, products) {
        categories.map { cat ->
            cat to products.filter { it.categoryId == cat.id }
                .sortedWith(compareBy({ it.completed }, { it.createdAt }))
        }
    }
    val knownIds = remember(categories) { categories.map { it.id }.toSet() }
    val uncategorized = remember(categories, products, knownIds) {
        products.filter { it.categoryId.isBlank() || it.categoryId !in knownIds }
            .sortedWith(compareBy({ it.completed }, { it.createdAt }))
    }
    val pendingCount = products.count { !it.completed }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(list?.name ?: "Llista", fontWeight = FontWeight.Bold)
                        Text(
                            text = "$pendingCount pendents de ${products.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Enrere")
                    }
                },
                actions = {
                    IconButton(onClick = { showShare = true }) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = "Compartir")
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Més opcions")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Renombrar llista") },
                                onClick = { menuExpanded = false; showRename = true },
                            )
                            if (isOwner) {
                                DropdownMenuItem(
                                    text = { Text("Eliminar llista") },
                                    onClick = { menuExpanded = false; showDeleteConfirm = true },
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Sortir de la llista") },
                                    onClick = { menuExpanded = false; showLeaveConfirm = true },
                                )
                            }
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                productInitial = Product()
                showProductDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Afegir producte")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item {
                TextButton(
                    onClick = { showAddCategory = true },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Afegir categoria")
                }
                HorizontalDivider()
            }

            if (products.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Aquesta llista és buida. Afegeix-hi productes!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            grouped.forEach { (category, categoryProducts) ->
                item(key = "header-${category.id}") {
                    CategoryHeader(
                        category = category,
                        pending = categoryProducts.count { !it.completed },
                        total = categoryProducts.size,
                        onAddProduct = {
                            productInitial = Product(categoryId = category.id)
                            showProductDialog = true
                        },
                        onEdit = { editingCategory = category },
                        onDelete = { viewModel.deleteCategory(category.id) },
                    )
                }
                items(categoryProducts, key = { it.id }) { product ->
                    ProductRow(
                        product = product,
                        fallbackEmoji = category.emoji,
                        onToggle = { viewModel.toggleCompleted(product) },
                        onEdit = { productInitial = product; showProductDialog = true },
                        onDelete = { viewModel.deleteProduct(product.id) },
                    )
                }
            }

            if (uncategorized.isNotEmpty()) {
                item(key = "header-uncat") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("\uD83D\uDCE6", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Sense categoria",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                items(uncategorized, key = { it.id }) { product ->
                    ProductRow(
                        product = product,
                        fallbackEmoji = "\uD83D\uDCE6",
                        onToggle = { viewModel.toggleCompleted(product) },
                        onEdit = { productInitial = product; showProductDialog = true },
                        onDelete = { viewModel.deleteProduct(product.id) },
                    )
                }
            }
        }
    }

    if (showAddCategory) {
        CategoryDialog(
            title = "Nova categoria",
            onDismiss = { showAddCategory = false },
            onConfirm = { name, emoji ->
                viewModel.addCategory(name, emoji)
                showAddCategory = false
            },
        )
    }

    editingCategory?.let { category ->
        CategoryDialog(
            title = "Editar categoria",
            initialName = category.name,
            initialEmoji = category.emoji,
            onDismiss = { editingCategory = null },
            onConfirm = { name, emoji ->
                viewModel.updateCategory(category, name, emoji)
                editingCategory = null
            },
        )
    }

    if (showProductDialog) {
        ProductDialog(
            title = if (productInitial.id.isBlank()) "Nou producte" else "Editar producte",
            categories = categories,
            initial = productInitial,
            onDismiss = { showProductDialog = false },
            onConfirm = { product ->
                viewModel.saveProduct(product)
                showProductDialog = false
            },
        )
    }

    if (showShare) {
        ShareDialog(
            list = list,
            members = members,
            currentUserId = viewModel.currentUserId,
            onDismiss = { showShare = false },
            onShare = { email, callback -> viewModel.share(email, callback) },
            onRemoveMember = { viewModel.removeMember(it) },
        )
    }

    if (showRename) {
        RenameDialog(
            current = list?.name.orEmpty(),
            onDismiss = { showRename = false },
            onConfirm = { newName, onResult ->
                viewModel.renameList(newName) { err ->
                    if (err != null) {
                        onResult(err)
                    } else {
                        showRename = false
                    }
                }
            },
        )
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "Eliminar la llista",
            message = "Segur que vols eliminar aquesta llista i tots els seus productes? Aquesta acció no es pot desfer.",
            confirmText = "Eliminar",
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteList { onBack() }
            },
        )
    }

    if (showLeaveConfirm) {
        ConfirmDialog(
            title = "Sortir de la llista",
            message = "Deixaràs de veure aquesta llista compartida.",
            confirmText = "Sortir",
            onDismiss = { showLeaveConfirm = false },
            onConfirm = {
                showLeaveConfirm = false
                viewModel.leaveList { onBack() }
            },
        )
    }
}

@Composable
private fun CategoryHeader(
    category: Category,
    pending: Int,
    total: Int,
    onAddProduct: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 4.dp, top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(category.emoji, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                category.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (total == 0) "Sense productes" else "$pending pendents de $total",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onAddProduct) {
            Icon(Icons.Filled.Add, contentDescription = "Afegir producte")
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Opcions")
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Editar categoria") },
                    onClick = { menu = false; onEdit() },
                )
                DropdownMenuItem(
                    text = { Text("Eliminar categoria") },
                    onClick = { menu = false; onDelete() },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductRow(
    product: Product,
    fallbackEmoji: String,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = product.completed, onCheckedChange = { onToggle() })
        Text(
            text = product.icon.ifBlank { fallbackEmoji },
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (product.completed) TextDecoration.LineThrough else null,
                color = if (product.completed) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            val subtitle = listOfNotNull(
                product.quantity.takeIf { it.isNotBlank() },
                product.tags.takeIf { it.isNotEmpty() }?.joinToString(" · "),
            ).joinToString("  |  ")
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Opcions")
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Editar") },
                    onClick = { menu = false; onEdit() },
                )
                DropdownMenuItem(
                    text = { Text("Eliminar") },
                    leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                    onClick = { menu = false; onDelete() },
                )
            }
        }
    }
}

@Composable
private fun RenameDialog(
    current: String,
    onDismiss: () -> Unit,
    onConfirm: (String, (String?) -> Unit) -> Unit,
) {
    var name by remember { mutableStateOf(current) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renombrar la llista") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Nom de la llista") },
                    isError = errorMessage != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                errorMessage?.let { err ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(name) { err ->
                        if (err != null) {
                            errorMessage = err
                        }
                    }
                },
                enabled = name.isNotBlank(),
            ) {
                Text("Desar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel·lar") } },
    )
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel·lar") } },
    )
}
