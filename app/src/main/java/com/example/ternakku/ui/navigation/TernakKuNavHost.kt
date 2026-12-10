// [NAVIGATION-GRAPH] Controls screen navigation, Auth Gate (auto-redirect on login/logout/session expiry), and ViewModel creation.
// KEYWORDS: navigation, navhost, auth-gate, session, viewmodel-factory, savedstatehandle
package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.di.AppContainer
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.LoginViewModel
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.auth.RegisterViewModel
import com.example.ternakku.ui.hewan.HewanDetailScreen
import com.example.ternakku.ui.hewan.HewanDetailViewModel
import com.example.ternakku.ui.hewan.HewanFormScreen
import com.example.ternakku.ui.hewan.HewanFormViewModel
import com.example.ternakku.ui.hewan.HewanListScreen
import com.example.ternakku.ui.hewan.HewanListViewModel

@Composable
fun TernakKuNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val session by container.authRepository.sessionFlow.collectAsStateWithLifecycle()
    val sessionExpiredMessage by container.authRepository.sessionExpiredMessageFlow.collectAsStateWithLifecycle()
    var loginInfoBanner by rememberSaveable { mutableStateOf<String?>(null) }

    // Choose initial screen based on whether a valid saved JWT token already exists.
    val startDestination = remember {
        if (container.sessionStorage.getValidToken() != null) {
            Routes.HEWAN_LIST
        } else {
            Routes.LOGIN
        }
    }

    // Show banner on LoginScreen whenever session expires (e.g. 401/403 from backend).
    LaunchedEffect(sessionExpiredMessage) {
        if (!sessionExpiredMessage.isNullOrBlank()) {
            loginInfoBanner = sessionExpiredMessage
            container.authRepository.consumeSessionExpiredMessage()
        }
    }

    // [AUTH-GATE] Automatically navigates to LOGIN when session becomes null, or to HEWAN_LIST after login.
    LaunchedEffect(session) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (session == null) {
            if (currentRoute != null && currentRoute != Routes.LOGIN && currentRoute != Routes.REGISTER) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            if (currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER) {
                loginInfoBanner = null
                navController.navigate(Routes.HEWAN_LIST) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModel.provideFactory(container.authRepository)
            )
            LoginScreen(
                viewModel = loginViewModel,
                infoBannerMessage = loginInfoBanner,
                onDismissInfoBanner = { loginInfoBanner = null },
                onNavigateToRegister = {
                    loginInfoBanner = null
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            val registerViewModel: RegisterViewModel = viewModel(
                factory = RegisterViewModel.provideFactory(container.authRepository)
            )
            RegisterScreen(
                viewModel = registerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = { successMessage ->
                    loginInfoBanner = successMessage
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.HEWAN_LIST) { backStackEntry ->
            val listViewModel: HewanListViewModel = viewModel(
                factory = HewanListViewModel.provideFactory(
                    hewanRepository = container.hewanRepository,
                    authRepository = container.authRepository
                )
            )

            val shouldRefresh by backStackEntry.savedStateHandle
                .getStateFlow(Routes.RESULT_REFRESH, false)
                .collectAsStateWithLifecycle()
            val resultMessage by backStackEntry.savedStateHandle
                .getStateFlow<String?>(Routes.RESULT_MESSAGE, null)
                .collectAsStateWithLifecycle()

            LaunchedEffect(shouldRefresh, resultMessage) {
                if (shouldRefresh) {
                    backStackEntry.savedStateHandle[Routes.RESULT_REFRESH] = false
                    listViewModel.loadHewan(isRefresh = true)
                }
                val msg = resultMessage
                if (!msg.isNullOrBlank()) {
                    backStackEntry.savedStateHandle[Routes.RESULT_MESSAGE] = null
                    listViewModel.showActionMessage(msg)
                }
            }

            HewanListScreen(
                viewModel = listViewModel,
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Routes.hewanDetail(hewanId))
                },
                onNavigateToCreate = {
                    navController.navigate(Routes.HEWAN_CREATE)
                },
                onNavigateToEdit = { hewanId ->
                    navController.navigate(Routes.hewanEdit(hewanId))
                }
            )
        }

        composable(
            route = Routes.HEWAN_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: return@composable
            val detailViewModel: HewanDetailViewModel = viewModel(
                factory = HewanDetailViewModel.provideFactory(
                    hewanId = hewanId,
                    hewanRepository = container.hewanRepository
                )
            )

            val shouldRefreshDetail by backStackEntry.savedStateHandle
                .getStateFlow(Routes.RESULT_REFRESH, false)
                .collectAsStateWithLifecycle()

            LaunchedEffect(shouldRefreshDetail) {
                if (shouldRefreshDetail) {
                    backStackEntry.savedStateHandle[Routes.RESULT_REFRESH] = false
                    detailViewModel.loadDetail()
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        Routes.RESULT_REFRESH,
                        true
                    )
                }
            }

            HewanDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        Routes.RESULT_REFRESH,
                        true
                    )
                    navController.popBackStack()
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Routes.hewanEdit(id))
                },
                onDeleted = { message ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(Routes.RESULT_REFRESH, true)
                        set(Routes.RESULT_MESSAGE, message)
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.HEWAN_CREATE) {
            val formViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.provideFactory(
                    hewanId = null,
                    hewanRepository = container.hewanRepository
                )
            )
            HewanFormScreen(
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSaved = { message ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(Routes.RESULT_REFRESH, true)
                        set(Routes.RESULT_MESSAGE, message)
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.HEWAN_EDIT,
            arguments = listOf(navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: return@composable
            val formViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.provideFactory(
                    hewanId = hewanId,
                    hewanRepository = container.hewanRepository
                )
            )
            HewanFormScreen(
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSaved = { message ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(Routes.RESULT_REFRESH, true)
                        set(Routes.RESULT_MESSAGE, message)
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}
