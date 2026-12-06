package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SuvicharEntity::class,
        PathshalaLessonEntity::class,
        BhajanEntity::class,
        ReelEntity::class,
        QuizQuestionEntity::class,
        TambolaTermEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class JinVaniDatabase : RoomDatabase() {
    abstract fun jinVaniDao(): JinVaniDao

    companion object {
        @Volatile
        private var INSTANCE: JinVaniDatabase? = null

        fun getInstance(context: Context): JinVaniDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JinVaniDatabase::class.java,
                    "jin_vani_pathshala.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
