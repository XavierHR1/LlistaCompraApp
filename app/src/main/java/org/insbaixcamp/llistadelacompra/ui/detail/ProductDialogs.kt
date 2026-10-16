package org.insbaixcamp.llistadelacompra.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.insbaixcamp.llistadelacompra.data.AutoCategorizer
import org.insbaixcamp.llistadelacompra.data.CatalogItem
import org.insbaixcamp.llistadelacompra.data.ProductCatalog
import org.insbaixcamp.llistadelacompra.data.model.Category
import org.insbaixcamp.llistadelacompra.data.model.Product
import org.insbaixcamp.llistadelacompra.data.model.ShoppingList
import org.insbaixcamp.llistadelacompra.data.model.Member

private val categoryEmojis = listOf(
    "\uD83D\uDCE6", "\uD83E\uDD5B", "\uD83E\uDD66", "\uD83E\uDD69", "\uD83C\uDF5E", "\uD83E\uDD64",
    "\uD83C\uDF6B", "\uD83E\uDDCA", "\uD83E\uDD6B", "\uD83E\uDDFD", "\uD83D\uDC37", "\uD83C\uDF54",
    "\uD83C\uDF5D", "\uD83C\uDF73", "\uD83E\uDDC0", "\uD83C\uDF4E", "\uD83D\uDC1F", "\uD83C\uDF7D\uFE0F",
    "\uD83E\uDDFB", "\uD83D\uDD0B", "\uD83D\uDCA1", "\uD83E\uDDF4",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryDialog(
    title: String,
    initialName: String = "",
    initialEmoji: String = "\uD83D\uDCE6",
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var emoji by remember { mutableStateOf(initialEmoji) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nom de la categoria") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Tria una icona", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    categoryEmojis.forEach { option ->
                        FilterChip(
                            selected = option == emoji,
                            onClick = { emoji = option },
                            label = { Text(option, style = MaterialTheme.typography.titleMedium) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim(), emoji) },
                enabled = name.isNotBlank(),
            ) { Text("Desar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDialog(
    title: String,
    categories: List<Category>,
    initial: Product,
    onDismiss: () -> Unit,
    onConfirm: (Product) -> Unit,
) {
    var name by remember { mutableStateOf(initial.name) }
    var quantity by remember { mutableStateOf(initial.quantity) }
    var categoryId by remember { mutableStateOf(initial.categoryId) }
    var icon by remember { mutableStateOf(initial.icon) }
    var tags by remember { mutableStateOf(initial.tags) }
    var tagInput by remember { mutableStateOf("") }
    var userChoseCategory by remember { mutableStateOf(initial.categoryId.isNotBlank()) }
    var showCatalog by remember { mutableStateOf(false) }

    val suggestion = remember(name, categories) {
        if (name.isBlank()) null else AutoCategorizer.guessCategoryIn(name, categories)
    }

    LaunchedEffect(suggestion) {
        if (!userChoseCategory && suggestion != null) {
            categoryId = suggestion.id
        }
    }

    LaunchedEffect(name) {
        if (initial.icon.isBlank()) {
            ProductCatalog.items.firstOrNull {
                AutoCategorizer.normalize(it.name) == AutoCategorizer.normalize(name)
            }?.let { icon = it.icon }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon.isNotBlank()) {
                        Text(icon, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.width(8.dp))
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nom del producte") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                TextButton(onClick = { showCatalog = true }) {
                    Icon(Icons.Filled.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Triar d'un producte habitual")
                }

                if (!userChoseCategory && suggestion != null) {
                    AssistChip(
                        onClick = { categoryId = suggestion.id },
                        label = {
                            Text("Categoria detectada: ${suggestion.name} ${suggestion.emoji}")
                        },
                    )
                }

                Text("Categoria", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = categoryId.isEmpty(),
                        onClick = {
                            categoryId = ""
                            userChoseCategory = true
                        },
                        label = { Text("Sense categoria") },
                    )
                    categories.forEach { category ->
                        FilterChip(
                            selected = categoryId == category.id,
                            onClick = {
                                categoryId = category.id
                                userChoseCategory = true
                            },
                            label = { Text("${category.emoji} ${category.name}") },
                        )
                    }
                }

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantitat (opcional)") },
                    placeholder = { Text("1, 2 kg, 6 unitats…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Etiquetes", style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        label = { Text("Nova etiqueta") },
                        placeholder = { Text("Bonpreu-Esclat") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            val clean = tagInput.trim()
                            if (clean.isNotBlank() && clean !in tags) tags = tags + clean
                            tagInput = ""
                        },
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Afegir etiqueta")
                    }
                }
                if (tags.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tags.forEach { tag ->
                            AssistChip(
                                onClick = { tags = tags - tag },
                                label = { Text(tag) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Treure",
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        initial.copy(
                            name = name.trim(),
                            quantity = quantity.trim(),
                            categoryId = categoryId,
                            icon = icon,
                            tags = tags,
                        )
                    )
                },
                enabled = name.isNotBlank(),
            ) { Text("Desar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        },
    )

    if (showCatalog) {
        CatalogPickerDialog(
            onDismiss = { showCatalog = false },
            onSelect = { item ->
                name = item.name
                icon = item.icon
                categoryId = categories.firstOrNull {
                    AutoCategorizer.normalize(it.name) == AutoCategorizer.normalize(item.category)
                }?.id ?: categoryId
                userChoseCategory = true
                showCatalog = false
            },
        )
    }
}

@Composable
fun CatalogPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (CatalogItem) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { ProductCatalog.search(query) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Productes habituals") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Cercar") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(results, key = { it.name }) { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            TextButton(
                                onClick = { onSelect(item) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(item.icon, style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.name,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        item.category,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tancar") }
        },
    )
}

@Composable
fun ShareDialog(
    list: ShoppingList?,
    members: List<Member>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onShare: (String, (String) -> Unit) -> Unit,
    onRemoveMember: (String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    val isOwner = list?.ownerId == currentUserId

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compartir llista") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Convida una persona pel seu correu (ha d'estar registrada).",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correu electrònic") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            onShare(email) { result ->
                                feedback = result
                                if (result.startsWith("Llista compartida")) email = ""
                            }
                        },
                        enabled = email.isNotBlank(),
                    ) { Text("Compartir") }
                }
                feedback?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(16.dp))
                Text("Membres", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                members.forEach { member ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.email.ifBlank { member.uid })
                            if (member.isOwner) {
                                Text(
                                    "Propietari",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        if (isOwner && !member.isOwner) {
                            IconButton(onClick = { onRemoveMember(member.uid) }) {
                                Icon(Icons.Filled.Close, contentDescription = "Treure membre")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fet") }
        },
    )
}
