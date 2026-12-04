package com.sahiva.pam.tugas1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(
        listOf(
            Laporan(1, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Baru),
            Laporan(2, "AC mati", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
            Laporan(3, "Keran bocor", "Perpustakaan", null, StatusLaporan.Selesai("Keran diganti")),
            Laporan(4, "WiFi lambat", "Lab Komputer 2", null, StatusLaporan.Baru)
        )
    )
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    fun tambahLaporan(baru: Laporan) {
        _daftar.update { lama -> listOf(baru) + lama }
    }

    fun ubahStatus(id: Int, statusBaru: StatusLaporan) {
        _daftar.update { lama ->
            lama.map { item ->
                if (item.id == id) item.copy(status = statusBaru) else item
            }
        }
    }
}

@Composable
fun KolomTeks(
    label: String,
    nilai: String,
    onUbah: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth()
    )
}

data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
    val sedangMengirim: Boolean = false,
    val statusPesan: String? = null,
    val laporanTerkirim: Laporan? = null,
    val pesanGalat: String? = null
) {
    val bisaKirim: Boolean
        get() = judul.trim().length >= 3 && lokasi.isNotBlank() && !sedangMengirim

    val selesai: Boolean
        get() = statusPesan == "Laporan terkirim"
}

class FormLaporanViewModel(
    private val sumber: SumberLaporanJaringan = SumberLaporanJaringan(),
    private val sumberOffline: SumberLaporanOffline = SumberLaporanOffline()
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    init {
        val drafTersimpan = sumberOffline.ambilDraf()
        if (drafTersimpan != null) {
            _uiState.update {
                it.copy(
                    judul = drafTersimpan.judul,
                    lokasi = drafTersimpan.lokasi,
                    deskripsi = drafTersimpan.deskripsi
                )
            }
        }
    }

    fun ubahJudul(nilai: String) {
        _uiState.update {
            val galat = if (nilai.isNotEmpty() && nilai.trim().length < 3) {
                "Judul minimal 3 huruf"
            } else {
                null
            }
            val baru = it.copy(judul = nilai, pesanGalat = galat)
            sumberOffline.simpanDraf(baru.judul, baru.lokasi, baru.deskripsi)
            baru
        }
    }

    fun ubahLokasi(nilai: String) {
        _uiState.update {
            val baru = it.copy(lokasi = nilai)
            sumberOffline.simpanDraf(baru.judul, baru.lokasi, baru.deskripsi)
            baru
        }
    }

    fun ubahDeskripsi(nilai: String) {
        _uiState.update {
            val baru = it.copy(deskripsi = nilai)
            sumberOffline.simpanDraf(baru.judul, baru.lokasi, baru.deskripsi)
            baru
        }
    }

    fun kosongkan() {
        sumberOffline.hapusDraf()
        _uiState.value = FormLaporanUiState()
    }

    fun konsumsiSelesai() {
        _uiState.update { it.copy(statusPesan = null, laporanTerkirim = null) }
    }

    fun kirim() {
        val state = _uiState.value
        if (state.judul.trim().length < 3) {
            _uiState.update { it.copy(pesanGalat = "Judul minimal 3 huruf") }
            return
        }
        if (state.lokasi.isBlank()) {
            _uiState.update { it.copy(pesanGalat = "Lokasi tidak boleh kosong") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMengirim = true, pesanGalat = null, statusPesan = "Mengirim...")
            }
            sumber.kirim(state.judul, state.lokasi).fold(
                onSuccess = { laporanBaru ->
                    PenyimpananLaporan.tambahLaporan(laporanBaru)
                    sumberOffline.simpanSatuLokal(laporanBaru)
                    sumberOffline.hapusDraf()
                    _uiState.value = FormLaporanUiState(
                        statusPesan = "Laporan terkirim",
                        laporanTerkirim = laporanBaru
                    )
                },
                onFailure = { galat ->
                    _uiState.update {
                        it.copy(
                            sedangMengirim = false,
                            statusPesan = null,
                            pesanGalat = pesanUntuk(galat)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun FormLaporanScreen(
    onSelesai: () -> Unit,
    onLaporanDitambahkan: (Laporan) -> Unit = {},
    viewModel: FormLaporanViewModel = viewModel { FormLaporanViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.statusPesan) {
        if (uiState.selesai) {
            uiState.laporanTerkirim?.let { onLaporanDitambahkan(it) }
            viewModel.konsumsiSelesai()
            onSelesai()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Buat Laporan Baru", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        KolomTeks(
            label = "Judul Laporan",
            nilai = uiState.judul,
            onUbah = viewModel::ubahJudul
        )

        KolomTeks(
            label = "Lokasi Kejadian",
            nilai = uiState.lokasi,
            onUbah = viewModel::ubahLokasi
        )

        KolomTeks(
            label = "Deskripsi Singkat",
            nilai = uiState.deskripsi,
            onUbah = viewModel::ubahDeskripsi
        )

        if (uiState.pesanGalat != null) {
            Text(
                text = uiState.pesanGalat!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.kirim() },
                enabled = uiState.bisaKirim
            ) {
                Text(if (uiState.sedangMengirim) "Mengirim..." else "Kirim")
            }

            OutlinedButton(
                onClick = { viewModel.kosongkan() },
                enabled = !uiState.sedangMengirim
            ) {
                Text("Kosongkan")
            }

            TextButton(onClick = onSelesai) {
                Text("Batal")
            }
        }
    }
}