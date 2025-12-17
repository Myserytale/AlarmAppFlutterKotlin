package com.example.ebookreader.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.ebookreader.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookViewModel: BookViewModel,
    // 1. THE FIX: The 'bookId' parameter is now part of the function signature.
    bookId: String?,
    onNavigateBack: () -> Unit
) {
    // 2. Use the new 'bookId' to tell the ViewModel which book to load.
    //    This happens when the screen is first shown.
    LaunchedEffect(bookId) {
        bookViewModel.selectBookById(bookId)
    }

    // Observe the selectedBook state from the ViewModel
    val selectedBook by bookViewModel.selectedBook.collectAsState()

    // This side-effect handles navigating back if the book is deleted.
    LaunchedEffect(selectedBook) {
        if (bookId != null && selectedBook == null) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedBook?.title ?: "Book Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        // Only display the content if the book is not null.
        selectedBook?.let { book ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(text = book.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                book.author?.let {
                    Text(
                        text = "by $it",
                        style = MaterialTheme.typography.titleMedium,
                        fontStyle = FontStyle.Italic
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = book.description ?: "No description available.",
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = { /* TODO: Implement book opening logic */ }) {
                        Text("Open")
                    }

                    Button(
                        onClick = {
                            bookViewModel.deleteBook(book.id)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                }
            }
        } ?: run {
            // Show a loading indicator while the book is being fetched
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }

    // Clean up the selection when the user navigates away
    DisposableEffect(Unit) {
        onDispose {
            bookViewModel.clearBookSelection()
        }
    }
}