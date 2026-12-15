package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DayRecordEntity::class,
        BlockedRuleEntity::class,
        BlockedAttemptEntity::class,
        ShieldConfigEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class InvictoDatabase : RoomDatabase() {
    abstract fun invictoDao(): InvictoDao

    companion object {
        @Volatile
        private var INSTANCE: InvictoDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE shield_config ADD COLUMN biometricLockEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE shield_config ADD COLUMN customPin TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): InvictoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    InvictoDatabase::class.java,
                    "invicto_shield.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
