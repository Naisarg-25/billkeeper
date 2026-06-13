package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    object Dashboard : Screen()
    object AddEditBill : Screen()
    object Checkout : Screen()
    object AdminDashboard : Screen()
    object NotificationLogs : Screen()
}

class BillViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = BillRepository(database.appDao())

    // App state
    val currentScreen = MutableStateFlow<Screen>(Screen.Login)
    val currentUser = MutableStateFlow<UserEntity?>(null)
    val loginError = MutableStateFlow<String?>(null)
    val registerError = MutableStateFlow<String?>(null)
    val registerSuccess = MutableStateFlow<Boolean>(false)

    // Editing bill state
    val editingBill = MutableStateFlow<BillEntity?>(null)

    // Toast/Status alerts
    val statusMessage = MutableStateFlow<String?>(null)

    // Selected filter on dashboard
    val selectedFilter = MutableStateFlow<String>("All") // "All", "Paid", "Unpaid", "Overdue", "Cancelled"

    // System configurations
    val systemConfig = repository.getSystemConfig().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ConfigEntity()
    )

    // Lists backing active user
    private val _userBills = MutableStateFlow<List<BillEntity>>(emptyList())
    val userBills: StateFlow<List<BillEntity>> = combine(_userBills, selectedFilter) { bills, filter ->
        if (filter == "All") bills else bills.filter { it.status.equals(filter, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val userEmails = MutableStateFlow<List<EmailNotificationEntity>>(emptyList())

    // Admin lists
    val adminAllUsers = repository.getAllUsers().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val adminAllBills = repository.getAllBillsAdmin().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val adminAllTransactions = repository.getAllTransactionsAdmin().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val adminAllEmails = repository.getAllEmailsAdmin().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Collect user context reactively
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    // Update user flows
                    launch {
                        repository.getBillsForUser(user.id).collect {
                            _userBills.value = it
                        }
                    }
                    launch {
                        repository.getTransactionsForUser(user.id).collect {
                            userTransactions.value = it
                        }
                    }
                    launch {
                        repository.getEmailsForUser(user.id).collect {
                            userEmails.value = it
                        }
                    }
                    
                    // Reactively keep current user model updated (e.g. if updated to pro)
                    launch {
                        repository.getUserById(user.id).collect { updatedUser ->
                            if (updatedUser != null) {
                                currentUser.value = updatedUser
                            }
                        }
                    }
                } else {
                    _userBills.value = emptyList()
                    userTransactions.value = emptyList()
                    userEmails.value = emptyList()
                }
            }
        }
    }

    // Navigation helper
    fun navigateTo(screen: Screen) {
        currentScreen.value = screen
    }

    // Actions: Login
    fun login(email: String, passwordHash: String) {
        viewModelScope.launch {
            loginError.value = null
            if (email.isBlank() || passwordHash.isBlank()) {
                loginError.value = "Username or password cannot be blank"
                return@launch
            }
            val user = repository.getUserByEmail(email)
            if (user == null) {
                loginError.value = "Account not found. Please register!"
            } else if (user.passwordHash != passwordHash) {
                loginError.value = "Invalid credentials. Please try again."
            } else {
                currentUser.value = user
                navigateTo(Screen.Dashboard)
                showToast("Welcome back, ${user.email}!")
            }
        }
    }

    // Actions: Quick Login for Testing Ease
    fun quickLogin(email: String) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user != null) {
                currentUser.value = user
                navigateTo(Screen.Dashboard)
                showToast("Logged in as ${user.email}")
            }
        }
    }

    // Actions: Register
    fun register(email: String, passwordHash: String, isAdmin: Boolean = false) {
        viewModelScope.launch {
            registerError.value = null
            registerSuccess.value = false
            if (email.isBlank() || passwordHash.isBlank()) {
                registerError.value = "Fields cannot be empty"
                return@launch
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                registerError.value = "Please enter a valid email address"
                return@launch
            }
            val userId = repository.registerUser(email, passwordHash, isAdmin)
            if (userId == -1L) {
                registerError.value = "An account with this email already exists"
            } else {
                registerSuccess.value = true
                showToast("Registration successful! Please login.")
                navigateTo(Screen.Login)
            }
        }
    }

    // Actions: Logout
    fun logout() {
        currentUser.value = null
        selectedFilter.value = "All"
        navigateTo(Screen.Login)
        showToast("Logged out successfully.")
    }

    // Actions: Add/Edit Bills
    fun saveBill(title: String, amount: Double, category: String, dueDate: String, notes: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val editing = editingBill.value
            if (editing != null) {
                // Editing existing bill
                val updated = editing.copy(
                    title = title,
                    amount = amount,
                    category = category,
                    dueDate = dueDate,
                    notes = notes
                )
                repository.editBill(updated)
                showToast("Bill \"$title\" updated successfully")
                editingBill.value = null
                navigateTo(Screen.Dashboard)
            } else {
                // Adding new bill
                val success = repository.addBill(
                    userId = user.id,
                    title = title,
                    amount = amount,
                    category = category,
                    dueDate = dueDate,
                    notes = notes
                )
                if (success) {
                    showToast("Bill \"$title\" created!")
                    navigateTo(Screen.Dashboard)
                } else {
                    // Limit exceeded! Redirect to upgrade paywall page
                    showToast("Free 5 bills limit exceeded. Please subscribe!")
                    navigateTo(Screen.Checkout)
                }
            }
        }
    }

    fun deleteBill(bill: BillEntity) {
        viewModelScope.launch {
            repository.deleteBill(bill)
            showToast("Bill deleted successfully")
        }
    }

    fun updateBillStatus(bill: BillEntity, status: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.updateBillStatus(user.id, bill, status)
            showToast("Bill updated to $status")
        }
    }

    // Actions: Pay wall checkout simulation
    fun triggerPremiumCheckout(gateway: String, amount: Double) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val success = repository.processPremiumPayment(user.id, gateway, amount)
            if (success) {
                showToast("Subscription Activated under $gateway!")
                navigateTo(Screen.Dashboard)
            } else {
                showToast("Payment processing failed. Please retry.")
            }
        }
    }

    // Actions: Admin Actions
    fun updateAdminPrice(newPrice: Double) {
        viewModelScope.launch {
            if (newPrice <= 0.0) {
                showToast("Price must be greater than zero")
                return@launch
            }
            repository.updatePremiumPrice(newPrice)
            showToast("Premium subscription price updated to $${String.format("%.2f", newPrice)}")
        }
    }

    fun toggleUserProStatus(user: UserEntity) {
        viewModelScope.launch {
            val updated = user.copy(isPro = !user.isPro)
            repository.updateUser(updated)
            showToast("User ${user.email} status updated to ${if (updated.isPro) "PAID" else "FREE"}")
        }
    }

    // Toast helpers
    fun showToast(msg: String) {
        statusMessage.value = msg
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
