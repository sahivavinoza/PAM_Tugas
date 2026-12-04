package com.sahiva.pam.tugas1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun App() {
    val profileViewModel: ProfileViewModel = viewModel { ProfileViewModel() }
    val profileState by profileViewModel.uiState.collectAsState()
    val daftarLaporan by PenyimpananLaporan.daftar.collectAsState()

    val skemaWarna = if (profileState.isDarkMode) darkColorScheme() else lightColorScheme()

    MaterialTheme(colorScheme = skemaWarna) {
        Surface(modifier = Modifier.fillMaxSize()) {
            var layarAktif by remember { mutableStateOf("laporan") }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (layarAktif == "profil") {
                        Button(onClick = { layarAktif = "profil" }) { Text("My Profile App") }
                    } else {
                        OutlinedButton(onClick = { layarAktif = "profil" }) { Text("My Profile App") }
                    }

                    if (layarAktif == "laporan") {
                        Button(onClick = { layarAktif = "laporan" }) { Text("LaporKampus") }
                    } else {
                        OutlinedButton(onClick = { layarAktif = "laporan" }) { Text("LaporKampus") }
                    }

                    if (layarAktif == "form") {
                        Button(onClick = { layarAktif = "form" }) { Text("+ Form") }
                    } else {
                        OutlinedButton(onClick = { layarAktif = "form" }) { Text("+ Form") }
                    }
                }

                when (layarAktif) {
                    "profil" -> MyProfileScreen(viewModel = profileViewModel)
                    "form" -> FormLaporanScreen(onSelesai = { layarAktif = "laporan" })
                    else -> LayarUtama(
                        semua = daftarLaporan,
                        onTambahKlik = { layarAktif = "form" }
                    )
                }
            }
        }
    }
}