package com.example.caixadafeirinha.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.caixadafeirinha.presentation.components.CaixaScaffold
import com.example.caixadafeirinha.presentation.navigation.WelcomeRoute
import com.example.caixadafeirinha.presentation.navigation.viewModels.AppViewModel
import com.example.caixadafeirinha.presentation.navigation.viewModels.WelcomeViewModel
import com.example.caixadafeirinha.presentation.screens.WelcomeScreen
import com.example.caixadafeirinha.ui.theme.appBackgroundBrush
import kotlinx.coroutines.delay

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

@Composable
fun AppRoot(viewModel: AppViewModel = hiltViewModel()) {
    val showWelcome by viewModel.showWelcome.collectAsStateWithLifecycle()
    val loaded = showWelcome != null

    val isFirstTime = remember(loaded) { showWelcome == true }

    if (loaded) AppNavHost(isFirstTime = isFirstTime) else GradientBackground { }
}
@Composable
private fun AppNavHost(isFirstTime: Boolean) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }

    fun goToTab(index: Int) {
        nav.navigate(tabs[index]) {
            popUpTo(Destinations.SUMMARY) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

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