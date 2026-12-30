package com.umadnan.alkhayta.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "pattern_records")
data class PatternRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientName: String,
    val patternTypeName: String,
    val patternTypeTitleAr: String,
    val gregorianDate: String,
    val hijriDate: String,
    val bustCm: Double,
    val waistCm: Double,
    val hipCm: Double,
    val shoulderWidthCm: Double,
    val garmentLengthCm: Double,
    val sleeveLengthCm: Double,
    val neckCm: Double,
    val seamAllowanceCm: Double,
    val fabricTypeAr: String,
    val fabricMeters: Double,
    val easeTitleAr: String,
    val summaryMetricsText: String,
    val notes: String,
    val status: String = "قيد التفصيل"
)

@Dao
interface PatternRecordDao {
    @Query("SELECT * FROM pattern_records ORDER BY id DESC")
    fun getAll(): Flow<List<PatternRecordEntity>>

    @Query("SELECT * FROM pattern_records WHERE clientName LIKE '%' || :q || '%' OR patternTypeTitleAr LIKE '%' || :q || '%' OR hijriDate LIKE '%' || :q || '%' ORDER BY id DESC")
    fun search(q: String): Flow<List<PatternRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: PatternRecordEntity): Long

    @Update
    suspend fun update(record: PatternRecordEntity)

    @Delete
    suspend fun delete(record: PatternRecordEntity)

    @Query("SELECT COUNT(*) FROM pattern_records")
    fun getCount(): Flow<Int>
}

@Database(entities = [PatternRecordEntity::class], version = 1, exportSchema = false)
abstract class PatternDatabase : RoomDatabase() {
    abstract fun patternRecordDao(): PatternRecordDao

    companion object {
        @Volatile
        private var INSTANCE: PatternDatabase? = null

        fun getInstance(context: Context): PatternDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PatternDatabase::class.java,
                    "alkhayta_um_adnan.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
