package com.sahiva.pam.tugas1

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.sahiva.pam.tugas1.db.LaporKampusDb
import java.io.File

actual class DriverFactory {
    actual fun buatDriver(): SqlDriver {
        val fileDb = File("laporkampus.db")
        val sudahAda = fileDb.exists()
        val driver = JdbcSqliteDriver("jdbc:sqlite:${fileDb.absolutePath}")
        if (!sudahAda) {
            LaporKampusDb.Schema.create(driver)
        }
        return driver
    }
}