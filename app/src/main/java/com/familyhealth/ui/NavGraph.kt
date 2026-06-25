package com.familyhealth.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.familyhealth.ui.auth.LoginScreen
import com.familyhealth.ui.entry.bp.BpEntryScreen
import com.familyhealth.ui.entry.glucose.GlucoseEntryScreen
import com.familyhealth.ui.subjects.SubjectFormScreen
import com.familyhealth.ui.subjects.SubjectListScreen
import com.familyhealth.ui.trends.TrendsScreen

sealed class Screen(val route: String) {
    object Login        : Screen("login")
    object SubjectList  : Screen("subjects")
    object SubjectForm  : Screen("subjects/form?id={id}") {
        fun withId(id: String?) = if (id != null) "subjects/form?id=$id" else "subjects/form"
    }
    object BpEntry      : Screen("entry/bp/{subjectId}") {
        fun withSubject(id: String) = "entry/bp/$id"
    }
    object GlucoseEntry : Screen("entry/glucose/{subjectId}") {
        fun withSubject(id: String) = "entry/glucose/$id"
    }
    object Trends       : Screen("trends/{subjectId}") {
        fun withSubject(id: String) = "trends/$id"
    }
}

@Composable
fun FamilyHealthNavHost() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Screen.Login.route) {
        composable(Screen.Login.route) {
            LoginScreen(onLoginSuccess = { nav.navigate(Screen.SubjectList.route) { popUpTo(0) } })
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
    }
}
