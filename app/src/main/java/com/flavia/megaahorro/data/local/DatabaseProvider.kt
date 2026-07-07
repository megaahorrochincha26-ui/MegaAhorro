package com.flavia.megaahorro.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: MegaAhorroDatabase? = null

    fun getDatabase(context: Context): MegaAhorroDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                MegaAhorroDatabase::class.java,
                "megaahorro_db"
            )
                .fallbackToDestructiveMigration()
                .build()

            INSTANCE = instance

            instance

        }
    }
}