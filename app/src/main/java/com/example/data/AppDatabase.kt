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
    entities = [
        UserEntity::class,
        BillEntity::class,
        ConfigEntity::class,
        TransactionEntity::class,
        EmailNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bill_keeper_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate system config and dummy admin account
                        CoroutineScope(Dispatchers.IO).launch {
                            val dao = getDatabase(context).appDao()
                            // Set initial price to $9.99
                            dao.insertConfig(ConfigEntity(premiumPrice = 9.99))
                            
                            // Let's create a default admin to let the user login immediately as admin to test the admin features!
                            // Email: admin@example.com, Password: admin
                            dao.insertUser(
                                UserEntity(
                                    email = "admin@example.com",
                                    passwordHash = "admin", // Simple plaintext password for testing
                                    isPro = true,
                                    isAdmin = true
                                )
                            )
                            
                            // Let's also create a test user
                            // Email: user@example.com, Password: user
                            dao.insertUser(
                                UserEntity(
                                    email = "user@example.com",
                                    passwordHash = "user",
                                    isPro = false,
                                    isAdmin = false
                                )
                            )
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
