package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.EscrowEntity
import com.example.data.entity.GatewayPaymentEntity
import com.example.data.entity.TransactionEntity
import com.example.data.entity.WithdrawalEntity
import com.example.ui.navigation.Screen
import com.example.ui.components.MerchantPaymentDialog
import com.example.ui.components.NotificationBottomSheet
import com.example.ui.components.SomadhanBottomNav
import com.example.ui.components.SomadhanPullToRefresh
import com.example.ui.components.SomadhanTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.handleSomadhanNotification
import com.example.ui.theme.SomadhanBg
import com.example.ui.theme.SomadhanBorder
import com.example.ui.theme.SomadhanCardBg
import com.example.ui.theme.SomadhanDivider
import com.example.ui.theme.SomadhanError
import com.example.ui.theme.SomadhanInfo
import com.example.ui.theme.SomadhanOrange
import com.example.ui.theme.SomadhanOrangeLight
import com.example.ui.theme.SomadhanSuccess
import com.example.ui.theme.SomadhanTextHint
import com.example.ui.theme.SomadhanTextPrimary
import com.example.ui.theme.SomadhanTextSecondary
import com.example.ui.viewmodel.SomadhanViewModel
import com.example.util.DistanceUtil
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserWalletScreen(
    viewModel: SomadhanViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: ((String) -> Unit)? = null,
    onNavigateToSupport: (() -> Unit)? = null,
    onProblemClick: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val liveLocation by viewModel.liveLocation.collectAsStateWithLifecycle()
    val isLocationUpdating by viewModel.isLocationUpdating.collectAsStateWithLifecycle()
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val userEscrows by viewModel.userEscrows.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val userGatewayPayments by viewModel.userGatewayPayments.collectAsStateWithLifecycle()
    val allProblems by viewModel.allProblems.collectAsStateWithLifecycle()
    val allAdditionalCharges by viewModel.allAdditionalCharges.collectAsStateWithLifecycle()
    val minWithdrawalAmount by viewModel.minWithdrawalAmount.collectAsStateWithLifecycle()

    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var addMoneyAmountStr by remember { mutableStateOf("") }
    var addMoneyPayableAmount by remember { mutableStateOf<Double?>(null) }
    var selectedGatewayDetail by remember { mutableStateOf<GatewayPaymentEntity?>(null) }
    var selectedProblemGateways by remember { mutableStateOf<List<GatewayPaymentEntity>?>(null) }
    var selectedProblemGatewaysTitle by remember { mutableStateOf("") }
    var selectedProblemGatewaysId by remember { mutableStateOf("") }

    val minWithdrawBengali = DistanceUtil.toBengaliDigits(DistanceUtil.roundTaka(minWithdrawalAmount))

    LaunchedEffect(Unit) {
        viewModel.reconcileEscrows()
    }

    val currentBalance = currentUser?.balance ?: 0.0

    // Filter held escrows for the current user (guarding against cancelled or refunded posts)
    val heldEscrows = remember(userEscrows, allProblems, userTransactions) {
        val refundedProblemIds = userTransactions.filter { it.type.equals("REFUND", ignoreCase = true) }.map { it.problemId }.toSet()
        userEscrows.filter { escrow ->
            if (escrow.status.uppercase() != "HELD") return@filter false
            if (refundedProblemIds.contains(escrow.problemId)) return@filter false
            val prob = allProblems.find { it.id == escrow.problemId }
            if (prob != null && (prob.status == "CANCELLED" || prob.status == "COMPLETED" || (prob.status == "OPEN" && prob.acceptedSolverId.isNullOrBlank()))) {
                return@filter false
            }
            true
        }
    }
    val totalHeldEscrowAmount = remember(heldEscrows) {
        heldEscrows.sumOf { it.baseAmount + it.extraAmount }
    }

    val isSolver = currentUser?.role == "SOLVER"

    if (showNotificationsSheet) {
        NotificationBottomSheet(
            notifications = notifications,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllAsRead = { viewModel.markAllNotificationsRead() },
            onMarkAsRead = { notifId -> viewModel.markNotificationRead(notifId) },
            onNotificationItemClick = { notif ->
                showNotificationsSheet = false
                if (onNavigate != null) {
                    handleSomadhanNotification(
                        notif = notif,
                        onNavigate = onNavigate,
                        onProblemClick = onProblemClick,
                        isSolver = isSolver
                    )
                }
            },
            isSolver = isSolver
        )
    }

    Scaffold(
        topBar = {
            SomadhanTopBar(
                title = "ওয়ালেট",
                currentUser = currentUser,
                unreadCount = unreadCount,
                onNotificationClick = { showNotificationsSheet = true },
                onAdminClick = null,
                showReputation = false,
                locationAddress = liveLocation.address,
                onLocationRefresh = { viewModel.refreshLiveLocation() },
                isLocationUpdating = isLocationUpdating
            )
        },
        bottomBar = {
            if (onNavigate != null) {
                val platformSettings by viewModel.allPlatformSettings.collectAsStateWithLifecycle()
                val isWalletEnabled = platformSettings.find { it.key == "menu_wallet_enabled" }?.value != "false"
                val isInstantJobEnabled = platformSettings.find { it.key == "instant_job_feature_enabled" }?.value?.toBooleanStrictOrNull() ?: true
                SomadhanBottomNav(
                    currentRoute = "wallet",
                    isSolver = isSolver,
                    isWalletEnabled = isWalletEnabled,
                    isInstantJobEnabled = isInstantJobEnabled,
                    onNavigate = onNavigate
                )
            }
        },
        containerColor = SomadhanBg
    ) { paddingValues ->
        SomadhanPullToRefresh(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshData() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SomadhanBg)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .testTag("user_wallet_screen")
            ) {
            // 1. Current Balance Card (Withdrawable Balance)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D4ED8)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "বর্তমান ওয়ালেট ব্যালেন্স",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = Formatters.formatTaka(currentBalance),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "সর্বনিম্ন উত্তোলনের পরিমাণ ${minWithdrawBengali} টাকা",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showAddMoneyDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SomadhanOrange,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_add_money_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "রিচার্জ করুন",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { onNavigate?.invoke(Screen.UserWithdraw.route) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF1D4ED8)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_withdraw_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "টাকা তুলুন",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Escrow Section (Funds Held in Escrow)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD97706).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "এসক্রোতে রক্ষিত টাকা",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                                Text(
                                    text = "কাজ সফলভাবে সম্পন্ন হলে রিলিজ হবে",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }

                        Text(
                            text = Formatters.formatTaka(totalHeldEscrowAmount),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }

                    if (heldEscrows.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color(0xFFFDE68A), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        heldEscrows.forEach { escrow ->
                            val totalAmount = escrow.baseAmount + escrow.extraAmount
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (escrow.problemId.isNotBlank()) {
                                            if (onProblemClick != null) {
                                                onProblemClick(escrow.problemId)
                                            } else if (onNavigate != null) {
                                                onNavigate("${Screen.ProblemDetail.route}/${escrow.problemId}")
                                            }
                                        }
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = escrow.problemTitle.ifBlank { "সমস্যা #${escrow.problemId.take(8)}" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SomadhanTextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = Formatters.formatTaka(totalAmount),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD97706)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Escrow ID", escrow.id))
                                                Toast.makeText(context, "এসক্রো ID কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Text(
                                                text = "এসক্রো ID: #${escrow.id.uppercase()}",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFD97706)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "কপি করুন",
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFFEF3C7))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "HELD",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFD97706)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "হোল্ড সময়: ${Formatters.formatDateTimeBengali(escrow.createdAt)}",
                                            fontSize = 10.5.sp,
                                            color = SomadhanTextHint
                                        )
                                        Text(
                                            text = "বিস্তারিত দেখুন 👉",
                                            fontSize = 10.5.sp,
                                            color = Color(0xFFD97706),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "বর্তমানে কোনো টাকা এসক্রোতে আটকে নেই।",
                            fontSize = 12.sp,
                            color = Color(0xFF92400E).copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Transaction History (2-Tab View: App Transactions & Gateway Transactions)
            var selectedHistoryTab by rememberSaveable { mutableStateOf("APP") } // "APP" or "GATEWAY"
            var selectedAppSubFilter by rememberSaveable { mutableStateOf("ALL") } // "ALL", "PAYMENT", "DEPOSIT", "REFUND"
            val currentUid = currentUser?.id ?: ""
            val isDepositTrx = { trx: com.example.data.entity.TransactionEntity ->
                trx.type.equals("WALLET_DEPOSIT", ignoreCase = true) || trx.type.equals("DEPOSIT", ignoreCase = true) || trx.id.contains("DEP", ignoreCase = true)
            }
            val isRefundTrx = { trx: com.example.data.entity.TransactionEntity ->
                trx.type.equals("REFUND", ignoreCase = true) || trx.id.contains("REFUND", ignoreCase = true)
            }
            val isPaymentTrx = { trx: com.example.data.entity.TransactionEntity ->
                !isDepositTrx(trx) && !isRefundTrx(trx)
            }

            val sortedUserTransactions = remember(userTransactions, currentUid) {
                userTransactions
                    .distinctBy { it.id }
                    .filter { trx ->
                        trx.userId == currentUid || trx.solverId == currentUid
                    }
                    .sortedByDescending { it.timestamp }
            }
            val sortedGatewayPayments = remember(userGatewayPayments) {
                userGatewayPayments.sortedByDescending { it.timestamp }
            }
            val filteredUserTransactions = remember(sortedUserTransactions, selectedAppSubFilter, currentUid) {
                when (selectedAppSubFilter) {
                    "PAYMENT" -> sortedUserTransactions.filter { isPaymentTrx(it) && it.userId == currentUid }
                    "DEPOSIT" -> sortedUserTransactions.filter { isDepositTrx(it) && it.userId == currentUid }
                    "REFUND" -> sortedUserTransactions.filter { isRefundTrx(it) && it.userId == currentUid }
                    else -> sortedUserTransactions
                }
            }
            val userPaymentCount = remember(sortedUserTransactions, currentUid) {
                sortedUserTransactions.count { isPaymentTrx(it) && it.userId == currentUid }
            }
            val userDepositCount = remember(sortedUserTransactions, currentUid) {
                sortedUserTransactions.count { isDepositTrx(it) && it.userId == currentUid }
            }
            val userRefundCount = remember(sortedUserTransactions, currentUid) {
                sortedUserTransactions.count { isRefundTrx(it) && it.userId == currentUid }
            }

            val totalCountDisplay = when (selectedHistoryTab) {
                "GATEWAY" -> sortedGatewayPayments.size
                else -> filteredUserTransactions.size
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "লেনদেনের ইতিহাস (${DistanceUtil.toBengaliDigits(totalCountDisplay.toString())})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SomadhanTextPrimary
                )

                val showSeeMore = if (selectedHistoryTab == "APP") sortedUserTransactions.size > 2 else sortedGatewayPayments.size > 5
                if (showSeeMore) {
                    TextButton(
                        onClick = { onNavigate?.invoke(Screen.TransactionHistory.route) },
                        modifier = Modifier.testTag("see_more_user_transactions_btn")
                    ) {
                        Text(
                            text = "আরও দেখুন (See More)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2 Primary Tabs: "অ্যাপের লেনদেন" (App Transactions) & "গেটওয়ে লেনদেন" (Gateway Transactions)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Tab 1: App Transactions
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedHistoryTab == "APP") Color.White else Color.Transparent)
                        .border(
                            width = if (selectedHistoryTab == "APP") 1.dp else 0.dp,
                            color = if (selectedHistoryTab == "APP") SomadhanOrange.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedHistoryTab = "APP" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            tint = if (selectedHistoryTab == "APP") SomadhanOrange else SomadhanTextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "অ্যাপের লেনদেন (${DistanceUtil.toBengaliDigits(sortedUserTransactions.size.toString())})",
                            fontSize = 12.sp,
                            fontWeight = if (selectedHistoryTab == "APP") FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedHistoryTab == "APP") SomadhanOrange else SomadhanTextSecondary
                        )
                    }
                }

                // Tab 2: Gateway Transactions
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedHistoryTab == "GATEWAY") Color.White else Color.Transparent)
                        .border(
                            width = if (selectedHistoryTab == "GATEWAY") 1.dp else 0.dp,
                            color = if (selectedHistoryTab == "GATEWAY") Color(0xFFE2136E).copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedHistoryTab = "GATEWAY" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = if (selectedHistoryTab == "GATEWAY") Color(0xFFE2136E) else SomadhanTextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "গেটওয়ে লেনদেন (${DistanceUtil.toBengaliDigits(sortedGatewayPayments.size.toString())})",
                            fontSize = 12.sp,
                            fontWeight = if (selectedHistoryTab == "GATEWAY") FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedHistoryTab == "GATEWAY") Color(0xFFE2136E) else SomadhanTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedHistoryTab == "GATEWAY") {
                if (sortedGatewayPayments.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SomadhanDivider, RoundedCornerShape(10.dp))
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.CreditCard,
                                    contentDescription = null,
                                    tint = SomadhanTextHint,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "এখনও কোনো গেটওয়ে লেনদেনের তথ্য নেই।",
                                    fontSize = 13.sp,
                                    color = SomadhanTextHint
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "বিকাশ, নগদ বা রকেট দিয়ে রিচার্জ বা পেমেন্ট করলে এখানে সংরক্ষিত থাকবে।",
                                    fontSize = 11.sp,
                                    color = SomadhanTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    sortedGatewayPayments.take(5).forEach { gw ->
                        val brandColor = when (gw.gateway.uppercase()) {
                            "BKASH" -> Color(0xFFE2136E)
                            "NAGAD" -> Color(0xFFF7941D)
                            "ROCKET" -> Color(0xFF8C3494)
                            else -> Color(0xFF1D4ED8)
                        }
                        val lightBg = when (gw.gateway.uppercase()) {
                            "BKASH" -> Color(0xFFFDF2F8)
                            "NAGAD" -> Color(0xFFFFF7ED)
                            "ROCKET" -> Color(0xFFFAF5FF)
                            else -> Color(0xFFEFF6FF)
                        }
                        val gatewayDisplayName = when (gw.gateway.uppercase()) {
                            "BKASH" -> "bKash (বিকাশ)"
                            "NAGAD" -> "Nagad (নগদ)"
                            "ROCKET" -> "Rocket (রকেট)"
                            else -> gw.gateway
                        }
                        val purposeText = when (gw.purpose) {
                            "WALLET_DEPOSIT" -> "ওয়ালেট রিচার্জ (টপ-আপ)"
                            "ESCROW_PAYMENT" -> "বিড পেমেন্ট (এসক্রো)"
                            "ADDITIONAL_CHARGE" -> "অতিরিক্ত বিল পেমেন্ট"
                            "RELEASE_EXTRA" -> "রিলিজ অতিরিক্ত বিল"
                            "DIRECT_PAYMENT" -> "সরাসরি চুক্তি পেমেন্ট"
                            else -> gw.purpose
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(1.dp, brandColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .testTag("user_gateway_card_${gw.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(lightBg)
                                                .border(1.dp, brandColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = gatewayDisplayName,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = brandColor
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFF1F5F9))
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = purposeText,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = SomadhanTextPrimary
                                            )
                                        }
                                    }

                                    Text(
                                        text = "+${Formatters.formatTaka(gw.amount)}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SomadhanSuccess
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                             val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                             clipboard.setPrimaryClip(ClipData.newPlainText("TrxID", gw.gatewayTrxId))
                                             Toast.makeText(context, "ট্রানজেকশন আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Text(
                                            text = "TrxID: ${gw.gatewayTrxId}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = brandColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "কপি করুন",
                                            tint = brandColor,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }

                                    if (gw.userPhone.isNotBlank()) {
                                        Text(
                                            text = "নম্বর: ${gw.userPhone}",
                                            fontSize = 11.sp,
                                            color = SomadhanTextSecondary
                                        )
                                    }
                                }

                                if (gw.problemId.isNotBlank() || gw.problemTitle.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFFF7ED))
                                            .border(0.5.dp, Color(0xFFFFEDD5), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable {
                                                if (gw.problemId.isNotBlank()) {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText("Post ID", gw.problemId))
                                                    Toast.makeText(context, "পোস্ট আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Assignment, contentDescription = null, tint = SomadhanOrange, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (gw.problemId.isNotBlank()) "পোস্ট ID: #${gw.problemId.take(8).uppercase()}" else "পোস্ট সংযুক্ত",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SomadhanOrange
                                            )
                                            if (gw.problemId.isNotBlank()) {
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Icon(Icons.Default.ContentCopy, contentDescription = "কপি", tint = SomadhanOrange, modifier = Modifier.size(10.dp))
                                            }
                                        }
                                        if (gw.problemTitle.isNotBlank()) {
                                            Text(
                                                text = gw.problemTitle,
                                                fontSize = 10.5.sp,
                                                color = SomadhanTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(start = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Formatters.formatDateTimeBengali(gw.timestamp),
                                        fontSize = 10.5.sp,
                                        color = SomadhanTextHint
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { selectedGatewayDetail = gw }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = SomadhanSuccess,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "সফল • রসিদ দেখুন",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SomadhanSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Sub-tabs for App transactions: "সব", "পেমেন্ট", "রিচার্জ", "রিফান্ড"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedAppSubFilter == "ALL",
                        onClick = { selectedAppSubFilter = "ALL" },
                        label = {
                            Text(
                                text = "সব (${DistanceUtil.toBengaliDigits(sortedUserTransactions.size.toString())})",
                                fontSize = 11.sp,
                                fontWeight = if (selectedAppSubFilter == "ALL") FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SomadhanOrange,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("user_wallet_tab_all")
                    )
                    FilterChip(
                        selected = selectedAppSubFilter == "PAYMENT",
                        onClick = { selectedAppSubFilter = "PAYMENT" },
                        label = {
                            Text(
                                text = "পেমেন্ট (${DistanceUtil.toBengaliDigits(userPaymentCount.toString())})",
                                fontSize = 11.sp,
                                fontWeight = if (selectedAppSubFilter == "PAYMENT") FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SomadhanOrange,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("user_wallet_tab_payment")
                    )
                    FilterChip(
                        selected = selectedAppSubFilter == "DEPOSIT",
                        onClick = { selectedAppSubFilter = "DEPOSIT" },
                        label = {
                            Text(
                                text = "রিচার্জ (${DistanceUtil.toBengaliDigits(userDepositCount.toString())})",
                                fontSize = 11.sp,
                                fontWeight = if (selectedAppSubFilter == "DEPOSIT") FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SomadhanOrange,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("user_wallet_tab_deposit")
                    )
                    FilterChip(
                        selected = selectedAppSubFilter == "REFUND",
                        onClick = { selectedAppSubFilter = "REFUND" },
                        label = {
                            Text(
                                text = "রিফান্ড (${DistanceUtil.toBengaliDigits(userRefundCount.toString())})",
                                fontSize = 11.sp,
                                fontWeight = if (selectedAppSubFilter == "REFUND") FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SomadhanOrange,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("user_wallet_tab_refund")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (filteredUserTransactions.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SomadhanDivider, RoundedCornerShape(10.dp))
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = when (selectedAppSubFilter) {
                                    "PAYMENT" -> "কোনো পেমেন্টের তথ্য নেই।"
                                    "DEPOSIT" -> "কোনো রিচার্জের তথ্য নেই।"
                                    "REFUND" -> "কোনো রিফান্ডের তথ্য নেই।"
                                    else -> "এখনও কোনো অ্যাপ লেনদেনের তথ্য নেই।"
                                },
                                fontSize = 13.sp,
                                color = SomadhanTextHint
                            )
                        }
                    }
                } else {
                    filteredUserTransactions.take(if (selectedAppSubFilter == "ALL") 2 else 5).forEach { trx ->
                    val isDeposit = isDepositTrx(trx)
                    val isRefund = isRefundTrx(trx)
                    val isEarning = (currentUser?.id == trx.solverId && !isRefund && !isDeposit)
                    val isUserRefund = (currentUser?.id == trx.userId && isRefund)
                    val isUserDeposit = (currentUser?.id == trx.userId && isDeposit)
                    val isPositive = isEarning || isUserRefund || isUserDeposit
                    val displayTitle = when {
                        isDeposit -> trx.problemTitle.ifBlank { "ওয়ালেট রিচার্জ (টপ-আপ)" }
                        isRefund -> if (trx.problemTitle.isNotBlank()) "রিফান্ড: ${trx.problemTitle}" else "বাতিল কাজের রিফান্ড"
                        else -> if (trx.problemTitle.isNotBlank()) "সমস্যা: ${trx.problemTitle}" else "সমস্যা সমাধান লেনদেন"
                    }

                    val escrow = userEscrows.find { it.problemId == trx.problemId }
                    val problem = allProblems.find { it.id == trx.problemId }
                    val acceptedExtraCharges = allAdditionalCharges.filter { it.problemId == trx.problemId && it.status == "ACCEPTED" }.sumOf { it.amount }

                    val extraAmt = if (escrow != null && escrow.extraAmount > 0.0) {
                        escrow.extraAmount
                    } else if (acceptedExtraCharges > 0.0) {
                        acceptedExtraCharges
                    } else if (problem != null && problem.releaseRequestExtraAmount > 0.0) {
                        problem.releaseRequestExtraAmount
                    } else {
                        0.0
                    }

                    val baseBidAmt = if (escrow != null && escrow.baseAmount > 0.0) {
                        escrow.baseAmount
                    } else if (problem?.acceptedAmount != null && problem.acceptedAmount > 0.0) {
                        problem.acceptedAmount
                    } else {
                        (trx.grossAmount - extraAmt).coerceAtLeast(0.0)
                    }

                    val finalExtra = if (extraAmt > 0.0 && baseBidAmt + extraAmt == trx.grossAmount) {
                        extraAmt
                    } else if (trx.grossAmount > baseBidAmt && baseBidAmt > 0.0) {
                        (trx.grossAmount - baseBidAmt)
                    } else {
                        extraAmt
                    }
                    val finalBid = (trx.grossAmount - finalExtra).coerceAtLeast(0.0)
                    val effectiveEscrowId = when {
                        trx.escrowId.isNotBlank() -> trx.escrowId
                        escrow != null && escrow.id.isNotBlank() -> escrow.id
                        trx.problemId.isNotBlank() -> "ESC_${trx.problemId.take(8).uppercase()}"
                        else -> "ESC_${trx.id.take(8).uppercase()}"
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SomadhanBg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, SomadhanDivider, RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = displayTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SomadhanTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPositive) "+${Formatters.formatTaka(if (isEarning) trx.netAmount else trx.grossAmount)}" else "-${Formatters.formatTaka(trx.grossAmount)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPositive) Color(0xFF16A34A) else Color(0xFFDC2626)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (isDeposit) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF0FDF4))
                                        .border(0.5.dp, Color(0xFFBBF7D0), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "লেনদেনের ধরন: ওয়ালেট ব্যালেন্স রিচার্জ",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SomadhanTextPrimary
                                        )
                                        Text(
                                            text = "স্ট্যাটাস: সফলভাবে ওয়ালেটে যোগ হয়েছে ✅",
                                            fontSize = 11.sp,
                                            color = Color(0xFF16A34A)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "জমা: +৳${DistanceUtil.toBengaliDigits(trx.grossAmount)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF16A34A)
                                        )
                                    }
                                }
                            } else {
                                // Breakdown container with Bid Amount, Extra Amount, and Total Amount
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF1F5F9))
                                        .border(0.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isRefund) "ফেরত মূল অংশ: ৳${DistanceUtil.toBengaliDigits(finalBid)}" else "বিড চুক্তি মূল্য: ৳${DistanceUtil.toBengaliDigits(finalBid)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SomadhanTextPrimary
                                        )
                                        if (finalExtra > 0.0) {
                                            Text(
                                                text = if (isRefund) "ফেরত অতিরিক্ত বিল: +৳${DistanceUtil.toBengaliDigits(finalExtra)}" else "অতিরিক্ত বিল: +৳${DistanceUtil.toBengaliDigits(finalExtra)}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isRefund) Color(0xFF2563EB) else SomadhanOrange
                                            )
                                        } else {
                                            Text(
                                                text = if (isRefund) "অতিরিক্ত বিল: ৳০" else "অতিরিক্ত বিল: ৳০",
                                                fontSize = 11.sp,
                                                color = SomadhanTextSecondary
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (isRefund) "মোট রিফান্ড: ৳${DistanceUtil.toBengaliDigits(trx.grossAmount)}" else "সর্বমোট লেনদেন: ৳${DistanceUtil.toBengaliDigits(trx.grossAmount)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPositive) Color(0xFF16A34A) else Color(0xFF1E293B)
                                        )
                                        if (isEarning) {
                                            val effectiveBaseAmt = if (trx.baseAmount > 0.0) trx.baseAmount else (trx.grossAmount - trx.extraAmount).coerceAtLeast(0.0)
                                            val effectiveBaseComm = if (trx.baseCommissionAmount > 0.0 || trx.wasFreeQuotaJob) trx.baseCommissionAmount else (trx.commissionAmount - trx.extraCommissionAmount).coerceAtLeast(0.0)
                                            if (effectiveBaseAmt > 0.0) {
                                                val basePercent = if (effectiveBaseAmt > 0.0) (effectiveBaseComm / effectiveBaseAmt) * 100.0 else 0.0
                                                Text(
                                                    text = "বেস কমিশন (${DistanceUtil.toBengaliDigits(basePercent)}%): " +
                                                        "-৳${DistanceUtil.toBengaliDigits(effectiveBaseComm)}" +
                                                        (if (trx.wasFreeQuotaJob) "  🆓 কমিশন-ফ্রি জব" else ""),
                                                    fontSize = 11.sp,
                                                    color = if (trx.wasFreeQuotaJob) SomadhanSuccess else Color(0xFF64748B)
                                                )
                                            }
                                            if (trx.extraAmount > 0.0) {
                                                val extraPercent = (trx.extraCommissionAmount / trx.extraAmount) * 100.0
                                                Text(
                                                    text = "অতিরিক্ত বিল কমিশন (${DistanceUtil.toBengaliDigits(extraPercent)}%" +
                                                        (if (trx.extraCommissionApplied) ", ছাড় প্রযোজ্য" else "") + "): " +
                                                        "-৳${DistanceUtil.toBengaliDigits(trx.extraCommissionAmount)}",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                            Text(
                                                text = "মোট কমিশন: -৳${DistanceUtil.toBengaliDigits(trx.commissionAmount)} " +
                                                    "(নিট প্রাপ্তি: ৳${DistanceUtil.toBengaliDigits(trx.netAmount)})",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SomadhanTextPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Escrow ID and Date Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isDeposit) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFDCFCE7))
                                            .border(0.5.dp, Color(0xFFBBF7D0), RoundedCornerShape(6.dp))
                                            .clickable {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Trx ID", trx.id))
                                                Toast.makeText(context, "রিচার্জ আইডি কপি করা হয়েছে (${trx.id.take(12)})", Toast.LENGTH_SHORT).show()
                                            }
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalanceWallet,
                                            contentDescription = "রিচার্জ আইডি",
                                            tint = Color(0xFF16A34A),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "আইডি: ${trx.id.take(12)}",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "কপি করুন",
                                            tint = Color(0xFF16A34A),
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFEF3C7))
                                            .border(0.5.dp, Color(0xFFFDE68A), RoundedCornerShape(6.dp))
                                            .clickable {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Escrow ID", effectiveEscrowId))
                                                Toast.makeText(context, "এসক্রো আইডি কপি করা হয়েছে ($effectiveEscrowId)", Toast.LENGTH_SHORT).show()
                                            }
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "এসক্রো আইডি",
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "এসক্রো আইডি: $effectiveEscrowId",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "কপি করুন",
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = Formatters.formatDateTimeBengali(trx.timestamp),
                                    fontSize = 10.sp,
                                    color = SomadhanTextHint
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Post ID and Connected Gateway Transactions
                            if (trx.problemId.isNotBlank()) {
                                val matchingGateways = userGatewayPayments.filter { it.problemId == trx.problemId && it.problemId.isNotBlank() }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Post ID", trx.problemId))
                                            Toast.makeText(context, "পোস্ট আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(Icons.Default.Assignment, contentDescription = null, tint = SomadhanOrange, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "পোস্ট ID: #${trx.problemId.take(8).uppercase()}",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SomadhanOrange
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(Icons.Default.ContentCopy, contentDescription = "কপি", tint = SomadhanOrange, modifier = Modifier.size(10.dp))
                                    }

                                    if (matchingGateways.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFEFF6FF))
                                                .border(0.6.dp, Color(0xFFBFDBFE), RoundedCornerShape(6.dp))
                                                .clickable {
                                                    selectedProblemGateways = matchingGateways
                                                    selectedProblemGatewaysTitle = matchingGateways.firstOrNull()?.problemTitle ?: ""
                                                    selectedProblemGatewaysId = trx.problemId
                                                }
                                                .padding(horizontal = 7.dp, vertical = 2.5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Receipt,
                                                contentDescription = null,
                                                tint = Color(0xFF1D4ED8),
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "পেমেন্ট রসিদ",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1D4ED8)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                            }

                            // Transaction ID Click-to-copy
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Transaction ID", trx.id))
                                    val msg = if (isRefund) "রিফান্ড আইডি কপি করা হয়েছে" else "ট্রানজেকশন আইডি কপি করা হয়েছে"
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    text = if (isRefund) "রিফান্ড আইডি: ${trx.id}" else "লেনদেন আইডি: ${trx.id}",
                                    fontSize = 10.5.sp,
                                    color = SomadhanTextSecondary
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "কপি করুন",
                                    tint = SomadhanTextHint,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
    }

    // Add Money BottomSheet (Gateway Top-up)
    if (showAddMoneyDialog) {
        var depositError by remember { mutableStateOf<String?>(null) }
        val addMoneySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

        ModalBottomSheet(
            onDismissRequest = {
                showAddMoneyDialog = false
                depositError = null
            },
            sheetState = addMoneySheetState,
            containerColor = Color.White,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                // Header with icon, title and Close (✕) icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SomadhanOrange.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = SomadhanOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ওয়ালেট রিচার্জ করুন",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = SomadhanTextPrimary
                            )
                            Text(
                                text = "বিকাশ, নগদ বা রকেট গেটওয়ে",
                                fontSize = 11.5.sp,
                                color = SomadhanTextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            showAddMoneyDialog = false
                            depositError = null
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = SomadhanTextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "টপ-আপ পরিমাণ নির্বাচন করুন অথবা নিচে লিখুন:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = SomadhanTextPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Preset Amount Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(100.0, 500.0, 1000.0, 2000.0).forEach { presetAmt ->
                        val isSelected = addMoneyAmountStr == presetAmt.toInt().toString()
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                addMoneyAmountStr = presetAmt.toInt().toString()
                                depositError = null
                            },
                            label = {
                                Text(
                                    text = "৳${DistanceUtil.toBengaliDigits(presetAmt.toInt().toString())}",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SomadhanOrange,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = addMoneyAmountStr,
                    onValueChange = {
                        addMoneyAmountStr = it.filter { ch -> ch.isDigit() || ch == '.' }
                        depositError = null
                    },
                    label = { Text("রিচার্জের পরিমাণ (টাকা)") },
                    placeholder = { Text("যেমন: 500") },
                    leadingIcon = {
                        Text(
                            text = "৳",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SomadhanOrange,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SomadhanOrange,
                        focusedLabelColor = SomadhanOrange,
                        cursorColor = SomadhanOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_money_amount_input")
                )

                if (depositError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = depositError ?: "",
                        fontSize = 12.sp,
                        color = SomadhanError
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val amt = addMoneyAmountStr.toDoubleOrNull()
                        if (amt == null || amt < 10) {
                            depositError = "অনুগ্রহ করে সর্বনিম্ন ১০ টাকা বা তার বেশি পরিমাণ লিখুন।"
                            return@Button
                        }
                        showAddMoneyDialog = false
                        depositError = null
                        addMoneyPayableAmount = amt
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SomadhanOrange),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_proceed_to_payment_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "পেমেন্ট গেটওয়েতে যান",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Merchant Payment Gateway Dialog for Wallet Recharge
    if (addMoneyPayableAmount != null) {
        val payableAmt = addMoneyPayableAmount!!
        MerchantPaymentDialog(
            amount = payableAmt,
            problemTitle = "ওয়ালেট রিচার্জ (Top-up)",
            solverName = "সমাধান অনলাইন ওয়ালেট",
            onPaymentSuccess = {
                addMoneyPayableAmount = null
                addMoneyAmountStr = ""
            },
            onDismissRequest = {
                addMoneyPayableAmount = null
            },
            onPaymentCompleteWithDetails = { gateway, trxId, phone ->
                val amountToDeposit = payableAmt
                addMoneyPayableAmount = null
                addMoneyAmountStr = ""
                viewModel.depositMoneyViaGateway(
                    amount = amountToDeposit,
                    gateway = gateway,
                    gatewayTrxId = trxId,
                    senderPhone = phone,
                    note = "ওয়ালেট রিচার্জ (Top-up)",
                    onSuccess = {
                        // The user balance, transactions, and gateway payments are reactively updated via StateFlow and Room Flow without page reloading
                    },
                    onError = { err ->
                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        )
    }

    // Gateway Payment Receipt Dialog
    if (selectedGatewayDetail != null) {
        val item = selectedGatewayDetail!!
        val brandColor = when (item.gateway.uppercase()) {
            "BKASH" -> Color(0xFFE2136E)
            "NAGAD" -> Color(0xFFF7941D)
            "ROCKET" -> Color(0xFF8C3494)
            else -> Color(0xFF1D4ED8)
        }
        val lightBg = when (item.gateway.uppercase()) {
            "BKASH" -> Color(0xFFFDF2F8)
            "NAGAD" -> Color(0xFFFFF7ED)
            "ROCKET" -> Color(0xFFFAF5FF)
            else -> Color(0xFFEFF6FF)
        }
        val gatewayDisplayName = when (item.gateway.uppercase()) {
            "BKASH" -> "bKash (বিকাশ)"
            "NAGAD" -> "Nagad (নগদ)"
            "ROCKET" -> "Rocket (রকেট)"
            else -> item.gateway
        }
        val purposeText = when (item.purpose) {
            "WALLET_DEPOSIT" -> "ওয়ালেট রিচার্জ (ব্যালেন্স যুক্ত)"
            "ESCROW_PAYMENT" -> "কাজের এসক্রো পেমেন্ট"
            "ADDITIONAL_CHARGE" -> "অতিরিক্ত বিল পেমেন্ট"
            "RELEASE_EXTRA" -> "রিলিজ অতিরিক্ত বিল"
            else -> item.purpose
        }

        val detailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

        ModalBottomSheet(
            onDismissRequest = { selectedGatewayDetail = null },
            sheetState = detailSheetState,
            containerColor = Color.White,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 32.dp)
            ) {
                // Top Header Row with Title and Close (✕) Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(lightBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = null,
                                tint = brandColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অনলাইন পেমেন্ট রসিদ",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SomadhanTextPrimary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(lightBg)
                                .border(0.5.dp, brandColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = gatewayDisplayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = brandColor
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { selectedGatewayDetail = null },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = SomadhanTextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Summary Amount Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "মোট পরিশোধিত অর্থ",
                                fontSize = 12.sp,
                                color = SomadhanTextSecondary
                            )
                            Text(
                                text = "সফল ও স্বয়ংক্রিয়ভাবে যাচাইকৃত",
                                fontSize = 10.5.sp,
                                color = SomadhanTextHint
                            )
                        }
                        Text(
                            text = Formatters.formatTaka(item.amount),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SomadhanSuccess
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Detail Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SomadhanDivider, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "উদ্দেশ্য: $purposeText",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SomadhanTextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (item.problemId.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Post ID", item.problemId))
                                    Toast.makeText(context, "পোস্ট আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    text = "পোস্ট আইডি: #${item.problemId.take(8).uppercase()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SomadhanOrange
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "কপি",
                                    tint = SomadhanOrange,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        if (item.problemTitle.isNotBlank()) {
                            Text(
                                text = "কাজের শিরোনাম: ${item.problemTitle}",
                                fontSize = 12.sp,
                                color = SomadhanTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("TrxID", item.gatewayTrxId))
                                Toast.makeText(context, "ট্রানজেকশন আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text(
                                text = "ট্রানজেকশন আইডি: ${item.gatewayTrxId}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = brandColor
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "কপি",
                                tint = brandColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }

                        if (item.userPhone.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "প্রেরক অ্যাকাউন্ট: ${item.userPhone}",
                                fontSize = 12.sp,
                                color = SomadhanTextSecondary
                            )
                        }

                        if (item.note.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "রেফারেন্স / নোট: ${item.note}",
                                fontSize = 12.sp,
                                color = SomadhanTextHint
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "তারিখ ও সময়: ${Formatters.formatDateTimeBengali(item.timestamp)}",
                            fontSize = 11.sp,
                            color = SomadhanTextHint
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = SomadhanSuccess,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "পেমেন্ট সফল ও যাচাইকৃত",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SomadhanSuccess
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Bottom Close button
                Button(
                    onClick = { selectedGatewayDetail = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "বন্ধ করুন",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet for Post-wise Multiple Gateway Payments (Draggable with Close Button)
    if (selectedProblemGateways != null) {
        val gateways = selectedProblemGateways!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val totalAmount = gateways.sumOf { it.amount }
        val countBengali = DistanceUtil.toBengaliDigits(gateways.size.toString())

        ModalBottomSheet(
            onDismissRequest = { selectedProblemGateways = null },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 32.dp)
            ) {
                // Top Header Row with Title and Close (✕) Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEFF6FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = null,
                                    tint = Color(0xFF1D4ED8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "গেটওয়ে পেমেন্ট রসিদ বিবরণ",
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SomadhanTextPrimary
                            )
                        }

                        if (selectedProblemGatewaysId.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Post ID", selectedProblemGatewaysId))
                                    Toast.makeText(context, "পোস্ট আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    text = "পোস্ট ID: #${selectedProblemGatewaysId.take(8).uppercase()}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SomadhanOrange
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "কপি",
                                    tint = SomadhanOrange,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { selectedProblemGateways = null },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = SomadhanTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Summary Card Banner
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "মোট অনলাইন পেমেন্ট (${countBengali}টি)",
                                fontSize = 12.sp,
                                color = SomadhanTextSecondary
                            )
                            Text(
                                text = "সফল ও যাচাইকৃত লেনদেনসমূহ",
                                fontSize = 10.5.sp,
                                color = SomadhanTextHint
                            )
                        }
                        Text(
                            text = Formatters.formatTaka(totalAmount),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SomadhanSuccess
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "প্রতিটি লেনদেনের তালিকা:",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = SomadhanTextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // List of individual gateway payments
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    gateways.forEachIndexed { index, gw ->
                        val brandColor = when (gw.gateway.uppercase()) {
                            "BKASH" -> Color(0xFFD12053)
                            "NAGAD" -> Color(0xFFE31B23)
                            "ROCKET" -> Color(0xFF8C3494)
                            "BANK" -> Color(0xFF1D4ED8)
                            else -> SomadhanOrange
                        }
                        val lightBg = when (gw.gateway.uppercase()) {
                            "BKASH" -> Color(0xFFFDF2F4)
                            "NAGAD" -> Color(0xFFFEF2F2)
                            "ROCKET" -> Color(0xFFFAF5FF)
                            "BANK" -> Color(0xFFEFF6FF)
                            else -> SomadhanOrangeLight
                        }
                        val purposeText = when (gw.purpose) {
                            "WALLET_DEPOSIT" -> "ওয়ালেট রিচার্জ"
                            "ESCROW_PAYMENT" -> "মূল চুক্তি এসক্রো পেমেন্ট"
                            "ADDITIONAL_CHARGE" -> "অতিরিক্ত বিল পেমেন্ট"
                            "RELEASE_EXTRA" -> "রিলিজ অতিরিক্ত বিল"
                            else -> gw.purpose.ifBlank { "কাজের পেমেন্ট" }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SomadhanDivider, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                // Header: Method badge + Amount
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(lightBg)
                                                .border(0.5.dp, brandColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "${DistanceUtil.toBengaliDigits((index + 1).toString())}. ${gw.gateway.uppercase()}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = brandColor
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = purposeText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = SomadhanTextPrimary
                                        )
                                    }

                                    Text(
                                        text = "+৳${DistanceUtil.toBengaliDigits(gw.amount)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SomadhanSuccess
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 0.8.dp)
                                Spacer(modifier = Modifier.height(8.dp))

                                // Transaction ID click to copy
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Gateway TrxID", gw.gatewayTrxId))
                                            Toast.makeText(context, "TrxID কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Text(
                                            text = "TrxID: ${gw.gatewayTrxId}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = brandColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "কপি",
                                            tint = brandColor,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }

                                    if (gw.userPhone.isNotBlank()) {
                                        Text(
                                            text = "প্রেরক: ${gw.userPhone}",
                                            fontSize = 11.sp,
                                            color = SomadhanTextSecondary
                                        )
                                    }
                                }

                                if (gw.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "নোট: ${gw.note}",
                                        fontSize = 11.sp,
                                        color = SomadhanTextHint
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "সময়: ${Formatters.formatDateTimeBengali(gw.timestamp)}",
                                        fontSize = 10.5.sp,
                                        color = SomadhanTextHint
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = SomadhanSuccess,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "সফল",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SomadhanSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Bottom Close button
                Button(
                    onClick = { selectedProblemGateways = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "বন্ধ করুন",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
