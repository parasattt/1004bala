package com.example.a1004bala.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.a1004bala.ui.theme.BookWormTheme

@Composable
fun ImportConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Кітапхананы алмастыру?") },
        text = {
            Text("Қазіргі кітаптар мен дәйексөздер файлдағы деректермен алмастырылады. Бұл әрекетті қайтару мүмкін емес.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Импорттау") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Бас тарту") }
        }
    )
}

@Preview(name = "ImportConfirmDialog · light")
@Composable
private fun ImportConfirmDialogLightPreview() {
    BookWormTheme(darkTheme = false) {
        ImportConfirmDialog(onConfirm = {}, onDismiss = {})
    }
}

@Preview(name = "ImportConfirmDialog · dark")
@Composable
private fun ImportConfirmDialogDarkPreview() {
    BookWormTheme(darkTheme = true) {
        ImportConfirmDialog(onConfirm = {}, onDismiss = {})
    }
}
