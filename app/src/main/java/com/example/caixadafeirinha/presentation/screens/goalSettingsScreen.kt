package com.example.caixadafeirinha.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.presentation.components.AppTextField
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.ChipRow
import com.example.caixadafeirinha.presentation.components.SectionCard
import com.example.caixadafeirinha.presentation.state.GoalSettingsUiState
import com.example.caixadafeirinha.presentation.util.label
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.PurpleBg
import com.example.caixadafeirinha.ui.theme.PurpleBgTop

class GoalSettingsActions(
    val onFeiraName: (String) -> Unit,
    val onGoalName: (String) -> Unit,
    val onGoalValue: (String) -> Unit,
    val onMode: (GoalMode) -> Unit,
    val onSave: () -> Unit,
    val onBack: () -> Unit
)

@Composable
fun GoalSettingsScreen(
    state: GoalSettingsUiState,
    actions: GoalSettingsActions,
    modifier: Modifier = Modifier
) {
    GoalSettingsContent(
        feiraName = state.feiraName,
        goalName = state.goalName,
        goalValue = state.goalValue,
        goalMode = state.goalMode,
        error = state.error,
        actions = actions,
        modifier = modifier
    )
}

@Composable
private fun GoalSettingsContent(
    feiraName: String,
    goalName: String,
    goalValue: String,
    goalMode: GoalMode,
    error: String?,
    actions: GoalSettingsActions,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().imePadding()) {
        CaixaTopBar("Meta da feira", onBack = actions.onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard {
                Text("Feira", style = MaterialTheme.typography.titleMedium)
                AppTextField(feiraName, actions.onFeiraName, "Nome da feira")
            }

            SectionCard {
                Text("Meta", style = MaterialTheme.typography.titleMedium)
                AppTextField(goalName, actions.onGoalName, "Nome da meta (ex.: Máquina de botons)")
                AppTextField(
                    goalValue,
                    actions.onGoalValue,
                    "Valor da meta (R$)",
                    keyboard = KeyboardType.Decimal
                )
            }

            SectionCard {
                Text("A meta conta o quê?", style = MaterialTheme.typography.titleMedium)
                ChipRow(GoalMode.entries, goalMode, { it.label() }, actions.onMode)
                Text(
                    if (goalMode == GoalMode.PROFIT)
                        "Só o que sobra depois de pagar os gastos conta para a meta."
                    else
                        "Todo o dinheiro das vendas conta para a meta, sem descontar os gastos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
            Text("Salvar", fontWeight = FontWeight.SemiBold)
        }
    }
}

private val previewActions = GoalSettingsActions(
    onFeiraName = {}, onGoalName = {}, onGoalValue = {},
    onMode = {}, onSave = {}, onBack = {}
)

@Composable
private fun PreviewGoal(mode: GoalMode, error: String? = null) {
    CaixaTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(PurpleBgTop, PurpleBg)))
        ) {
            GoalSettingsContent(
                feiraName = "Feirinha de Domingo",
                goalName = "Máquina de botons",
                goalValue = "450,00",
                goalMode = mode,
                error = error,
                actions = previewActions
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900, name = "Meta no lucro")
@Composable
private fun GoalProfitPreview() = PreviewGoal(GoalMode.PROFIT)

@Preview(showBackground = true, heightDp = 900, name = "Meta no faturamento")
@Composable
private fun GoalRevenuePreview() = PreviewGoal(GoalMode.entries.first { it != GoalMode.PROFIT })

@Preview(showBackground = true, heightDp = 900, name = "Meta com erro")
@Composable
private fun GoalErrorPreview() = PreviewGoal(GoalMode.PROFIT, "Informe um valor maior que zero.")

@Preview(showBackground = true, heightDp = 900, name = "Meta fonte grande", fontScale = 1.5f)
@Composable
private fun GoalLargeFontPreview() = PreviewGoal(GoalMode.PROFIT)

