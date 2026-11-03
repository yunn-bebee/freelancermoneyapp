package com.example.freelancermoneyapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.freelancermoneyapp.data.local.dao.TransactionDao
import com.example.freelancermoneyapp.data.local.entity.Transaction

/**
 * The Room database definition.
 *
 * DESIGN NOTE (Singleton pattern): Creating a Room database is expensive. The
 * double-checked locking below guarantees exactly ONE instance exists for the whole
 * app process. Without this, each screen would open its own connection and you would
 * risk inconsistent state.
 *
 * DESIGN NOTE (Repository pattern): No class outside the data layer should ever touch
 * this database directly. The Repository is the only consumer, which keeps UI and
 * business logic free of persistence concerns.
 *
 * `exportSchema = false` keeps the build simple for this project. In a production app
 * you would set it to true and commit the schema JSON to enable safe migrations.
 */
@Database(
    entities = [Transaction::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    companion object {
        private const val DATABASE_NAME = "freelancer_money_app.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Returns the singleton database instance, creating it on first call. */
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build().also { INSTANCE = it }
            }
    }
}