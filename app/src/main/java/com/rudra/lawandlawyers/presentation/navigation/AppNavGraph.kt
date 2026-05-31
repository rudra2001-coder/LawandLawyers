package com.rudra.lawandlawyers.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rudra.lawandlawyers.presentation.ui.screens.analytics.AnalyticsScreen
import com.rudra.lawandlawyers.presentation.ui.screens.caseregister.CaseRegisterScreen
import com.rudra.lawandlawyers.presentation.ui.screens.cases.CaseDetailScreen
import com.rudra.lawandlawyers.presentation.ui.screens.cases.CaseDetailViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.cases.CaseListScreen
import com.rudra.lawandlawyers.presentation.ui.screens.cases.CaseListViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.dashboard.DashboardScreen
import com.rudra.lawandlawyers.presentation.ui.screens.dashboard.DashboardViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.group.GroupDetailScreen
import com.rudra.lawandlawyers.presentation.ui.screens.group.GroupListScreen
import com.rudra.lawandlawyers.presentation.ui.screens.group.GroupViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.hearing.HearingDetailScreen
import com.rudra.lawandlawyers.presentation.ui.screens.hearing.HearingListScreen
import com.rudra.lawandlawyers.presentation.ui.screens.hearing.HearingViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.procedure.ProcedureBuilderScreen
import com.rudra.lawandlawyers.presentation.ui.screens.procedure.ProcedureViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.section.SectionDetailScreen
import com.rudra.lawandlawyers.presentation.ui.screens.section.SectionListScreen
import com.rudra.lawandlawyers.presentation.ui.screens.section.SectionViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.settings.SettingsScreen
import com.rudra.lawandlawyers.presentation.ui.screens.settings.SettingsViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    dashboardViewModel: DashboardViewModel,
    caseListViewModel: CaseListViewModel,
    caseDetailViewModel: CaseDetailViewModel,
    hearingViewModel: HearingViewModel,
    sectionViewModel: SectionViewModel,
    groupViewModel: GroupViewModel,
    procedureViewModel: ProcedureViewModel,
    settingsViewModel: SettingsViewModel
) {
    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                onCaseClick = { navController.navigate(Screen.CaseDetail.createRoute(it)) },
                onHearingClick = { navController.navigate(Screen.HearingDetail.createRoute(it)) }
            )
        }

        composable(Screen.CaseList.route) {
            CaseListScreen(
                viewModel = caseListViewModel,
                onCaseClick = { navController.navigate(Screen.CaseDetail.createRoute(it)) },
                onAddCase = { navController.navigate(Screen.CaseRegister.route) }
            )
        }

        composable(
            Screen.CaseDetail.route,
            arguments = listOf(navArgument("caseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getLong("caseId") ?: return@composable
            CaseDetailScreen(
                caseId = caseId,
                viewModel = caseDetailViewModel,
                onBack = { navController.popBackStack() },
                onEditProcedure = {
                    navController.navigate(
                        Screen.ProcedureBuilder.createRoute(
                            "CASE",
                            caseId
                        )
                    )
                }
            )
        }

        composable(Screen.CaseRegister.route) {
            CaseRegisterScreen(
                viewModel = caseDetailViewModel,
                onBack = { navController.popBackStack() },
                onCaseCreated = {
                    navController.navigate(Screen.CaseDetail.createRoute(it)) {
                        popUpTo(
                            Screen.CaseList.route
                        )
                    }
                }
            )
        }

        composable(Screen.HearingList.route) {
            HearingListScreen(
                viewModel = hearingViewModel,
                onHearingClick = { navController.navigate(Screen.HearingDetail.createRoute(it)) }
            )
        }

        composable(
            Screen.HearingDetail.route,
            arguments = listOf(navArgument("hearingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val hearingId = backStackEntry.arguments?.getLong("hearingId") ?: return@composable
            HearingDetailScreen(
                hearingId = hearingId,
                viewModel = hearingViewModel,
                onBack = { navController.popBackStack() })
        }

        composable(Screen.SectionList.route) {
            SectionListScreen(
                viewModel = sectionViewModel,
                onSectionClick = { navController.navigate(Screen.SectionDetail.createRoute(it)) },
                onAddSection = { /* handled in screen */ }
            )
        }

        composable(
            Screen.SectionDetail.route,
            arguments = listOf(navArgument("sectionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sectionId = backStackEntry.arguments?.getLong("sectionId") ?: return@composable
            SectionDetailScreen(
                sectionId = sectionId,
                viewModel = sectionViewModel,
                groupViewModel = groupViewModel,
                onBack = { navController.popBackStack() },
                onEditProcedure = {
                    navController.navigate(
                        Screen.ProcedureBuilder.createRoute(
                            "SECTION",
                            sectionId
                        )
                    )
                }
            )
        }

        composable(Screen.GroupList.route) {
            GroupListScreen(
                viewModel = groupViewModel,
                onGroupClick = { navController.navigate(Screen.GroupDetail.createRoute(it)) }
            )
        }

        composable(
            Screen.GroupDetail.route,
            arguments = listOf(navArgument("groupId") { type = NavType.LongType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getLong("groupId") ?: return@composable
            GroupDetailScreen(
                groupId = groupId,
                viewModel = groupViewModel,
                sectionViewModel = sectionViewModel,
                onBack = { navController.popBackStack() },
                onEditProcedure = {
                    navController.navigate(
                        Screen.ProcedureBuilder.createRoute(
                            "GROUP",
                            groupId
                        )
                    )
                }
            )
        }

        composable(
            Screen.ProcedureBuilder.route,
            arguments = listOf(
                navArgument("ownerType") { type = NavType.StringType },
                navArgument("ownerId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val ownerType = backStackEntry.arguments?.getString("ownerType") ?: return@composable
            val ownerId = backStackEntry.arguments?.getLong("ownerId") ?: return@composable
            ProcedureBuilderScreen(
                ownerType = ownerType,
                ownerId = ownerId,
                viewModel = procedureViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen()
        }

        composable(Screen.Settings.route) {
            SettingsScreen(viewModel = settingsViewModel)
        }
    }
}
