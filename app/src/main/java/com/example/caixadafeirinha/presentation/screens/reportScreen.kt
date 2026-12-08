package com.example.caixadafeirinha.presentation.screens

import com.example.caixadafeirinha.presentation.state.ReportExtras
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.FeiraSummary
import com.example.caixadafeirinha.presentation.components.CalendarIcon
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.CartIcon
import com.example.caixadafeirinha.presentation.components.EmptyState
import com.example.caixadafeirinha.presentation.components.FlagIcon
import com.example.caixadafeirinha.presentation.components.LabeledRow
import com.example.caixadafeirinha.presentation.components.LayersIcon
import com.example.caixadafeirinha.presentation.components.ProductsIcon
import com.example.caixadafeirinha.presentation.components.RevenueIcon
import com.example.caixadafeirinha.presentation.components.SectionCard
import com.example.caixadafeirinha.presentation.components.ShareIcon
import com.example.caixadafeirinha.presentation.components.TrophyIcon
import com.example.caixadafeirinha.presentation.state.ReportUiState
import com.example.caixadafeirinha.presentation.util.label
import com.example.caixadafeirinha.presentation.util.toBrl
import com.example.caixadafeirinha.presentation.util.toBrlOrHidden
import com.example.caixadafeirinha.ui.theme.LocalPrivacyMode
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.Green
import com.example.caixadafeirinha.ui.theme.PurpleBg
import com.example.caixadafeirinha.ui.theme.PurpleBgTop
import com.example.caixadafeirinha.ui.theme.Red

@Composable
fun ReportScreen(
    state: ReportUiState,
    onBack: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    ReportContent(
        feiraName = state.feiraName,
        summary = state.summary,
        extras = state.extras,
        onBack = onBack,
        onExportPdf = onExportPdf,
        modifier = modifier
    )
}

