package com.sahiva.pam.tugas1

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

interface Sumber<T> {
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
}

fun contohLaporan(id: Int) = Laporan(id, "Proyektor mati", "GKU 1 R201", null)

class SumberLaporanPalsu : Sumber<Laporan> {
    override suspend fun ambil(id: Int): Laporan {
        delay(1000)
        return contohLaporan(id)
    }

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val awal = contohLaporan(id)
        emit(awal.copy(status = StatusLaporan.Baru))
        delay(1500)
        emit(awal.copy(status = StatusLaporan.Diproses("Pak Joko")))
        delay(2000)
        emit(awal.copy(status = StatusLaporan.Selesai("Lampu proyektor diganti")))
    }
}

suspend fun ambilLaporan(id: Int): Laporan {
    delay(1000)
    return Laporan(id, "Proyektor mati", "GKU 1 R201", null)
}

suspend fun ambilRiwayat(id: Int): List<String> {
    delay(800)
    return listOf("Dikirim 08.10", "Diterima 08.40")
}

suspend fun muatDetail(id: Int): Laporan = withContext(Dispatchers.IO) {
    ambilLaporan(id)
}

fun pantauStatus(id: Int): Flow<StatusLaporan> = flow {
    emit(StatusLaporan.Baru)
    delay(1500)
    emit(StatusLaporan.Diproses("Pak Joko"))
    delay(2000)
    emit(StatusLaporan.Selesai("Lampu proyektor diganti"))
}