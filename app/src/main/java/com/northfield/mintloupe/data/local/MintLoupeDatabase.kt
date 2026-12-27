package com.northfield.mintloupe.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.mintloupe.domain.OpticalFilterMode
import com.northfield.mintloupe.domain.SpecimenKind
import com.northfield.mintloupe.domain.SpecimenRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "specimens")
data class SpecimenEntity(
    @PrimaryKey val id: String,
    val title: String,
    val seriesId: String,
    val mintMark: String,
    val year: Int,
    val kind: String,
    val sheldonGrade: Int,
    val metalSymbol: String,
    val grossWeightGrams: Double,
    val netPurity: Double,
    val meltValueUsd: Double,
    val filterUsed: String,
    val zoomLevel: Float,
    val rakingAngleDeg: Int,
    val notes: String,
    val varietyCode: String,
    val varietyVerified: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "variety_checks")
data class VarietyCheckEntity(
    @PrimaryKey val varietyId: String,
    val verified: Boolean,
    val updatedAtEpochMs: Long,
)

@Dao
interface SpecimenDao {
    @Query("SELECT * FROM specimens ORDER BY updatedAtEpochMs DESC")
    fun observeSpecimens(): Flow<List<SpecimenEntity>>

    @Query("SELECT * FROM specimens ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllSpecimens(): List<SpecimenEntity>

    @Upsert
    suspend fun upsertSpecimen(entity: SpecimenEntity)

    @Upsert
    suspend fun upsertAll(entities: List<SpecimenEntity>)

    @Query("DELETE FROM specimens WHERE id = :id")
    suspend fun deleteSpecimenById(id: String)

    @Query("SELECT * FROM variety_checks")
    fun observeVarietyChecks(): Flow<List<VarietyCheckEntity>>

    @Upsert
    suspend fun upsertVarietyCheck(entity: VarietyCheckEntity)
}

@Database(
    entities = [SpecimenEntity::class, VarietyCheckEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class MintLoupeDatabase : RoomDatabase() {
    abstract fun specimenDao(): SpecimenDao

    companion object {
        @Volatile
        private var instance: MintLoupeDatabase? = null

        fun getInstance(context: Context): MintLoupeDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MintLoupeDatabase::class.java,
                    "mint_loupe.db",
                ).build().also { instance = it }
            }
        }
    }
}

fun SpecimenEntity.toDomain(): SpecimenRecord = SpecimenRecord(
    id = id,
    title = title,
    seriesId = seriesId,
    mintMark = mintMark,
    year = year,
    kind = runCatching { SpecimenKind.valueOf(kind) }.getOrDefault(SpecimenKind.COIN),
    sheldonGrade = sheldonGrade.coerceIn(1, 70),
    metalSymbol = metalSymbol,
    grossWeightGrams = grossWeightGrams,
    netPurity = netPurity,
    meltValueUsd = meltValueUsd,
    filterUsed = runCatching { OpticalFilterMode.valueOf(filterUsed) }
        .getOrDefault(OpticalFilterMode.RAKING_CONTRAST),
    zoomLevel = zoomLevel,
    rakingAngleDeg = rakingAngleDeg,
    notes = notes,
    varietyCode = varietyCode,
    varietyVerified = varietyVerified,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun SpecimenRecord.toEntity(): SpecimenEntity = SpecimenEntity(
    id = id,
    title = title,
    seriesId = seriesId,
    mintMark = mintMark,
    year = year,
    kind = kind.name,
    sheldonGrade = sheldonGrade,
    metalSymbol = metalSymbol,
    grossWeightGrams = grossWeightGrams,
    netPurity = netPurity,
    meltValueUsd = meltValueUsd,
    filterUsed = filterUsed.name,
    zoomLevel = zoomLevel,
    rakingAngleDeg = rakingAngleDeg,
    notes = notes,
    varietyCode = varietyCode,
    varietyVerified = varietyVerified,
    updatedAtEpochMs = updatedAtEpochMs,
)

class LocalVaultRepository(private val dao: SpecimenDao) {
    val specimensFlow: Flow<List<SpecimenRecord>> = dao.observeSpecimens().map { list ->
        list.map { it.toDomain() }
    }

    val verifiedVarietiesFlow: Flow<Set<String>> = dao.observeVarietyChecks().map { list ->
        list.filter { it.verified }.map { it.varietyId }.toSet()
    }

    suspend fun saveSpecimen(record: SpecimenRecord) {
        dao.upsertSpecimen(record.toEntity())
    }

    suspend fun importSpecimens(records: List<SpecimenRecord>) {
        dao.upsertAll(records.map { it.toEntity() })
    }

    suspend fun deleteSpecimen(id: String) {
        dao.deleteSpecimenById(id)
    }

    suspend fun setVarietyVerified(varietyId: String, verified: Boolean) {
        dao.upsertVarietyCheck(
            VarietyCheckEntity(
                varietyId = varietyId,
                verified = verified,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun snapshotAll(): List<SpecimenRecord> = dao.getAllSpecimens().map { it.toDomain() }
}
