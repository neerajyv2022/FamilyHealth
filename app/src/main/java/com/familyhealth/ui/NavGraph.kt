package com.familyhealth.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.familyhealth.ui.auth.JoinHouseholdScreen
import com.familyhealth.ui.auth.LoginScreen
import com.familyhealth.ui.auth.OnboardingScreen
import com.familyhealth.ui.dashboard.DashboardScreen
import com.familyhealth.ui.entry.bp.BpEntryScreen
import com.familyhealth.ui.entry.glucose.GlucoseEntryScreen
import com.familyhealth.ui.history.ReadingHistoryScreen
import com.familyhealth.ui.landing.LandingScreen
import com.familyhealth.ui.settings.InviteScreen
import com.familyhealth.ui.subjects.SubjectFormScreen
import com.familyhealth.ui.subjects.SubjectListScreen
import com.familyhealth.ui.trends.TrendsScreen
import com.google.firebase.auth.FirebaseAuth

sealed class Screen(val route: String) {
    object Landing       : Screen("landing")
    object Bootstrap     : Screen("bootstrap")
    object Login         : Screen("login")
    object Onboarding    : Screen("onboarding")
    object JoinHousehold : Screen("join-household")
    object Dashboard     : Screen("dashboard")
    object SubjectList   : Screen("subjects")
    object SubjectForm   : Screen("subjects/form?id={id}") {
        fun withId(id: String?) = if (id != null) "subjects/form?id=$id" else "subjects/form"
    }
    object BpEntry       : Screen("entry/bp/{subjectId}") {
        fun withSubject(id: String) = "entry/bp/$id"
    }
    object GlucoseEntry  : Screen("entry/glucose/{subjectId}") {
        fun withSubject(id: String) = "entry/glucose/$id"
    }
    object Trends        : Screen("trends/{subjectId}") {
        fun withSubject(id: String) = "trends/$id"
    }
    object ReadingHistory : Screen("history/{subjectId}/{subjectName}") {
        fun withSubject(id: String, name: String) = "history/$id/${name.encode()}"
    }
    object Invite        : Screen("settings/invite")
}

private fun String.encode() = java.net.URLEncoder.encode(this, "UTF-8")
private fun String.decode() = java.net.URLDecoder.decode(this, "UTF-8")

@Composable
fun FamilyHealthNavHost() {
    val nav = rememberNavController()
    val isLoggedIn = FirebaseAuth.getInstance().currentUser != null
    val start = if (isLoggedIn) Screen.Bootstrap.route else Screen.Landing.route

    NavHost(navController = nav, startDestination = start) {

        composable(Screen.Bootstrap.route) {
            BootstrapScreen(
                onReady = { nav.navigate(Screen.Dashboard.route) { popUpTo(0) } },
                onNeedsOnboarding = { nav.navigate(Screen.Onboarding.route) { popUpTo(0) } },
                onSignedOut = { nav.navigate(Screen.Login.route) { popUpTo(0) } },
            )
        }

        composable(Screen.Landing.route) {
            LandingScreen(
                onGetStarted = { nav.navigate(Screen.Login.route) },
                onSignIn = { nav.navigate(Screen.Login.route) },
            )
        }

        composable(
            route = "login?tab={tab}",
            arguments = listOf(navArgument("tab") { defaultValue = "0"; nullable = true }),
        ) { back ->
            val tab = back.arguments?.getString("tab")?.toIntOrNull() ?: 0
            LoginScreen(
                onLoginSuccess = {
                    nav.navigate(Screen.Dashboard.route) { popUpTo(0) }
                },
                onNeedsOnboarding = {
                    nav.navigate(Screen.Onboarding.route) { popUpTo(Screen.Login.route) }
                },
                initialTab = tab,
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onDone = {
                    nav.navigate(Screen.Dashboard.route) { popUpTo(0) }
                },
                onJoinInstead = {
                    nav.navigate(Screen.JoinHousehold.route)
                },
            )
        }

        composable(Screen.JoinHousehold.route) {
            JoinHouseholdScreen(
                onDone = {
                    nav.navigate(Screen.Dashboard.route) { popUpTo(0) }
                },
                onBack = { nav.popBackStack() },
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onSignInAgain = { nav.navigate(Screen.Login.route) { popUpTo(0) } },
                onManageMembers = { nav.navigate(Screen.SubjectList.route) },
                onAddSubject = { nav.navigate(Screen.SubjectForm.withId(null)) },
                onLogBp = { id -> nav.navigate(Screen.BpEntry.withSubject(id)) },
                onLogGlucose = { id -> nav.navigate(Screen.GlucoseEntry.withSubject(id)) },
                onViewTrends = { id -> nav.navigate(Screen.Trends.withSubject(id)) },
                onViewHistory = { id, name ->
                    nav.navigate("history/$id/${name.encode()}")
                },
                onInvite = { nav.navigate(Screen.Invite.route) },
            )
        }

        composable(Screen.SubjectList.route) {
            SubjectListScreen(
                onAddSubject = { nav.navigate(Screen.SubjectForm.withId(null)) },
                onEditSubject = { id -> nav.navigate(Screen.SubjectForm.withId(id)) },
                onSelectSubject = { id -> nav.navigate(Screen.BpEntry.withSubject(id)) },
                onViewTrends = { id -> nav.navigate(Screen.Trends.withSubject(id)) },
            )
        }

        composable(
            route = "subjects/form?id={id}",
            arguments = listOf(navArgument("id") { nullable = true; defaultValue = null }),
        ) { back ->
            SubjectFormScreen(
                subjectId = back.arguments?.getString("id"),
                onDone = { nav.popBackStack() },
            )
        }

        composable(
            route = Screen.BpEntry.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
        ) { back ->
            BpEntryScreen(
                subjectId = back.arguments!!.getString("subjectId")!!,
                onSaved = { nav.popBackStack() },
                onGlucose = { id -> nav.navigate(Screen.GlucoseEntry.withSubject(id)) },
            )
        }

        composable(
            route = Screen.GlucoseEntry.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
        ) { back ->
            GlucoseEntryScreen(
                subjectId = back.arguments!!.getString("subjectId")!!,
                onSaved = { nav.popBackStack() },
            )
        }

        composable(
            route = Screen.Trends.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
        ) { back ->
            TrendsScreen(
                subjectId = back.arguments!!.getString("subjectId")!!,
                onBack = { nav.popBackStack() },
            )
        }

        composable(
            route = "history/{subjectId}/{subjectName}",
            arguments = listOf(
                navArgument("subjectId") { type = NavType.StringType },
                navArgument("subjectName") { type = NavType.StringType },
            ),
        ) { back ->
            val subjectId = back.arguments!!.getString("subjectId")!!
            ReadingHistoryScreen(
                subjectId = subjectId,
                subjectName = back.arguments!!.getString("subjectName")!!.decode(),
                onBack = { nav.popBackStack() },
                onLogBp = { nav.navigate(Screen.BpEntry.withSubject(subjectId)) },
                onLogGlucose = { nav.navigate(Screen.GlucoseEntry.withSubject(subjectId)) },
            )
        }

        composable(Screen.Invite.route) {
            InviteScreen(onBack = { nav.popBackStack() })
        }
    }
}
