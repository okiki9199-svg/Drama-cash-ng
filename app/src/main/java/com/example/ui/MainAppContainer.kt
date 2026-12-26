package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.DramaRepository
import com.example.data.UserRepository
import com.example.data.WalletRepository
import com.example.model.Drama
import com.example.model.Episode
import com.example.model.Transaction
import com.example.model.UserProfile
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.dramas.DramaDetailScreen
import com.example.ui.dramas.DramasScreen
import com.example.ui.home.HomeScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.theme.*
import com.example.ui.wallet.WalletScreen
import com.example.ui.wallet.WithdrawModal
import com.example.ui.watch.WatchScreen
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Dramas : Screen("dramas")
    object Wallet : Screen("wallet")
    object Profile : Screen("profile")
    object Detail : Screen("detail/{dramaId}") {
        fun createRoute(dramaId: String) = "detail/$dramaId"
    }
    object Watch : Screen("watch/{episodeId}") {
        fun createRoute(episodeId: String) = "watch/$episodeId"
    }
    object Admin : Screen("admin")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    dramaRepository: DramaRepository,
    userRepository: UserRepository,
    walletRepository: WalletRepository
) {
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()

    var currentUserUid by remember { mutableStateOf<String?>(null) }
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var dramas by remember { mutableStateOf<List<Drama>>(emptyList()) }
    val episodesMap = remember { mutableStateMapOf<String, List<Episode>>() }
    var transactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }

    var showWithdrawModal by remember { mutableStateOf(false) }

    // Load initial data
    LaunchedEffect(currentUserUid) {
        val uid = currentUserUid
        if (uid != null) {
            userProfile = userRepository.getUserProfile(uid)
            transactions = userRepository.getTransactions(uid)
        }
        dramas = dramaRepository.getDramas()
        dramas.forEach { drama ->
            episodesMap[drama.id] = dramaRepository.getEpisodes(drama.id)
        }
    }

    if (currentUserUid == null) {
        AuthScreen { uid, email, name ->
            coroutineScope.launch {
                val profile = userRepository.getOrCreateUserProfile(uid, email, name, "")
                currentUserUid = uid
                userProfile = profile
                transactions = userRepository.getTransactions(uid)
            }
        }
    } else {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val showBottomNav = currentRoute in listOf(
            Screen.Home.route,
            Screen.Dramas.route,
            Screen.Wallet.route,
            Screen.Profile.route
        )

        Scaffold(
            bottomBar = {
                if (showBottomNav) {
                    NavigationBar(containerColor = SurfaceDark) {
                        NavigationBarItem(
                            selected = currentRoute == Screen.Home.route,
                            onClick = { navController.navigate(Screen.Home.route) { popUpTo(Screen.Home.route) } },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldPrimary,
                                unselectedIconColor = TextGray,
                                selectedTextColor = GoldPrimary,
                                unselectedTextColor = TextGray,
                                indicatorColor = SurfaceCard
                            )
                        )
                        NavigationBarItem(
                            selected = currentRoute == Screen.Dramas.route,
                            onClick = { navController.navigate(Screen.Dramas.route) { popUpTo(Screen.Home.route) } },
                            icon = { Icon(Icons.Default.Movie, contentDescription = "Dramas") },
                            label = { Text("Dramas") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldPrimary,
                                unselectedIconColor = TextGray,
                                selectedTextColor = GoldPrimary,
                                unselectedTextColor = TextGray,
                                indicatorColor = SurfaceCard
                            )
                        )
                        NavigationBarItem(
                            selected = currentRoute == Screen.Wallet.route,
                            onClick = { navController.navigate(Screen.Wallet.route) { popUpTo(Screen.Home.route) } },
                            icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Wallet") },
                            label = { Text("Wallet") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldPrimary,
                                unselectedIconColor = TextGray,
                                selectedTextColor = GoldPrimary,
                                unselectedTextColor = TextGray,
                                indicatorColor = SurfaceCard
                            )
                        )
                        NavigationBarItem(
                            selected = currentRoute == Screen.Profile.route,
                            onClick = { navController.navigate(Screen.Profile.route) { popUpTo(Screen.Home.route) } },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                            label = { Text("Profile") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldPrimary,
                                unselectedIconColor = TextGray,
                                selectedTextColor = GoldPrimary,
                                unselectedTextColor = TextGray,
                                indicatorColor = SurfaceCard
                            )
                        )
                    }
                }
            },
            containerColor = BlackBackground
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route
                ) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            userProfile = userProfile,
                            dramas = dramas,
                            onDramaClick = { drama ->
                                navController.navigate(Screen.Detail.createRoute(drama.id))
                            },
                            onNavigateToDramas = {
                                navController.navigate(Screen.Dramas.route)
                            }
                        )
                    }
                    composable(Screen.Dramas.route) {
                        DramasScreen(
                            dramas = dramas,
                            onDramaClick = { drama ->
                                navController.navigate(Screen.Detail.createRoute(drama.id))
                            }
                        )
                    }
                    composable(Screen.Wallet.route) {
                        WalletScreen(
                            userProfile = userProfile,
                            transactions = transactions,
                            onOpenWithdrawModal = { showWithdrawModal = true }
                        )
                    }
                    composable(Screen.Profile.route) {
                        ProfileScreen(
                            userProfile = userProfile,
                            onSignOut = {
                                currentUserUid = null
                                userProfile = null
                            },
                            onOpenAdminDashboard = {
                                navController.navigate(Screen.Admin.route)
                            }
                        )
                    }
                    composable(
                        route = Screen.Detail.route,
                        arguments = listOf(navArgument("dramaId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val dramaId = backStackEntry.arguments?.getString("dramaId") ?: ""
                        val drama = dramas.find { it.id == dramaId } ?: dramas.firstOrNull()
                        val eps = episodesMap[dramaId] ?: emptyList()
                        if (drama != null) {
                            DramaDetailScreen(
                                drama = drama,
                                episodes = eps,
                                onBackClick = { navController.popBackStack() },
                                onEpisodeClick = { episode ->
                                    navController.navigate(Screen.Watch.createRoute(episode.id))
                                }
                            )
                        }
                    }
                    composable(
                        route = Screen.Watch.route,
                        arguments = listOf(navArgument("episodeId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val episodeId = backStackEntry.arguments?.getString("episodeId") ?: ""
                        val allEpisodes = episodesMap.values.flatten()
                        val episode = allEpisodes.find { it.id == episodeId } ?: allEpisodes.firstOrNull()
                        if (episode != null) {
                            WatchScreen(
                                episode = episode,
                                currentUserId = currentUserUid!!,
                                onBackClick = { navController.popBackStack() },
                                onRewardEarned = { uid, dramaId, epId, amount ->
                                    coroutineScope.launch {
                                        userRepository.completeEpisodeAndReward(uid, dramaId, epId, amount)
                                        userProfile = userRepository.getUserProfile(uid)
                                        transactions = userRepository.getTransactions(uid)
                                    }
                                }
                            )
                        }
                    }
                    composable(Screen.Admin.route) {
                        AdminDashboardScreen(
                            onBackClick = { navController.popBackStack() },
                            onAddDrama = { title, desc, cat, thumb, seasons ->
                                val res = dramaRepository.addDrama(title, desc, cat, thumb, seasons)
                                if (res.isSuccess) {
                                    coroutineScope.launch {
                                        dramas = dramaRepository.getDramas()
                                        dramas.forEach { d ->
                                            episodesMap[d.id] = dramaRepository.getEpisodes(d.id)
                                        }
                                    }
                                }
                                res
                            },
                            onGenerateAiDescription = { prompt ->
                                dramaRepository.generateAiDramaDescription(prompt)
                            }
                        )
                    }
                }

                if (showWithdrawModal) {
                    WithdrawModal(
                        availableBalance = userProfile?.balance ?: 0.0,
                        onDismiss = { showWithdrawModal = false },
                        onVerifyBank = { bank, acc ->
                            walletRepository.verifyBankAccount(bank, acc)
                        },
                        onConfirmWithdrawal = { amount, bank, acc, name ->
                            val res = walletRepository.requestWithdrawal(currentUserUid!!, amount, bank, acc, name)
                            if (res.isSuccess) {
                                coroutineScope.launch {
                                    userProfile = userRepository.getUserProfile(currentUserUid!!)
                                    transactions = userRepository.getTransactions(currentUserUid!!)
                                }
                            }
                            res
                        }
                    )
                }
            }
        }
    }
}
