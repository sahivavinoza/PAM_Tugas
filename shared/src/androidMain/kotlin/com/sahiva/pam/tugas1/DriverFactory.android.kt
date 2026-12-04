package com.sahiva.pam.tugas1

import android.app.Application
import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.sahiva.pam.tugas1.db.LaporKampusDb

object AndroidContextHolder {
    var context: Context? = null

    fun dapatkanContext(): Context {
        context?.let { return it }
        val app = Class.forName("android.app.ActivityThread")
            .getMethod("currentApplication")
            .invoke(null) as? Application
        return app?.applicationContext
            ?: error("Context Android belum tersedia.")
    }
}

actual class DriverFactory {
    actual fun buatDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = LaporKampusDb.Schema,
            context = AndroidContextHolder.dapatkanContext(),
            name = "laporkampus.db"
        )
    }
}