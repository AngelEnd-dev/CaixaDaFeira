package com.example.caixadafeirinha.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.caixadafeirinha.presentation.components.ConfirmDialog
import com.example.caixadafeirinha.presentation.components.LabeledRow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.presentation.components.AddIcon
import com.example.caixadafeirinha.presentation.components.CaixaScaffold
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.ChipRow
import com.example.caixadafeirinha.presentation.components.EditIcon
import com.example.caixadafeirinha.presentation.components.EmptyState
import com.example.caixadafeirinha.presentation.components.ProductThumb
import com.example.caixadafeirinha.presentation.components.ProductsIcon
import com.example.caixadafeirinha.presentation.util.toBrl
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.Red

@Composable
fun ProductScreen(
    products: List<Product>,
    filters: List<String>,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (productId: Long) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<String> = emptyList(),
    selectedCategory: String? = null,
    onCategoryChange: (String?) -> Unit = {},
    onDelete: (productId: Long) -> Unit = {}
) {
    var detailFor by remember { mutableStateOf<Product?>(null) }
    var deleteFor by remember { mutableStateOf<Product?>(null) }

    Column(modifier.fillMaxSize()) {
        CaixaTopBar(
            title = "Produtos",
            leadingIcon = { ProductsIcon() },
            actions = {
                FilledIconButton(
                    onClick = onAdd,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    AddIcon()
                }
                androidx.compose.foundation.layout.Spacer(Modifier.padding(end = 8.dp))
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                ChipRow(
                    options = filters,
                    selected = selectedFilter,
                    label = { it },
                    onSelect = onFilterChange
                )
            }

            if (categories.isNotEmpty()) {
                item {
                    ChipRow(
                        options = listOf<String?>(null) + categories,
                        selected = selectedCategory,
                        label = { it ?: "Todas" },
                        onSelect = onCategoryChange
                    )
                }
            }

            if (products.isEmpty()) {
                item { EmptyState("Nenhum produto cadastrado.") }
            }

            items(products, key = { "product-${it.id}" }) { product ->
                ProductListCard(
                    product = product,
                    onClick = { detailFor = product },
                    onEdit = { onEdit(product.id) },
                    onDelete = { deleteFor = product }
                )
            }
        }
    }

    detailFor?.let { product ->
        ProductDetailDialog(
            product = product,
            onEdit = {
                detailFor = null
                onEdit(product.id)
            },
            onDismiss = { detailFor = null }
        )
    }

    deleteFor?.let { product ->
        ConfirmDialog(
            title = "Excluir produto?",
            message = "\"${product.name}\" será removido da lista. Essa ação não pode ser desfeita.",
            confirmText = "Excluir",
            destructive = true,
            onConfirm = {
                onDelete(product.id)
                deleteFor = null
            },
            onDismiss = { deleteFor = null }
        )
    }
}

@Composable
private fun ProductListCard(
    product: Product,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val outOfStock = product.stock <= 0

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProductThumb(product.imagePath)

            Column(Modifier.weight(1f)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (outOfStock) "Esgotado" else "Estoque: ${product.stock}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (outOfStock) Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "|",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        product.princeCents?.toBrl() ?: "Preço livre",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onEdit) { EditIcon() }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Excluir produto", tint = Red)
            }
        }
    }
}

@Composable
private fun ProductDetailDialog(
    product: Product,
    onEdit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(24.dp),
        title = { Text(product.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (product.imagePath != null) {
                        AsyncImage(
                            model = product.imagePath,
                            contentDescription = product.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text("Sem foto", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                LabeledRow("Categoria", product.category.ifBlank { "—" })
                LabeledRow("Preço", product.princeCents?.toBrl() ?: "Preço livre")
                LabeledRow("Estoque", if (product.stock <= 0) "Esgotado" else product.stock.toString())
                LabeledRow("Custo", product.costCents.toBrl())
            }
        },
        confirmButton = { TextButton(onClick = onEdit) { Text("Editar") } },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private val mockProductList = listOf(
    Product(id = 1, feiraId = 1, name = "Bottons variados", category = "Bottons", princeCents = 500L, stock = 15),
    Product(id = 2, feiraId = 1, name = "Quadros de anime", category = "Quadros", princeCents = 1500L, stock = 20),
    Product(id = 3, feiraId = 1, name = "Action figures Demon Slayer", category = "Action Figures", princeCents = 3500L, stock = 8),
    Product(id = 4, feiraId = 1, name = "Totens Alien Stage", category = "Totens", princeCents = null, stock = 6),
    Product(id = 5, feiraId = 1, name = "Itens Pokémon", category = "Pokémon", princeCents = 1200L, stock = 0)
)

private val mockFilters = listOf("Todos", "Em estoque", "Esgotados")

@Composable
private fun PreviewProducts(products: List<Product>) {
    CaixaTheme {
        var tab by remember { mutableIntStateOf(2) }
        var filter by remember { mutableStateOf("Todos") }
        CaixaScaffold(selectedIndex = tab, onSelect = { tab = it }) { padding ->
            ProductScreen(
                products = products,
                filters = mockFilters,
                selectedFilter = filter,
                onFilterChange = { filter = it },
                onAdd = {},
                onEdit = {},
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900, name = "Produtos com dados")
@Composable
private fun ProductScreenPreview() = PreviewProducts(mockProductList)

@Preview(showBackground = true, heightDp = 900, name = "Produtos vazio")
@Composable
private fun ProductScreenEmptyPreview() = PreviewProducts(emptyList())

@Preview(showBackground = true, heightDp = 900, name = "Produtos fonte grande", fontScale = 1.5f)
@Composable
private fun ProductScreenLargeFontPreview() = PreviewProducts(mockProductList)