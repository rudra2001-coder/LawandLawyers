package com.rudra.lawandlawyers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rudra.lawandlawyers.presentation.navigation.AppNavGraph
import com.rudra.lawandlawyers.presentation.navigation.Screen
import com.rudra.lawandlawyers.presentation.ui.screens.cases.CaseDetailViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.cases.CaseListViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.dashboard.DashboardViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.group.GroupViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.hearing.HearingViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.procedure.ProcedureViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.section.SectionViewModel
import com.rudra.lawandlawyers.presentation.ui.screens.settings.SettingsViewModel
import com.rudra.lawandlawyers.presentation.ui.theme.LawAndLawyersTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LawAndLawyersTheme {
                MainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val dashboardViewModel: DashboardViewModel = hiltViewModel()
    val caseListViewModel: CaseListViewModel = hiltViewModel()
    val caseDetailViewModel: CaseDetailViewModel = hiltViewModel()
    val hearingViewModel: HearingViewModel = hiltViewModel()
    val sectionViewModel: SectionViewModel = hiltViewModel()
    val groupViewModel: GroupViewModel = hiltViewModel()
    val procedureViewModel: ProcedureViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    val showBottomBar = currentRoute in Screen.bottomNavItems.map { it.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    Screen.bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { screen.icon?.let { Icon(it, contentDescription = screen.title) } },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AppNavGraph(
                navController = navController,
                dashboardViewModel = dashboardViewModel,
                caseListViewModel = caseListViewModel,
                caseDetailViewModel = caseDetailViewModel,
                hearingViewModel = hearingViewModel,
                sectionViewModel = sectionViewModel,
                groupViewModel = groupViewModel,
                procedureViewModel = procedureViewModel,
                settingsViewModel = settingsViewModel
            )
        }
    }
}
