package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CreatureEntity::class, CreatureDossier::class, TamedSpecimenEntity::class],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun creatureDao(): CreatureDao
    abstract fun creatureDossierDao(): CreatureDossierDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ark_dossier_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        try {
                            populateInitialData(database)
                        } catch (e: Exception) {
                            android.util.Log.e("AppDatabase", "Error during initial onCreate data seeding", e)
                        }
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        try {
                            if (database.creatureDao().getCreatureCount() == 0) {
                                populateInitialData(database)
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("AppDatabase", "Error during onOpen data seeding check", e)
                        }
                    }
                }
            }
        }

        private suspend fun populateInitialData(db: AppDatabase) {
            val initial = PreloadedDinoData.getAllInitialCreatures()
            db.creatureDao().insertCreatures(initial)
            db.creatureDossierDao().insertDossiers(initial.map { it.toDossier() })
        }
    }
}
