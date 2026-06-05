package com.learnforge.android.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.learnforge.android.data.SupabaseProvider
import com.learnforge.android.data.repository.GroupRepository
import com.learnforge.android.data.repository.SessionRepository
import com.learnforge.android.ui.screens.auth.AuthScreen
import com.learnforge.android.ui.screens.auth.AuthViewModel
import com.learnforge.android.ui.screens.detail.SessionDetailScreen
import com.learnforge.android.ui.screens.detail.SessionDetailViewModel
import com.learnforge.android.ui.screens.groups.GroupDetailScreen
import com.learnforge.android.ui.screens.groups.GroupDetailViewModel
import com.learnforge.android.ui.screens.groups.GroupsScreen
import com.learnforge.android.ui.screens.groups.GroupsViewModel
import com.learnforge.android.ui.screens.home.HomeScreen
import com.learnforge.android.ui.screens.home.HomeViewModel
import com.learnforge.android.ui.screens.quiz.QuizScreen
import com.learnforge.android.ui.screens.quiz.QuizViewModel
import com.learnforge.android.ui.screens.review.FlashcardReviewScreen
import com.learnforge.android.ui.screens.review.FlashcardReviewViewModel
import com.learnforge.android.ui.screens.stats.StatsScreen
import com.learnforge.android.ui.screens.stats.StatsViewModel
import com.learnforge.android.ui.theme.Background
import com.learnforge.android.ui.theme.Muted
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Outline
import com.learnforge.android.ui.theme.Primary
import com.learnforge.android.ui.theme.Surface
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import androidx.lifecycle.compose.collectAsStateWithLifecycle

object Routes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val HOME = "home"
    const val STATS = "stats"
    const val GROUPS = "groups"

    const val DETAIL = "detail/{sessionId}"
    const val QUIZ = "quiz/{sessionId}"
    const val REVIEW = "review/{sessionId}"
    const val GROUP_DETAIL = "group/{groupId}"

    fun detail(id: String) = "detail/$id"
    fun quiz(id: String) = "quiz/$id"
    fun review(id: String) = "review/$id"
    fun groupDetail(id: String) = "group/$id"
}

private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Home", Icons.Filled.MenuBook),
    BottomTab(Routes.GROUPS, "Groups", Icons.Filled.Group),
    BottomTab(Routes.STATS, "Stats", Icons.Filled.BarChart),
)

private val bottomBarRoutes = bottomTabs.map { it.route }.toSet()

@Composable
fun LearnForgeNavGraph() {
    val navController = rememberNavController()
    val sessionRepo = remember { SessionRepository() }
    val groupRepo = remember { GroupRepository() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentRouteState by rememberUpdatedState(currentRoute)

    val sessionStatus by SupabaseProvider.client.auth.sessionStatus.collectAsStateWithLifecycle()
    LaunchedEffect(sessionStatus) {
        val route = currentRouteState ?: return@LaunchedEffect
        if (sessionStatus is SessionStatus.Authenticated && route == Routes.AUTH) {
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.AUTH) { inclusive = true }
            }
        }
    }

    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Surface) {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                indicatorColor = Outline,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    repository = sessionRepo,
                    onAuthenticated = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onUnauthenticated = {
                        navController.navigate(Routes.AUTH) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.AUTH) {
                val vm: AuthViewModel = viewModel(factory = factory { AuthViewModel(sessionRepo) })
                AuthScreen(
                    viewModel = vm,
                    onAuthenticated = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.AUTH) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.HOME) {
                val vm: HomeViewModel = viewModel(factory = factory { HomeViewModel(sessionRepo) })
                HomeScreen(
                    viewModel = vm,
                    onSessionClick = { id -> navController.navigate(Routes.detail(id)) },
                    onSignedOut = {
                        navController.navigate(Routes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.STATS) {
                val vm: StatsViewModel = viewModel(factory = factory { StatsViewModel(sessionRepo) })
                StatsScreen(viewModel = vm)
            }

            composable(Routes.GROUPS) {
                val vm: GroupsViewModel = viewModel(factory = factory { GroupsViewModel(groupRepo) })
                GroupsScreen(
                    viewModel = vm,
                    onGroupClick = { id -> navController.navigate(Routes.groupDetail(id)) },
                )
            }

            composable(
                route = Routes.GROUP_DETAIL,
                arguments = listOf(navArgument("groupId") { type = NavType.StringType }),
            ) { entry ->
                val groupId = entry.arguments?.getString("groupId").orEmpty()
                val vm: GroupDetailViewModel = viewModel(
                    factory = factory { GroupDetailViewModel(groupRepo, sessionRepo, groupId) },
                )
                GroupDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSessionClick = { id -> navController.navigate(Routes.detail(id)) },
                )
            }

            sessionComposable(Routes.DETAIL) { id ->
                val vm: SessionDetailViewModel =
                    viewModel(factory = factory { SessionDetailViewModel(sessionRepo, id) })
                SessionDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onTakeQuiz = { navController.navigate(Routes.quiz(id)) },
                    onReviewCards = { navController.navigate(Routes.review(id)) },
                )
            }

            sessionComposable(Routes.QUIZ) { id ->
                val vm: QuizViewModel =
                    viewModel(factory = factory { QuizViewModel(sessionRepo, id) })
                QuizScreen(viewModel = vm, onDone = { navController.popBackStack() })
            }

            sessionComposable(Routes.REVIEW) { id ->
                val vm: FlashcardReviewViewModel =
                    viewModel(factory = factory { FlashcardReviewViewModel(sessionRepo, id) })
                FlashcardReviewScreen(viewModel = vm, onDone = { navController.popBackStack() })
            }
        }
    }
}

private fun NavGraphBuilder.sessionComposable(
    route: String,
    content: @Composable (sessionId: String) -> Unit,
) {
    composable(
        route = route,
        arguments = listOf(navArgument("sessionId") { type = NavType.StringType }),
    ) { entry ->
        content(entry.arguments?.getString("sessionId").orEmpty())
    }
}

private inline fun <reified VM : androidx.lifecycle.ViewModel> factory(
    crossinline create: () -> VM,
) = viewModelFactory { initializer { create() } }

@Composable
private fun SplashScreen(
    repository: SessionRepository,
    onAuthenticated: () -> Unit,
    onUnauthenticated: () -> Unit,
) {
    LaunchedEffect(Unit) {
        val signedIn = runCatching { repository.hasActiveSession() }.getOrDefault(false)
        if (signedIn) onAuthenticated() else onUnauthenticated()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(Primary, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = "LearnForge",
                    tint = OnBackground,
                    modifier = Modifier.size(56.dp),
                )
            }
            Column(
                modifier = Modifier.padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("LearnForge", color = OnBackground, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            }
        }
    }
}
