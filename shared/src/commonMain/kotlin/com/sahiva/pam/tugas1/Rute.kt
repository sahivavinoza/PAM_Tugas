package com.sahiva.pam.tugas1

import kotlinx.serialization.Serializable

// Lima rute bertipe (type-safe navigation)
@Serializable
data object RuteDaftar

@Serializable
data class RuteDetail(val laporanId: Int)

@Serializable
data object RuteForm

@Serializable
data object RuteProfil

@Serializable
data object RuteTentang