package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BillEntity
import com.example.data.ConfigEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillApp(viewModel: BillViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val systemConfig by viewModel.systemConfig.collectAsStateWithLifecycle()

    // Handle standard toast/snackbar messages
    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SlateDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { target ->
                when (target) {
                    is Screen.Login -> LoginScreen(viewModel)
                    is Screen.Register -> RegisterScreen(viewModel)
                    is Screen.Dashboard -> DashboardScreen(viewModel)
                    is Screen.AddEditBill -> AddEditBillScreen(viewModel)
                    is Screen.Checkout -> CheckoutScreen(viewModel, systemConfig ?: ConfigEntity())
                    is Screen.AdminDashboard -> AdminDashboardScreen(viewModel)
                    is Screen.NotificationLogs -> NotificationLogsScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: BillViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(AccentTeal.copy(alpha = 0.2f))
                .border(2.dp, AccentTealLight, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = AccentTealLight,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "BILL KEEPER",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            ),
            color = SoftCream
        )
        Text(
            text = "Organize bills, automate logs, & track checkout limits",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Sign In",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SoftCream
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    ),
                    singleLine = true
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = loginError ?: "",
                        color = SoftRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { viewModel.login(email, password) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        "Sign In",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Don't have an account? ", color = SoftGray, fontSize = 14.sp)
                    Text(
                        "Register",
                        color = AccentTealLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.navigateTo(Screen.Register) }
                            .testTag("register_navigation_link")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Demo login indicators
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔐 Quick Review Admin/User accounts",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = SoftGray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { viewModel.quickLogin("user@example.com") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_user_login"),
                        colors = ButtonDefaults.buttonColors(containerColor = BorderColor),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("User Access", fontSize = 12.sp, color = Color.White)
                    }

                    Button(
                        onClick = { viewModel.quickLogin("admin@example.com") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_admin_login"),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentTeal.copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentTeal)
                    ) {
                        Text("Admin Dashboard", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(viewModel: BillViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isAdmin by remember { mutableStateOf(false) }
    val registerError by viewModel.registerError.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(AccentTeal.copy(alpha = 0.2f))
                .border(2.dp, AccentTealLight, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                tint = AccentTealLight,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = SoftCream
        )
        Text(
            text = "Sign up to start organizing liabilities",
            style = MaterialTheme.typography.bodySmall,
            color = SoftGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_email_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_password_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateDark.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isAdmin,
                        onCheckedChange = { isAdmin = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AccentTealLight,
                            uncheckedColor = SoftGray
                        ),
                        modifier = Modifier.testTag("admin_role_checkbox")
                    )
                    Text(
                        text = "Register as Admin (For Dashboard Review)",
                        color = SoftCream,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (registerError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = registerError ?: "",
                        color = SoftRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { viewModel.register(email, password, isAdmin) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("register_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        "Register Account",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Already have an account? ", color = SoftGray, fontSize = 14.sp)
                    Text(
                        "Sign In",
                        color = AccentTealLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.navigateTo(Screen.Login) }
                            .testTag("login_navigation_link")
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: BillViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val bills by viewModel.userBills.collectAsStateWithLifecycle()
    val rawBillsForCount = viewModel.userBills.collectAsStateWithLifecycle() // reactive bill count
    val filter by viewModel.selectedFilter.collectAsStateWithLifecycle()

    var activeBillOptions by remember { mutableStateOf<BillEntity?>(null) }

    val user = currentUser ?: return

    // Calculate metrics
    val totalUnpaid = bills.filter { it.status == "Unpaid" }.sumOf { it.amount }
    val totalOverdue = bills.filter { it.status == "Overdue" }.sumOf { it.amount }
    val countBills = bills.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
    ) {
        // Upper Header Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(0.dp, 0.dp, 24.dp, 24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (user.isPro) Icons.Default.WorkspacePremium else Icons.Default.Person,
                                contentDescription = null,
                                tint = if (user.isPro) Color(0xFFB45309) else SoftGray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = user.email.substringBefore("@"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SoftCream
                            )
                        }
                        Text(
                            text = if (user.isPro) "PRO Unlimited License" else "Free Account (Max 5)",
                            fontSize = 12.sp,
                            color = if (user.isPro) Color(0xFFB45309) else SoftGray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Admin quick route
                        if (user.isAdmin) {
                            IconButton(
                                onClick = { viewModel.navigateTo(Screen.AdminDashboard) },
                                modifier = Modifier
                                    .testTag("admin_panel_button")
                                    .background(AccentTeal.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin Area",
                                    tint = AccentTealLight
                                )
                            }
                        }

                        // Notification Outbox logs
                        IconButton(
                            onClick = { viewModel.navigateTo(Screen.NotificationLogs) },
                            modifier = Modifier
                                .testTag("notify_logs_button")
                                .background(BorderColor, RoundedCornerShape(8.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = "Email Center",
                                tint = SoftCream
                            )
                        }

                        // Logout
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier
                                .testTag("logout_button")
                                .background(SoftRed.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "Logout",
                                tint = SoftRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Subscription Status / Paywall entry
                if (!user.isPro) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(OrangeFlame.copy(alpha = 0.15f))
                            .border(1.5.dp, OrangeFlame, RoundedCornerShape(12.dp))
                            .clickable { viewModel.navigateTo(Screen.Checkout) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = OrangeFlame,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free Limit active (${bills.size}/5)",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = OrangeFlame
                            )
                            Text(
                                text = "Upgrade to Premium for unlimited scheduling",
                                fontSize = 11.sp,
                                color = SoftCream
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = SoftCream,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftGreen.copy(alpha = 0.12f))
                            .border(1.dp, SoftGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Premium Account Active — Unlimited scheduling enabled",
                            fontSize = 11.sp,
                            color = Color(0xFFB45309),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Summary Dashboard Cards
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Outstand Unpaid",
                        value = "$${String.format("%.2f", totalUnpaid)}",
                        icon = Icons.Default.TrendingUp,
                        iconColor = OrangeFlame,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Overdue Red Alert",
                        value = "$${String.format("%.2f", totalOverdue)}",
                        icon = Icons.Default.ReportProblem,
                        iconColor = SoftRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Active filters list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val filters = listOf("All", "Paid", "Unpaid", "Overdue", "Cancelled")
            filters.forEach { filterItem ->
                val selected = filterItem == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) AccentTeal else CharcoalDark)
                        .clickable { viewModel.selectedFilter.value = filterItem }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = filterItem,
                        fontSize = 12.sp,
                        color = if (selected) Color.White else SoftGray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Bills list body
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp)
        ) {
            if (bills.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = BorderColor,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No bills matching search filters",
                        color = SoftGray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap + below to catalog a new payment",
                        fontSize = 12.sp,
                        color = BorderColor
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(bills, key = { it.id }) { bill ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bill_item_${bill.id}")
                                .clickable { activeBillOptions = bill },
                            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Category Icon Indicator
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CategoryHelper.getColor(bill.category).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = CategoryHelper.getIcon(bill.category),
                                        contentDescription = null,
                                        tint = CategoryHelper.getColor(bill.category),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bill.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = SoftCream
                                    )
                                    Text(
                                        text = "${bill.category} • Due: ${bill.dueDate}",
                                        fontSize = 12.sp,
                                        color = SoftGray
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$${String.format("%.2f", bill.amount)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        color = SoftCream
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    StatusBadge(status = bill.status)
                                }
                            }
                        }
                    }
                }
            }

            // floating action button to schedule bill
            FloatingActionButton(
                onClick = {
                    viewModel.editingBill.value = null
                    viewModel.navigateTo(Screen.AddEditBill)
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_bill_fab"),
                containerColor = AccentTeal,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Bill")
            }
        }
    }

    // Bill Action Selector Overlay
    if (activeBillOptions != null) {
        val targetBill = activeBillOptions!!
        AlertDialog(
            onDismissRequest = { activeBillOptions = null },
            title = {
                Text(
                    text = "Manage: ${targetBill.title}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SoftCream
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Quick Status Update:", fontSize = 12.sp, color = SoftGray)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateBillStatus(targetBill, "Paid")
                                activeBillOptions = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Paid", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Button(
                            onClick = {
                                viewModel.updateBillStatus(targetBill, "Unpaid")
                                activeBillOptions = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeFlame),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Unpaid", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Button(
                            onClick = {
                                viewModel.updateBillStatus(targetBill, "Overdue")
                                activeBillOptions = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftRed),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Overdue", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateBillStatus(targetBill, "Cancelled")
                                activeBillOptions = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BorderColor),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Cancel", fontSize = 11.sp, color = SoftGray)
                        }
                    }

                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 10.dp))

                    Text(text = "Modify Record Actions:", fontSize = 12.sp, color = SoftGray)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                viewModel.editingBill.value = targetBill
                                activeBillOptions = null
                                viewModel.navigateTo(Screen.AddEditBill)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CharcoalDark),
                            border = BorderStroke(1.dp, AccentTeal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = AccentTealLight)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Record", fontSize = 11.sp, color = AccentTealLight)
                        }

                        Button(
                            onClick = {
                                viewModel.deleteBill(targetBill)
                                activeBillOptions = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftRed.copy(alpha = 0.2f)),
                            border = BorderStroke(1.dp, SoftRed),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = SoftRed)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete File", fontSize = 11.sp, color = SoftRed)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { activeBillOptions = null }) {
                    Text("Close Panel", color = AccentTealLight)
                }
            },
            containerColor = CharcoalDark
        )
    }
}

