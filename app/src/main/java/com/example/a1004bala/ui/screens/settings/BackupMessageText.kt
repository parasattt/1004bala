package com.example.a1004bala.ui.screens.settings

fun BackupMessage.toText(): String = when (this) {
    is BackupMessage.Exported -> "Көшірме сақталды · кітаптар: $bookCount"
    is BackupMessage.Imported -> "Кітапхана қалпына келтірілді · кітаптар: $bookCount"
    BackupMessage.ExportFailed -> "Көшірме жасалмады. Қайта көріңіз."
    BackupMessage.ImportFailed -> "Файлды оқу мүмкін болмады. Қайта көріңіз."
    BackupMessage.InvalidFile -> "Бұл файл жарамсыз. BookWorm көшірмесін таңдаңыз."
}
