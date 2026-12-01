package com.zaidan.quraneasy.feature.rijalalfajr

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable

const val RIJAL_AL_FAJR_ROUTE = "rijal_al_fajr"

fun NavGraphBuilder.rijalAlFajrGraph(navController: NavHostController) {
    composable(RIJAL_AL_FAJR_ROUTE) {
        RijalAlFajrScreen(onBack = { navController.popBackStack() })
    }
}
