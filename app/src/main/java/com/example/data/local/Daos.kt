package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    fun observeUser(phone: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET walletBalanceToman = :newBalance WHERE phone = :phone")
    suspend fun updateWalletBalance(phone: String, newBalance: Long)

    @Query("UPDATE users SET referralCode = :code WHERE phone = :phone")
    suspend fun updateReferralCode(phone: String, code: String)

    @Query("UPDATE users SET referredByCode = :code WHERE phone = :phone")
    suspend fun updateReferredByCode(phone: String, code: String)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders WHERE userPhone = :phone ORDER BY createdAtMs DESC")
    fun observeOrdersForUser(phone: String): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM orders WHERE userPhone = :phone")
    suspend fun countOrdersForUser(phone: String): Int

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrder(orderId: Long): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET statusCode = :statusCode, updatedAtMs = :updatedAtMs WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, statusCode: String, updatedAtMs: Long = System.currentTimeMillis())

    @Query("UPDATE orders SET missingDocRequest = NULL, attachmentUri = :newUri, statusCode = :statusCode, updatedAtMs = :updatedAtMs WHERE id = :orderId")
    suspend fun resolveMissingDoc(
        orderId: Long,
        newUri: String,
        statusCode: String,
        updatedAtMs: Long = System.currentTimeMillis(),
    )

    @Query("UPDATE orders SET ratingStars = :stars, ratingComment = :comment, updatedAtMs = :updatedAtMs WHERE id = :orderId")
    suspend fun submitOrderRating(
        orderId: Long,
        stars: Int,
        comment: String,
        updatedAtMs: Long = System.currentTimeMillis(),
    )

    @Query("UPDATE orders SET paidAmountToman = :paid, remainingAmountToman = :remaining, updatedAtMs = :updatedAtMs WHERE id = :orderId")
    suspend fun updateOrderPayment(
        orderId: Long,
        paid: Long,
        remaining: Long,
        updatedAtMs: Long = System.currentTimeMillis(),
    )

    @Query("SELECT * FROM order_messages WHERE orderId = :orderId ORDER BY timestampMs ASC")
    fun observeMessages(orderId: Long): Flow<List<OrderMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: OrderMessageEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userPhone = :phone OR userPhone = 'ALL' ORDER BY createdAtMs DESC")
    fun observeNotifications(phone: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE (userPhone = :phone OR userPhone = 'ALL') AND isRead = 0")
    fun observeUnreadCount(phone: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userPhone = :phone OR userPhone = 'ALL'")
    suspend fun markAllRead(phone: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)
}

@Dao
interface CatalogCacheDao {
    @Query("SELECT * FROM catalog_cache WHERE id = 1 LIMIT 1")
    fun observeCatalog(): Flow<CatalogCacheEntity?>

    @Query("SELECT * FROM catalog_cache WHERE id = 1 LIMIT 1")
    suspend fun getCatalog(): CatalogCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCatalog(cache: CatalogCacheEntity)
}

@Dao
interface DocumentVaultDao {
    @Query("SELECT * FROM document_vault WHERE userPhone = :phone ORDER BY updatedAtMs DESC")
    fun observeDocuments(phone: String): Flow<List<DocumentVaultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentVaultEntity): Long

    @Query("DELETE FROM document_vault WHERE id = :id")
    suspend fun deleteDocument(id: Long)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet_transactions WHERE userPhone = :phone ORDER BY timestampMs DESC")
    fun observeTransactions(phone: String): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE userPhone = :phone ORDER BY isDone ASC, dueEpochMs ASC")
    fun observeReminders(phone: String): Flow<List<ReminderEntity>>

    @Query("SELECT COUNT(*) FROM reminders WHERE userPhone = :phone")
    suspend fun countRemindersForUser(phone: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Query("UPDATE reminders SET isDone = :isDone WHERE id = :id")
    suspend fun setReminderDone(id: Long, isDone: Boolean)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)
}

@Dao
interface FamilyMemberDao {
    @Query("SELECT * FROM family_members WHERE userPhone = :phone ORDER BY createdAtMs ASC")
    fun observeMembers(phone: String): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: FamilyMemberEntity): Long

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteMember(id: Long)
}

@Dao
interface SavedRecordDao {
    @Query("SELECT * FROM saved_records WHERE userPhone = :phone ORDER BY createdAtMs DESC")
    fun observeRecords(phone: String): Flow<List<SavedRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: SavedRecordEntity): Long

    @Query("DELETE FROM saved_records WHERE id = :id")
    suspend fun deleteRecord(id: Long)
}
