package com.example.caixadafeirinha.presentation.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.caixadafeirinha.presentation.navigation.viewModels.ExpensesViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.FeirasViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.GoalSettingsViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.ProductFormViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.ProductsViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.ReportViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.SellViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.SettingsViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.SummaryViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.WelcomeViewModel
import com.example.caixadafeirinha.presentation.screens.ExpensesScreen
import com.example.caixadafeirinha.presentation.screens.FeirasScreen
import com.example.caixadafeirinha.presentation.screens.GoalSettingsActions
import com.example.caixadafeirinha.presentation.screens.GoalSettingsScreen
import com.example.caixadafeirinha.presentation.screens.ProductFormActions
import com.example.caixadafeirinha.presentation.screens.ProductFormScreen
import com.example.caixadafeirinha.presentation.screens.ProductScreen
import com.example.caixadafeirinha.presentation.screens.ReportScreen
import com.example.caixadafeirinha.presentation.screens.SellScreen
import com.example.caixadafeirinha.presentation.screens.SettingsActions
import com.example.caixadafeirinha.presentation.screens.SettingsScreen
import com.example.caixadafeirinha.presentation.screens.SummaryScreen
import com.example.caixadafeirinha.presentation.screens.WelcomeScreen
import com.example.caixadafeirinha.presentation.state.StockFilter
import kotlinx.coroutines.flow.Flow
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.caixadafeirinha.presentation.util.createReportPdf
import com.example.caixadafeirinha.presentation.util.sharePdf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
/* Cola entre ViewModel e Screen: as Screens continuam "burras" (e com preview). */

@Composable
private fun <T> CollectEvents(events: Flow<T>, onEvent: (T) -> Unit) {
    val current by rememberUpdatedState(onEvent)
    LaunchedEffect(events) { events.collect { current(it) } }
}

@Composable
private fun ToastEffect(messages: Flow<String>) {
    val context = LocalContext.current
    CollectEvents(messages) { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
}

@Composable
fun SummaryRoute(
    onOpenFeiras: () -> Unit,
    onOpenGoal: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SummaryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SummaryScreen(
        state = state,
        onOpenFeiras = onOpenFeiras,
        onOpenGoal = onOpenGoal,
        onOpenReport = onOpenReport,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    )
}

@Composable
fun SellRoute(
    modifier: Modifier = Modifier,
    viewModel: SellViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ToastEffect(viewModel.messages)
    SellScreen(
        state = state,
        onSell = viewModel::onSell,
        onUndo = viewModel::onUndo,
        onQueryChange = viewModel::onQueryChange,
        onCategoryChange = viewModel::onCategoryChange,
        onPaymentChange = viewModel::onPaymentChange,
        modifier = modifier
    )
}

@Composable
fun ProductsRoute(
    onAdd: () -> Unit,
    onEdit: (productId: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProductScreen(
        products = state.products,
        filters = StockFilter.entries.map { it.label },
        selectedFilter = state.filter.label,
        onFilterChange = { label ->
            StockFilter.entries.firstOrNull { it.label == label }?.let(viewModel::onFilterChange)
        },
        onAdd = onAdd,
        onEdit = onEdit,
        categories = state.categories,
        selectedCategory = state.selectedCategory,
        onCategoryChange = viewModel::onCategoryChange,
        onDelete = viewModel::onDelete,
        modifier = modifier
    )
}

@Composable
fun ProductFormRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val usedCategories by viewModel.usedCategories.collectAsStateWithLifecycle()

    CollectEvents(viewModel.done) { onBack() }

    val actions = remember(viewModel, onBack) {
        ProductFormActions(
            onName = viewModel::onName,
            onCategory = viewModel::onCategory,
            onPrice = viewModel::onPrice,
            onCost = viewModel::onCost,
            onStock = viewModel::onStock,
            onImage = viewModel::onImage,
            onSave = viewModel::onSave,
            onDelete = viewModel::onDelete,
            onBack = onBack
        )
    }
    ProductFormScreen(
        state = state,
        actions = actions,
        modifier = modifier,
        usedCategories = usedCategories
    )
}

@Composable
fun ExpensesRoute(
    modifier: Modifier = Modifier,
    viewModel: ExpensesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ToastEffect(viewModel.messages)
    ExpensesScreen(
        state = state,
        onFilterChange = viewModel::onFilterChange,
        onSave = viewModel::onSave,
        onDelete = viewModel::onDelete,
        modifier = modifier
    )
}

@Composable
fun FeirasRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeirasViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ToastEffect(viewModel.messages)
    FeirasScreen(
        state = state,
        onSelect = { id ->
            viewModel.onSelect(id)
            onBack() // escolheu a feira, volta pro Resumo (tire esta linha se quiser ficar na lista)
        },
        onCreate = viewModel::onCreate,
        onDelete = viewModel::onDelete,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun GoalSettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GoalSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CollectEvents(viewModel.done) { onBack() }

    val actions = remember(viewModel, onBack) {
        GoalSettingsActions(
            onFeiraName = viewModel::onFeiraName,
            onGoalName = viewModel::onGoalName,
            onGoalValue = viewModel::onGoalValue,
            onMode = viewModel::onMode,
            onSave = viewModel::onSave,
            onBack = onBack
        )
    }
    GoalSettingsScreen(state = state, actions = actions, modifier = modifier)
}

@Composable
fun ReportRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    ReportScreen(
        state = state,
        onBack = onBack,
        onExportPdf = {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) { createReportPdf(context, state) }
                }.onSuccess { file ->
                    context.sharePdf(file)
                }.onFailure {
                    Toast.makeText(context, "Não foi possível gerar o PDF.", Toast.LENGTH_SHORT).show()
                }
            }
        },
        modifier = modifier
    )
}

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backup by viewModel.backup.collectAsStateWithLifecycle()

    // o Android abre a tela de "salvar como" / "escolher arquivo" (Drive, Downloads, WhatsApp...)
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> uri?.let(viewModel::onExport) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::onImport) }

    val actions = remember(viewModel, onBack, exportLauncher, importLauncher) {
        SettingsActions(
            onBack = onBack,
            onThemeMode = viewModel::onThemeMode,
            onFontScale = viewModel::onFontScale,
            onPrivacyMode = viewModel::onPrivacyMode,
            onExportClick = {
                val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
                exportLauncher.launch("caixa-feirinha-backup_$stamp.zip")
            },
            onImportClick = {
                importLauncher.launch(
                    arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")
                )
            },
            onRestartNow = viewModel::onRestartNow,
            onCancelRestore = viewModel::onCancelRestore,
            onDismissBackupMessage = viewModel::onDismissBackupMessage
        )
    }
    SettingsScreen(settings = state, actions = actions, modifier = modifier, backup = backup)
}