@Composable
private fun ReportContent(
    feiraName: String,
    summary: FeiraSummary?,
    extras: ReportExtras = ReportExtras(),
    onBack: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        CaixaTopBar(
            title = "Relatório da feira",
            onBack = onBack,
            actions = {
                IconButton(onClick = onExportPdf) {
                    ShareIcon()
                }
            }
        )

        if (summary == null) {
            EmptyState("Sem dados para o relatório.")
            return@Column
        }

        val reached = summary.goalCents > 0 && summary.goalValueCents >= summary.goalCents

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBox { CalendarIcon() }
                    Text(
                        feiraName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SectionCard {
                ReportRow(
                    icon = { RevenueIcon() },
                    label = "Faturamento total",
                    value = summary.revenueCents.toBrlOrHidden()
                )
                ReportRow(
                    icon = { LayersIcon() },
                    label = "Total investido",
                    value = summary.investedCents.toBrl()
                )
                ReportRow(
                    icon = { TrophyIcon() },
                    label = "Lucro final",
                    value = summary.profitCents.toBrlOrHidden(),
                    valueColor = if (summary.profitCents >= 0) Green else Red
                )
                ReportRow(
                    icon = { FlagIcon() },
                    label = "Meta de ${summary.goalCents.toBrl()}",
                    value = if (reached) "Atingida ✓" else "Falta ${summary.remaininToGoalCents.toBrlOrHidden()}",
                    valueColor = if (reached) Green else MaterialTheme.colorScheme.onSurface
                )
            }

            SectionCard {
                Text("Resumo de produtos", style = MaterialTheme.typography.titleMedium)
                ReportRow(
                    icon = { CartIcon() },
                    label = "Itens vendidos",
                    value = summary.itemsSold.toString()
                )
                ReportRow(
                    icon = { ProductsIcon() },
                    label = "Itens em estoque",
                    value = summary.itemsInSTock.toString()
                )
                ReportRow(
                    icon = { RevenueIcon() },
                    label = "Ticket médio",
                    value = summary.averageTicketCents.toBrlOrHidden()
                )
            }
            if (extras.salesCount > 0) {
                SectionCard {
                    Text("Mais vendidos", style = MaterialTheme.typography.titleMedium)
                    extras.topSellers.forEachIndexed { i, p ->
                        LabeledRow("${i + 1}º ${p.name}", "${p.quantity} un · ${p.revenueCents.toBrlOrHidden()}")
                    }
                }

                SectionCard {
                    Text("Destaques da feira", style = MaterialTheme.typography.titleMedium)
                    extras.mostProfitable?.let { p ->
                        HighlightRow(
                            icon = { TrophyIcon() },
                            label = "Mais lucrativo",
                            title = p.name,
                            detail = "Lucro de ${(p.profitCents ?: 0L).toBrlOrHidden()}"
                        )
                    }
                    extras.mostLeftover?.let { l ->
                        HighlightRow(
                            icon = { ProductsIcon() },
                            label = "Mais sobrou no estoque",
                            title = l.name,
                            detail = "${l.stock} unidades"
                        )
                    }
                    HighlightRow(
                        icon = { CartIcon() },
                        label = "Esgotaram",
                        title = if (extras.soldOut.isEmpty()) "Nenhum produto"
                        else "${extras.soldOut.size} produto(s)",
                        detail = extras.soldOut.joinToString(", ").ifBlank { null }
                    )
                    extras.peakHour?.let { h ->
                        HighlightRow(
                            icon = { CalendarIcon() },
                            label = "Horário de pico",
                            title = "${h}h às ${(h + 1) % 24}h",
                            detail = "${extras.peakHourSales} vendas nesse horário"
                        )
                    }
                }

                SectionCard {
                    Text("Números da feira", style = MaterialTheme.typography.titleMedium)
                    LabeledRow("Vendas realizadas", extras.salesCount.toString())
                    LabeledRow("Maior venda", extras.biggestSaleCents.toBrlOrHidden())
                    if (summary.revenueCents > 0) {
                        LabeledRow(
                            "Margem de lucro",
                            if (LocalPrivacyMode.current) "••%" else "${summary.profitCents * 100 / summary.revenueCents}%"
                        )
                    }
                    LabeledRow("Capital parado no estoque (custo)", extras.stockCostCents.toBrl())
                }
            }

            SectionCard {
                Text("Vendas por pagamento", style = MaterialTheme.typography.titleMedium)
                PaymentMethod.entries.forEach {
                    LabeledRow(it.label(), (summary.revenueByPayment[it] ?: 0L).toBrlOrHidden())
                }
            }
        }

        Button(
            onClick = onExportPdf,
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
            ShareIcon()
            Spacer(Modifier.width(8.dp))
            Text("Exportar PDF", fontWeight = FontWeight.SemiBold)
        }
    }
}
@Composable
private fun HighlightRow(
    icon: @Composable () -> Unit,
    label: String,
    title: String,
    detail: String? = null
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { icon() }
        Column(Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            detail?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun IconBox(content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun ReportRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { icon() }
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

private val mockReport = FeiraSummary(
    revenueCents = 83200L,
    investedCents = 36900L,
    profitCents = 46300L,
    remainingToBreakEvenCents = 0L,
    itemsSold = 104,
    itemsInSTock = 82,
    averageTicketCents = 800L,
    stockPotentialCents = 45000L,
    revenueByPayment = mapOf(
        PaymentMethod.PIX to 50000L,
        PaymentMethod.CASH to 20000L,
        PaymentMethod.CARD to 13200L
    ),
    goalCents = 45000L,
    goalValueCents = 46300L,
    goalMode = GoalMode.PROFIT,
    progress = 1f,
    remaininToGoalCents = 0L
)

@Composable
private fun PreviewReport(summary: FeiraSummary?) {
    CaixaTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(PurpleBgTop, PurpleBg)))
        ) {
            ReportContent(
                feiraName = "Feirinha de Dezembro",
                summary = summary,
                onBack = {},
                onExportPdf = {}
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1000, name = "Relatório meta atingida")
@Composable
private fun ReportPreview() = PreviewReport(mockReport)

@Preview(showBackground = true, heightDp = 1000, name = "Relatório meta pendente")
@Composable
private fun ReportPendingPreview() = PreviewReport(
    mockReport.copy(profitCents = 20000L, goalValueCents = 20000L, progress = 0.44f, remaininToGoalCents = 25000L)
)

@Preview(showBackground = true, heightDp = 1000, name = "Relatório vazio")
@Composable
private fun ReportEmptyPreview() = PreviewReport(null)

@Preview(showBackground = true, heightDp = 1000, name = "Relatório fonte grande", fontScale = 1.5f)
@Composable
private fun ReportLargeFontPreview() = PreviewReport(mockReport)