package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CreatureEntity::class, CreatureDossier::class, TamedSpecimenEntity::class, DossierSubmissionEntity::class],
    version = 11,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun creatureDao(): CreatureDao
    abstract fun creatureDossierDao(): CreatureDossierDao
    abstract fun dossierSubmissionDao(): DossierSubmissionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Schema unchanged; migration preserves tamed specimens, favorites, and user images
                // while onOpen refreshes canonical & modded creature dossiers.
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dossier_submissions` (
                        `submissionId` TEXT NOT NULL,
                        `creatureId` TEXT NOT NULL,
                        `creatureName` TEXT NOT NULL,
                        `modName` TEXT NOT NULL,
                        `modId` TEXT NOT NULL,
                        `submissionType` TEXT NOT NULL,
                        `submittedBy` TEXT NOT NULL,
                        `submitterNote` TEXT NOT NULL,
                        `creatorVersionTag` TEXT NOT NULL,
                        `markCreatorVerified` INTEGER NOT NULL,
                        `speciesName` TEXT NOT NULL,
                        `timePeriod` TEXT NOT NULL,
                        `diet` TEXT NOT NULL,
                        `temperament` TEXT NOT NULL,
                        `tamingMethod` TEXT NOT NULL,
                        `preferredFood` TEXT NOT NULL,
                        `baseHealth` INTEGER NOT NULL,
                        `baseStamina` INTEGER NOT NULL,
                        `baseWeight` INTEGER NOT NULL,
                        `baseMelee` INTEGER NOT NULL,
                        `baseTorpor` INTEGER NOT NULL,
                        `saddleLevel` INTEGER NOT NULL,
                        `wildNotes` TEXT NOT NULL,
                        `domesticatedNotes` TEXT NOT NULL,
                        `tamingStrategy` TEXT NOT NULL,
                        `specialAbilities` TEXT NOT NULL,
                        `spawnCommand` TEXT NOT NULL,
                        `localImageUri` TEXT,
                        `dossierUrl` TEXT,
                        `status` TEXT NOT NULL,
                        `submittedAtMillis` INTEGER NOT NULL,
                        `reviewedAtMillis` INTEGER,
                        `reviewedBy` TEXT,
                        PRIMARY KEY(`submissionId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ark_dossier_db"
                )
                    .addMigrations(MIGRATION_9_10, MIGRATION_10_11)
                    .fallbackToDestructiveMigration(true)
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
                            val initial = PreloadedDinoData.getAllInitialCreatures()
                            val existingById = database.creatureDao().getAllCreaturesList().associateBy { it.id }
                            if (existingById.isEmpty()) {
                                populateInitialData(database)
                            } else {
                                val obsoleteDragontopiaIds = listOf(
                                    "dragontopia_pygmy_dragon",
                                    "dragontopia_imperial_dragon",
                                    "dragontopia_ridge_dragon",
                                    "dragontopia_nether_drake",
                                    "dragontopia_forest_drake",
                                    "dragontopia_glacial_dragon",
                                    "gargantar"
                                )
                                val legacyMatches = obsoleteDragontopiaIds.filter { id ->
                                    val exist = existingById[id]
                                    exist != null && exist.iconKey != "creator_verified_dossier" && exist.iconKey != "custom_dossier"
                                }
                                if (legacyMatches.isNotEmpty()) {
                                    database.creatureDao().deleteCreaturesByIds(legacyMatches)
                                }

                                val missingOrUpdated = initial.filter { candidate ->
                                    val exist = existingById[candidate.id]
                                    when {
                                        exist == null -> true
                                        exist.iconKey == "creator_verified_dossier" || exist.iconKey == "custom_dossier" -> false
                                        candidate.isBlankDossier() && !exist.isBlankDossier() -> false
                                        else -> exist.dossierUrl != candidate.dossierUrl ||
                                            exist.spawnCommand != candidate.spawnCommand ||
                                            exist.specialAbilities != candidate.specialAbilities ||
                                            exist.wildNotes != candidate.wildNotes ||
                                            exist.tamingMethod != candidate.tamingMethod ||
                                            exist.tamingStrategy != candidate.tamingStrategy ||
                                            exist.preferredFood != candidate.preferredFood ||
                                            exist.saddleCrafting != candidate.saddleCrafting ||
                                            exist.harvestingRatings != candidate.harvestingRatings
                                    }
                                }.map { candidate ->
                                    val exist = existingById[candidate.id]
                                    if (exist != null) {
                                        candidate.copy(
                                            isFavorite = exist.isFavorite,
                                            localImageUri = exist.localImageUri ?: candidate.localImageUri
                                        )
                                    } else {
                                        candidate
                                    }
                                }
                                if (missingOrUpdated.isNotEmpty()) {
                                    database.creatureDao().insertCreatures(missingOrUpdated)
                                    database.creatureDossierDao().insertDossiers(missingOrUpdated.map { it.toDossier() })
                                }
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
