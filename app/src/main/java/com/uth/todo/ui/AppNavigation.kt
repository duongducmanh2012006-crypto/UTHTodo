package com.uth.todo.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.uth.todo.data.AppAnalytics
import com.uth.todo.ui.tasks.TasksAddScreen
import com.uth.todo.ui.tasks.TasksDest
import com.uth.todo.ui.tasks.TasksDetailScreen
import com.uth.todo.ui.tasks.TasksHomeScreen
import com.uth.todo.ui.tasks.TasksListScreen
import com.uth.todo.ui.tasks.TasksNotificationsScreen
import com.uth.todo.ui.tasks.TasksSettingsScreen

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val PROFILE = "profile"
    const val TASKS_HOME = TasksDest.HOME
    const val TASKS_LIST = TasksDest.LIST
    const val TASKS_NOTIFICATIONS = TasksDest.NOTIFICATIONS
    const val TASKS_SETTINGS = TasksDest.SETTINGS
    const val TASKS_ADD = "tasks_add"
    const val TASKS_DETAIL = "tasks_detail"
}

@Composable
fun AppNavigation(vm: AuthViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val todoVm: TodoViewModel = viewModel()

    // Mỗi lần chuyển màn hình thì ghi một sự kiện screen_view
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            AppAnalytics.screen(destination.route ?: "unknown")
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    // Lắng nghe sự kiện từ AuthViewModel: hiện Toast và chuyển màn hình
    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is AuthEvent.ShowMessage ->
                    Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()

                AuthEvent.NavigateHome ->
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }

                AuthEvent.NavigateLogin ->
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
            }
        }
    }

    // Chuyển qua lại giữa Trang chủ và Danh sách của Tuần 04
    val goTasks: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.TASKS_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val goAdd: () -> Unit = { navController.navigate(Routes.TASKS_ADD) }

    // Đã đăng nhập từ trước (Firebase tự nhớ phiên) -> vào thẳng Home
    val start = if (vm.isLoggedIn) Routes.HOME else Routes.LOGIN

    NavHost(navController, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(vm)
        }
        composable(Routes.HOME) {
            HomeScreen(vm, todoVm, onOpenProfile = { navController.navigate(Routes.PROFILE) })
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                vm, todoVm,
                onBack = { navController.popBackStack() },
                onOpenTasks = { navController.navigate(Routes.TASKS_HOME) }
            )
        }
        composable(Routes.TASKS_HOME) {
            TasksHomeScreen(
                onNavigate = goTasks,
                onAddClick = goAdd,
                onTaskClick = { id -> navController.navigate("${Routes.TASKS_DETAIL}/$id") },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onNotificationsClick = { goTasks(Routes.TASKS_NOTIFICATIONS) }
            )
        }
        composable(Routes.TASKS_LIST) {
            TasksListScreen(
                onNavigate = goTasks,
                onAddClick = goAdd,
                onTaskClick = { id -> navController.navigate("${Routes.TASKS_DETAIL}/$id") }
            )
        }
        composable(Routes.TASKS_NOTIFICATIONS) {
            TasksNotificationsScreen(
                onNavigate = goTasks,
                onAddClick = goAdd,
                onOpenSettings = { goTasks(Routes.TASKS_SETTINGS) }
            )
        }
        composable(Routes.TASKS_SETTINGS) {
            TasksSettingsScreen(
                onNavigate = goTasks,
                onAddClick = goAdd,
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenFirebaseHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.TASKS_ADD) {
            TasksAddScreen(
                onCancel = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable(
            route = "${Routes.TASKS_DETAIL}/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("taskId") ?: 0
            val from = navController.previousBackStackEntry?.destination?.route
            TasksDetailScreen(
                taskId = id,
                backLabel = if (from == Routes.TASKS_LIST) "Danh sách" else "Trang chủ",
                onBack = { navController.popBackStack() },
                onDeleted = { navController.popBackStack() }
            )
        }
    }
}