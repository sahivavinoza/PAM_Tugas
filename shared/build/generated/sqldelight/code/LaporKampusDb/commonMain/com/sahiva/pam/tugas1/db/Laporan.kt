package com.sahiva.pam.tugas1.db

import kotlin.Long
import kotlin.String

public data class Laporan(
  public val id: Long,
  public val judul: String,
  public val lokasi: String,
  public val fotoUrl: String?,
  public val status: String,
)
