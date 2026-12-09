package com.example.ternakku.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.di.AppContainer
import com.example.ternakku.ui.components.LoadingContent
import com.example.ternakku.ui.screens.HewanDetailScreen
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HewanListScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.viewmodel.AuthEvent
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanEvent
import com.example.ternakku.ui.viewmodel.HewanViewModel
import kotlinx.coroutines.launch

/**
 * Grafik navigasi utama TernakKu dengan proteksi sesi JWT dan penanganan global 401/403.
 */
@Composable
fun TernakNavGraph(appContainer: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(appContainer.authRepository)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModel.provideFactory(appContainer.hewanRepository)
    )

    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()

    if (sessionState is SessionState.Loading) {
        LoadingContent(message = "Memeriksa sesi...")
        return
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val startDestination = remember {
        if (sessionState is SessionState.Authenticated) {
            Screen.HewanList.route
        } else {
            Screen.Login.route
        }
    }

    LaunchedEffect(Unit) {
        launch {
            appContainer.sessionManager.unauthorizedEvents.collect { message ->
                hewanViewModel.resetState()
                authViewModel.setLoginInfoMessage(message)
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        launch {
            authViewModel.events.collect { event ->
                when (event) {
                    AuthEvent.LoginSuccess -> {
                        navController.navigate(Screen.HewanList.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }

                    is AuthEvent.RegisterSuccess -> {
                        navController.popBackStack(Screen.Login.route, inclusive = false)
                    }
                }
            }
        }
        launch {
            hewanViewModel.events.collect { event ->
                when (event) {
                    is HewanEvent.ActionSuccess -> {
                        navController.popBackStack()
                        launch { snackbarHostState.showSnackbar(event.message) }
                    }

                    is HewanEvent.Deleted -> {
                        navController.popBackStack(Screen.HewanList.route, inclusive = false)
                        launch { snackbarHostState.showSnackbar(event.message) }
                    }

                    is HewanEvent.ActionError -> {
                        launch { snackbarHostState.showSnackbar(event.message) }
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            val loginState by authViewModel.loginState.collectAsStateWithLifecycle()
            LoginScreen(
                state = loginState,
                onEmailChange = authViewModel::onLoginEmailChange,
                onPasswordChange = authViewModel::onLoginPasswordChange,
                onLoginClick = authViewModel::login,
                onNavigateToRegister = {
                    authViewModel.clearRegisterMessages()
                    navController.navigate(Screen.Register.route)
                },
                onDismissMessages = authViewModel::clearLoginMessages
            )
        }

        composable(Screen.Register.route) {
            val registerState by authViewModel.registerState.collectAsStateWithLifecycle()
            RegisterScreen(
                state = registerState,
                onUsernameChange = authViewModel::onRegisterUsernameChange,
                onEmailChange = authViewModel::onRegisterEmailChange,
                onPasswordChange = authViewModel::onRegisterPasswordChange,
                onRegisterClick = authViewModel::register,
                onNavigateBack = { navController.popBackStack() },
                onDismissError = authViewModel::clearRegisterMessages
            )
        }

        composable(Screen.HewanList.route) {
            val listUiState by hewanViewModel.listUiState.collectAsStateWithLifecycle()
            val filteredList by hewanViewModel.filteredHewanList.collectAsStateWithLifecycle()
            val summary by hewanViewModel.summaryStats.collectAsStateWithLifecycle()
            val searchQuery by hewanViewModel.searchQuery.collectAsStateWithLifecycle()
            val statusFilter by hewanViewModel.statusFilter.collectAsStateWithLifecycle()
            val isRefreshing by hewanViewModel.isRefreshing.collectAsStateWithLifecycle()
            val username = (sessionState as? SessionState.Authenticated)?.session?.username.orEmpty()

            LaunchedEffect(Unit) {
                if (listUiState is UiState.Idle) {
                    hewanViewModel.loadHewanList()
                }
            }

            HewanListScreen(
                username = username,
                listUiState = listUiState,
                filteredHewanList = filteredList,
                summary = summary,
                searchQuery = searchQuery,
                statusFilter = statusFilter,
                isRefreshing = isRefreshing,
                snackbarHostState = snackbarHostState,
                onSearchQueryChange = hewanViewModel::onSearchQueryChange,
                onStatusFilterChange = hewanViewModel::onStatusFilterChange,
                onRefresh = { hewanViewModel.loadHewanList(isRefresh = true) },
                onHewanClick = { id ->
                    navController.navigate(Screen.HewanDetail.createRoute(id))
                },
                onAddClick = {
                    navController.navigate(Screen.HewanForm.createRoute(null))
                },
                onLogoutConfirm = {
                    hewanViewModel.resetState()
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(
                navArgument(Screen.HewanDetail.ARG_HEWAN_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Screen.HewanDetail.ARG_HEWAN_ID) ?: return@composable
            val detailUiState by hewanViewModel.detailUiState.collectAsStateWithLifecycle()
            val isDeleting by hewanViewModel.isDeleting.collectAsStateWithLifecycle()

            HewanDetailScreen(
                hewanId = hewanId,
                detailUiState = detailUiState,
                isDeleting = isDeleting,
                snackbarHostState = snackbarHostState,
                onLoadDetail = { hewanViewModel.loadHewanDetail(hewanId) },
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(Screen.HewanForm.createRoute(id))
                },
                onDeleteConfirm = { id ->
                    hewanViewModel.deleteHewan(id)
                }
            )
        }

        composable(
            route = Screen.HewanForm.route,
            arguments = listOf(
                navArgument(Screen.HewanForm.ARG_HEWAN_ID) {
                    type = NavType.IntType
                    defaultValue = Screen.HewanForm.NO_HEWAN_ID
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt(Screen.HewanForm.ARG_HEWAN_ID)
                ?: Screen.HewanForm.NO_HEWAN_ID
            val editingId = rawId.takeIf { it > 0 }
            val formState by hewanViewModel.formState.collectAsStateWithLifecycle()

            HewanFormScreen(
                hewanId = editingId,
                state = formState,
                onInitForm = {
                    if (editingId == null) {
                        hewanViewModel.prepareCreateForm()
                    } else {
                        hewanViewModel.prepareEditForm(editingId)
                    }
                },
                onNamaChange = hewanViewModel::onFormNamaChange,
                onJenisChange = hewanViewModel::onFormJenisChange,
                onTanggalLahirChange = hewanViewModel::onFormTanggalLahirChange,
                onHargaChange = hewanViewModel::onFormHargaChange,
                onStatusChange = hewanViewModel::onFormStatusChange,
                onSubmitClick = hewanViewModel::submitForm,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
