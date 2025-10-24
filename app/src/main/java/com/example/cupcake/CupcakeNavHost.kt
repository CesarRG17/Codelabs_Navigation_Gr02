package com.example.cupcake.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.cupcake.R

@Composable
fun CupcakeNavHost(
    navController: NavHostController,
    viewModel: OrderViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "start",
        modifier = modifier
    ) {
        // Pantalla 1: cantidad
        composable(route = "start") {
            StartOrderScreen(
                quantityOptions = listOf(
                    Pair(R.string.one_cupcake, 1),
                    Pair(R.string.six_cupcakes, 6),
                    Pair(R.string.twelve_cupcakes, 12)
                ),
                onNextButtonClicked = { quantity ->
                    viewModel.setQuantity(quantity)
                    navController.navigate("flavor")
                }
            )
        }

        // Pantalla 2: sabor
        composable(route = "flavor") {
            SelectOptionScreen(
                subtotal = uiState.price,
                options = listOf("Vainilla", "Chocolate", "Red Velvet", "Salted Caramel", "Café"),
                onSelectionChanged = { flavor ->
                    viewModel.setFlavor(flavor)
                },
                onCancelButtonClicked = {
                    viewModel.resetOrder()
                    navController.popBackStack("start", inclusive = false)
                },
                onNextButtonClicked = {
                    navController.navigate("pickup")
                }
            )
        }

        // 🆕 Pantalla 3: fecha de retiro
        composable(route = "pickup") {
            SelectOptionScreen(
                subtotal = uiState.price,
                options = uiState.pickupOptions, // aquí viene de ViewModel
                onSelectionChanged = { date ->
                    viewModel.setDate(date)
                },
                onCancelButtonClicked = {
                    viewModel.resetOrder()
                    navController.popBackStack("start", inclusive = false)
                },
                onNextButtonClicked = {
                    navController.navigate("summary")
                }
            )
        }

        // Pantalla 4: resumen final
        composable(route = "summary") {
            OrderSummaryScreen(
                orderUiState = uiState,
                onCancelButtonClicked = {
                    viewModel.resetOrder()
                    navController.popBackStack("start", inclusive = false)
                }
            )
        }
    }
}
