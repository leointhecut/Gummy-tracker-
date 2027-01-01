package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.DefaultGmpData
import com.example.model.GmpAppState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Entity(tableName = "gmp_state_store")
data class GmpStateEntity(
    @PrimaryKey val id: Int = 1,
    val stateJson: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface GmpStateDao {
    @Query("SELECT * FROM gmp_state_store WHERE id = 1 LIMIT 1")
    fun observeState(): Flow<GmpStateEntity?>

    @Query("SELECT * FROM gmp_state_store WHERE id = 1 LIMIT 1")
    suspend fun getStateOnce(): GmpStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveState(entity: GmpStateEntity)
}

@Database(entities = [GmpStateEntity::class], version = 1, exportSchema = false)
abstract class GmpDatabase : RoomDatabase() {
    abstract fun gmpStateDao(): GmpStateDao

    companion object {
        @Volatile
        private var INSTANCE: GmpDatabase? = null

        fun getInstance(context: Context): GmpDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GmpDatabase::class.java,
                    "gummy_gmp_tracker.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class GmpRepository(private val dao: GmpStateDao) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(GmpAppState::class.java).indent("  ")

    val stateFlow: Flow<GmpAppState> = dao.observeState().map { entity ->
        if (entity == null) {
            DefaultGmpData.createDefaultState()
        } else {
            parseStateOrDefault(entity.stateJson)
        }
    }

    suspend fun loadInitialState(): GmpAppState = withContext(Dispatchers.IO) {
        val existing = dao.getStateOnce()
        if (existing == null) {
            val initial = DefaultGmpData.createDefaultState()
            saveState(initial)
            initial
        } else {
            parseStateOrDefault(existing.stateJson)
        }
    }

    suspend fun saveState(state: GmpAppState) = withContext(Dispatchers.IO) {
        val json = stateAdapter.toJson(state)
        dao.saveState(GmpStateEntity(id = 1, stateJson = json, updatedAtMillis = System.currentTimeMillis()))
    }

    fun serializeState(state: GmpAppState): String = stateAdapter.toJson(state)

    fun deserializeBackupJson(json: String): Result<GmpAppState> = runCatching {
        val parsed = stateAdapter.fromJson(json)
            ?: throw IllegalArgumentException("Invalid backup JSON structure")
        normalizeState(parsed)
    }

    private fun parseStateOrDefault(json: String): GmpAppState {
        return try {
            val parsed = stateAdapter.fromJson(json)
            if (parsed != null) normalizeState(parsed) else DefaultGmpData.createDefaultState()
        } catch (_: Exception) {
            DefaultGmpData.createDefaultState()
        }
    }

    private fun normalizeState(parsed: GmpAppState): GmpAppState {
        val fallback = DefaultGmpData.createDefaultState()
        val recipes = parsed.recipes.ifEmpty { fallback.recipes }
        val schedule = if (parsed.lineSchedule.size == 4) parsed.lineSchedule else fallback.lineSchedule
        val ledger = parsed.ledgerRows.ifEmpty { fallback.ledgerRows }
        val preStart = parsed.preStartSteps.ifEmpty { fallback.preStartSteps }
        val mixClean = parsed.mixingCleaningSteps.ifEmpty { fallback.mixingCleaningSteps }
        val lineClean = parsed.lineCleaningSteps.ifEmpty { fallback.lineCleaningSteps }
        val lib = parsed.ingredientLibrary.ifEmpty { fallback.ingredientLibrary }
        val checksMap = mutableMapOf<String, Map<String, com.example.model.StepCheckEntry>>()
        for (line in 1..4) {
            checksMap[line.toString()] = parsed.activeChecksByLine[line.toString()] ?: emptyMap()
        }
        return parsed.copy(
            lang = if (parsed.lang in listOf("en", "es", "zh")) parsed.lang else "en",
            theme = if (parsed.theme in listOf("light", "dark")) parsed.theme else "light",
            selectedLine = parsed.selectedLine.coerceIn(1, 4),
            editorRecipeId = if (recipes.any { it.id == parsed.editorRecipeId }) parsed.editorRecipeId else recipes.first().id,
            batchMeta = if (parsed.batchMeta.date.isBlank()) fallback.batchMeta else parsed.batchMeta,
            lineSchedule = schedule,
            recipes = recipes,
            preStartSteps = preStart,
            mixingCleaningSteps = mixClean,
            lineCleaningSteps = lineClean,
            ingredientLibrary = lib,
            activeChecksByLine = checksMap,
            ledgerRows = ledger
        )
    }
}
