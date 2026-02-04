package com.example.pilltracker

import android.content.Context
import java.io.File

object LastPillStore {
    private const val FILE_NAME = "last_pill_time.txt"

    fun read(context: Context): Long? {
        val file = file(context)
        if (!file.exists()) return null
        return file.readText().trim().toLongOrNull()
    }

    fun write(context: Context, epochMillis: Long) {
        val file = file(context)
        file.writeText(epochMillis.toString())
    }

    private fun file(context: Context): File = File(context.filesDir, FILE_NAME)
}
