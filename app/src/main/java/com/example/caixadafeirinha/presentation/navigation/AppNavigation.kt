package com.example.caixadafeirinha.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.caixadafeirinha.presentation.components.AppDrawerContent
import com.example.caixadafeirinha.presentation.components.CaixaScaffold
import com.example.caixadafeirinha.presentation.components.DrawerEntry
import com.example.caixadafeirinha.presentation.components.LocalOpenDrawer
import com.example.caixadafeirinha.presentation.screens.ComingSoonScreen
import com.example.caixadafeirinha.presentation.navigation.WelcomeRoute
import com.example.caixadafeirinha.presentation.navigation.viewModels.AppViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.WelcomeViewModel
import com.example.caixadafeirinha.presentation.screens.WelcomeScreen
import com.example.caixadafeirinha.ui.theme.appBackgroundBrush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object Destinations {
    const val WELCOME = "welcome"
    const val SUMMARY = "summary"
    const val SELL = "sell"
    const val PRODUCTS = "products"
    const val EXPENSES = "expenses"
    const val FEIRAS = "feiras"
    const val GOAL = "goal"
    const val REPORT = "report"
    const val SETTINGS = "settings"
    const val INSIGHTS = "insights"
    const val ORDERS = "orders"
    const val NOTES = "notes"
    const val PRODUCT_FORM = "product_form?productId={productId}"

    fun productForm(productId: Long = 0L) = "product_form?productId=$productId"
}

/** Mesma ordem de defaultBottomItems(): Resumo, Vender, Produtos, Gastos. */
private val tabs = listOf(
    Destinations.SUMMARY,
    Destinations.SELL,
    Destinations.PRODUCTS,
    Destinations.EXPENSES
)

/** Opções do menu lateral, na ordem em que aparecem. */
private val drawerEntries = listOf(
    DrawerEntry(Destinations.INSIGHTS, "Relatórios detalhados", Icons.Default.Insights, comingSoon = true),
    DrawerEntry(Destinations.ORDERS, "Encomendas", Icons.Default.Checklist, comingSoon = true),
    DrawerEntry(Destinations.NOTES, "Bloco de notas", Icons.Default.EditNote, comingSoon = true),
    DrawerEntry(Destinations.GOAL, "Meta da feira", Icons.Default.Flag, sectionTitle = "Configurações"),
    DrawerEntry(Destinations.SETTINGS, "Configurações do app", Icons.Default.Settings)
)

