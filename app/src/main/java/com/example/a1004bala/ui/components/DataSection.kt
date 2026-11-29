package com.example.a1004bala.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a1004bala.ui.theme.BookWormTheme

@Composable
fun DataSection(
    isBusy: Boolean,
    onExport: () -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val busyLabel = if (isBusy) "Күте тұрыңыз" else null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
    ) {
        SettingsRow(
            icon = Icons.Filled.Share,
            iconContainer = colors.primaryContainer,
            iconTint = colors.primary,
            title = "Көшірме жасау",
            subtitle = "Кітаптар мен дәйексөздерді файлға сақтау",
            value = busyLabel,
            onClick = if (isBusy) null else onExport
        )
        HorizontalDivider(
            modifier = Modifier.padding(start = 66.dp),
            color = colors.outlineVariant
        )
        SettingsRow(
            icon = Icons.Filled.Refresh,
            iconContainer = colors.tertiaryContainer,
            iconTint = colors.tertiary,
            title = "Көшірмеден қалпына келтіру",
            subtitle = "Файлдағы деректер қазіргісін алмастырады",
            value = busyLabel,
            onClick = if (isBusy) null else onImport
        )
    }
}

@Preview(name = "DataSection · idle", showBackground = true, backgroundColor = 0xFFF4F3EE)
@Composable
private fun DataSectionIdlePreview() {
    BookWormTheme(darkTheme = false) {
        DataSection(isBusy = false, onExport = {}, onImport = {})
    }
}

@Preview(name = "DataSection · busy dark", showBackground = true, backgroundColor = 0xFF0F100E)
@Composable
private fun DataSectionBusyPreview() {
    BookWormTheme(darkTheme = true) {
        DataSection(isBusy = true, onExport = {}, onImport = {})
    }
}
