package com.example.annussreminders.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.annussreminders.data.reminder.ReminderScheduler
import com.example.annussreminders.data.repository.AuthRepository
import com.example.annussreminders.data.repository.NotesRepository
import com.example.annussreminders.data.repository.TodoRepository
import com.example.annussreminders.domain.viewmodels.HubViewModel
import com.example.annussreminders.domain.viewmodels.HubViewModelFactory
import com.example.annussreminders.domain.viewmodels.LoginViewModel
import com.example.annussreminders.domain.viewmodels.LoginViewModelFactory
import com.example.annussreminders.domain.viewmodels.NotesViewModel
import com.example.annussreminders.domain.viewmodels.NotesViewModelFactory
import com.example.annussreminders.domain.viewmodels.SplashViewModel
import com.example.annussreminders.domain.viewmodels.SplashViewModelFactory
import com.example.annussreminders.domain.viewmodels.TodoViewModel
import com.example.annussreminders.domain.viewmodels.TodoViewModelFactory
import com.example.annussreminders.ui.hub.HubScreen
import com.example.annussreminders.ui.login.LoginScreen
import com.example.annussreminders.ui.notes.NoteEditorScreen
import com.example.annussreminders.ui.notes.NotesListScreen
import com.example.annussreminders.ui.splash.SplashScreen
import com.example.annussreminders.ui.todo.TodoListScreen

@Composable
fun AppNavGraph(
    authRepository: AuthRepository,
    notesRepository: NotesRepository,
    todoRepository: TodoRepository,
    reminderScheduler: ReminderScheduler,
    initialNoteId: String? = null,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val initialNavHandled = remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            val splashViewModel: SplashViewModel = viewModel(
                factory = SplashViewModelFactory(authRepository)
            )
            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToHub = {
                    navController.navigate(Screen.Hub.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    if (!initialNoteId.isNullOrEmpty() && !initialNavHandled.value) {
                        initialNavHandled.value = true
                        navController.navigate(Screen.NoteEditor.createRoute(initialNoteId))
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(authRepository)
            )
            LoginScreen(
                viewModel = loginViewModel,
                onNavigateToHub = {
                    navController.navigate(Screen.Hub.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                    if (!initialNoteId.isNullOrEmpty() && !initialNavHandled.value) {
                        initialNavHandled.value = true
                        navController.navigate(Screen.NoteEditor.createRoute(initialNoteId))
                    }
                }
            )
        }

        composable(Screen.Hub.route) {
            val hubViewModel: HubViewModel = viewModel(
                factory = HubViewModelFactory(authRepository, notesRepository, todoRepository)
            )

            LaunchedEffect(initialNoteId) {
                if (!initialNoteId.isNullOrEmpty() && !initialNavHandled.value) {
                    initialNavHandled.value = true
                    navController.navigate(Screen.NoteEditor.createRoute(initialNoteId))
                }
            }

            HubScreen(
                viewModel = hubViewModel,
                onNavigateToNotesList = {
                    navController.navigate(Screen.NotesList.route)
                },
                onNavigateToNoteEditor = { noteId ->
                    navController.navigate(Screen.NoteEditor.createRoute(noteId))
                },
                onNavigateToTodoList = {
                    navController.navigate(Screen.TodoList.route)
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Hub.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.NotesList.route) {
            val notesViewModel: NotesViewModel = viewModel(
                factory = NotesViewModelFactory(notesRepository, reminderScheduler)
            )
            NotesListScreen(
                viewModel = notesViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToNoteEditor = { noteId ->
                    navController.navigate(Screen.NoteEditor.createRoute(noteId))
                }
            )
        }

        composable(
            route = Screen.NoteEditor.route,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            val notesViewModel: NotesViewModel = viewModel(
                factory = NotesViewModelFactory(notesRepository, reminderScheduler)
            )
            NoteEditorScreen(
                noteId = noteId,
                viewModel = notesViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.TodoList.route) {
            val todoViewModel: TodoViewModel = viewModel(
                factory = TodoViewModelFactory(todoRepository, reminderScheduler)
            )
            TodoListScreen(
                viewModel = todoViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
