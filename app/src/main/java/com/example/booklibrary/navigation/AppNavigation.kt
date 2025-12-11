package com.example.booklibrary.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.booklibrary.data.Book
import com.example.booklibrary.ui.screens.AddEditBookScreen
import com.example.booklibrary.ui.screens.AudiobooksScreen
import com.example.booklibrary.ui.screens.BookListScreen
import com.example.booklibrary.ui.screens.FilterScreen
import com.example.booklibrary.ui.screens.HomeScreen
import com.example.booklibrary.ui.screens.LoginScreen
import com.example.booklibrary.ui.screens.ProfileScreen
import com.example.booklibrary.ui.screens.StoreScreen
import com.example.booklibrary.ui.components.BottomNavigationBar
import com.example.booklibrary.viewmodel.AuthViewModel
import com.example.booklibrary.viewmodel.BookViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object BookList : Screen("book_list") {
        fun createRoute(filter: String? = null) = if (filter != null) {
            "book_list?filter=$filter"
        } else {
            "book_list"
        }
    }
    object Audiobooks : Screen("audiobooks")
    object Store : Screen("store")
    object Profile : Screen("profile")
    object AddBook : Screen("add_book") {
        fun createRoute(isAudiobook: Boolean = false) = if (isAudiobook) {
            "add_book?isAudiobook=true"
        } else {
            "add_book"
        }
    }
    object EditBook : Screen("edit_book") {
        fun createRoute(bookId: String) = "edit_book/$bookId"
    }
    object Filter : Screen("filter")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    bookViewModel: BookViewModel
) {
    val authState by authViewModel.uiState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    
    val bottomNavRoutes = listOf(
        Screen.Home.route,
        Screen.BookList.route,
        Screen.Audiobooks.route,
        Screen.Store.route,
        Screen.Profile.route
    )
    val showBottomNav = currentRoute in bottomNavRoutes
    
    Column(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = if (authState.isLoggedIn) Screen.Home.route else Screen.Login.route,
            modifier = Modifier.weight(1f)
        ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onSignInSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                currentRoute = currentRoute,
                bookViewModel = bookViewModel,
                authViewModel = authViewModel
            )
        }
        
        composable(Screen.BookList.route) { backStackEntry ->
            BookListScreen(
                onAddBook = {
                    navController.navigate(Screen.AddBook.route)
                },
                onEditBook = { book ->
                    navController.navigate(Screen.EditBook.createRoute(book.id))
                },
                onSignOut = {
                    // Sign out handled in Profile screen
                },
                onFilterClick = {
                    navController.navigate(Screen.Filter.route)
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                currentRoute = currentRoute,
                bookViewModel = bookViewModel,
                authViewModel = authViewModel,
                filterType = null
            )
        }
        
        composable(
            route = "${Screen.BookList.route}?filter={filter}",
            arguments = listOf(
                navArgument("filter") {
                    type = NavType.StringType
                    defaultValue = null
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val filterType = backStackEntry.arguments?.getString("filter")
            BookListScreen(
                onAddBook = {
                    navController.navigate(Screen.AddBook.route)
                },
                onEditBook = { book ->
                    navController.navigate(Screen.EditBook.createRoute(book.id))
                },
                onSignOut = {
                    // Sign out handled in Profile screen
                },
                onFilterClick = {
                    navController.navigate(Screen.Filter.route)
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                currentRoute = currentRoute,
                bookViewModel = bookViewModel,
                authViewModel = authViewModel,
                filterType = filterType
            )
        }
        
        composable(Screen.Filter.route) {
            val currentFilter = bookViewModel.uiState.value.filterState
            FilterScreen(
                currentFilter = currentFilter,
                onApplyFilters = { filterState ->
                    bookViewModel.setFilterState(filterState)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.AddBook.route) {
            AddEditBookScreen(
                book = null,
                onBack = {
                    navController.popBackStack()
                },
                bookViewModel = bookViewModel,
                isAudiobookMode = false
            )
        }
        
        composable(
            route = "${Screen.AddBook.route}?isAudiobook={isAudiobook}",
            arguments = listOf(
                navArgument("isAudiobook") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val isAudiobook = backStackEntry.arguments?.getBoolean("isAudiobook") ?: false
            AddEditBookScreen(
                book = null,
                onBack = {
                    navController.popBackStack()
                },
                bookViewModel = bookViewModel,
                isAudiobookMode = isAudiobook
            )
        }
        
        composable(
            route = "edit_book/{bookId}",
            arguments = listOf(
                navArgument("bookId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            val books by bookViewModel.uiState.collectAsState()
            val book = books.books.find { it.id == bookId }
            
            AddEditBookScreen(
                book = book,
                onBack = {
                    navController.popBackStack()
                },
                bookViewModel = bookViewModel,
                isAudiobookMode = book?.bookFormat == "Audiobook"
            )
        }
        
        composable(Screen.Audiobooks.route) {
            AudiobooksScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                onAddAudiobook = {
                    navController.navigate(Screen.AddBook.createRoute(isAudiobook = true))
                },
                currentRoute = currentRoute,
                bookViewModel = bookViewModel
            )
        }
        
        composable(Screen.Store.route) {
            StoreScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                currentRoute = currentRoute,
                bookViewModel = bookViewModel
            )
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = false }
                    }
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                currentRoute = currentRoute,
                bookViewModel = bookViewModel
            )
        }
        }
        
        if (showBottomNav) {
            BottomNavigationBar(
                currentRoute = currentRoute,
                onItemClick = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

