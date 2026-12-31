package com.dede.android_eggs.cat_editor

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Ignore
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import com.dede.android_eggs.cat_editor.Cat.Companion.createCat
import com.dede.android_eggs.cat_editor.model.CatPartColors
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Provides the Room database instance for remembered cats.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object CatDatabaseModule {

    @Provides
    @Singleton
    fun provideCatRememberDatabase(
        @ApplicationContext context: Context,
    ): CatRememberDatabase {
        return Room.databaseBuilder<CatRememberDatabase>(context, "cat_remember.db")
            .addMigrations(MIGRATION_1_2)
            .setDriver(AndroidSQLiteDriver())
            .build()
    }
}

/**
 * Repository for persisting and querying remembered cats.
 */
@Singleton
internal class CatRepository @Inject constructor(
    private val db: CatRememberDatabase,
) {

    suspend fun remember(seed: Long, colors: List<Color>? = null) {
        withContext(Dispatchers.IO) {
            val cat = createCat(seed, colors)
            db.catDao().remember(cat)
        }
    }

    suspend fun forgetById(id: Long) {
        withContext(Dispatchers.IO) {
            db.catDao().forgetById(id)
        }
    }

    suspend fun forget(seed: Long, colors: List<Color>? = null) {
        withContext(Dispatchers.IO) {
            val resolvedColors = colors ?: CatPartColors.colors(seed).toList()
            db.catDao().forget(seed, resolvedColors)
        }
    }

    suspend fun isFavorite(seed: Long, colors: List<Color>): Boolean {
        return withContext(Dispatchers.IO) {
            db.catDao().isFavorite(seed, colors)
        }
    }

    suspend fun getAllCats(): List<Cat> {
        return withContext(Dispatchers.IO) {
            db.catDao().getAllCats()
        }
    }

    fun observeAllCats(): Flow<List<Cat>> {
        return db.catDao().observeAllCats()
    }

    suspend fun getCatById(id: Long): Cat? {
        return withContext(Dispatchers.IO) {
            db.catDao().getCatById(id)
        }
    }
}

@Database(
    version = 2,
    entities = [Cat::class],
    exportSchema = true,
)
@ColumnTypeConverters(value = [CatColorsConverter::class])
internal abstract class CatRememberDatabase : RoomDatabase() {
    abstract fun catDao(): CatDao
}

/**
 * v4.3.0 wrote an extra `isMirrorMode` column (identity hash 9638cec1...).
 * Recreate the table without it so both schema variants converge.
 */
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `remember_cats_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `seed` INTEGER NOT NULL, `colors` TEXT NOT NULL)"
        )
        connection.execSQL(
            "INSERT INTO `remember_cats_new` (`id`, `seed`, `colors`) SELECT `id`, `seed`, `colors` FROM `remember_cats`"
        )
        connection.execSQL("DROP TABLE `remember_cats`")
        connection.execSQL("ALTER TABLE `remember_cats_new` RENAME TO `remember_cats`")
    }
}

@Entity(tableName = "remember_cats")
internal data class Cat(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "seed") val seed: Long,
    @ColumnInfo(name = "colors") val colors: List<Color>,
) {
    @Ignore
    var isMirrorMode: Boolean = false
        private set

    companion object {
        fun createCat(seed: Long, colors: List<Color>?, isMirrorMode: Boolean = false): Cat {
            return Cat(0, seed, colors ?: listOf(*CatPartColors.colors(seed))).apply {
                this.isMirrorMode = isMirrorMode
            }
        }
    }
}

@Dao
internal interface CatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun remember(cat: Cat)

    @Query("DELETE FROM remember_cats WHERE id = :id")
    suspend fun forgetById(id: Long)

    @Query("DELETE FROM remember_cats WHERE seed = :seed AND colors = :colors")
    suspend fun forget(seed: Long, colors: List<Color>)

    @Query("SELECT EXISTS(SELECT * FROM remember_cats WHERE seed = :seed AND colors = :colors LIMIT 1)")
    suspend fun isFavorite(seed: Long, colors: List<Color>?): Boolean

    @Query("SELECT * FROM remember_cats ORDER BY id DESC")
    suspend fun getAllCats(): List<Cat>

    @Query("SELECT * FROM remember_cats ORDER BY id DESC")
    fun observeAllCats(): Flow<List<Cat>>

    @Query("SELECT * FROM remember_cats WHERE id = :id LIMIT 1")
    suspend fun getCatById(id: Long): Cat?
}

@ColumnTypeConverters
internal class CatColorsConverter {
    @ColumnTypeConverter
    fun colorsToString(value: List<Color>?): String? {
        return value?.joinToString(separator = ",") { it.toArgb().toString() }
    }

    @ColumnTypeConverter
    fun stringToColors(string: String?): List<Color>? {
        if (string.isNullOrBlank()) {
            return null
        }
        val parts = string.split(",")
        if (parts.size != CatPartColors.COLOR_SIZE) {
            return null
        }
        val colors = ArrayList<Color>(parts.size)
        for (part in parts) {
            val argb = part.trim().toIntOrNull() ?: return null
            colors.add(Color(argb))
        }
        return colors
    }
}
