package com.example.ebookreader.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ebookreader.model.Book
import com.example.ebookreader.viewmodel.BookViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookFormScreen(
    bookViewModel: BookViewModel,
    bookId: String?,
    onNavigateBack: () -> Unit
) {
    val isEditing = bookId != null

    val bookToEdit = if (isEditing) {
        // FIX #1: Compare String to String directly.
        bookViewModel.books.collectAsState().value.find { it.id == bookId }
    } else {
        null
    }

    var title by remember { mutableStateOf(bookToEdit?.title ?: "") }
    var author by remember { mutableStateOf(bookToEdit?.author ?: "") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var authorError by remember { mutableStateOf<String?>(null) }
    var description by remember { mutableStateOf(bookToEdit?.description ?: "") }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var filepath by remember { mutableStateOf(bookToEdit?.filepath ?: "") }
    var filepathError by remember { mutableStateOf<String?>(null) }


    fun validate(): Boolean {
        titleError = if (title.isBlank()) "Title cannot be empty" else null
        authorError = if (author.isBlank()) "Author cannot be empty" else null
        return titleError == null && authorError == null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Book" else "Add Book") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        )
        {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                isError = titleError != null,
                supportingText = { titleError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Author") },
                isError = authorError != null,
                supportingText = { authorError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                isError = descriptionError != null,
                supportingText = { descriptionError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = filepath,
                onValueChange = { filepath = it },
                label = { Text("Filepath") },
                isError = filepathError != null,
                supportingText = { filepathError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (validate()) {
                        val book = Book(
                            // FIX #2: When creating a new book, generate the ID as a String.
                            id = bookToEdit?.id ?: UUID.randomUUID().toString(),
                            title = title,
                            author = author,
                            description = description,
                            filepath = filepath
                        )
                        if (isEditing) {
                            bookViewModel.updateBook(book)
                        } else {
                            bookViewModel.addBook(book)
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Save" else "Add")
            }
        }
    }
}