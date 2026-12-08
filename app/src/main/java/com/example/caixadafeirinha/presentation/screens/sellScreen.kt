package com.example.caixadafeirinha.presentation.screens

import androidx.compose.ui.platform.LocalContext
import com.example.caixadafeirinha.presentation.util.saleFeedback
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.model.Sale
import com.example.caixadafeirinha.presentation.components.AddIcon
import com.example.caixadafeirinha.presentation.components.BellIcon
import com.example.caixadafeirinha.presentation.components.CaixaScaffold
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.CartIcon
import com.example.caixadafeirinha.presentation.components.ChipRow
import com.example.caixadafeirinha.presentation.components.EmptyState
import com.example.caixadafeirinha.presentation.components.ProductThumb
import com.example.caixadafeirinha.presentation.components.SearchIcon
import com.example.caixadafeirinha.presentation.state.SellUiState
import com.example.caixadafeirinha.presentation.util.label
import com.example.caixadafeirinha.presentation.util.toBrl
import com.example.caixadafeirinha.presentation.util.toCentsOrNull
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.Red

@Composable
fun SellScreen(
    state: SellUiState,
    onSell: (productId: Long, customPriceCents: Long?) -> Unit,
    onUndo: (saleId: Long) -> Unit,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onPaymentChange: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var priceDialogFor by remember { mutableStateOf<Product?>(null) }
    var searchText by remember { mutableStateOf(state.query) }

    Column(modifier.fillMaxSize()) {
        CaixaTopBar(
            title = "Vender",
            leadingIcon = { CartIcon() }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SearchField(
                    value = searchText,
                    onChange = { text ->
                        searchText = text
                        // só filtra com 3+ caracteres; abaixo disso, mostra tudo
                        onQueryChange(if (text.trim().length >= 3) text.trim() else "")
                    }
                )
            }

            item {
                ChipRow(
                    options = listOf<String?>(null) + state.categories,
                    selected = state.selectedCategory,
                    label = { it ?: "Todos" },
                    onSelect = onCategoryChange
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Pagamento",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ChipRow(PaymentMethod.entries, state.payment, { it.label() }, onPaymentChange)
                }
            }

            if (state.products.isEmpty()) item { EmptyState("Nenhum produto encontrado.") }

            items(state.products, key = { "product-${it.id}" }) { product ->
                ProductSellCard(product) {
                    if (product.princeCents == null) priceDialogFor = product
                    else {
                        context.saleFeedback()
                        onSell(product.id, null)
                    }
                }
            }

            item {
                Text(
                    "Últimas vendas",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (state.recentSales.isEmpty()) item { EmptyState("Nenhuma venda ainda.") }

            items(state.recentSales, key = { it.id }) { sale ->
                SaleRow(sale) { onUndo(sale.id) }
            }
        }
    }

    priceDialogFor?.let { product ->
        PriceDialog(
            productName = product.name,
            onConfirm = { cents ->
                context.saleFeedback()
                onSell(product.id, cents)
                priceDialogFor = null
            },
            onDismiss = { priceDialogFor = null }
        )
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(50),
        placeholder = { Text("Buscar produto...") },
        leadingIcon = { SearchIcon() },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun ProductSellCard(product: Product, onSell: () -> Unit) {
    val outOfStock = product.stock <= 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                Text(
                    if (outOfStock) "Esgotado" else "Estoque: ${product.stock}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (outOfStock) Red else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    product.princeCents?.toBrl() ?: "Preço livre",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            FilledIconButton(
                onClick = onSell,
                enabled = !outOfStock,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                // Ícone: edite em AppIcons.kt (AddIcon)
                AddIcon()
            }
        }
    }
}

@Composable
private fun SaleRow(sale: Sale, onUndo: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${sale.quantity}x ${sale.productName}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${sale.paymentMethod.label()} · ${sale.totalCents.toBrl()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onUndo) {
                Text("Desfazer", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun PriceDialog(
    productName: String,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val cents = text.toCentsOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Preço da venda") },
        text = {
            Column {
                Text(productName, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Valor (R$)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { cents?.let(onConfirm) },
                enabled = cents != null && cents > 0
            ) { Text("Vender") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

/* ---------------------------------------------------------------
 *  MOCKS E PREVIEWS
 * --------------------------------------------------------------- */
private val mockProducts = listOf(
    Product(id = 1, feiraId = 1, name = "Kit botton + chaveiro phone", category = "Kits", princeCents = 800L, stock = 5),
    Product(id = 2, feiraId = 1, name = "Chaveiro capivara", category = "Chaveiros", princeCents = 800L, stock = 12),
    Product(id = 3, feiraId = 1, name = "Totem Naruto", category = "Totens", princeCents = 700L, stock = 8),
    Product(id = 4, feiraId = 1, name = "Quadro de gato", category = "Quadros", princeCents = null, stock = 10),
    Product(id = 5, feiraId = 1, name = "Action figure Demon Slayer", category = "Totens", princeCents = 3500L, stock = 0)
)

private val mockSales = listOf(
    Sale(
        id = 1,
        feiraId = 1,
        productId = 2,
        productName = "Chaveiro capivara",
        quantity = 1,
        unitPriceCents = 800L,
        paymentMethod = PaymentMethod.PIX
    ),
    Sale(
        id = 2,
        feiraId = 1,
        productId = 3,
        productName = "Totem Naruto",
        quantity = 2,
        unitPriceCents = 700L,
        paymentMethod = PaymentMethod.CASH
    )
)
private val mockSellState = SellUiState(
    query = "",
    categories = listOf("Kits", "Chaveiros", "Totens", "Quadros"),
    selectedCategory = null,
    payment = PaymentMethod.PIX,
    products = mockProducts,
    recentSales = mockSales
)

@Composable
private fun PreviewSell(state: SellUiState) {
    CaixaTheme {
        var tab by remember { mutableIntStateOf(1) }
        CaixaScaffold(selectedIndex = tab, onSelect = { tab = it }) { padding ->
            SellScreen(
                state = state,
                onSell = { _, _ -> },
                onUndo = {},
                onQueryChange = {},
                onCategoryChange = {},
                onPaymentChange = {},
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900, name = "Vender com produtos")
@Composable
private fun SellScreenPreview() = PreviewSell(mockSellState)

@Preview(showBackground = true, heightDp = 900, name = "Vender sem produtos")
@Composable
private fun SellScreenEmptyPreview() =
    PreviewSell(mockSellState.copy(products = emptyList(), recentSales = emptyList()))

@Preview(showBackground = true, heightDp = 900, name = "Vender fonte grande", fontScale = 1.5f)
@Composable
private fun SellScreenLargeFontPreview() = PreviewSell(mockSellState)