package com.sahiva.pam.tugas1

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// =====================================================================
// BAGIAN 1 NO. 4: FUNGSI artiStatus DENGAN CABANG 3xx
// =====================================================================
fun artiStatus(kode: Int): String = when (kode) {
    in 200..299 -> "Berhasil"
    in 300..399 -> "Dialihkan (Redirect)"
    in 400..499 -> "Kesalahan Klien"
    in 500..599 -> "Kesalahan Server"
    else -> "Kode tidak dikenal"
}

// =====================================================================
// BAGIAN 2 NO. 1: DTO (DATA TRANSFER OBJECT) UNTUK REST API
// =====================================================================
@Serializable
data class LaporanDto(
    val id: Int,
    @SerialName("title") val judul: String,
    @SerialName("body") val lokasi: String
)

@Serializable
data class BuatLaporanDto(
    @SerialName("title") val judul: String,
    @SerialName("body") val lokasi: String,
    val userId: Int = 1
)

// =====================================================================
// BAGIAN 2 NO. 3: buatClient() DAN LaporanApi (GET SEMUA, GET SATU, POST)
// =====================================================================
fun buatClient(): HttpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            }
        )
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
        connectTimeoutMillis = 10_000
    }
}

class LaporanApi(
    private val client: HttpClient = buatClient(),
    private val baseUrl: String = "https://jsonplaceholder.typicode.com"
) {
    suspend fun ambilSemua(): List<LaporanDto> =
        client.get("$baseUrl/posts").body<List<LaporanDto>>().take(15)

    suspend fun ambilSatu(id: Int): LaporanDto =
        client.get("$baseUrl/posts/$id").body()

    suspend fun kirim(baru: BuatLaporanDto): LaporanDto =
        client.post("$baseUrl/posts") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}

// =====================================================================
// BAGIAN 3 NO. 1: pesanUntuk, keLaporan(), DAN SumberLaporanJaringan
// =====================================================================
fun LaporanDto.keLaporan(): Laporan = Laporan(
    id = id,
    judul = judul.replaceFirstChar { it.uppercase() },
    lokasi = lokasi.lines().firstOrNull()?.take(45) ?: "Kampus ITERA",
    fotoUrl = null,
    status = StatusLaporan.Baru
)

fun pesanUntuk(e: Throwable): String {
    val namaClass = e::class.simpleName.orEmpty()
    val pesanAsli = e.message.orEmpty()
    return when {
        e is HttpRequestTimeoutException || namaClass.contains("Timeout", ignoreCase = true) ->
            "Koneksi habis waktu. Coba lagi beberapa saat."
        e is ClientRequestException ->
            if (e.response.status.value == 404) "Data laporan tidak ditemukan (404)."
            else "Permintaan ditolak server (${e.response.status.value})."
        e is ServerResponseException ->
            "Server sedang bermasalah (${e.response.status.value})."
        namaClass.contains("UnknownHost", ignoreCase = true) ||
                namaClass.contains("Connect", ignoreCase = true) ||
                namaClass.contains("UnresolvedAddress", ignoreCase = true) ||
                pesanAsli.contains("Unable to resolve host", ignoreCase = true) ->
            "Tidak ada koneksi internet. Periksa jaringan atau mode pesawat."
        else ->
            "Terjadi gangguan jaringan: ${e.message ?: "kesalahan tidak diketahui"}"
    }
}

class SumberLaporanJaringan(
    private val api: LaporanApi = LaporanApi()
) {
    suspend fun ambilSemua(): Result<List<Laporan>> = runCatching {
        api.ambilSemua().map { it.keLaporan() }
    }

    suspend fun ambilSatu(id: Int): Result<Laporan> = runCatching {
        api.ambilSatu(id).keLaporan()
    }

    suspend fun kirim(judul: String, lokasi: String): Result<Laporan> = runCatching {
        val dto = api.kirim(
            BuatLaporanDto(
                judul = judul.trim(),
                lokasi = lokasi.trim()
            )
        )
        dto.keLaporan()
    }
}