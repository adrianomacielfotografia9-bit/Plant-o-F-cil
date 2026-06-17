package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.PlantaoEntity

/**
 * Banco de dados Room principal do aplicativo.
 * Contém a entidade PlantaoEntity e disponibiliza acesso via PlantaoDao.
 */
@Database(entities = [PlantaoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun plantaoDao(): PlantaoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Retorna a instância única (Singleton) do banco de dados, criando-a se necessário.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "plantao_facil_database"
                )
                // Caso queira atualizar o schema em futuras versões sem perder dados,
                // utilize migrations ou fallbackToDestructiveMigration() para desenvolvimento.
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
