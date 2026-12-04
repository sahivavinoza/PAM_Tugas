package com.sahiva.pam.tugas1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val daftar: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
    data object Kosong : DaftarUiState
}

class DaftarLaporanViewModel(
    private val sumberOffline: SumberLaporanOffline = SumberLaporanOffline()
) : ViewModel() {
    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState: StateFlow<DaftarUiState> = _uiState.asStateFlow()

    private var cacheTerakhir: List<Laporan> = emptyList()

    init {
        viewModelScope.launch {
            sumberOffline.pantauSemua().collect { daftarLokal ->
                cacheTerakhir = daftarLokal
                if (daftarLokal.isNotEmpty()) {
                    _uiState.value = DaftarUiState.Berhasil(daftarLokal)
                }
            }
        }
        muatUlang()
    }

    fun muatUlang() {
        viewModelScope.launch {
            if (cacheTerakhir.isEmpty()) {
                _uiState.value = DaftarUiState.Memuat
            }
            sumberOffline.segarkan().fold(
                onSuccess = {
                    if (cacheTerakhir.isEmpty()) {
                        _uiState.value = DaftarUiState.Kosong
                    }
                },
                onFailure = { galat ->
                    if (cacheTerakhir.isEmpty()) {
                        _uiState.value = DaftarUiState.Gagal(pesanUntuk(galat))
                    }
                }
            )
        }
    }

    fun sisipkanLaporanBaru(baru: Laporan) {
        sumberOffline.simpanSatuLokal(baru)
    }
}