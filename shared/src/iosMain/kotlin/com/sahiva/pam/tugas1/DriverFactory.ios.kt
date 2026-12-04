package com.sahiva.pam.tugas1

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.sahiva.pam.tugas1.db.LaporKampusDb

actual class DriverFactory {
    actual fun buatDriver(): SqlDriver {
        return NativeSqliteDriver(LaporKampusDb.Schema, "laporkampus.db")
    }
}