package com.example.caixadafeirinha.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.caixadafeirinha.domain.enumClass.ThemeMode
import com.example.caixadafeirinha.data.backup.BackupSummary
import com.example.caixadafeirinha.domain.model.AppSettings
import com.example.caixadafeirinha.presentation.components.ConfirmDialog
import com.example.caixadafeirinha.presentation.navigation.viewModels.BackupStatus
import com.example.caixadafeirinha.presentation.components.CaixaTopBar
import com.example.caixadafeirinha.presentation.components.ChipRow
import com.example.caixadafeirinha.presentation.components.SectionCard
import com.example.caixadafeirinha.presentation.util.label
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.Green
import kotlin.math.roundToInt

class SettingsActions(
    val onBack: () -> Unit,
    val onThemeMode: (ThemeMode) -> Unit,
    val onFontScale: (Float) -> Unit,
    val onPrivacyMode: (Boolean) -> Unit,
    val onExportClick: () -> Unit = {},
    val onImportClick: () -> Unit = {},
    val onRestartNow: () -> Unit = {},
    val onCancelRestore: () -> Unit = {},
    val onDismissBackupMessage: () -> Unit = {}
)

@Composable
fun SettingsScreen(
    settings: AppSettings,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
    backup: BackupStatus = BackupStatus.Idle
) {
    if (backup is BackupStatus.ReadyToRestore) {
        ConfirmDialog(
            title = "Restaurar este backup?",
            message = "O arquivo tem ${backup.summary.describe()}.\n\n" +
                    "Os dados atuais deste celular serão substituídos por ele. " +
                    "Uma cópia de segurança do que existe hoje fica guardada no app.\n\n" +
                    "Ao tocar em Restaurar, o app vai fechar e abrir de novo.",
            onConfirm = actions.onRestartNow,
            onDismiss = actions.onCancelRestore,
            confirmText = "Restaurar",
            dismissText = "Cancelar",
            destructive = true
        )
    }

    Column(modifier.fillMaxSize()) {
        CaixaTopBar("Configurações", onBack = actions.onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ---------- Tema ----------
            SectionCard {
                Text("Tema", style = MaterialTheme.typography.titleMedium)
                ChipRow(ThemeMode.entries, settings.themeMode, { it.label() }, actions.onThemeMode)
                Text(
                    when (settings.themeMode) {
                        ThemeMode.DARK -> "Fundo escuro, mais confortável em ambientes fechados."
                        ThemeMode.LIGHT -> "Fundo claro com cores suaves."
                        ThemeMode.SUN -> "Fundo branco e letra preta, com contraste máximo para enxergar no sol."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ---------- Tamanho da letra ----------
            SectionCard {
                // enquanto arrasta, só o slider muda; o app inteiro aplica ao soltar
                var value by remember(settings.fontScale) { mutableFloatStateOf(settings.fontScale) }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tamanho da letra", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${(value * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = value,
                    onValueChange = { value = it },
                    onValueChangeFinished = { actions.onFontScale(value) },
                    valueRange = AppSettings.FONT_SCALE_MIN..AppSettings.FONT_SCALE_MAX,
                    steps = 10
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Menor",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { value = 1f; actions.onFontScale(1f) }) {
                        Text("Voltar ao normal")
                    }
                    Text(
                        "Maior",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ---------- Privacidade ----------
            SectionCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Modo privacidade", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Oculta faturamento, lucro e valores de vendas nas telas de Resumo e Relatório.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = settings.privacyMode, onCheckedChange = actions.onPrivacyMode)
                }
            }

            // ---------- Backup ----------
            SectionCard {
                val working = backup == BackupStatus.Working
                Text("Backup dos dados", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Salva feiras, produtos, vendas, gastos, notas, encomendas e fotos em um arquivo. " +
                            "Guarde no Google Drive ou mande para você no WhatsApp. " +
                            "Faça um backup antes de cada atualização do app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = actions.onExportClick,
                        enabled = !working,
                        modifier = Modifier.weight(1f)
                    ) { Text("Exportar dados") }
                    OutlinedButton(
                        onClick = actions.onImportClick,
                        enabled = !working,
                        modifier = Modifier.weight(1f)
                    ) { Text("Importar dados") }
                }
                when (backup) {
                    BackupStatus.Working -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    is BackupStatus.Exported -> BackupMessage(
                        text = "Backup salvo com ${backup.summary.describe()}.",
                        color = Green,
                        onDismiss = actions.onDismissBackupMessage
                    )
                    is BackupStatus.Failed -> BackupMessage(
                        text = backup.message,
                        color = MaterialTheme.colorScheme.error,
                        onDismiss = actions.onDismissBackupMessage
                    )
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun BackupMessage(text: String, color: androidx.compose.ui.graphics.Color, onDismiss: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onDismiss) { Text("OK") }
    }
}

private fun BackupSummary.describe(): String =
    "$feiras feira(s), $products produto(s), $sales venda(s) e $images foto(s)"

@Preview(showBackground = true)
@Composable
private fun PreviewSettings() {
    CaixaTheme {
        SettingsScreen(
            settings = AppSettings(),
            actions = SettingsActions({}, {}, {}, {})
        )
    }
}