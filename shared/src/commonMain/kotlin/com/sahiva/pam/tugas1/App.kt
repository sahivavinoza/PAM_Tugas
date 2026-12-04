package com.sahiva.pam.tugas1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

fun pindahTab(nav: NavHostController, tujuan: Any) {
    nav.navigate(tujuan) {
        nav.graph.findStartDestination().route?.let { ruteAwal ->
            popUpTo(ruteAwal) {
                saveState = true
            }
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun App() {
    val profileViewModel: ProfileViewModel = viewModel { ProfileViewModel() }
    val profileState by profileViewModel.uiState.collectAsState()

    val daftarViewModel: DaftarLaporanViewModel = viewModel { DaftarLaporanViewModel() }
    val daftarState by daftarViewModel.uiState.collectAsState()

    val skemaWarna = if (profileState.isDarkMode) darkColorScheme() else lightColorScheme()

    MaterialTheme(colorScheme = skemaWarna) {
        val nav = rememberNavController()
        val backStackEntry by nav.currentBackStackEntryAsState()
        val destinasiSaatIni = backStackEntry?.destination

        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = destinasiSaatIni?.hasRoute<RuteDaftar>() == true,
                        onClick = { pindahTab(nav, RuteDaftar) },
                        icon = { Text("📋") },
                        label = { Text("Daftar") }
                    )
                    NavigationBarItem(
                        selected = destinasiSaatIni?.hasRoute<RuteForm>() == true,
                        onClick = { pindahTab(nav, RuteForm) },
                        icon = { Text("➕") },
                        label = { Text("Tambah") }
                    )
                    NavigationBarItem(
                        selected = destinasiSaatIni?.hasRoute<RuteProfil>() == true,
                        onClick = { pindahTab(nav, RuteProfil) },
                        icon = { Text("👤") },
                        label = { Text("Profil") }
                    )
                }
            }
        ) { paddingDalam ->
            NavHost(
                navController = nav,
                startDestination = RuteDaftar,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingDalam)
            ) {
                composable<RuteDaftar> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(onClick = { nav.navigate(RuteDetail(999)) }) {
                                Text("Uji ID 999")
                            }
                            OutlinedButton(onClick = { nav.navigate(RuteTentang) }) {
                                Text("Tentang")
                            }
                        }
                        LayarUtama(
                            uiState = daftarState,
                            onCobaLagi = { daftarViewModel.muatUlang() },
                            onTambahKlik = { pindahTab(nav, RuteForm) },
                            onPilihLaporan = { id -> nav.navigate(RuteDetail(id)) }
                        )
                    }
                }

                composable<RuteDetail> { entry ->
                    val rute = entry.toRoute<RuteDetail>()
                    LayarDetail(
                        laporanId = rute.laporanId,
                        onKembali = { nav.popBackStack() }
                    )
                }

                composable<RuteForm> {
                    FormLaporanScreen(
                        onSelesai = { pindahTab(nav, RuteDaftar) },
                        onLaporanDitambahkan = { baru -> daftarViewModel.sisipkanLaporanBaru(baru) }
                    )
                }

                composable<RuteProfil> {
                    MyProfileScreen(viewModel = profileViewModel)
                }

                composable<RuteTentang> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Tentang LaporKampus", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Aplikasi pelaporan fasilitas kampus berbasis Compose Multiplatform, Navigation Compose, dan Ktor Client.")
                        Button(onClick = { nav.popBackStack() }) {
                            Text("Kembali")
                        }
                    }
                }
            }
        }
    }
}