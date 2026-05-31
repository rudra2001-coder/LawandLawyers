package com.rudra.lawandlawyers.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object CaseList : Screen("caseList", "Cases", Icons.Default.Description)
    data object CaseDetail : Screen("caseDetail/{caseId}", "Case Detail") {
        fun createRoute(caseId: Long) = "caseDetail/$caseId"
    }
    data object CaseRegister : Screen("caseRegister", "Register Case")
    data object HearingList : Screen("hearingList", "Hearings", Icons.Default.CalendarMonth)
    data object HearingDetail : Screen("hearingDetail/{hearingId}", "Hearing Detail") {
        fun createRoute(hearingId: Long) = "hearingDetail/$hearingId"
    }
    data object SectionList : Screen("sectionList", "Sections", Icons.Default.Groups)
    data object SectionDetail : Screen("sectionDetail/{sectionId}", "Section Detail") {
        fun createRoute(sectionId: Long) = "sectionDetail/$sectionId"
    }
    data object GroupList : Screen("groupList", "Groups")
    data object GroupDetail : Screen("groupDetail/{groupId}", "Group Detail") {
        fun createRoute(groupId: Long) = "groupDetail/$groupId"
    }
    data object ProcedureBuilder : Screen("procedureBuilder/{ownerType}/{ownerId}", "Procedure Builder") {
        fun createRoute(ownerType: String, ownerId: Long) = "procedureBuilder/$ownerType/$ownerId"
    }
    data object Analytics : Screen("analytics", "Analytics", Icons.Default.Analytics)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)

    companion object {
        val bottomNavItems = listOf(Dashboard, CaseList, HearingList, SectionList, Analytics, Settings)
    }
}
