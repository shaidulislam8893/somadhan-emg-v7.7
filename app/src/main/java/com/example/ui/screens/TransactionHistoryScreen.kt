package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import android.widget.Toast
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.data.entity.GatewayPaymentEntity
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.SomadhanBg
import com.example.ui.theme.SomadhanCardBg
import com.example.ui.theme.SomadhanDivider
import com.example.ui.theme.SomadhanOrange
import com.example.ui.theme.SomadhanSuccess
import com.example.ui.theme.SomadhanTextHint
import com.example.ui.theme.SomadhanTextPrimary
import com.example.ui.theme.SomadhanTextSecondary
import com.example.ui.viewmodel.SomadhanViewModel
import com.example.util.DistanceUtil
import com.example.util.Formatters
import com.example.util.RefundCategory
import com.example.util.RefundMeta
import com.example.util.TransactionHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    viewModel: SomadhanViewModel,
    onNavigateBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val transactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val allProblems by viewModel.allProblems.collectAsStateWithLifecycle()
    val userEscrows by viewModel.userEscrows.collectAsStateWithLifecycle()
    val allAdditionalCharges by viewModel.allAdditionalCharges.collectAsStateWithLifecycle()
    val userGatewayPayments by viewModel.userGatewayPayments.collectAsStateWithLifecycle()
    val currentUserId = currentUser?.id ?: ""
    val isSolver = currentUser?.role.equals("SOLVER", ignoreCase = true)

    LaunchedEffect(currentUser?.id) {
        viewModel.resetTransactionsPagination(currentUser?.id)
    }

    val transactionsPaged = viewModel.transactionsPaged
    var selectedMainTab by rememberSaveable { mutableStateOf("APP") } // "APP" or "GATEWAY"
    var selectedSubTab by rememberSaveable { mutableStateOf("ALL") } // "ALL", "PAYMENT", "DEPOSIT", "REFUND"

    val isDepositTrx = { trx: com.example.data.entity.TransactionEntity ->
        TransactionHelper.isDepositTrx(trx)
    }
    val isRefundTrx = { trx: com.example.data.entity.TransactionEntity ->
        TransactionHelper.isRefundTrx(trx)
    }
    val isPaymentTrx = { trx: com.example.data.entity.TransactionEntity ->
        TransactionHelper.isPaymentTrx(trx)
    }

    val allTransactionsList = remember(transactions, transactionsPaged, currentUserId) {
        val raw = if (transactions.isNotEmpty()) transactions else transactionsPaged.toList()
        raw.distinctBy { it.id }.filter { trx ->
            trx.userId == currentUserId || trx.solverId == currentUserId
        }
    }
    val sortedTransactions = remember(allTransactionsList) {
        allTransactionsList.sortedByDescending { it.timestamp }
    }
    val sortedGatewayPayments = remember(userGatewayPayments) {
        userGatewayPayments.sortedByDescending { it.timestamp }
    }
    var selectedGatewayDetail by remember { mutableStateOf<GatewayPaymentEntity?>(null) }
    var selectedProblemGateways by remember { mutableStateOf<List<GatewayPaymentEntity>?>(null) }
    var selectedProblemGatewaysTitle by remember { mutableStateOf("") }
    var selectedProblemGatewaysId by remember { mutableStateOf("") }
    val filteredTransactions = remember(sortedTransactions, selectedSubTab, isSolver, currentUserId) {
        if (isSolver) {
            sortedTransactions
        } else {
            when (selectedSubTab) {
                "PAYMENT" -> sortedTransactions.filter { isPaymentTrx(it) && it.userId == currentUserId }
                "DEPOSIT" -> sortedTransactions.filter { isDepositTrx(it) && it.userId == currentUserId }
                "REFUND" -> sortedTransactions.filter { isRefundTrx(it) && it.userId == currentUserId }
                else -> sortedTransactions
            }
        }
    }

    val totalCount = sortedTransactions.size
    val paymentCount = remember(sortedTransactions, currentUserId) {
        sortedTransactions.count { isPaymentTrx(it) && it.userId == currentUserId }
    }
    val depositCount = remember(sortedTransactions, currentUserId) {
        sortedTransactions.count { isDepositTrx(it) && it.userId == currentUserId }
    }
    val refundCount = remember(sortedTransactions, currentUserId) {
        sortedTransactions.count { isRefundTrx(it) && it.userId == currentUserId }
    }
    val totalFilterCount = if (selectedMainTab == "GATEWAY") sortedGatewayPayments.size else filteredTransactions.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "সকল লেনদেনের ইতিহাস",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = SomadhanTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("transaction_history_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SomadhanTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SomadhanCardBg)
            )
        },
        containerColor = SomadhanBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(14.dp))

                // Summary Stats Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SomadhanDivider, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "মোট লেনদেন",
                                fontSize = 12.sp,
                                color = SomadhanTextSecondary
                            )
                            Text(
                                text = "${DistanceUtil.toBengaliDigits(totalCount.toString())} টি",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SomadhanOrange
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ফিল্টার ফলাফল",
                                fontSize = 12.sp,
                                color = SomadhanTextSecondary
                            )
                            Text(
                                text = "${DistanceUtil.toBengaliDigits(totalFilterCount.toString())} টি",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SomadhanTextPrimary
                            )
                        }
                    }
                }

                if (!isSolver) {
                    Spacer(modifier = Modifier.height(12.dp))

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
                                .background(if (selectedMainTab == "APP") Color.White else Color.Transparent)
                                .border(
                                    width = if (selectedMainTab == "APP") 1.dp else 0.dp,
                                    color = if (selectedMainTab == "APP") SomadhanOrange.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedMainTab = "APP" }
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
                                    tint = if (selectedMainTab == "APP") SomadhanOrange else SomadhanTextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "অ্যাপের লেনদেন (${DistanceUtil.toBengaliDigits(totalCount.toString())})",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedMainTab == "APP") FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedMainTab == "APP") SomadhanOrange else SomadhanTextSecondary
                                )
                            }
                        }

                        // Tab 2: Gateway Transactions
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedMainTab == "GATEWAY") Color.White else Color.Transparent)
                                .border(
                                    width = if (selectedMainTab == "GATEWAY") 1.dp else 0.dp,
                                    color = if (selectedMainTab == "GATEWAY") Color(0xFFE2136E).copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedMainTab = "GATEWAY" }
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
                                    tint = if (selectedMainTab == "GATEWAY") Color(0xFFE2136E) else SomadhanTextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "গেটওয়ে লেনদেন (${DistanceUtil.toBengaliDigits(sortedGatewayPayments.size.toString())})",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedMainTab == "GATEWAY") FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedMainTab == "GATEWAY") Color(0xFFE2136E) else SomadhanTextSecondary
                                )
                            }
                        }
                    }

                    if (selectedMainTab == "APP") {
                        Spacer(modifier = Modifier.height(10.dp))
                        // Sub-tabs for App transactions (সব, পেমেন্ট, রিচার্জ, রিফান্ড)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedSubTab == "ALL",
                                onClick = { selectedSubTab = "ALL" },
                                label = {
                                    Text(
                                        text = "সব (${DistanceUtil.toBengaliDigits(totalCount.toString())})",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedSubTab == "ALL") FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SomadhanOrange,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("transaction_history_tab_all")
                            )
                            FilterChip(
                                selected = selectedSubTab == "PAYMENT",
                                onClick = { selectedSubTab = "PAYMENT" },
                                label = {
                                    Text(
                                        text = "পেমেন্ট (${DistanceUtil.toBengaliDigits(paymentCount.toString())})",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedSubTab == "PAYMENT") FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SomadhanOrange,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("transaction_history_tab_payment")
                            )
                            FilterChip(
                                selected = selectedSubTab == "DEPOSIT",
                                onClick = { selectedSubTab = "DEPOSIT" },
                                label = {
                                    Text(
                                        text = "রিচার্জ (${DistanceUtil.toBengaliDigits(depositCount.toString())})",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedSubTab == "DEPOSIT") FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SomadhanOrange,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("transaction_history_tab_deposit")
                            )
                            FilterChip(
                                selected = selectedSubTab == "REFUND",
                                onClick = { selectedSubTab = "REFUND" },
                                label = {
                                    Text(
                                        text = "রিফান্ড (${DistanceUtil.toBengaliDigits(refundCount.toString())})",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedSubTab == "REFUND") FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SomadhanOrange,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("transaction_history_tab_refund")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            if (selectedMainTab == "GATEWAY") {
                if (sortedGatewayPayments.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SomadhanDivider, RoundedCornerShape(12.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "কোনো গেটওয়ে পেমেন্ট বা রিচার্জের তথ্য পাওয়া যায়নি।",
                                    fontSize = 14.sp,
                                    color = SomadhanTextHint
                                )
                            }
                        }
                    }
                } else {
                    items(sortedGatewayPayments, key = { it.id }) { gw ->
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
                        val isDeposit = gw.purpose.uppercase() == "WALLET_DEPOSIT"
                        val purposeText = when (gw.purpose) {
                            "WALLET_DEPOSIT" -> "ওয়ালেট রিচার্জ (টপ-আপ)"
                            "ESCROW_PAYMENT" -> "বিড পেমেন্ট (এসক্রো)"
                            "ADDITIONAL_CHARGE" -> "অতিরিক্ত বিল পেমেন্ট"
                            "RELEASE_EXTRA" -> "রিলিজ অতিরিক্ত বিল"
                            "DIRECT_PAYMENT" -> "সরাসরি চুক্তি পেমেন্ট"
                            else -> if (gw.problemTitle.isNotBlank()) gw.problemTitle else gw.purpose
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(1.dp, brandColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable { selectedGatewayDetail = gw }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(brandColor)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = gw.gateway.uppercase(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(lightBg)
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = purposeText,
                                                fontSize = 11.sp,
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
                                            clipboardManager.setText(AnnotatedString(gw.gatewayTrxId))
                                            Toast.makeText(context, "ট্রানজেকশন আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Text(
                                            text = "TrxID: ${gw.gatewayTrxId}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = brandColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "কপি করুন",
                                            tint = brandColor,
                                            modifier = Modifier.size(12.dp)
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
                                                    clipboardManager.setText(AnnotatedString(gw.problemId))
                                                    Toast.makeText(context, "পোস্ট আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Receipt, contentDescription = null, tint = SomadhanOrange, modifier = Modifier.size(12.dp))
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(brandColor.copy(alpha = 0.1f))
                                                .clickable { selectedGatewayDetail = gw }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "রসিদ দেখুন",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = brandColor
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFDCFCE7))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF166534),
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "গেটওয়ে সম্পন্ন",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF166534)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (filteredTransactions.isEmpty() && !viewModel.transactionsLoadingMore) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SomadhanDivider, RoundedCornerShape(12.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isSolver) {
                                    "এখনও কোনো লেনদেনের তথ্য নেই।"
                                } else {
                                    when (selectedSubTab) {
                                        "PAYMENT" -> "কোনো সম্পন্ন পেমেন্টের লেনদেন পাওয়া যায়নি।"
                                        "DEPOSIT" -> "কোনো ওয়ালেট রিচার্জের লেনদেন পাওয়া যায়নি।"
                                        "REFUND" -> "কোনো রিফান্ডের লেনদেন পাওয়া যায়নি।"
                                        else -> "এখনও কোনো লেনদেনের তথ্য নেই।"
                                    }
                                },
                                fontSize = 14.sp,
                                color = SomadhanTextHint
                            )
                        }
                    }
                }
            } else {
                items(filteredTransactions, key = { it.id }) { trx ->
                    val isDeposit = isDepositTrx(trx)
                    val isRefund = isRefundTrx(trx)
                    val isEarning = (currentUserId == trx.solverId && !isRefund && !isDeposit)
                    val isUserRefund = (currentUserId == trx.userId && isRefund)
                    val isUserDeposit = (currentUserId == trx.userId && isDeposit)
                    val isPositive = isEarning || isUserRefund || isUserDeposit

                    val escrow = userEscrows.find { it.problemId == trx.problemId }
                    val problem = allProblems.find { it.id == trx.problemId }
                    val refundMeta = if (isRefund) TransactionHelper.getRefundMeta(trx, problem) else null
                    val displayTitle = TransactionHelper.getDisplayTitle(trx, problem)

                    val refundIconColor = when (refundMeta?.category) {
                        RefundCategory.SPLIT_REFUND -> Color(0xFF9333EA)
                        RefundCategory.DISPUTE_REFUND -> Color(0xFFDC2626)
                        else -> Color(0xFF2563EB)
                    }

                    val acceptedExtraCharges = allAdditionalCharges.filter { it.problemId == trx.problemId && it.status == "ACCEPTED" }.sumOf { it.amount }

                    val extraAmt = if (trx.extraAmount > 0.0) {
                        trx.extraAmount
                    } else if (escrow != null && escrow.extraAmount > 0.0) {
                        escrow.extraAmount
                    } else if (acceptedExtraCharges > 0.0) {
                        acceptedExtraCharges
                    } else if (problem != null && problem.releaseRequestExtraAmount > 0.0) {
                        problem.releaseRequestExtraAmount
                    } else {
                        0.0
                    }

                    val baseBidAmt = if (trx.baseAmount > 0.0) {
                        trx.baseAmount
                    } else if (escrow != null && escrow.baseAmount > 0.0) {
                        escrow.baseAmount
                    } else if (problem?.acceptedAmount != null && problem.acceptedAmount > 0.0) {
                        problem.acceptedAmount
                    } else {
                        (trx.grossAmount - extraAmt).coerceAtLeast(0.0)
                    }

                    val finalExtra = if (trx.extraAmount > 0.0) {
                        trx.extraAmount
                    } else if (extraAmt > 0.0 && baseBidAmt + extraAmt == trx.grossAmount) {
                        extraAmt
                    } else if (trx.grossAmount > baseBidAmt && baseBidAmt > 0.0) {
                        (trx.grossAmount - baseBidAmt)
                    } else {
                        extraAmt
                    }
                    val finalBid = if (trx.baseAmount > 0.0) {
                        trx.baseAmount
                    } else {
                        (trx.grossAmount - finalExtra).coerceAtLeast(0.0)
                    }
                    val effectiveEscrowId = when {
                        trx.escrowId.isNotBlank() -> trx.escrowId
                        escrow != null && escrow.id.isNotBlank() -> escrow.id
                        trx.problemId.isNotBlank() -> "ESC_${trx.problemId.take(8).uppercase()}"
                        else -> "ESC_${trx.id.take(8).uppercase()}"
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SomadhanCardBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .border(1.dp, SomadhanDivider, RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isDeposit -> SomadhanSuccess.copy(alpha = 0.12f)
                                                    isRefund -> refundIconColor.copy(alpha = 0.12f)
                                                    isEarning -> SomadhanSuccess.copy(alpha = 0.12f)
                                                    else -> SomadhanOrange.copy(alpha = 0.12f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                isDeposit -> Icons.Default.AccountBalanceWallet
                                                isRefund -> Icons.Default.MonetizationOn
                                                isEarning -> Icons.Default.MonetizationOn
                                                else -> Icons.Default.ReceiptLong
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                isDeposit -> SomadhanSuccess
                                                isRefund -> refundIconColor
                                                isEarning -> SomadhanSuccess
                                                else -> SomadhanOrange
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = displayTitle,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SomadhanTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable {
                                                clipboardManager.setText(AnnotatedString(trx.id))
                                                val msg = when {
                                                    isDeposit -> "রিচার্জ আইডি কপি করা হয়েছে"
                                                    isRefund -> "${refundMeta?.labelBn ?: "রিফান্ড"} আইডি কপি করা হয়েছে"
                                                    else -> "লেনদেন আইডি কপি করা হয়েছে"
                                                }
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Text(
                                                text = when {
                                                    isDeposit -> "রিচার্জ: ${trx.id.take(12)}"
                                                    isRefund -> "${refundMeta?.labelBn ?: "রিফান্ড"}: ${trx.id.take(12)}"
                                                    else -> "আইডি: ${trx.id.take(12)}"
                                                },
                                                fontSize = 11.sp,
                                                color = SomadhanTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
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

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${if (isPositive) "+ " else "- "}৳ ${DistanceUtil.toBengaliDigits(if (isEarning) trx.netAmount else trx.grossAmount)}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPositive) SomadhanSuccess else SomadhanOrange
                                    )
                                    Text(
                                        text = Formatters.formatDateTimeBengali(trx.timestamp),
                                        fontSize = 10.sp,
                                        color = SomadhanTextHint
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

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
                                            text = "ওয়ালেট ডিপোজিট (অনলাইন রিচার্জ)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF166534)
                                        )
                                        Text(
                                            text = "সরাসরি মূল ওয়ালেটে যোগ হয়েছে",
                                            fontSize = 11.sp,
                                            color = Color(0xFF15803D)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "+ ৳${DistanceUtil.toBengaliDigits(trx.grossAmount)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534)
                                        )
                                        Text(
                                            text = "সফল রিচার্জ",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SomadhanSuccess
                                        )
                                    }
                                }
                            } else {
                                // Breakdown section with Bid Amount, Extra Amount, and Total Amount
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
                                            text = if (isRefund) "মোট ${refundMeta?.labelBn ?: "রিফান্ড"}: ৳${DistanceUtil.toBengaliDigits(trx.grossAmount)}" else "সর্বমোট লেনদেন: ৳${DistanceUtil.toBengaliDigits(trx.grossAmount)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPositive) SomadhanSuccess else Color(0xFF1E293B)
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
                                            clipboardManager.setText(AnnotatedString(trx.problemId))
                                            Toast.makeText(context, "পোস্ট আইডি কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(Icons.Default.Receipt, contentDescription = null, tint = SomadhanOrange, modifier = Modifier.size(11.dp))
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
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            // Escrow ID and full Transaction ID details with Click to copy
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isDeposit) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFEF3C7))
                                            .border(0.5.dp, Color(0xFFFDE68A), RoundedCornerShape(6.dp))
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(effectiveEscrowId))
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
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFF0FDF4))
                                            .border(0.5.dp, Color(0xFFBBF7D0), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "সফল",
                                            tint = SomadhanSuccess,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "গেটওয়ে পেমেন্ট",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable {
                                        clipboardManager.setText(AnnotatedString(trx.id))
                                        val msg = when {
                                            isDeposit -> "রিচার্জ আইডি কপি করা হয়েছে"
                                            isRefund -> "${refundMeta?.labelBn ?: "রিফান্ড"} আইডি কপি করা হয়েছে"
                                            else -> "লেনদেন আইডি কপি করা হয়েছে"
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            isDeposit -> "রিচার্জ: ${trx.id}"
                                            isRefund -> "${refundMeta?.labelBn ?: "রিফান্ড"}: ${trx.id}"
                                            else -> "লেনদেন: ${trx.id}"
                                        },
                                        fontSize = 10.sp,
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

                // Infinite Scroll Footer
                if (viewModel.transactionsHasMore) {
                    item {
                        LaunchedEffect(Unit) {
                            viewModel.loadNextTransactionsPage()
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (viewModel.transactionsLoadingMore) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = SomadhanOrange
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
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
            "WALLET_DEPOSIT" -> "ওয়ালেট রিচার্জ (টপ-আপ)"
            "ESCROW_PAYMENT" -> "কাজের এসক্রো পেমেন্ট (বিড গ্রহণ)"
            "ADDITIONAL_CHARGE" -> "অতিরিক্ত বিল পেমেন্ট"
            "RELEASE_EXTRA" -> "রিলিজ অতিরিক্ত বিল"
            "DIRECT_PAYMENT" -> "সরাসরি চুক্তি পেমেন্ট"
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
                                    clipboardManager.setText(AnnotatedString(item.problemId))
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
                                clipboardManager.setText(AnnotatedString(item.gatewayTrxId))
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
                                text = "প্রেরক একাউন্ট: ${item.userPhone}",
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
                                    clipboardManager.setText(AnnotatedString(selectedProblemGatewaysId))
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
                            else -> Color(0xFFFFF7ED)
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
                                            clipboardManager.setText(AnnotatedString(gw.gatewayTrxId))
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
