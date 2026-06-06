package com.example.eventbuddy.Navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eventbuddy.Screens.*
import com.example.eventbuddy.ViewModels.*

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val CREATE_EVENT = "create_event"
    const val PROFILE = "profile"
    const val EVENT_DETAILS = "event_details"
    const val CHAT = "chat"
    const val CREATE_GROUP = "create_group"
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val eventViewModel: EventViewModel = viewModel()
    val loginViewModel: LoginViewModel = viewModel()
    val signupViewModel: SignupViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val eventDetailsViewModel: EventDetailsViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = loginViewModel,
                onNavigateToRegister = { navController.navigate(Routes.SIGNUP) },
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SIGNUP) {
            SignupScreen(
                viewModel = signupViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignupSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            EventListScreen(
                navController = navController,
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onJoinClick = { eventId ->
                    navController.navigate("${Routes.EVENT_DETAILS}/$eventId")
                },
                viewModel = eventViewModel
            )
        }

        composable(Routes.CREATE_EVENT) {
            CreateEventScreen(
                viewModel = eventViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = profileViewModel,
                onBackClick = { navController.popBackStack() },
                onLogoutSuccess = {
                    loginViewModel.resetAuthState()
                    signupViewModel.resetAuthState()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "${Routes.EVENT_DETAILS}/{eventId}",
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId")
            val uiState by eventDetailsViewModel.uiState.collectAsState()
            
            LaunchedEffect(eventId) {
                eventId?.let { id ->
                    val event = eventViewModel.events.find { it.id == id }
                    event?.let {
                        eventDetailsViewModel.setEvent(it)
                    }
                }
            }
            
            EventDetailsScreen(
                state = uiState,
                onBackClick = { navController.popBackStack() },
                onTabSelected = eventDetailsViewModel::onTabSelected,
                onToggleJoinAsIndividual = {
                    eventDetailsViewModel.onToggleJoinAsIndividual()
                },
                onToggleJoinGroup = { groupId ->
                    eventDetailsViewModel.onToggleJoinGroup(groupId)
                },
                onCreateNewGroup = {
                    navController.navigate(Routes.CREATE_GROUP)
                },
                onChatClick = {
                    uiState.userGroupId?.let { groupId ->
                        navController.navigate("${Routes.CHAT}/$groupId")
                    }
                }
            )
        }

        composable(Routes.CREATE_GROUP) {
            CreateGroupScreen(
                viewModel = eventDetailsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Routes.CHAT}/{groupId}",
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId")
            LaunchedEffect(groupId) {
                groupId?.let { chatViewModel.setGroup(it) }
            }
            ChatScreen(
                viewModel = chatViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
