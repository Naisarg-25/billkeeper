package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Users
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: Int): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserByIdDirect(id: Int): UserEntity?

    @Query("SELECT * FROM users ORDER BY id DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // Bills
    @Query("SELECT * FROM bills WHERE userId = :userId ORDER BY createdAt DESC")
    fun getBillsByUserId(userId: Int): Flow<List<BillEntity>>

    @Query("SELECT COUNT(*) FROM bills WHERE userId = :userId")
    suspend fun getBillCountByUserId(userId: Int): Int

    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun getBillById(id: Int): BillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity): Long

    @Update
    suspend fun updateBill(bill: BillEntity)

    @Delete
    suspend fun deleteBill(bill: BillEntity)

    @Query("SELECT * FROM bills ORDER BY createdAt DESC")
    fun getAllBills(): Flow<List<BillEntity>>

    // Config
    @Query("SELECT * FROM system_config WHERE id = 1")
    fun getConfig(): Flow<ConfigEntity?>

    @Query("SELECT * FROM system_config WHERE id = 1")
    suspend fun getConfigDirect(): ConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: ConfigEntity)

    // Transactions
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTransactionsByUserId(userId: Int): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity): Long

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    // Emails
    @Query("SELECT * FROM email_notifications WHERE userId = :userId ORDER BY timestamp DESC")
    fun getEmailsByUserId(userId: Int): Flow<List<EmailNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmail(email: EmailNotificationEntity): Long

    @Query("SELECT * FROM email_notifications ORDER BY timestamp DESC")
    fun getAllEmails(): Flow<List<EmailNotificationEntity>>
}
