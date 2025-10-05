package com.example.proyectomovil.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.proyectomovil.data.local.dao.CategoryDao
import com.example.proyectomovil.data.local.dao.TransactionDao
import com.example.proyectomovil.data.local.dao.UserDao
import com.example.proyectomovil.data.local.entity.CategoryEntity
import com.example.proyectomovil.data.local.entity.TransactionEntity
import com.example.proyectomovil.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, UserEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gestor_gastos_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration() // Para desarrollo, en producción usar migraciones
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.categoryDao())
                    }
                }
            }
        }

        private suspend fun populateDatabase(categoryDao: CategoryDao) {
            // Seed de categorías iniciales
            val defaultCategories = listOf(
                CategoryEntity(
                    name = "Comida",
                    icon = "restaurant",
                    color = 0xFFFFC107 // Amarillo
                ),
                CategoryEntity(
                    name = "Transporte",
                    icon = "directions_car",
                    color = 0xFF4CAF50 // Verde
                ),
                CategoryEntity(
                    name = "Casa",
                    icon = "home",
                    color = 0xFFCDDC39 // Lima/Limón
                ),
                CategoryEntity(
                    name = "Salud",
                    icon = "local_hospital",
                    color = 0xFFF44336 // Rojo
                ),
                CategoryEntity(
                    name = "Entretenimiento",
                    icon = "movie",
                    color = 0xFF9C27B0 // Púrpura
                ),
                CategoryEntity(
                    name = "Educación",
                    icon = "school",
                    color = 0xFF2196F3 // Azul
                ),
                CategoryEntity(
                    name = "Ropa",
                    icon = "shopping_bag",
                    color = 0xFFE91E63 // Rosa
                ),
                CategoryEntity(
                    name = "Otros",
                    icon = "more_horiz",
                    color = 0xFF9E9E9E // Gris
                )
            )

            categoryDao.insertCategories(defaultCategories)
        }
    }
}