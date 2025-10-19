package com.example.musicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.musicapp.ui.screens.DetailScreen
import com.example.musicapp.ui.screens.HomeScreen
import com.example.musicapp.ui.theme.MusicAppTheme
import com.google.gson.Gson

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusicAppTheme {
                AppNavHost()
            }
        }
    }
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(onAlbumClick = { album ->
                val json = Gson().toJson(mapOf("id" to album.id))
                navController.navigate("detail/${java.net.URLEncoder.encode(json, "utf-8")}")
            })
        }

        composable(
            route = "detail/{albumJson}",
            arguments = listOf(
                navArgument("albumJson") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("albumJson") ?: "{}"
            val decoded = java.net.URLDecoder.decode(json, "utf-8")
            val map = Gson().fromJson(decoded, Map::class.java)
            val idFloat = (map["id"] as? Double) ?: (map["id"] as? Float)?.toDouble()
            val id = idFloat?.toInt() ?: 0
            DetailScreen(albumId = id, onBack = { navController.popBackStack() })
        }
    }
}
