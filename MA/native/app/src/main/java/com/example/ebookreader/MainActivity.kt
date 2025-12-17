package com.example.ebookreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ebookreader.ui.navigation.Routes
import com.example.ebookreader.ui.screens.BookDetailScreen
import com.example.ebookreader.ui.screens.BookFormScreen
import com.example.ebookreader.ui.screens.BookListScreen
import com.example.ebookreader.ui.theme.EBookReaderTheme
import com.example.ebookreader.viewmodel.BookViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EBookReaderTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()

                NavHost(navController = navController, startDestination = Routes.BOOK_LIST) {
                    composable(Routes.BOOK_LIST) {
                        BookListScreen(
                            bookViewModel = bookViewModel,
                            // Tap on a book item now goes to the detail/description screen
                            onViewDetailsClick = { book ->
                                navController.navigate("${Routes.BOOK_DETAIL}/${book.id}")
                            },
                            // The popup menu's "Edit" option navigates to the form
                            onEditClick = { book ->
                                navController.navigate("${Routes.EDIT_BOOK}/${book.id}")
                            },
                            // The FAB click navigates to the "add book" screen
                            onAddBookClick = {
                                navController.navigate(Routes.ADD_BOOK)
                            }
                        )
                    }
                    composable(Routes.ADD_BOOK) {
                        BookFormScreen(
                            bookViewModel = bookViewModel,
                            bookId = null, // null ID means "add" mode
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = "${Routes.EDIT_BOOK}/{bookId}",
                        arguments = listOf(navArgument("bookId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val bookId = backStackEntry.arguments?.getString("bookId")
                        BookFormScreen(
                            bookViewModel = bookViewModel,
                            bookId = bookId,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // The book detail route accepts an ID and shows the detail screen
                    composable(
                        route = "${Routes.BOOK_DETAIL}/{bookId}",
                        arguments = listOf(navArgument("bookId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val bookId = backStackEntry.arguments?.getString("bookId")
                        BookDetailScreen(
                            bookViewModel = bookViewModel,
                            bookId = bookId,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EBookReaderTheme {
        Greeting("Android")
    }
}