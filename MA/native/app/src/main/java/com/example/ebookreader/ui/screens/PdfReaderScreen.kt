package com.example.ebookreader.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun PdfReaderScreen(fileUri: Uri) {
    val context = LocalContext.current
    // Use 'remember' to avoid re-opening the file on every recomposition
    val renderer by remember(fileUri) {
        mutableStateOf<PdfRenderer?>(
            try {
                val pfd = context.contentResolver.openFileDescriptor(fileUri, "r")
                pfd?.let { PdfRenderer(it) }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        )
    }

    if (renderer == null) {
        Text("Error opening PDF")
        return
    }

    val pageCount = renderer?.pageCount ?: 0

    // Display pages in a vertical list
    LazyColumn {
        items(pageCount) { index ->
            val page = renderer?.openPage(index)
            val bitmap = Bitmap.createBitmap(page!!.width, page.height, Bitmap.Config.ARGB_8888)

            // Render the page onto the bitmap
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Page ${index + 1}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }

    // Don't forget to close the renderer when the composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            renderer?.close()
        }
    }
}