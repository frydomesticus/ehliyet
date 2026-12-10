package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sorular")
data class SoruEntity(
    @PrimaryKey val id: String,
    val ders: String,
    val metin: String,
    val gorsel: String?,
    val sikA: String,
    val sikB: String,
    val sikC: String,
    val sikD: String,
    val dogru: Int,
    val aciklama: String,
    val favori: Boolean
)

@Entity(tableName = "cevaplar")
data class CevapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val soruId: String,
    val secilen: Int,
    val dogruMu: Boolean,
    val tarih: Long
)

@Entity(tableName = "sinav_sonuclari")
data class SinavSonucuEntity(
    @PrimaryKey val id: String,
    val tarih: Long,
    val puan: Int,
    val dogru: Int,
    val yanlis: Int,
    val bos: Int,
    val dersDagilimiJson: String,
    val sureSn: Int,
    val detaylarJson: String
)

@Entity(tableName = "arac_modelleri")
data class AracModeliEntity(
    @PrimaryKey val id: String,
    val ad: String,
    val tip: String,
    val dosyaYolu: String,
    val dosyaBoyutu: Long,
    val parcaEslesmeleriJson: String,
    val menteseAyarlariJson: String
)
