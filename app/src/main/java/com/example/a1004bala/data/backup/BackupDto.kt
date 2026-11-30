package com.example.a1004bala.data.backup

const val BACKUP_APP_ID = "BookWorm"
const val BACKUP_FORMAT_VERSION = 1

data class BackupDto(
    val app: String? = null,
    val formatVersion: Int? = null,
    val exportedAt: Long? = null,
    val books: List<BackupBookDto>? = null,
    val quotes: List<BackupQuoteDto>? = null
)

data class BackupBookDto(
    val id: Int? = null,
    val title: String? = null,
    val author: String? = null,
    val totalPages: Int? = null,
    val currentPage: Int? = null,
    val status: String? = null,
    val coverUrl: String? = null,
    val createdAt: Long? = null
)

data class BackupQuoteDto(
    val id: Int? = null,
    val bookId: Int? = null,
    val text: String? = null,
    val page: Int? = null
)