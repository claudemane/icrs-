package com.example.icrs

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.icrs.recommendations.RecommendationsScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface {
                    val navController: NavHostController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Recommendations.route
                    ) {
                        composable(
                            route = Screen.Recommendations.route,
                            deepLinks = listOf(
                                navDeepLink {
                                    uriPattern = "icrs://course/{courseId}"
                                },
                                navDeepLink {
                                    uriPattern = "https://icrs.example.com/course/{courseId}"
                                }
                            ),
                            arguments = listOf(
                                navArgument("courseId") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) {
                            RecommendationsScreen()
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
    }
}

sealed class Screen(val route: String) {
    data object Recommendations : Screen("recommendations?courseId={courseId}")
}
