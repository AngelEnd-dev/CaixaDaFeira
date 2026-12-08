package com.example.caixadafeirinha.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.FeiraSummary
import com.example.caixadafeirinha.presentation.components.CaixaScaffold
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.CalendarIcon
import com.example.caixadafeirinha.presentation.components.EmptyState
import com.example.caixadafeirinha.presentation.components.LabeledRow
import com.example.caixadafeirinha.presentation.components.MiniStat
import com.example.caixadafeirinha.presentation.components.RevenueIcon
import com.example.caixadafeirinha.presentation.components.SectionCard
import com.example.caixadafeirinha.presentation.components.StatCard
import com.example.caixadafeirinha.presentation.state.SummaryUiState
import com.example.caixadafeirinha.presentation.util.label
import com.example.caixadafeirinha.presentation.util.toBrl
import com.example.caixadafeirinha.presentation.util.toBrlOrHidden
import com.example.caixadafeirinha.ui.theme.LocalPrivacyMode
import androidx.compose.material.icons.filled.Tune
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.Gold
import com.example.caixadafeirinha.ui.theme.Green
import com.example.caixadafeirinha.ui.theme.Red

@Composable
fun SummaryScreen(
    state: SummaryUiState,
    onOpenFeiras: () -> Unit,
    onOpenGoal: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {}
) {
    val s = state.summary
    Column(modifier.fillMaxSize()) {
        CaixaTopBar(
            title = "Caixa da Feirinha",
            // 🔧 TROQUE AQUI: ícone da sacola à esquerda do título
            leadingIcon = {
                Icon(Icons.Default.ShoppingBag, null, tint = MaterialTheme.colorScheme.primary)
            },
            actions = {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, "Configurações do app")
                }
                IconButton(onClick = onOpenGoal) {
                    // 🔧 TROQUE AQUI: ícone da engrenagem
                    Icon(Icons.Default.Tune, "Configurar meta")
                }
            }
        )

        if (s == null) {
            EmptyState("Crie uma feira para começar.")
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { FeiraSelector(state.feiraName, onOpenFeiras) }
            item { GoalCard(state.goalName, s) }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label = "Faturamento",
                        value = s.revenueCents.toBrlOrHidden(),
                        modifier = Modifier.weight(1f),
                        // Ícone: edite em AppIcons.kt (RevenueIcon)
                        icon = { RevenueIcon() }
                    )
                    StatCard(
                        label = "Investimento",
                        value = s.investedCents.toBrl(),
                        modifier = Modifier.weight(1f),
                        // 🔧 TROQUE AQUI: ícone de camadas/pilha
                        icon = { Icon(Icons.Default.Flag, null, tint = MaterialTheme.colorScheme.primary) }
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label = "Lucro",
                        value = s.profitCents.toBrlOrHidden(),
                        modifier = Modifier.weight(1f),
                        valueColor = if (s.profitCents >= 0) Green else Red,
                        // 🔧 TROQUE AQUI: ícone de troféu
                        icon = { Icon(Icons.Default.EmojiEvents, null, tint = Gold) }
                    )
                    StatCard(
                        label = "Para empatar",
                        value = s.remainingToBreakEvenCents.toBrlOrHidden(),
                        modifier = Modifier.weight(1f),
                        icon = { Icon(Icons.Default.Flag, null, tint = MaterialTheme.colorScheme.primary) }
                    )
                }
            }

            item {
                SectionCard {
                    Text("Indicadores da feira", style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MiniStat("Itens vendidos", s.itemsSold.toString())
                        MiniStat("Em estoque", s.itemsInSTock.toString())
                        MiniStat("Ticket médio", s.averageTicketCents.toBrlOrHidden())
                    }
                    LabeledRow("Potencial do estoque", s.stockPotentialCents.toBrl())
                }
            }

            item {
                SectionCard {
                    Text("Vendas por pagamento", style = MaterialTheme.typography.titleMedium)
                    PaymentMethod.entries.forEach {
                        LabeledRow(it.label(), (s.revenueByPayment[it] ?: 0L).toBrlOrHidden())
                    }
                }
            }

            item {
                Button(
                    onClick = onOpenReport,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Ver relatório da feira", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun FeiraSelector(name: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ícone: edite em AppIcons.kt (CalendarIcon)
                CalendarIcon()
                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
            Icon(Icons.Default.ArrowDropDown, "Trocar de feira")
        }
    }
}

