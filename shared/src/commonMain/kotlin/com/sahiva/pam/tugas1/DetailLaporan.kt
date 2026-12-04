package com.sahiva.pam.tugas1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Tiga keadaan layar detail
sealed interface DetailUiState {
    data object Memuat : DetailUiState
    data class Berhasil(val laporan: Laporan) : DetailUiState
    data class TidakDitemukan(val pesan: String) : DetailUiState
}

class DetailViewModel(private val laporanId: Int) : ViewModel() {
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Memuat)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(250) // simulasi pemuatan awal
            PenyimpananLaporan.daftar.collect { daftar ->
                val ditemukan = daftar.find { it.id == laporanId }
                _uiState.value = if (ditemukan != null) {
                    DetailUiState.Berhasil(ditemukan)
                } else {
                    DetailUiState.TidakDitemukan("Laporan dengan ID #$laporanId tidak ditemukan.")
                }
            }
        }
    }

    fun tandaiDiproses() {
        PenyimpananLaporan.ubahStatus(laporanId, StatusLaporan.Diproses("Tim Sarpras"))
    }

    fun tandaiSelesai() {
        PenyimpananLaporan.ubahStatus(laporanId, StatusLaporan.Selesai("Sudah diperbaiki"))
    }
}

@Composable
fun LayarDetail(
    laporanId: Int,
    onKembali: () -> Unit,
    viewModel: DetailViewModel = viewModel(key = "detail_$laporanId") { DetailViewModel(laporanId) }
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is DetailUiState.Memuat -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Memuat detail laporan...")
                }
            }
        }

        is DetailUiState.TidakDitemukan -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = state.pesan,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                    Button(onClick = onKembali) {
                        Text("Kembali ke Daftar")
                    }
                }
            }
        }

        is DetailUiState.Berhasil -> {
            val laporan = state.laporan
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Detail Laporan #${laporan.id}", fontSize = 22.sp, fontWeight = FontWeight.Bold)

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(laporan.judul, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Lokasi: ${laporan.lokasi}", color = Color.Gray)
                        LabelStatus(laporan.status)
                    }
                }

                Text("Ubah Status Laporan:", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.tandaiDiproses() }) {
                        Text("Proses")
                    }
                    Button(onClick = { viewModel.tandaiSelesai() }) {
                        Text("Selesai")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onKembali) {
                        Text("Kembali")
                    }
                }
            }
        }
    }
}