package com.sahiva.pam.tugas1

import app.cash.sqldelight.db.SqlDriver
import com.sahiva.pam.tugas1.db.LaporKampusDb

expect class DriverFactory() {
    fun buatDriver(): SqlDriver
}

object DatabaseProvider {
    val database: LaporKampusDb by lazy {
        LaporKampusDb(DriverFactory().buatDriver())
    }
}