@Composable
fun AppRoot(viewModel: AppViewModel = hiltViewModel()) {
    val showWelcome by viewModel.showWelcome.collectAsStateWithLifecycle()
    val loaded = showWelcome != null

    val isFirstTime = remember(loaded) { showWelcome == true }
    val feiraName by viewModel.currentFeiraName.collectAsStateWithLifecycle()

    if (loaded) AppNavHost(isFirstTime = isFirstTime, feiraName = feiraName) else GradientBackground { }
}
@Composable
private fun AppNavHost(isFirstTime: Boolean, feiraName: String?) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val onTab = currentRoute in tabs

    val openDrawer = remember<() -> Unit>(scope, drawerState) { { scope.launch { drawerState.open() } } }

    // botão voltar do celular fecha o menu antes de sair da tela
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    fun goToTab(index: Int) {
        nav.navigate(tabs[index]) {
            popUpTo(Destinations.SUMMARY) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        // o gesto de arrastar da borda só vale nas 4 abas, para não atrapalhar as outras telas
        gesturesEnabled = onTab || drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
                AppDrawerContent(
                    feiraName = feiraName,
                    entries = drawerEntries,
                    selectedRoute = currentRoute,
                    onSelect = { entry ->
                        scope.launch { drawerState.close() }
                        if (currentRoute != entry.route) {
                            nav.navigate(entry.route) { launchSingleTop = true }
                        }
                    }
                )
            }
        }
    ) {
        CompositionLocalProvider(LocalOpenDrawer provides openDrawer) {
            NavHost(
                navController = nav,
                startDestination = Destinations.WELCOME,
                modifier = Modifier.background(appBackgroundBrush()),
                enterTransition = {
                    fadeIn(tween(210, delayMillis = 90)) +
                            scaleIn(tween(210, delayMillis = 90), initialScale = 0.96f)
                },
                exitTransition = { fadeOut(tween(90)) },
                popEnterTransition = {
                    fadeIn(tween(210, delayMillis = 90)) +
                            scaleIn(tween(210, delayMillis = 90), initialScale = 0.96f)
                },
                popExitTransition = { fadeOut(tween(90)) }
            ) {

                composable(Destinations.WELCOME) {
                    WelcomeRoute(
                        isFirstTime = isFirstTime,
                        onFinished = {
                            nav.navigate(Destinations.SUMMARY) {
                                popUpTo(Destinations.WELCOME) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Destinations.SUMMARY) {
                    TabScaffold(index = 0, onSelect = ::goToTab) { modifier ->
                        SummaryRoute(
                            onOpenFeiras = { nav.navigate(Destinations.FEIRAS) },
                            onOpenGoal = { nav.navigate(Destinations.GOAL) },
                            onOpenReport = { nav.navigate(Destinations.REPORT) },
                            onOpenSettings = { nav.navigate(Destinations.SETTINGS) },
                            modifier = modifier
                        )
                    }
                }

                composable(Destinations.SELL) {
                    TabScaffold(index = 1, onSelect = ::goToTab) { modifier ->
                        SellRoute(modifier = modifier)
                    }
                }

                composable(Destinations.PRODUCTS) {
                    TabScaffold(index = 2, onSelect = ::goToTab) { modifier ->
                        ProductsRoute(
                            onAdd = { nav.navigate(Destinations.productForm()) },
                            onEdit = { id -> nav.navigate(Destinations.productForm(id)) },
                            modifier = modifier
                        )
                    }
                }

                composable(Destinations.EXPENSES) {
                    TabScaffold(index = 3, onSelect = ::goToTab) { modifier ->
                        ExpensesRoute(modifier = modifier)
                    }
                }

                composable(Destinations.FEIRAS) {
                    GradientBackground { modifier -> FeirasRoute(onBack = back, modifier = modifier) }
                }

                composable(Destinations.GOAL) {
                    GradientBackground { modifier -> GoalSettingsRoute(onBack = back, modifier = modifier) }
                }

                composable(Destinations.SETTINGS) {
                    GradientBackground { modifier -> SettingsRoute(onBack = back, modifier = modifier) }
                }

                composable(Destinations.REPORT) {
                    GradientBackground { modifier -> ReportRoute(onBack = back, modifier = modifier) }
                }

                composable(
                    route = Destinations.PRODUCT_FORM,
                    arguments = listOf(
                        navArgument("productId") {
                            type = NavType.LongType
                            defaultValue = 0L
                        }
                    )
                ) {
                    GradientBackground { modifier -> ProductFormRoute(onBack = back, modifier = modifier) }
                }

                // ---------- Menu lateral (telas preenchidas nas próximas etapas) ----------
                composable(Destinations.INSIGHTS) {
                    GradientBackground { modifier ->
                        ComingSoonScreen(
                            title = "Relatórios detalhados",
                            icon = Icons.Default.Insights,
                            description = "Análises que não cabem no Resumo, com gráficos, para você decidir o que levar e onde vender.",
                            features = listOf(
                                "Faturamento e lucro por categoria",
                                "Em qual local você mais vende e lucra",
                                "Comparação entre as feiras encerradas",
                                "Produtos campeões e produtos encalhados",
                                "O que sobrou e quanto faltou para vender tudo"
                            ),
                            onBack = back,
                            modifier = modifier
                        )
                    }
                }

                composable(Destinations.ORDERS) {
                    GradientBackground { modifier ->
                        ComingSoonScreen(
                            title = "Encomendas",
                            icon = Icons.Default.Checklist,
                            description = "Anote pedidos de clientes e acompanhe até a venda.",
                            features = listOf(
                                "Nome do cliente e de onde ele é (bazar, escola, família...)",
                                "Produtos e quantidades de cada pedido",
                                "Data em que o cliente vai pagar",
                                "Check de vendido, que já registra a venda na feira"
                            ),
                            onBack = back,
                            modifier = modifier
                        )
                    }
                }

                composable(Destinations.NOTES) {
                    GradientBackground { modifier ->
                        ComingSoonScreen(
                            title = "Bloco de notas",
                            icon = Icons.Default.EditNote,
                            description = "Um lugar para as suas anotações da feira.",
                            features = listOf(
                                "Criar, editar e apagar notas",
                                "Fixar as notas mais importantes no topo",
                                "Buscar pelo texto"
                            ),
                            onBack = back,
                            modifier = modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabScaffold(
    index: Int,
    onSelect: (Int) -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    CaixaScaffold(selectedIndex = index, onSelect = onSelect) { padding ->
        content(Modifier.padding(padding))
    }
}

@Composable
private fun GradientBackground(content: @Composable (Modifier) -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(appBackgroundBrush())
    ) {
        content(Modifier.navigationBarsPadding())
    }
}

@Composable
private fun WelcomeRoute(
    isFirstTime: Boolean,
    onFinished: () -> Unit,
    viewModel: WelcomeViewModel = hiltViewModel()
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    var finished by remember { mutableStateOf(false) }

    // garante que a navegação só aconteça uma vez
    val finish = {
        if (!finished) {
            finished = true
            currentOnFinished()
        }
    }

    // 1ª vez: a ViewModel cria a feira e avisa quando terminou
    LaunchedEffect(viewModel) { viewModel.done.collect { finish() } }

    // Próximas vezes: fica 3 segundos e entra sozinho
    LaunchedEffect(isFirstTime) {
        if (!isFirstTime) {
            delay(3_000)
            finish()
        }
    }

    WelcomeScreen(
        showNameField = isFirstTime,
        onStart = { name ->
            if (isFirstTime) viewModel.onStart(name)  // 1ª vez: cria a feira
            else finish()                             // depois: o botão pula a espera
        }
    )
}