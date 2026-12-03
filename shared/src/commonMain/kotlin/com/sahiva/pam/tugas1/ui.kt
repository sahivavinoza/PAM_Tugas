package com.sahiva.pam.tugas1

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =====================================================================
// BAGIAN 2: ROW, BOX, DAN MODIFIER
// =====================================================================

// Bagian 2 No. 2: BarisLokasi dengan weight(2f) dan weight(1f)
@Composable
fun BarisLokasi(lokasi: String, waktu: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color(0xFF2E7D32))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = lokasi, modifier = Modifier.weight(2f))
        Text(text = waktu, color = Color.Gray, modifier = Modifier.weight(1f))
    }
}

// Bagian 2 No. 3: LabelStatus dan FotoLaporan (Box bertumpuk)
@Composable
fun FotoAtauKosong(url: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1EDE1)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (url == null) "Belum ada foto" else "Foto tersedia",
            color = Color.Gray
        )
    }
}

@Composable
fun LabelStatus(status: StatusLaporan) {
    val (teks, warna) = when (status) {
        StatusLaporan.Baru -> "Baru" to Color(0xFFE6E2D6)
        is StatusLaporan.Diproses -> "Diproses" to Color(0xFFF6EDCF)
        is StatusLaporan.Selesai -> "Selesai" to Color(0xFFDCEFD6)
        is StatusLaporan.Ditolak -> "Ditolak" to Color(0xFFF9D6D5)
    }

    Text(
        text = teks,
        fontSize = 12.sp,
        modifier = Modifier
            .background(warna, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Composable
fun FotoLaporan(laporan: Laporan) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        // Urutan normal: Foto di belakang, LabelStatus menumpuk di atasnya
        FotoAtauKosong(laporan.fotoUrl)
        LabelStatus(laporan.status)
    }
}

// Bagian 2 No. 4: Pembuktian urutan padding(16.dp).background(...).padding(8.dp)
@Composable
fun DemoUrutanModifier() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFE2E8F0)) // Bingkai luar agar jarak padding(16.dp) terlihat jelas
    ) {
        Text(
            text = "padding(16.dp) -> background -> padding(8.dp)",
            modifier = Modifier
                .padding(16.dp)
                .background(Color(0xFFDCEFD6), RoundedCornerShape(8.dp))
                .padding(8.dp)
        )
    }
}

// =====================================================================
// BAGIAN 3: KARTULAPORAN DAN LAZYCOLUMN
// =====================================================================

// Bagian 3 No. 1: KartuLaporan dengan parameter ringkas dan onKlik
@Composable
fun KartuLaporan(
    laporan: Laporan,
    ringkas: Boolean = false,
    onKlik: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onKlik() },
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(laporan.judul, fontWeight = FontWeight.Bold)
                if (!ringkas) {
                    Text(laporan.lokasi, color = Color.Gray)
                }
            }
            LabelStatus(laporan.status)
        }
    }
}

// Contoh pemakaian KartuLaporan dengan tiga cara
@Composable
fun DemoTigaCaraKartu(contoh: Laporan) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Cara 1: Tanpa argumen opsional (memakai default ringkas = false, onKlik kosong)
        KartuLaporan(laporan = contoh)

        // Cara 2: Named argument untuk mode ringkas
        KartuLaporan(laporan = contoh, ringkas = true)

        // Cara 3: Trailing lambda untuk aksi klik
        KartuLaporan(laporan = contoh) {
            println("Kartu diklik: ${contoh.judul}")
        }
    }
}

// Bagian 3 No. 2 & 3: DaftarLaporan (LazyColumn) dan LayarUtama (filter + sortedByDescending)
@Composable
fun DaftarLaporan(
    semua: List<Laporan>,
    onPilih: (Laporan) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(semua, key = { it.id }) { laporan ->
            KartuLaporan(
                laporan = laporan,
                onKlik = { onPilih(laporan) }
            )
        }
    }
}

@Composable
fun LayarUtama(semua: List<Laporan>) {
    val aktifTerbaru = semua
        .filter { it.status !is StatusLaporan.Selesai }
        .sortedByDescending { it.id }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { /* Pertemuan 5 */ }) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Text(
                text = "LaporKampus",
                fontSize = 28.sp,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )
            Text(
                text = "${aktifTerbaru.size} laporan aktif",
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            DaftarLaporan(
                semua = aktifTerbaru,
                onPilih = { println("Dipilih #${it.id}") }
            )
        }
    }
}

// Bagian 3 No. 3: Generator 200 laporan untuk uji LazyColumn vs Column + forEach
fun buat200Laporan(): List<Laporan> {
    return List(200) { index ->
        val id = index + 1
        Laporan(
            id = id,
            judul = "Laporan Fasilitas #$id",
            lokasi = "Gedung Kuliah ${(id % 5) + 1}",
            fotoUrl = null,
            status = if (id % 3 == 0) StatusLaporan.Selesai("Selesai") else StatusLaporan.Baru
        )
    }
}

// Bagian 3 No. 4: Fungsi ulangi menerima lambda (Int) -> Unit
fun ulangi(kali: Int, aksi: (Int) -> Unit) {
    for (i in 1..kali) {
        aksi(i)
    }
}

// =====================================================================
// BAGIAN 4 NO. 3: MY PROFILE APP
// =====================================================================

@Composable
fun ProfileHeader(
    name: String,
    role: String,
    bio: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color(0xFFDCEFD6))
                .border(2.dp, Color(0xFF2E7D32), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SV",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            text = role,
            fontSize = 14.sp,
            color = Color(0xFF2E7D32),
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = bio,
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun InfoItemRow(
    badgeText: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ProfileSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun MyProfileScreen() {
    var showContact by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileHeader(
            name = "Sahiva Syamdo Vinoza",
            role = "Mahasiswi Teknik Informatika — ITERA",
            bio = "Berfokus pada pengembangan aplikasi Full-Stack, Mobile Multiplatform, dan Artificial Intelligence."
        )

        Button(
            onClick = { showContact = !showContact },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (showContact) "Sembunyikan Info Kontak" else "Tampilkan Info Kontak")
        }

        AnimatedVisibility(visible = showContact) {
            ProfileSectionCard(title = "Informasi Kontak") {
                InfoItemRow(
                    badgeText = "@",
                    label = "Email",
                    value = "sahiva.123140194@student.itera.ac.id"
                )
                InfoItemRow(
                    badgeText = "HP",
                    label = "Phone",
                    value = "+62 812-3456-7890"
                )
                InfoItemRow(
                    badgeText = "ID",
                    label = "Location",
                    value = "Bandar Lampung, Indonesia"
                )
            }
        }
    }
}