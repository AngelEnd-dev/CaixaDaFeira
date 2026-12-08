package com.example.caixadafeirinha.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.presentation.components.AppTextField
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.CameraIcon
import com.example.caixadafeirinha.presentation.components.ChipRow
import com.example.caixadafeirinha.presentation.components.DeleteIcon
import com.example.caixadafeirinha.presentation.components.ProductThumb
import com.example.caixadafeirinha.presentation.components.SectionCard
import com.example.caixadafeirinha.presentation.state.ProductFormUiState
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.PurpleBg
import com.example.caixadafeirinha.ui.theme.PurpleBgTop

class ProductFormActions(
    val onName: (String) -> Unit,
    val onCategory: (String) -> Unit,
    val onPrice: (String) -> Unit,
    val onCost: (String) -> Unit,
    val onStock: (String) -> Unit,
    val onImage: (String?) -> Unit,
    val onSave: () -> Unit,
    val onDelete: () -> Unit,
    val onBack: () -> Unit
)

private val defaultCategories = listOf(
    "Bottons",
    "Chaveiros",
    "Totens",
    "Quadros",
    "Action Figures",
    "Mangás",
    "Kits",
    "Pokémon"
)

@Composable
fun ProductFormScreen(
    state: ProductFormUiState,
    actions: ProductFormActions,
    modifier: Modifier = Modifier,
    usedCategories: List<String> = emptyList()
) {
    var confirmDelete by remember { mutableStateOf(false) }

    val categories = remember(usedCategories) {
        (usedCategories + defaultCategories)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) actions.onImage(uri.toString()) }

    val pickImage = {
        picker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    ProductFormContent(
        isEditing = state.isEditing,
        imageModel = state.imageModel,
        name = state.name,
        category = state.category,
        categories = categories,
        price = state.price,
        cost = state.cost,
        stock = state.stock,
        error = state.error,
        actions = actions,
        onPickImage = pickImage,
        onRequestDelete = { confirmDelete = true },
        modifier = modifier
    )

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Excluir produto?") },
            text = { Text("O histórico de vendas deste produto continua salvo.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; actions.onDelete() }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun ProductFormContent(
    isEditing: Boolean,
    imageModel: String?,
    name: String,
    category: String,
    categories: List<String>,
    price: String,
    cost: String,
    stock: String,
    error: String?,
    actions: ProductFormActions,
    onPickImage: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().imePadding()) {
        CaixaTopBar(
            title = if (isEditing) "Editar produto" else "Novo produto",
            onBack = actions.onBack,
            actions = {
                if (isEditing) {
                    IconButton(onClick = onRequestDelete) {
                        DeleteIcon()
                    }
                }
            }
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ProductThumb(
                        model = imageModel,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onPickImage() },
                        size = 140.dp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onPickImage) {
                            CameraIcon()
                            Text(
                                if (imageModel == null) "  Escolher foto" else "  Trocar foto",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (imageModel != null) {
                            TextButton(onClick = { actions.onImage(null) }) {
                                Text("Remover", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            SectionCard {
                Text("Dados do produto", style = MaterialTheme.typography.titleMedium)
                AppTextField(name, actions.onName, "Nome do produto")
            }

            SectionCard {
                Text("Categoria", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Toque em uma categoria ou digite uma nova abaixo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ChipRow(
                    options = categories,
                    selected = categories.firstOrNull { it.equals(category.trim(), ignoreCase = true) },
                    label = { it },
                    onSelect = actions.onCategory
                )
                AppTextField(category, actions.onCategory, "Categoria (ex.: Chaveiros, Totens)")
            }

            SectionCard {
                Text("Preço e estoque", style = MaterialTheme.typography.titleMedium)
                AppTextField(
                    price,
                    actions.onPrice,
                    "Preço de venda (vazio = preço livre)",
                    keyboard = KeyboardType.Decimal
                )
                AppTextField(
                    cost,
                    actions.onCost,
                    "Custo por unidade (opcional)",
                    keyboard = KeyboardType.Decimal
                )
                AppTextField(
                    stock,
                    actions.onStock,
                    "Quantidade em estoque",
                    keyboard = KeyboardType.Number
                )
            }

            error?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Button(
            onClick = actions.onSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("Salvar produto", fontWeight = FontWeight.SemiBold)
        }
    }
}

private val previewActions = ProductFormActions(
    onName = {}, onCategory = {}, onPrice = {}, onCost = {}, onStock = {},
    onImage = {}, onSave = {}, onDelete = {}, onBack = {}
)

@Composable
private fun PreviewForm(
    isEditing: Boolean,
    name: String,
    category: String,
    price: String,
    cost: String,
    stock: String,
    error: String? = null
) {
    CaixaTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(PurpleBgTop, PurpleBg)))
        ) {
            ProductFormContent(
                isEditing = isEditing,
                imageModel = null,
                name = name,
                category = category,
                categories = defaultCategories,
                price = price,
                cost = cost,
                stock = stock,
                error = error,
                actions = previewActions,
                onPickImage = {},
                onRequestDelete = {}
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1100, name = "Novo produto")
@Composable
private fun ProductFormNewPreview() =
    PreviewForm(false, "", "", "", "", "")

@Preview(showBackground = true, heightDp = 1100, name = "Editar produto")
@Composable
private fun ProductFormEditPreview() =
    PreviewForm(true, "Chaveiro capivara", "Chaveiros", "8,00", "3,50", "12")

@Preview(showBackground = true, heightDp = 1100, name = "Categoria nova")
@Composable
private fun ProductFormNewCategoryPreview() =
    PreviewForm(false, "Mousepad", "Mousepads", "35,00", "", "4")

@Preview(showBackground = true, heightDp = 1100, name = "Com erro")
@Composable
private fun ProductFormErrorPreview() =
    PreviewForm(false, "", "Chaveiros", "8,00", "", "5", error = "Informe o nome do produto.")

@Preview(showBackground = true, heightDp = 1100, name = "Fonte grande", fontScale = 1.5f)
@Composable
private fun ProductFormLargeFontPreview() =
    PreviewForm(true, "Chaveiro capivara", "Chaveiros", "8,00", "3,50", "12")