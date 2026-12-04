package com.sahiva.pam.tugas1.db.shared

import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.sahiva.pam.tugas1.db.LaporKampusDb
import com.sahiva.pam.tugas1.db.LaporanQueries
import kotlin.Long
import kotlin.Unit
import kotlin.reflect.KClass

internal val KClass<LaporKampusDb>.schema: SqlSchema<QueryResult.Value<Unit>>
  get() = LaporKampusDbImpl.Schema

internal fun KClass<LaporKampusDb>.newInstance(driver: SqlDriver): LaporKampusDb =
    LaporKampusDbImpl(driver)

private class LaporKampusDbImpl(
  driver: SqlDriver,
) : TransacterImpl(driver), LaporKampusDb {
  override val laporanQueries: LaporanQueries = LaporanQueries(driver)

  public object Schema : SqlSchema<QueryResult.Value<Unit>> {
    override val version: Long
      get() = 1

    override fun create(driver: SqlDriver): QueryResult.Value<Unit> {
      driver.execute(null, """
          |CREATE TABLE Laporan (
          |    id INTEGER NOT NULL PRIMARY KEY,
          |    judul TEXT NOT NULL,
          |    lokasi TEXT NOT NULL,
          |    fotoUrl TEXT,
          |    status TEXT NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE Draf (
          |    id INTEGER NOT NULL PRIMARY KEY,
          |    judul TEXT NOT NULL,
          |    lokasi TEXT NOT NULL,
          |    deskripsi TEXT NOT NULL
          |)
          """.trimMargin(), 0)
      return QueryResult.Unit
    }

    override fun migrate(
      driver: SqlDriver,
      oldVersion: Long,
      newVersion: Long,
      vararg callbacks: AfterVersion,
    ): QueryResult.Value<Unit> = QueryResult.Unit
  }
}
