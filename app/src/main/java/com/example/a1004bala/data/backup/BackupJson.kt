package com.example.a1004bala.data.backup

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonIOException
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.io.Reader
import java.io.Writer

object BackupJson {
    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    fun write(backup: BackupDto, writer: Writer) {
        gson.toJson(backup, writer)
        writer.flush()
    }

    fun read(reader: Reader): BackupDto = try {
        gson.fromJson(reader, BackupDto::class.java)
            ?: throw InvalidBackupException("Backup file is empty")
    } catch (e: JsonSyntaxException) {
        throw InvalidBackupException("Backup file is not valid JSON", e)
    } catch (e: JsonIOException) {
        throw IOException("Could not read backup file", e)
    }
}