@Composable
fun AddEditBillScreen(viewModel: BillViewModel) {
    val editing = viewModel.editingBill.value

    var title by remember { mutableStateOf(editing?.title ?: "") }
    var amountText by remember { mutableStateOf(editing?.amount?.let { String.format("%.2f", it) } ?: "") }
    var category by remember { mutableStateOf(editing?.category ?: "Utilities") }
    var dueDate by remember { mutableStateOf(editing?.dueDate ?: "2026-06-30") }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }

    var categoryExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(20.dp)
    ) {
        // Custom Nav Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                modifier = Modifier
                    .background(CharcoalDark, RoundedCornerShape(10.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = SoftCream)
            }
            Text(
                text = if (editing != null) "Edit Bill Record" else "Schedule New Bill",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = SoftCream
            )
            Spacer(modifier = Modifier.size(44.dp)) // Equalizer placeholder
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Bill Identifier / Vendor Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_title_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_amount_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Custom drop-down drawer selector for Categories
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        label = { Text("Category Classification") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { categoryExpanded = !categoryExpanded }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Expand categories", tint = SoftCream)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { categoryExpanded = !categoryExpanded }
                            .testTag("bill_category_trigger"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTealLight,
                            unfocusedBorderColor = BorderColor,
                            focusedLabelColor = AccentTealLight,
                            unfocusedLabelColor = SoftGray,
                            focusedTextColor = SoftCream,
                            unfocusedTextColor = SoftCream
                        )
                    )

                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .background(CharcoalDark)
                    ) {
                        CategoryHelper.list.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, color = SoftCream) },
                                onClick = {
                                    category = item
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date (YYYY-MM-DD)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_duedate_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes & Account Numbers") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .testTag("bill_notes_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTealLight,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = AccentTealLight,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = SoftCream,
                        unfocusedTextColor = SoftCream
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val amount = amountText.toDoubleOrNull() ?: 0.0
                        if (title.isBlank()) {
                            viewModel.showToast("Title field cannot be empty")
                        } else if (amount <= 0.0) {
                            viewModel.showToast("Please enter a valid numeric transaction amount")
                        } else {
                            viewModel.saveBill(title, amount, category, dueDate, notes)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_bill_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (editing != null) "Update Record" else "Schedule Bill",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

data class CountryCurrency(
    val countryName: String,
    val currencyCode: String,
    val symbol: String,
    val multiplier: Double
)

private val countriesList = listOf(
    CountryCurrency("United States", "USD", "$", 1.0),
    CountryCurrency("India", "INR", "₹", 83.0),
    CountryCurrency("United Kingdom", "GBP", "£", 0.78),
    CountryCurrency("Europe", "EUR", "€", 0.92),
    CountryCurrency("Canada", "CAD", "C$", 1.37)
)

@Composable
fun CheckoutScreen(viewModel: BillViewModel, config: ConfigEntity) {
    var selectedCountry by remember { mutableStateOf(countriesList[0]) }
    var selectedGateway by remember { mutableStateOf("Stripe") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var securityCode by remember { mutableStateOf("") }

    var isProcessingPayment by remember { mutableStateOf(false) }
    var currentProcessingLog by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(20.dp)
    ) {
        // Custom Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                modifier = Modifier
                    .background(CharcoalDark, RoundedCornerShape(10.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = SoftCream)
            }
            Text(
                text = "Premium Checkout",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = SoftCream
            )
            Spacer(modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Country Dropdown Selector
            item {
                var countryExpanded by remember { mutableStateOf(false) }
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Text(
                        text = "Select Billing Country / Region",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SoftCream,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = "${selectedCountry.countryName} (${selectedCountry.symbol} ${selectedCountry.currencyCode})",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { countryExpanded = !countryExpanded }) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Expand countries",
                                        tint = SoftCream
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_country_input"),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentTeal,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = SoftCream,
                                unfocusedTextColor = SoftCream,
                                focusedLabelColor = AccentTeal
                            )
                        )

                        DropdownMenu(
                            expanded = countryExpanded,
                            onDismissRequest = { countryExpanded = false },
                            modifier = Modifier
                                .background(CharcoalDark)
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                        ) {
                            countriesList.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text("${item.countryName} (${item.symbol} ${item.currencyCode})", color = SoftCream) },
                                    onClick = {
                                        selectedCountry = item
                                        countryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                val localizedPriceString = "${selectedCountry.symbol}${String.format("%.2f", config.premiumPrice * selectedCountry.multiplier)}"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFB45309)) // Earthy gold accent border
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "MONTHLY PREMIUM SUBSCRIPTION",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFB45309)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = localizedPriceString,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 36.sp
                                ),
                                color = SoftCream
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "per month",
                                fontSize = 14.sp,
                                color = SoftGray,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Features List
                        val perks = listOf(
                            "Unlimited local bill configurations (Room database)",
                            "Automated status check notifications queued",
                            "Multi-Gateway validation simulation",
                            "Outbox system delivery confirmation receipts",
                            "Interactive administrative reporting modules"
                        )

                        perks.forEach { perk ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SoftGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(perk, fontSize = 12.sp, color = SoftCream)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Select Payment Gateway",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            // Stripe Gateway
            item {
                GatewayOptionCard(
                    name = "Stripe SECURE",
                    icon = Icons.Default.Payment,
                    isSelected = selectedGateway == "Stripe",
                    onClick = { selectedGateway = "Stripe" }
                )
            }

            // PayPal Gateway
            item {
                GatewayOptionCard(
                    name = "PayPal Express",
                    icon = Icons.Default.CurrencyExchange,
                    isSelected = selectedGateway == "PayPal",
                    onClick = { selectedGateway = "PayPal" }
                )
            }

            // Razorpay Gateway
            item {
                GatewayOptionCard(
                    name = "Razorpay Standard",
                    icon = Icons.Default.AccountBalanceWallet,
                    isSelected = selectedGateway == "Razorpay",
                    onClick = { selectedGateway = "Razorpay" }
                )
            }

            // Google Pay Gateway
            item {
                GatewayOptionCard(
                    name = "Google Pay Fast-Checkout",
                    icon = Icons.Default.Contactless,
                    isSelected = selectedGateway == "Google Pay",
                    onClick = { selectedGateway = "Google Pay" }
                )
            }

            // Payment Input detail
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Authorize subscription under: $selectedGateway",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftCream
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Stripe Custom Form Inputs
                        if (selectedGateway != "Google Pay") {
                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { if (it.length <= 16) cardNumber = it },
                                label = { Text("Account / Card Code") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_card_input"),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentTealLight,
                                    unfocusedBorderColor = BorderColor,
                                    focusedTextColor = SoftCream,
                                    unfocusedTextColor = SoftCream
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = expiryDate,
                                    onValueChange = { if (it.length <= 5) expiryDate = it },
                                    label = { Text("Expiry (MM/YY)") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("checkout_expiry_input"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentTealLight,
                                        unfocusedBorderColor = BorderColor,
                                        focusedTextColor = SoftCream,
                                        unfocusedTextColor = SoftCream
                                    )
                                )

                                OutlinedTextField(
                                    value = securityCode,
                                    onValueChange = { if (it.length <= 3) securityCode = it },
                                    label = { Text("CVV Code") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("checkout_cvv_input"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentTealLight,
                                        unfocusedBorderColor = BorderColor,
                                        focusedTextColor = SoftCream,
                                        unfocusedTextColor = SoftCream
                                    )
                                )
                            }
                        } else {
                            // Google Pay fast button setup
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Contactless,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Google Pay Enabled — Tap button below",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Trigger payment
                        Button(
                            onClick = {
                                if (selectedGateway != "Google Pay" && (cardNumber.length < 12 || expiryDate.length < 4 || securityCode.length < 3)) {
                                    viewModel.showToast("Please fully provide valid authorization values")
                                    return@Button
                                }
                                scope.launch {
                                    isProcessingPayment = true
                                    currentProcessingLog = "[1/3] Securing end-to-end socket path with gateway..."
                                    delay(1000)
                                    currentProcessingLog = "[2/3] Authorizing funds capture via $selectedGateway API..."
                                    delay(1200)
                                    currentProcessingLog = "[3/3] Syncing contract updates in database..."
                                    delay(800)
                                    viewModel.triggerPremiumCheckout("$selectedGateway (${selectedCountry.currencyCode})", config.premiumPrice * selectedCountry.multiplier)
                                    isProcessingPayment = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pay_premium_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "Unlock Monthly Subscription",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }

    // Processing Dialog Overlay
    if (isProcessingPayment) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    text = "Verifying Transaction State",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SoftCream
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = AccentTealLight)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = currentProcessingLog,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGray,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {},
            containerColor = CharcoalDark
        )
    }
}

@Composable
fun AdminDashboardScreen(viewModel: BillViewModel) {
    val users by viewModel.adminAllUsers.collectAsStateWithLifecycle()
    val bills by viewModel.adminAllBills.collectAsStateWithLifecycle()
    val transactions by viewModel.adminAllTransactions.collectAsStateWithLifecycle()
    val config by viewModel.systemConfig.collectAsStateWithLifecycle()

    var newPriceText by remember { mutableStateOf(config?.premiumPrice?.let { String.format("%.2f", it) } ?: "9.99") }
    var activeSubTab by remember { mutableStateOf("Logs") } // "Logs", "Bills", "Meters"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
    ) {
        // App header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(0.dp, 0.dp, 24.dp, 24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.Dashboard) },
                        modifier = Modifier
                            .background(SlateDark, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = SoftCream)
                    }
                    Text(
                        text = "Admin Hub Console",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = SoftCream
                    )
                    Spacer(modifier = Modifier.size(44.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MetricCard(
                        title = "Global Users",
                        value = "${users.size}",
                        icon = Icons.Default.People,
                        iconColor = AccentTealLight,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Gateway Rev (USD)",
                        value = "$${String.format("%.2f", transactions.filter { it.status == "Completed" }.sumOf { tx ->
                            val mult = when {
                                tx.gateway.contains("INR") -> 83.0
                                tx.gateway.contains("GBP") -> 0.78
                                tx.gateway.contains("EUR") -> 0.92
                                tx.gateway.contains("CAD") -> 1.37
                                else -> 1.0
                            }
                            tx.amount / mult
                        })}",
                        icon = Icons.Default.AccountBalance,
                        iconColor = SoftGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Changeable Price panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "⚙️ Modify Monthly Pricing",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SoftCream
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newPriceText,
                        onValueChange = { newPriceText = it },
                        label = { Text("Monthly Subscription cost ($)") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_price_tf"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTealLight,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = SoftCream,
                            unfocusedTextColor = SoftCream
                        )
                    )

                    Button(
                        onClick = {
                            val p = newPriceText.toDoubleOrNull() ?: 0.0
                            viewModel.updateAdminPrice(p)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("update_price_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply Code", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Subtabs selection
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Logs", "Bills", "Meters")
            tabs.forEach { tab ->
                val selected = tab == activeSubTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) AccentTeal else CharcoalDark)
                        .border(1.dp, if (selected) AccentTealLight else BorderColor, RoundedCornerShape(8.dp))
                        .clickable { activeSubTab = tab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (selected) Color.White else SoftGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Lists lists lists
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp)
        ) {
            when (activeSubTab) {
                "Logs" -> {
                    // Gateway Transactions logs
                    if (transactions.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No billing logs yet", color = SoftGray)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(transactions) { tx ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                                    border = BorderStroke(1.dp, BorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("User #${tx.userId}", color = SoftCream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Paid via ${tx.gateway}", fontSize = 11.sp, color = SoftGray)
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            val formattedAmount = when {
                                                tx.gateway.contains("INR") -> "₹${String.format("%.2f", tx.amount)}"
                                                tx.gateway.contains("GBP") -> "£${String.format("%.2f", tx.amount)}"
                                                tx.gateway.contains("EUR") -> "€${String.format("%.2f", tx.amount)}"
                                                tx.gateway.contains("CAD") -> "C$${String.format("%.2f", tx.amount)}"
                                                else -> "$${String.format("%.2f", tx.amount)}"
                                            }
                                            Text("+$formattedAmount", color = SoftGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(tx.status, fontSize = 11.sp, color = SoftGray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Bills" -> {
                    // Global Bills Database entries
                    if (bills.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No bills registered in DB", color = SoftGray)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(bills) { b ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                                    border = BorderStroke(1.dp, BorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(b.title, color = SoftCream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("User #${b.userId} • Due: ${b.dueDate}", fontSize = 11.sp, color = SoftGray)
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("$${String.format("%.2f", b.amount)}", color = SoftCream, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                            StatusBadge(b.status)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Meters" -> {
                    // List of registered accounts with filter
                    var userFilter by remember { mutableStateOf("All") } // "All", "Paid", "Free"
                    val filteredUsers = when (userFilter) {
                        "Paid" -> users.filter { it.isPro }
                        "Free" -> users.filter { !it.isPro }
                        else -> users
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Horizontal filter chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val filters = listOf("All", "Paid", "Free")
                            filters.forEach { f ->
                                val selected = f == userFilter
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) AccentTeal.copy(alpha = 0.2f) else CharcoalDark)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) AccentTealLight else BorderColor,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { userFilter = f }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when(f) {
                                            "Paid" -> "Priced (${users.count { it.isPro }})"
                                            "Free" -> "Unpriced (${users.count { !it.isPro }})"
                                            else -> "All Users (${users.size})"
                                        },
                                        color = if (selected) AccentTealLight else SoftGray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        if (filteredUsers.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                                Text("No matches under $userFilter status", color = SoftGray)
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(filteredUsers) { u ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                                        border = BorderStroke(1.dp, BorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = u.email,
                                                        color = SoftCream,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    )
                                                    Text(
                                                        text = "Role: ${if (u.isAdmin) "Admin" else "Standard"}",
                                                        fontSize = 11.sp,
                                                        color = SoftGray
                                                    )
                                                }
                                                StatusBadge(status = if (u.isPro) "PAID" else "FREE")
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(1.dp)
                                                    .background(BorderColor.copy(alpha = 0.3f))
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (u.isPro) {
                                                    OutlinedButton(
                                                        onClick = { viewModel.toggleUserProStatus(u) },
                                                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.6f)),
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                                        modifier = Modifier
                                                            .height(36.dp)
                                                            .testTag("downgrade_user_${u.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Remove,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Remove Paid License", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = { viewModel.toggleUserProStatus(u) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = SoftGreen),
                                                        shape = RoundedCornerShape(8.dp),
                                                        modifier = Modifier
                                                            .height(36.dp)
                                                            .testTag("upgrade_user_${u.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Add,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(14.dp),
                                                            tint = Color.Black
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "Add Paid License",
                                                            fontSize = 11.sp,
                                                            color = Color.Black,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationLogsScreen(viewModel: BillViewModel) {
    val emails by viewModel.userEmails.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(20.dp)
    ) {
        // Nav Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                modifier = Modifier
                    .background(CharcoalDark, RoundedCornerShape(10.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = SoftCream)
            }
            Text(
                text = "Autonomous Emails Queue",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = SoftCream
            )
            Spacer(modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Every bill scheduled, modified, or invoice authorized automatically triggers and queues an automated email notification below in your simulated output outbox.",
            fontSize = 11.sp,
            color = SoftGray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            if (emails.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.MarkEmailRead,
                        contentDescription = null,
                        tint = BorderColor,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No outbound alert logs triggered yet", color = SoftGray, fontSize = 13.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(emails) { email ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = email.subject,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentTealLight,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "To: ${email.recipientEmail}",
                                            fontSize = 11.sp,
                                            color = SoftGray
                                        )
                                    }

                                    StatusBadge(status = email.status)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SlateDark)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = email.body,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = SoftCream,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
