package com.kardeiro.appdisabler.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kardeiro.appdisabler.ui.screens.apps.AppListScreen
import com.kardeiro.appdisabler.ui.screens.apps.AppListViewModel
import com.kardeiro.appdisabler.ui.screens.detail.AppDetailScreen
import com.kardeiro.appdisabler.ui.screens.home.HomeScreen
import com.kardeiro.appdisabler.ui.screens.picker.AppPickerScreen
import com.kardeiro.appdisabler.ui.screens.profiles.ProfileEditScreen
import com.kardeiro.appdisabler.ui.screens.profiles.ProfileListScreen
import com.kardeiro.appdisabler.ui.screens.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val APP_LIST = "app_list"
    const val APP_DETAIL = "app_detail/{packageName}"
    const val PROFILE_LIST = "profile_list"
    const val PROFILE_EDIT = "profile_edit/{profileId}"
    const val SETTINGS = "settings"
    const val APP_PICKER = "app_picker"

    fun appDetail(packageName: String) = "app_detail/$packageName"
    fun profileEdit(profileId: Long) = "profile_edit/$profileId"
}

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToAppList = { navController.navigate(Routes.APP_LIST) },
                onNavigateToProfiles = { navController.navigate(Routes.PROFILE_LIST) }
            )
        }
        composable(Routes.APP_LIST) { backStackEntry ->
            val listViewModel: AppListViewModel = viewModel()
            androidx.compose.runtime.LaunchedEffect(Unit) {
                backStackEntry.savedStateHandle.getStateFlow("selected_packages", emptyList<String>())
                    .collect { packages ->
                        if (packages.isNotEmpty()) {
                            listViewModel.addApps(packages)
                            backStackEntry.savedStateHandle["selected_packages"] = emptyList<String>()
                        }
                    }
            }
            AppListScreen(
                onNavigateToDetail = { packageName ->
                    navController.navigate(Routes.appDetail(packageName))
                },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToProfiles = { navController.navigate(Routes.PROFILE_LIST) },
                onNavigateToPicker = { navController.navigate(Routes.APP_PICKER) },
                onNavigateBack = { navController.popBackStack() },
                viewModel = listViewModel
            )
        }
        composable(Routes.APP_PICKER) {
            AppPickerScreen(
                onConfirm = { packages ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("selected_packages", ArrayList(packages))
                    navController.popBackStack()
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.APP_DETAIL,
            arguments = listOf(navArgument("packageName") { type = NavType.StringType })
        ) { backStackEntry ->
            val packageName = backStackEntry.arguments?.getString("packageName") ?: ""
            AppDetailScreen(
                packageName = packageName,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.PROFILE_LIST) {
            ProfileListScreen(
                onNavigateToEdit = { profileId ->
                    navController.navigate(Routes.profileEdit(profileId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PROFILE_EDIT,
            arguments = listOf(navArgument("profileId") { type = NavType.LongType })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getLong("profileId") ?: -1L
            ProfileEditScreen(
                profileId = profileId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
