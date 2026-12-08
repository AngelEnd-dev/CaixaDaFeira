package com.example.caixadafeirinha.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.presentation.components.AddIcon
import com.example.caixadafeirinha.presentation.components.AppTextField
import com.example.caixadafeirinha.presentation.components.CaixaScaffold
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.ChipRow
import com.example.caixadafeirinha.presentation.components.EmptyState
import com.example.caixadafeirinha.presentation.components.ExpensesIcon
import com.example.caixadafeirinha.presentation.components.LayersIcon
import com.example.caixadafeirinha.presentation.components.SectionCard
import com.example.caixadafeirinha.presentation.components.TagIcon
import com.example.caixadafeirinha.presentation.state.ExpensesUiState
import com.example.caixadafeirinha.presentation.util.label
import com.example.caixadafeirinha.presentation.util.toBrl
import com.example.caixadafeirinha.presentation.util.toCentsOrNull
import com.example.caixadafeirinha.presentation.util.toInputString
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.PurpleBg
import com.example.caixadafeirinha.ui.theme.PurpleBgTop
import androidx.compose.ui.graphics.Brush
import com.example.caixadafeirinha.presentation.state.ExpenseFilter

private data class ExpenseRowUi(
    val id: Long,
    val description: String,
    val category: String,
    val amount: String
)

@Composable
fun ExpensesScreen(
    state: ExpensesUiState,
    onFilterChange: (ExpenseFilter) -> Unit,
    onSave: (id: Long, description: String, amount: String, category: ExpenseCategory) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Expense?>(null) }

    val rows = state.expenses.map {
        ExpenseRowUi(it.id, it.description, it.category.label(), it.amountCents.toBrl())
    }

    ExpensesContent(
        rows = rows,
        filter = state.filter,
        totalText = state.totalCents.toBrl(),
        onFilterChange = onFilterChange,
        onAdd = {
            editing = null
            showSheet = true
        },
        onEdit = { id ->
            editing = state.expenses.firstOrNull { it.id == id }
            showSheet = true
        },
        modifier = modifier
    )

    if (showSheet) {
        ExpenseSheet(
            initial = editing,
            onSave = { id, description, amount, category ->
                onSave(id, description, amount, category)
                showSheet = false
            },
            onDelete = {
                onDelete(it)
                showSheet = false
            },
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
private fun ExpensesContent(
    rows: List<ExpenseRowUi>,
    filter: ExpenseFilter,
    totalText: String,
    onFilterChange: (ExpenseFilter) -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        CaixaTopBar(
            title = "Gastos",
            leadingIcon = { ExpensesIcon() },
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
                Spacer(Modifier.size(8.dp))
            }
        )

        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            ChipRow(ExpenseFilter.entries, filter, { it.label }, onFilterChange)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (rows.isEmpty()) item { EmptyState("Nenhum gasto cadastrado.") }

            items(rows, key = { "expense-${it.id}" }) { row ->
                ExpenseRowCard(row) { onEdit(row.id) }
            }
        }

        SectionCard(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    LayersIcon()
                }
                Column {
                    Text(
                        "Total investido",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(totalText, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun ExpenseRowCard(row: ExpenseRowUi, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                TagIcon()
            }
            Column(Modifier.weight(1f)) {
                Text(
                    row.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    row.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                row.amount,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseSheet(
    initial: Expense?,
    onSave: (Long, String, String, ExpenseCategory) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var amount by remember { mutableStateOf(initial?.amountCents?.toInputString() ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: ExpenseCategory.MERCHANDISE) }
    val valid = description.isNotBlank() && (amount.toCentsOrNull() ?: 0L) > 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        ExpenseForm(
            isEditing = initial != null,
            description = description,
            amount = amount,
            category = category,
            valid = valid,
            onDescription = { description = it },
            onAmount = { amount = it },
            onCategory = { category = it },
            onSave = { onSave(initial?.id ?: 0L, description, amount, category) },
            onDelete = { initial?.let { onDelete(it.id) } }
        )
    }
}

@Composable
private fun ExpenseForm(
    isEditing: Boolean,
    description: String,
    amount: String,
    category: ExpenseCategory,
    valid: Boolean,
    onDescription: (String) -> Unit,
    onAmount: (String) -> Unit,
    onCategory: (ExpenseCategory) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (isEditing) "Editar gasto" else "Novo gasto",
            style = MaterialTheme.typography.titleMedium
        )
        AppTextField(description, onDescription, "Descrição")
        AppTextField(amount, onAmount, "Valor (R$)", keyboard = KeyboardType.Decimal)
        Text(
            "Categoria",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ChipRow(ExpenseCategory.entries, category, { it.label() }, onCategory)
        Button(
            onClick = onSave,
            enabled = valid,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text("Salvar", fontWeight = FontWeight.SemiBold)
        }
        if (isEditing) {
            TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                Text("Excluir gasto", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private val mockExpenseRows = listOf(
    ExpenseRowUi(1, "Bottons variados", "Mercadoria", "R$ 22,00"),
    ExpenseRowUi(2, "Quadros de anime (1º lote)", "Mercadoria", "R$ 19,00"),
    ExpenseRowUi(3, "Quadros de anime (2º lote)", "Mercadoria", "R$ 19,00"),
    ExpenseRowUi(4, "Action figures Demon Slayer", "Mercadoria", "R$ 27,00"),
    ExpenseRowUi(5, "Totens Alien Stage", "Mercadoria", "R$ 20,00")
)

@Composable
private fun PreviewExpenses(rows: List<ExpenseRowUi>) {
    CaixaTheme {
        var tab by remember { mutableIntStateOf(3) }
        CaixaScaffold(selectedIndex = tab, onSelect = { tab = it }) { padding ->
            ExpensesContent(
                rows = rows,
                filter = ExpenseFilter.entries.first(),
                totalText = "R$ 369,00",
                onFilterChange = {},
                onAdd = {},
                onEdit = {},
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun PreviewExpenseForm(isEditing: Boolean, description: String, amount: String) {
    CaixaTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(PurpleBgTop, PurpleBg)))
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Column(Modifier.padding(top = 24.dp)) {
                    ExpenseForm(
                        isEditing = isEditing,
                        description = description,
                        amount = amount,
                        category = ExpenseCategory.MERCHANDISE,
                        valid = description.isNotBlank() && amount.isNotBlank(),
                        onDescription = {},
                        onAmount = {},
                        onCategory = {},
                        onSave = {},
                        onDelete = {}
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 900, name = "Gastos com dados")
@Composable
private fun ExpensesPreview() = PreviewExpenses(mockExpenseRows)

@Preview(showBackground = true, heightDp = 900, name = "Gastos vazio")
@Composable
private fun ExpensesEmptyPreview() = PreviewExpenses(emptyList())

@Preview(showBackground = true, heightDp = 900, name = "Gastos fonte grande", fontScale = 1.5f)
@Composable
private fun ExpensesLargeFontPreview() = PreviewExpenses(mockExpenseRows)

@Preview(showBackground = true, heightDp = 700, name = "Novo gasto")
@Composable
private fun ExpenseFormNewPreview() = PreviewExpenseForm(false, "", "")

@Preview(showBackground = true, heightDp = 700, name = "Editar gasto")
@Composable
private fun ExpenseFormEditPreview() = PreviewExpenseForm(true, "Bottons variados", "22,00")

