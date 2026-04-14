package com.wojciechadamski.walkfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wojciechadamski.walkfinder.screens.HomeScreen
import com.wojciechadamski.walkfinder.screens.MapScreen
import com.wojciechadamski.walkfinder.ui.theme.WalkFinderTheme
import androidx.navigation.NavType
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WalkFinderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Kontroler nawigacji zarządza przechodzeniem między ekranami
                    val navController = rememberNavController()

                    // NavHost definiuje mapę ekranów w aplikacji
                    // NavHost definiuje mapę ekranów w aplikacji
                    NavHost(navController = navController, startDestination = "home") {

                        composable("home") {
                            HomeScreen(
                                onNavigateToMap = { distance ->
                                    // Doklejamy dystans do "adresu URL"
                                    navController.navigate("map/$distance")
                                }
                            )
                        }

                        // Ekran 2: Mapa (teraz zadeklarowana z parametrem {distance})
                        composable(
                            route = "map/{distance}",
                            arguments = listOf(navArgument("distance") { type = NavType.FloatType })
                        ) { backStackEntry ->
                            // Wyciągamy przesłany dystans (lub ustawiamy 4.0 jako bezpieczny domyślny)
                            val passedDistance = backStackEntry.arguments?.getFloat("distance")?.toDouble() ?: 4.0

                            MapScreen(
                                distanceKm = passedDistance,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}