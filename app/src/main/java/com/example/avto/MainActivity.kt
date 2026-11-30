package com.example.avto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.autosalon.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent { AutoTheme { AppNav() } }
    }
}

private val topRoutes = listOf("home", "sales", "clients", "employees", "dictionaries")

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()
    val idArg = listOf(navArgument("id") { type = NavType.IntType })
    val saleArgs = listOf(
        navArgument("id") { type = NavType.IntType },
        navArgument("component") { type = NavType.IntType; defaultValue = 0 }
    )
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        containerColor = Bg, contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (route != null && route in topRoutes) BottomNav(route) { r ->
                // «Каталог» — корень: возвращаемся к нему; остальные вкладки открываем поверх
                if (r == "home") nav.popBackStack("home", inclusive = false)
                else nav.navigate(r) { popUpTo("home"); launchSingleTop = true }
            }
        }
    ) { pad ->
        NavHost(
            nav, startDestination = "welcome", modifier = Modifier.padding(pad),
            enterTransition = { fadeIn(tween(220)) }, exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(220)) }, popExitTransition = { fadeOut(tween(160)) }
        ) {
            composable("welcome") { WelcomeScreen { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } } }
            composable("home") { CatalogScreen(vm, nav) }
            composable("car/{id}", idArg) { CarDetailScreen(vm, nav, it.arguments?.getInt("id") ?: 0) }
            composable("sales") { SalesScreen(vm, nav) }
            composable("sale_edit/{id}?component={component}", saleArgs) {
                SaleFormScreen(vm, nav, it.arguments?.getInt("id") ?: 0, it.arguments?.getInt("component") ?: 0)
            }
            composable("clients") { ClientsScreen(vm, nav) }
            composable("client_edit/{id}", idArg) { ClientFormScreen(vm, nav, it.arguments?.getInt("id") ?: 0) }
            composable("employees") { EmployeesScreen(vm, nav) }
            composable("employee_edit/{id}", idArg) { EmployeeFormScreen(vm, nav, it.arguments?.getInt("id") ?: 0) }
            composable("dictionaries") { DictionariesScreen(vm, nav) }
            composable("brand_edit/{id}", idArg) { BrandFormScreen(vm, nav, it.arguments?.getInt("id") ?: 0) }
            composable("model_edit/{id}", idArg) { ModelFormScreen(vm, nav, it.arguments?.getInt("id") ?: 0) }
            composable("component_edit/{id}", idArg) { ComponentFormScreen(vm, nav, it.arguments?.getInt("id") ?: 0) }
        }
    }
}
