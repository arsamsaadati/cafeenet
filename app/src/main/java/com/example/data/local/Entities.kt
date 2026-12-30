package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phone: String,
    val firstName: String,
    val lastName: String,
    val nationalCode: String,
    val province: String = "تهران",
    val city: String,
    val gender: String = "male", // "male" or "female"
    val email: String = "",
    val walletBalanceToman: Long = 0L,
    val referralCode: String = "",
    val referredByCode: String? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
) {
    val fullName: String get() = "$firstName $lastName".trim()
    val isFemale: Boolean get() = gender == "female"
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingCode: String,
    val userPhone: String,
    val serviceId: String,
    val serviceTitle: String,
    val categoryId: String,
    val feeToman: Long,
    val discountToman: Long = 0L,
    val promoCode: String? = null,
    val paymentMode: String = "pay_later", // "wallet_full", "split_50", "pay_later"
    val paidAmountToman: Long = 0L,
    val remainingAmountToman: Long = 0L,
    val statusCode: String,
    val notes: String,
    val submittedFieldsJson: String = "",
    val attachmentUri: String? = null,
    val voiceNotePath: String? = null,
    val missingDocRequest: String? = null,
    val deliverableTitle: String? = null,
    val deliverableSummary: String? = null,
    val deliverableReady: Boolean = false,
    val ratingStars: Int = 0,
    val ratingComment: String = "",
    val isExpress: Boolean = false,
    val expressFeeToman: Long = 0L,
    val deliverySlotFa: String = "عادی (اولین فرصت)",
    val forFamilyMemberName: String = "",
    val estimatedMinutes: Int = 30,
    val estimatedCompletionAtMs: Long = 0L,
    val isDemo: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "order_messages")
data class OrderMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val isFromUser: Boolean,
    val text: String,
    val audioPath: String? = null,
    val audioDurationSec: Int = 0,
    val attachmentUri: String? = null,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val title: String,
    val body: String,
    val type: String, // "order", "promo", "system", "reminder", "wallet"
    val isRead: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "catalog_cache")
data class CatalogCacheEntity(
    @PrimaryKey val id: Int = 1,
    val jsonPayload: String,
    val version: Int,
    val source: String, // "asset" or "server"
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "document_vault")
data class DocumentVaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val docType: String, // national_front, national_back, shenasnameh, car_card, license, insurance, other
    val titleFa: String,
    val ownerName: String = "خودم",
    val imageUri: String,
    val note: String = "",
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val amountToman: Long, // positive for credit, negative for debit
    val type: String, // "topup", "payment", "referral", "promo_refund"
    val title: String,
    val trackingCode: String? = null,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val title: String,
    val categoryKey: String = "insurance", // insurance, car, tax, edu, finance, general
    val dueDateFa: String,
    val dueEpochMs: Long,
    val note: String = "",
    val isDone: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val fullName: String,
    val relationFa: String, // پدر، مادر، همسر، فرزند، خواهر/برادر، سایر
    val nationalCode: String,
    val phone: String = "",
    val birthDateFa: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_records")
data class SavedRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val recordType: String, // postal_code, sheba, tracking_code, plate, bill_id, other
    val labelFa: String,
    val valueText: String,
    val note: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
)
