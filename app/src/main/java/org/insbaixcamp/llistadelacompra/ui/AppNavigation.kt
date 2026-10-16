package org.insbaixcamp.llistadelacompra.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.insbaixcamp.llistadelacompra.ui.auth.AuthScreen
import org.insbaixcamp.llistadelacompra.ui.auth.AuthViewModel
import org.insbaixcamp.llistadelacompra.ui.detail.ListDetailScreen
import org.insbaixcamp.llistadelacompra.ui.detail.ListDetailViewModel
import org.insbaixcamp.llistadelacompra.ui.lists.ListsScreen
import org.insbaixcamp.llistadelacompra.ui.lists.ListsViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppRoot() {
    val authViewModel: AuthViewModel = viewModel()
    if (authViewModel.isLoggedIn) {
        AppNavigation(onLogout = { authViewModel.signOut() })
    } else {
        AuthScreen(authViewModel)
    }
}

@Composable
private fun AppNavigation(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val userName = remember {
        val user = FirebaseAuth.getInstance().currentUser
        user?.displayName?.takeIf { it.isNotBlank() } ?: user?.email.orEmpty()
    }

    NavHost(navController = navController, startDestination = "lists") {
        composable("lists") {
            val viewModel: ListsViewModel = viewModel()
            ListsScreen(
                viewModel = viewModel,
                userName = userName,
                onOpenList = { listId -> navController.navigate("list/$listId") },
                onLogout = onLogout,
            )
        }
        composable("list/{listId}") { backStackEntry ->
            val listId = backStackEntry.arguments?.getString("listId").orEmpty()
            val viewModel: ListDetailViewModel =
                viewModel(factory = ListDetailViewModel.Factory(listId))
            ListDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