@Composable
private fun GoalCard(goalName: String, s: FeiraSummary) {
    val reached = s.goalCents > 0 && s.goalValueCents >= s.goalCents
    val percent = if (s.goalCents > 0) (s.goalValueCents * 100 / s.goalCents).toInt() else 0

    SectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 🔧 TROQUE AQUI: ícone grande da meta (alvo)
            Icon(Icons.Default.Flag, null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(
                    if (goalName.isBlank()) "Meta da feira" else "Meta: $goalName",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(s.goalCents.toBrl(), style = MaterialTheme.typography.titleLarge)
            }
            // 🔧 TROQUE AQUI: coroa/troféu quando bate a meta
            if (reached) Icon(Icons.Default.EmojiEvents, null, tint = Gold)
        }

        if (s.goalCents == 0L) {
            Text(
                "Toque na engrenagem para definir sua meta.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LinearProgressIndicator(
                progress = { s.progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = if (reached) Gold else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                "${s.goalValueCents.toBrlOrHidden()} (${if (LocalPrivacyMode.current) "••" else percent.toString()}%)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                if (s.goalMode == GoalMode.PROFIT) "A meta conta o lucro (vendas menos gastos)"
                else "A meta conta o faturamento (só as vendas)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                if (reached) "Meta batida! 🎉"
                else "Faltam ${s.remaininToGoalCents.toBrlOrHidden()} para a meta",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private val mockSummaryLucro = FeiraSummary(
    revenueCents = 150000L,
    investedCents = 80000L,
    profitCents = 70000L,
    remainingToBreakEvenCents = 0L,
    itemsSold = 45,
    itemsInSTock = 15,
    averageTicketCents = 3333L,
    stockPotentialCents = 45000L,
    revenueByPayment = mapOf(
        PaymentMethod.PIX to 90000L,
        PaymentMethod.CASH to 30000L,
        PaymentMethod.CARD to 20000L,
    ),
    goalCents = 100000L,
    goalValueCents = 70000L,
    goalMode = GoalMode.PROFIT,
    progress = 0.7f,
    remaininToGoalCents = 30000L
)

// Ainda não pagou o investimento (prejuízo parcial)
private val mockSummaryPrejuizo = mockSummaryLucro.copy(
    revenueCents = 30000L,
    profitCents = -50000L,
    remainingToBreakEvenCents = 50000L,
    itemsSold = 8,
    itemsInSTock = 52,
    averageTicketCents = 3750L,
    revenueByPayment = mapOf(PaymentMethod.PIX to 30000L),
    goalValueCents = 0L,
    progress = 0f,
    remaininToGoalCents = 100000L
)

// Meta batida
private val mockSummaryMetaBatida = mockSummaryLucro.copy(
    profitCents = 120000L,
    goalValueCents = 120000L,
    progress = 1f,
    remaininToGoalCents = 0L
)

@Composable
private fun PreviewSummary(summary: FeiraSummary?) {
    CaixaTheme {
        var tab by remember { mutableIntStateOf(0) }
        CaixaScaffold(selectedIndex = tab, onSelect = { tab = it }) { padding ->
            SummaryScreen(
                state = SummaryUiState(
                    feiraName = if (summary == null) "" else "Feirinha de Domingo",
                    goalName = if (summary == null) "" else "Lucro do Mês",
                    summary = summary
                ),
                onOpenFeiras = {},
                onOpenGoal = {},
                onOpenReport = {},
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900, name = "Resumo com Dados")
@Composable
private fun SummaryScreenPreview() = PreviewSummary(mockSummaryLucro)

@Preview(showBackground = true, heightDp = 900, name = "Prejuízo / Faltam pro break-even")
@Composable
private fun SummaryScreenLossPreview() = PreviewSummary(mockSummaryPrejuizo)

@Preview(showBackground = true, heightDp = 900, name = "Meta batida")
@Composable
private fun SummaryScreenGoalReachedPreview() = PreviewSummary(mockSummaryMetaBatida)

@Preview(showBackground = true, heightDp = 900, name = "Estado Vazio")
@Composable
private fun SummaryScreenEmptyPreview() = PreviewSummary(null)

@Preview(showBackground = true, heightDp = 900, name = "Fonte grande", fontScale = 1.5f)
@Composable
private fun SummaryScreenLargeFontPreview() = PreviewSummary(mockSummaryLucro)