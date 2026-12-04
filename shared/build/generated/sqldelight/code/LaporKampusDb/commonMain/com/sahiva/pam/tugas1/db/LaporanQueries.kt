package com.sahiva.pam.tugas1.db

import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import kotlin.Any
import kotlin.Long
import kotlin.String

public class LaporanQueries(
  driver: SqlDriver,
) : TransacterImpl(driver) {
  public fun <T : Any> semua(mapper: (
    id: Long,
    judul: String,
    lokasi: String,
    fotoUrl: String?,
    status: String,
  ) -> T): Query<T> = Query(1_342_128_494, arrayOf("Laporan"), driver, "Laporan.sq", "semua",
      "SELECT Laporan.id, Laporan.judul, Laporan.lokasi, Laporan.fotoUrl, Laporan.status FROM Laporan ORDER BY id DESC") {
      cursor ->
    mapper(
      cursor.getLong(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4)!!
    )
  }

  public fun semua(): Query<Laporan> = semua { id, judul, lokasi, fotoUrl, status ->
    Laporan(
      id,
      judul,
      lokasi,
      fotoUrl,
      status
    )
  }

  public fun <T : Any> byId(id: Long, mapper: (
    id: Long,
    judul: String,
    lokasi: String,
    fotoUrl: String?,
    status: String,
  ) -> T): Query<T> = ByIdQuery(id) { cursor ->
    mapper(
      cursor.getLong(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4)!!
    )
  }

  public fun byId(id: Long): Query<Laporan> = byId(id) { id_, judul, lokasi, fotoUrl, status ->
    Laporan(
      id_,
      judul,
      lokasi,
      fotoUrl,
      status
    )
  }

  public fun <T : Any> ambilDraf(mapper: (
    id: Long,
    judul: String,
    lokasi: String,
    deskripsi: String,
  ) -> T): Query<T> = Query(1_260_086_259, arrayOf("Draf"), driver, "Laporan.sq", "ambilDraf",
      "SELECT Draf.id, Draf.judul, Draf.lokasi, Draf.deskripsi FROM Draf WHERE id = 1") { cursor ->
    mapper(
      cursor.getLong(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3)!!
    )
  }

  public fun ambilDraf(): Query<Draf> = ambilDraf { id, judul, lokasi, deskripsi ->
    Draf(
      id,
      judul,
      lokasi,
      deskripsi
    )
  }

  public fun simpan(
    id: Long?,
    judul: String,
    lokasi: String,
    fotoUrl: String?,
    status: String,
  ) {
    driver.execute(-1_340_000_257, """
        |INSERT OR REPLACE INTO Laporan(id, judul, lokasi, fotoUrl, status)
        |VALUES (?, ?, ?, ?, ?)
        """.trimMargin(), 5) {
          bindLong(0, id)
          bindString(1, judul)
          bindString(2, lokasi)
          bindString(3, fotoUrl)
          bindString(4, status)
        }
    notifyQueries(-1_340_000_257) { emit ->
      emit("Laporan")
    }
  }

  public fun hapusSemua() {
    driver.execute(150_523_083, """DELETE FROM Laporan""", 0)
    notifyQueries(150_523_083) { emit ->
      emit("Laporan")
    }
  }

  public fun simpanDraf(
    judul: String,
    lokasi: String,
    deskripsi: String,
  ) {
    driver.execute(-858_275_374, """
        |INSERT OR REPLACE INTO Draf(id, judul, lokasi, deskripsi)
        |VALUES (1, ?, ?, ?)
        """.trimMargin(), 3) {
          bindString(0, judul)
          bindString(1, lokasi)
          bindString(2, deskripsi)
        }
    notifyQueries(-858_275_374) { emit ->
      emit("Draf")
    }
  }

  public fun hapusDraf() {
    driver.execute(1_944_083_471, """DELETE FROM Draf WHERE id = 1""", 0)
    notifyQueries(1_944_083_471) { emit ->
      emit("Draf")
    }
  }

  private inner class ByIdQuery<out T : Any>(
    public val id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("Laporan", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("Laporan", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-1_481_214_549,
        """SELECT Laporan.id, Laporan.judul, Laporan.lokasi, Laporan.fotoUrl, Laporan.status FROM Laporan WHERE id = ?""",
        mapper, 1) {
      bindLong(0, id)
    }

    override fun toString(): String = "Laporan.sq:byId"
  }
}
