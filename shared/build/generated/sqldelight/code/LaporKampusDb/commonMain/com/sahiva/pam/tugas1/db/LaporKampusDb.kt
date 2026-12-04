package com.sahiva.pam.tugas1.db

import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.sahiva.pam.tugas1.db.shared.newInstance
import com.sahiva.pam.tugas1.db.shared.schema
import kotlin.Unit

public interface LaporKampusDb : Transacter {
  public val laporanQueries: LaporanQueries

  public companion object {
    public val Schema: SqlSchema<QueryResult.Value<Unit>>
      get() = LaporKampusDb::class.schema

    public operator fun invoke(driver: SqlDriver): LaporKampusDb =
        LaporKampusDb::class.newInstance(driver)
  }
}
