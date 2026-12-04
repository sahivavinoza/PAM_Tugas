package com.sahiva.pam.tugas1

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.sahiva.pam.tugas1.db.Draf
import com.sahiva.pam.tugas1.db.LaporKampusDb
import com.sahiva.pam.tugas1.db.Laporan as LaporanRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private fun StatusLaporan.keTeksDb(): String = when (this) {
    StatusLaporan.Baru -> "Baru"
    is StatusLaporan.Diproses -> "Diproses"
    is StatusLaporan.Selesai -> "Selesai"
    is StatusLaporan.Ditolak -> "Ditolak"
}

private fun teksDbKeStatus(teks: String): StatusLaporan = when (teks) {
    "Diproses" -> StatusLaporan.Diproses("Tim Sarpras")
    "Selesai" -> StatusLaporan.Selesai("Sudah diperbaiki")
    "Ditolak" -> StatusLaporan.Ditolak("Laporan ditolak")
    else -> StatusLaporan.Baru
}

private fun LaporanRow.keDomain(): Laporan = Laporan(
    id = id.toInt(),
    judul = judul,
    lokasi = lokasi,
    fotoUrl = fotoUrl,
    status = teksDbKeStatus(status)
)

class SumberLaporanOffline(
    private val db: LaporKampusDb = DatabaseProvider.database,
    private val api: LaporanApi = LaporanApi()
) {
    private val queries = db.laporanQueries

    // Memantau seluruh data laporan dari database lokal secara reaktif
    fun pantauSemua(): Flow<List<Laporan>> =
        queries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { baris -> baris.map { it.keDomain() } }

    // Mengambil data terbaru dari jaringan lalu memperbarui database lokal
    suspend fun segarkan(): Result<Unit> = runCatching {
        val terbaru = api.ambilSemua().map { it.keLaporan() }
        db.transaction {
            queries.hapusSemua()
            terbaru.forEach { item ->
                queries.simpan(
                    id = item.id.toLong(),
                    judul = item.judul,
                    lokasi = item.lokasi,
                    fotoUrl = item.fotoUrl,
                    status = item.status.keTeksDb()
                )
            }
        }
    }

    fun simpanSatuLokal(item: Laporan) {
        queries.simpan(
            id = item.id.toLong(),
            judul = item.judul,
            lokasi = item.lokasi,
            fotoUrl = item.fotoUrl,
            status = item.status.keTeksDb()
        )
    }

    // Operasi Draf Form Otomatis
    fun ambilDraf(): Draf? = queries.ambilDraf().executeAsOneOrNull()

    fun simpanDraf(judul: String, lokasi: String, deskripsi: String) {
        queries.simpanDraf(judul = judul, lokasi = lokasi, deskripsi = deskripsi)
    }

    fun hapusDraf() {
        queries.hapusDraf()
    }
}