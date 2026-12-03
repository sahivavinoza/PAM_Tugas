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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun App() {
    MaterialTheme {
        var layarAktif by remember { mutableStateOf("laporan") }

        val contohLaporan = listOf(
            Laporan(1, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Baru),
            Laporan(2, "AC mati", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
            Laporan(3, "Keran bocor", "Perpustakaan", null, StatusLaporan.Selesai("Keran diganti")),
            Laporan(4, "WiFi lambat", "Lab Komputer 2", null, StatusLaporan.Baru)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SapaanPelapor(nama = "Sahiva")
                TombolAksi()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (layarAktif == "profil") {
                    Button(onClick = { layarAktif = "profil" }) { Text("My Profile App") }
                    OutlinedButton(onClick = { layarAktif = "laporan" }) { Text("LaporKampus") }
                } else {
                    OutlinedButton(onClick = { layarAktif = "profil" }) { Text("My Profile App") }
                    Button(onClick = { layarAktif = "laporan" }) { Text("LaporKampus") }
                }
            }

            if (layarAktif == "profil") {
                MyProfileScreen()
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DemoUrutanModifier()
                        FotoLaporan(contohLaporan.first())
                    }
                    LayarUtama(contohLaporan)
                }
            }
        }
    }
}