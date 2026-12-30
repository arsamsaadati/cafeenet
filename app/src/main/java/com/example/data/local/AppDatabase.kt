package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        OrderEntity::class,
        OrderMessageEntity::class,
        NotificationEntity::class,
        CatalogCacheEntity::class,
        DocumentVaultEntity::class,
        WalletTransactionEntity::class,
        ReminderEntity::class,
        FamilyMemberEntity::class,
        SavedRecordEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao
    abstract fun notificationDao(): NotificationDao
    abstract fun catalogCacheDao(): CatalogCacheDao
    abstract fun documentVaultDao(): DocumentVaultDao
    abstract fun walletDao(): WalletDao
    abstract fun reminderDao(): ReminderDao
    abstract fun familyMemberDao(): FamilyMemberDao
    abstract fun savedRecordDao(): SavedRecordDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kafinet_arsam.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
