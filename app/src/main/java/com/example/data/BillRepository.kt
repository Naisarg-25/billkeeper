package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class BillRepository(private val appDao: AppDao) {

    // Users
    suspend fun getUserByEmail(email: String): UserEntity? = appDao.getUserByEmail(email)

    fun getUserById(id: Int): Flow<UserEntity?> = appDao.getUserById(id)

    suspend fun getUserByIdDirect(id: Int): UserEntity? = appDao.getUserByIdDirect(id)

    fun getAllUsers(): Flow<List<UserEntity>> = appDao.getAllUsers()

    suspend fun registerUser(email: String, passwordHash: String, isAdmin: Boolean = false): Long {
        val existing = appDao.getUserByEmail(email)
        if (existing != null) return -1L
        val newUser = UserEntity(
            email = email,
            passwordHash = passwordHash,
            isPro = false,
            isAdmin = isAdmin
        )
        return appDao.insertUser(newUser)
    }

    suspend fun updateUser(user: UserEntity) = appDao.updateUser(user)

    // Bills
    fun getBillsForUser(userId: Int): Flow<List<BillEntity>> = appDao.getBillsByUserId(userId)

    suspend fun getBillCount(userId: Int): Int = appDao.getBillCountByUserId(userId)

    fun getAllBillsAdmin(): Flow<List<BillEntity>> = appDao.getAllBills()

    suspend fun addBill(userId: Int, title: String, amount: Double, category: String, dueDate: String, notes: String): Boolean {
        // Enforce 5 bills free check for non-pro users!
        val user = appDao.getUserByIdDirect(userId) ?: return false
        val billCount = appDao.getBillCountByUserId(userId)
        
        if (!user.isPro && billCount >= 5) {
            // Cannot add more than 5 bills on the free tier
            return false
        }

        val bill = BillEntity(
            userId = userId,
            title = title,
            amount = amount,
            category = category,
            dueDate = dueDate,
            status = "Unpaid", // Unpaid by default
            notes = notes
        )
        val billId = appDao.insertBill(bill)
        
        // Automated notification: Bill Added Email
        if (billId > 0) {
            sendAutomatedEmail(
                userId = userId,
                subject = "New Bill Scheduled: $title",
                body = """
                    Hello! 
                    
                    Your new bill "$title" of $${String.format("%.2f", amount)} under "$category" has been compiled in your Bill Keeper organizer.
                    
                    Due Date: $dueDate
                    Status: Unpaid
                    Notes: ${notes.ifBlank { "None" }}
                    
                    Keep tracking your bills on time to maintain a clear line of dynamic credit and financial health!
                    
                    Warm Regards,
                    The Bill Keeper Autopilot System
                """.trimIndent(),
                recipientEmail = user.email
            )
        }
        return true
    }

    suspend fun updateBillStatus(userId: Int, bill: BillEntity, newStatus: String) {
        val updated = bill.copy(status = newStatus)
        appDao.updateBill(updated)

        val user = appDao.getUserByIdDirect(userId) ?: return
        
        // Automated notification: Bill Status Changed Email
        sendAutomatedEmail(
            userId = userId,
            subject = "Bill Alert: Status Set to $newStatus on \"${bill.title}\"",
            body = """
                Hello!
                
                This is an automated notification from your Bill Keeper dashboard.
                
                The status for the bill "${bill.title}" has been updated.
                
                Details:
                - Bill Name: ${bill.title}
                - New Status: $newStatus
                - Amount: $${String.format("%.2f", bill.amount)}
                - Due Date: ${bill.dueDate}
                
                Thank you for utilizing Bill Keeper to organize your financial timeline!
                
                Warm Regards,
                The Bill Keeper Autopilot System
            """.trimIndent(),
            recipientEmail = user.email
        )
    }

    suspend fun deleteBill(bill: BillEntity) = appDao.deleteBill(bill)

    suspend fun editBill(bill: BillEntity) {
        appDao.updateBill(bill)
    }

    // Config
    fun getSystemConfig(): Flow<ConfigEntity?> = appDao.getConfig()

    suspend fun updatePremiumPrice(newPrice: Double) {
        val current = appDao.getConfigDirect()
        val updated = current?.copy(premiumPrice = newPrice) ?: ConfigEntity(premiumPrice = newPrice)
        appDao.insertConfig(updated)
    }

    // Transactions
    fun getTransactionsForUser(userId: Int): Flow<List<TransactionEntity>> = appDao.getTransactionsByUserId(userId)

    fun getAllTransactionsAdmin(): Flow<List<TransactionEntity>> = appDao.getAllTransactions()

    suspend fun processPremiumPayment(userId: Int, gateway: String, amount: Double): Boolean {
        // Here we simulate successful gateway authorization and register the payment
        val tx = TransactionEntity(
            userId = userId,
            gateway = gateway,
            amount = amount,
            status = "Completed"
        )
        val txId = appDao.insertTransaction(tx)
        
        if (txId > 0) {
            // Upgrade User to PRO!
            val user = appDao.getUserByIdDirect(userId)
            if (user != null) {
                appDao.updateUser(user.copy(isPro = true))
                
                // Queues an automated email confirming premium subscription
                sendAutomatedEmail(
                    userId = userId,
                    subject = "Welcome to Bill Keeper Premium!",
                    body = """
                        Congratulations!
                        
                        We received your subscription payment of $${String.format("%.2f", amount)} processed securely via $gateway.
                        
                        Your Bill Keeper Premium account is now active. You have unlocked unlimited bill scheduling, advanced notifications, and complete multi-gateway analytics.
                        
                        Receipt Reference Code: BK-TX-${txId}
                        Gateway: $gateway
                        Status: Success
                        
                        Thank you for your trust and support. Let's make bill tracking completely painless!
                        
                        Warm Regards,
                        The Bill Keeper Premium Team
                    """.trimIndent(),
                    recipientEmail = user.email
                )
                return true
            }
        }
        return false
    }

    // Automated simulated emails
    fun getEmailsForUser(userId: Int): Flow<List<EmailNotificationEntity>> = appDao.getEmailsByUserId(userId)

    fun getAllEmailsAdmin(): Flow<List<EmailNotificationEntity>> = appDao.getAllEmails()

    private suspend fun sendAutomatedEmail(userId: Int, subject: String, body: String, recipientEmail: String) {
        val outbox = EmailNotificationEntity(
            userId = userId,
            recipientEmail = recipientEmail,
            subject = subject,
            body = body,
            status = "Sent" // Instantly processed and simulated as Sent
        )
        appDao.insertEmail(outbox)
    }
}
