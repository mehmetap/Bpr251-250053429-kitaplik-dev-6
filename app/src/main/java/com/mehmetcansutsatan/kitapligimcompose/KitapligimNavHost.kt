package com.mehmetcansutsatan.kitapligimcompose

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mehmetcansutsatan.kitapligimcompose.ekranlar.DetayEkrani
import com.mehmetcansutsatan.kitapligimcompose.ekranlar.EkleEkrani
import com.mehmetcansutsatan.kitapligimcompose.ekranlar.KitapBulEkrani
import com.mehmetcansutsatan.kitapligimcompose.ekranlar.ListeEkrani

@Composable
fun KitapligimNavHost() {
    val navController = rememberNavController()
    val viewModel: KitapViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = ListeRota
    ) {
        composable<ListeRota> {
            ListeEkrani(
                viewModel = viewModel,
                onKitapClick = { kitapId ->
                    navController.navigate(DetayRota(kitapId))
                },
                onEkleClick = {
                    navController.navigate(EkleRota)
                },
                onKitapBulClick = {
                    navController.navigate(KitapBulRota)
                }
            )
        }

        composable<DetayRota> { backStackEntry ->
            val detayRota = backStackEntry.toRoute<DetayRota>()
            DetayEkrani(
                kitapId = detayRota.kitapId,
                viewModel = viewModel,
                onGeriDon = {
                    navController.popBackStack()
                }
            )
        }

        composable<EkleRota> {
            EkleEkrani(
                viewModel = viewModel,
                onKitapEklendi = { yeniId ->
                    navController.navigate(DetayRota(yeniId)) {
                        popUpTo<EkleRota> { inclusive = true }
                    }
                },
                onGeriDon = {
                    navController.popBackStack()
                }
            )
        }

        composable<KitapBulRota> {
            KitapBulEkrani(
                viewModel = viewModel,
                onKitapSecildi = { kitapId ->
                    navController.navigate(DetayRota(kitapId)) {
                        popUpTo<KitapBulRota> { inclusive = true }
                    }
                },
                onGeriDon = {
                    navController.popBackStack()
                }
            )
        }
    }
}
