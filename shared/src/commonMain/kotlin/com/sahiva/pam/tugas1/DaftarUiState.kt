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
    private val sumber: SumberLaporanJaringan = SumberLaporanJaringan()
) : ViewModel() {
    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState: StateFlow<DaftarUiState> = _uiState.asStateFlow()

    init {
        muatUlang()
    }

    fun muatUlang() {
        viewModelScope.launch {
            _uiState.value = DaftarUiState.Memuat
            sumber.ambilSemua().fold(
                onSuccess = { hasil ->
                    _uiState.value = if (hasil.isEmpty()) {
                        DaftarUiState.Kosong
                    } else {
                        DaftarUiState.Berhasil(hasil)
                    }
                },
                onFailure = { galat ->
                    _uiState.value = DaftarUiState.Gagal(pesanUntuk(galat))
                }
            )
        }
    }

    fun sisipkanLaporanBaru(baru: Laporan) {
        val lama = (_uiState.value as? DaftarUiState.Berhasil)?.daftar.orEmpty()
        _uiState.value = DaftarUiState.Berhasil(listOf(baru) + lama)
    }
}