package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SoruDao {
    @Query("SELECT * FROM sorular ORDER BY id ASC")
    fun observeAll(): Flow<List<SoruEntity>>

    @Query("SELECT * FROM sorular ORDER BY id ASC")
    suspend fun getAllOnce(): List<SoruEntity>

    @Query("SELECT COUNT(*) FROM sorular")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SoruEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SoruEntity)

    @Query("UPDATE sorular SET favori = :favori WHERE id = :id")
    suspend fun updateFavori(id: String, favori: Boolean)

    @Query("DELETE FROM sorular WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM sorular")
    suspend fun deleteAll()
}

@Dao
interface CevapDao {
    @Query("SELECT * FROM cevaplar ORDER BY tarih DESC")
    fun observeAll(): Flow<List<CevapEntity>>

    @Query("SELECT * FROM cevaplar ORDER BY tarih DESC")
    suspend fun getAllOnce(): List<CevapEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CevapEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CevapEntity>)

    @Query("DELETE FROM cevaplar")
    suspend fun deleteAll()
}

@Dao
interface SinavSonucuDao {
    @Query("SELECT * FROM sinav_sonuclari ORDER BY tarih DESC")
    fun observeAll(): Flow<List<SinavSonucuEntity>>

    @Query("SELECT * FROM sinav_sonuclari ORDER BY tarih DESC")
    suspend fun getAllOnce(): List<SinavSonucuEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SinavSonucuEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SinavSonucuEntity>)

    @Query("DELETE FROM sinav_sonuclari")
    suspend fun deleteAll()
}

@Dao
interface AracModeliDao {
    @Query("SELECT * FROM arac_modelleri ORDER BY CASE WHEN id = 'default_procedural_sedan' THEN 0 ELSE 1 END, ad ASC")
    fun observeAll(): Flow<List<AracModeliEntity>>

    @Query("SELECT * FROM arac_modelleri")
    suspend fun getAllOnce(): List<AracModeliEntity>

    @Query("SELECT COUNT(*) FROM arac_modelleri")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AracModeliEntity)

    @Update
    suspend fun update(item: AracModeliEntity)

    @Query("DELETE FROM arac_modelleri WHERE id = :id")
    suspend fun deleteById(id: String)
}
