package com.example.caixadafeirinha.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.presentation.components.AddIcon
import com.example.caixadafeirinha.presentation.components.AppTextField
import com.example.caixadafeirinha.presentation.components.CaixaScaffold
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.DeleteIcon
import com.example.caixadafeirinha.presentation.components.EmptyState
import com.example.caixadafeirinha.presentation.state.FeirasUiState
import com.example.caixadafeirinha.presentation.util.toBrl
import com.example.caixadafeirinha.ui.theme.CaixaTheme

private data class FeiraRowUi(
    val id: Long,
    val name: String,
    val goalText: String?,
    val selected: Boolean
)

@Composable
fun FeirasScreen(
    state: FeirasUiState,
    onSelect: (Long) -> Unit,
    onCreate: (String) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreate by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Feira?>(null) }

    val rows = state.feiras.map {
        FeiraRowUi(
            id = it.id,
            name = it.name,
            goalText = if (it.goalName.isNotBlank()) "Meta: ${it.goalName} · ${it.goalCents.toBrl()}" else null,
            selected = it.id == state.selectedId
        )
    }

    FeirasContent(
        rows = rows,
        onSelect = onSelect,
        onAdd = { showCreate = true },
        onRequestDelete = { id -> toDelete = state.feiras.firstOrNull { it.id == id } },
        onBack = onBack,
        modifier = modifier
    )

    if (showCreate) {
        CreateFeiraDialog(
            onCreate = {
                onCreate(it)
                showCreate = false
            },
            onDismiss = { showCreate = false }
        )
    }

    toDelete?.let { feira ->
        DeleteFeiraDialog(
            name = feira.name,
            onConfirm = {
                onDelete(feira.id)
                toDelete = null
            },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun FeirasContent(
    rows: List<FeiraRowUi>,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
    onRequestDelete: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        CaixaTopBar(
            title = "Minhas feiras",
            onBack = onBack,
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

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (rows.isEmpty()) item { EmptyState("Nenhuma feira criada ainda.") }

            items(rows, key = { "feira-${it.id}" }) { row ->
                FeiraCard(
                    row = row,
                    onSelect = { onSelect(row.id) },
                    onDelete = { onRequestDelete(row.id) }
                )
            }
        }
    }
}

@Composable
private fun FeiraCard(row: FeiraRowUi, onSelect: () -> Unit, onDelete: () -> Unit) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (row.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = row.selected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary,
                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Column(Modifier.weight(1f)) {
                Text(
                    row.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                row.goalText?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                DeleteIcon()
            }
        }
    }
}

@Composable
private fun CreateFeiraDialog(onCreate: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Nova feira") },
        text = { AppTextField(name, { name = it }, "Nome da feira") },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name) },
                enabled = name.isNotBlank()
            ) { Text("Criar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun DeleteFeiraDialog(name: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Excluir $name?") },
        text = { Text("Produtos, vendas e gastos dessa feira serão apagados. Isso não pode ser desfeito.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Excluir", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private val mockFeiraRows = listOf(
    FeiraRowUi(1, "Feirinha de Dezembro", "Meta: Máquina de botons · R$ 450,00", true),
    FeiraRowUi(2, "Feirinha de Domingo", "Meta: Lucro do Mês · R$ 1.000,00", false),
    FeiraRowUi(3, "Feira Geek Sul", null, false)
)

@Composable
private fun PreviewFeiras(rows: List<FeiraRowUi>) {
    CaixaTheme {
        var tab by remember { mutableIntStateOf(0) }
        CaixaScaffold(selectedIndex = tab, onSelect = { tab = it }) { padding ->
            FeirasContent(
                rows = rows,
                onSelect = {},
                onAdd = {},
                onRequestDelete = {},
                onBack = {},
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900, name = "Feiras com dados")
@Composable
private fun FeirasPreview() = PreviewFeiras(mockFeiraRows)

@Preview(showBackground = true, heightDp = 900, name = "Feiras vazio")
@Composable
private fun FeirasEmptyPreview() = PreviewFeiras(emptyList())

@Preview(showBackground = true, heightDp = 900, name = "Feiras fonte grande", fontScale = 1.5f)
@Composable
private fun FeirasLargeFontPreview() = PreviewFeiras(mockFeiraRows)

