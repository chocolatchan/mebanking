package com.mebanking.app.ui.account

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import com.mebanking.app.ui.components.tonalTextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.MortgageAccountDetails
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label
import com.mebanking.app.ui.theme.CardColorPreferences
import com.mebanking.app.ui.theme.CardColorPreset
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.NapasEmvChip
import com.mebanking.app.ui.theme.NapasLogoBadge
import com.mebanking.app.ui.theme.RoundedNumericFontFamily
import com.mebanking.app.ui.theme.SynchronizedStatusBar

@Composable
fun AccountDetailScreen(
    accountId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountDetailViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(accountId) {
        viewModel.load(accountId)
    }

    AccountDetailContent(
        uiState = uiState,
        onBack = onBack,
        onToggleOtt = viewModel::toggleOtt,
        onToggleBiometric = viewModel::toggleBiometric,
        onUpdateInterestRate = viewModel::updateInterestRate,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailContent(
    uiState: AccountDetailUiState,
    onBack: () -> Unit,
    onToggleOtt: () -> Unit = {},
    onToggleBiometric: () -> Unit = {},
    onUpdateInterestRate: (Long, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    SynchronizedStatusBar(darkIcons = !isDark)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        "Chi tiết tài khoản",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }

            uiState.errorMessage != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBack) {
                    Text("Quay lại")
                }
            }

            uiState.account != null -> {
                val paletteMap by CardColorPreferences.paletteByAccount.collectAsStateWithLifecycle()
                val accountIdKey = uiState.account.id.toString()
                val cardPreset = paletteMap[accountIdKey] ?: CardColorPreferences.getPreset(context, accountIdKey)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Primary Napas Account Card (matches chosen card color)
                    item {
                        ModernPrimaryAccountCard(
                            account = uiState.account,
                            holderName = uiState.userSession?.fullName ?: "NGUYỄN VĂN AN",
                            cardPreset = cardPreset,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(uiState.account.accountNumber))
                                Toast.makeText(context, "Đã sao chép số tài khoản: ${uiState.account.accountNumber}", Toast.LENGTH_SHORT).show()
                            },
                        )
                    }

                    // 1b. Card Color Customizer
                    item {
                        CardColorPickerRow(
                            selectedPreset = cardPreset,
                            onSelectPreset = { preset ->
                                CardColorPreferences.setPreset(context, accountIdKey, preset)
                            },
                        )
                    }

                    // 2. Chi tiết tài khoản & Số dư (Account Specs)
                    item {
                        AccountDetailSpecsCard(
                            account = uiState.account,
                            uiState = uiState,
                            accentColor = cardPreset.accentColor,
                        )
                    }

                    // 3. Hạn mức giao dịch (Daily Limits)
                    item {
                        TransactionLimitsCard(
                            accountType = uiState.account.accountType,
                            minPerTxLimit = uiState.minPerTxLimit,
                            dailyLimit = uiState.dailyLimit,
                            singleLimit = uiState.singleLimit,
                            atmLimit = uiState.atmLimit,
                            usedDailyAmount = uiState.usedDailyAmount,
                            remainingDailyAmount = uiState.remainingDailyAmount,
                            dailyUsageProgress = uiState.dailyUsageProgress,
                            usedAtmToday = uiState.usedAtmToday,
                            accentColor = cardPreset.accentColor,
                        )
                    }

                // 4. Cài đặt & Tiện ích (Settings & Utilities)
                // 4. Savings or Mortgage specialized details (if applicable)
                if (uiState.account.accountType == AccountType.SAVING) {
                    item {
                        SavingCard(
                            account = uiState.account,
                            profit = uiState.savingProfit,
                            formulaNotice = uiState.formulaNotice,
                            canEditInterestRate = uiState.userSession?.role == Role.OFFICER,
                            rateNotice = uiState.rateNotice,
                            onUpdateInterestRate = { newRate ->
                                onUpdateInterestRate(uiState.account.id, newRate)
                            },
                        )
                    }
                }
                uiState.mortgageDetails?.let { details ->
                    item { MortgageCard(details = details) }
                }
            }
            }

            uiState.userSession != null -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (uiState.userSession.role == com.mebanking.app.domain.model.Role.OFFICER) {
                                    "TÀI KHOẢN CÁN BỘ NGÂN HÀNG"
                                } else {
                                    "THÔNG TIN TÀI KHOẢN"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = uiState.userSession.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "Mã định danh / Username: ${uiState.userSession.username}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "Đơn vị công tác: ${uiState.branchName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Component Cards
// -----------------------------------------------------------------------------

@Composable
private fun CardColorPickerRow(
    selectedPreset: CardColorPreset,
    onSelectPreset: (CardColorPreset) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Màu thẻ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = selectedPreset.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardColorPreset.entries.forEach { preset ->
                    val isSelected = preset == selectedPreset
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(preset.gradient))
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable { onSelectPreset(preset) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ModernPrimaryAccountCard(
    account: Account,
    holderName: String,
    cardPreset: CardColorPreset = CardColorPreset.EMERALD,
    onCopy: () -> Unit,
) {
    val formattedNo = remember(account.accountNumber) {
        val compact = account.accountNumber.replace(" ", "")
        if (compact.length > 4) compact.chunked(4).joinToString(" ") else account.accountNumber
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = cardPreset.gradient))
                .padding(20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "MEBANKING",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = Color.White,
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = account.accountType.label(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NapasEmvChip(modifier = Modifier.size(width = 36.dp, height = 25.dp))
                    Text(
                        text = formattedNo,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RoundedNumericFontFamily,
                            fontFeatureSettings = "tnum",
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        onClick = onCopy,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Sao chép số tài khoản",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(13.dp),
                        )
                    }
                }

                Column {
                    Text(
                        text = "SỐ DƯ KHẢ DỤNG",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.76f),
                    )
                    Text(
                        text = CurrencyFormatter.formatVnd(account.balance),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = RoundedNumericFontFamily,
                            fontFeatureSettings = "tnum",
                        ),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CHỦ TÀI KHOẢN",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Text(
                            text = holderName.uppercase(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    NapasLogoBadge(logoHeight = 18.dp)
                }
            }
        }
    }
}

@Composable
private fun LegacyUnusedPrimaryCard(
    account: Account,
    holderName: String,
    onCopy: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Brand & Status Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = account.accountType.label(),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFE8F5E9),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Hoạt động",
                            color = Color(0xFF2E7D32),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Account Number & Copy Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "STK: ${account.accountNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                        .clickable(onClick = onCopy)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Sao chép",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Sao chép số tài khoản",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Available Balance
            Text(
                text = "Số dư khả dụng",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = CurrencyFormatter.formatVnd(account.balance),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = com.mebanking.app.ui.theme.RoundedNumericFontFamily,
                    fontFeatureSettings = "tnum",
                ),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(12.dp))

            // Account Holder Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "CHỦ TÀI KHOẢN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = holderName.uppercase(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                ) {
                    Text(
                        text = "VND",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountDetailSpecsCard(
    account: Account,
    uiState: AccountDetailUiState,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val statusText = account.status.ifBlank { "ACTIVE" }.let {
        when (it.uppercase()) {
            "ACTIVE", "ĐANG HOẠT ĐỘNG" -> "Đang hoạt động"
            "LOCKED" -> "Đang tạm khóa"
            "CLOSED" -> "Đã đóng"
            else -> it
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Thông tin chi tiết tài khoản",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoMetricTile(
                        label = "Số dư khả dụng",
                        value = CurrencyFormatter.formatVnd(account.balance),
                        isNumeric = true,
                        highlight = true,
                        modifier = Modifier.weight(1f),
                    )
                    InfoMetricTile(
                        label = "Tạm giữ / Phong tỏa",
                        value = CurrencyFormatter.formatVnd(uiState.holdBalance),
                        isNumeric = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoMetricTile(
                        label = "Loại tiền tệ",
                        value = "VND",
                        subtitle = "Đồng Việt Nam",
                        modifier = Modifier.weight(1f),
                    )
                    InfoMetricTile(
                        label = "Ngày mở tài khoản",
                        value = uiState.openDate,
                        isNumeric = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoMetricTile(
                        label = "Chi nhánh quản lý",
                        value = uiState.branchName,
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                    InfoMetricTile(
                        label = "Phương thức xác thực",
                        value = uiState.authMethod,
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionLimitsCard(
    accountType: AccountType,
    minPerTxLimit: Long,
    dailyLimit: Long,
    singleLimit: Long,
    atmLimit: Long,
    usedDailyAmount: Long,
    remainingDailyAmount: Long,
    dailyUsageProgress: Float,
    usedAtmToday: Long,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val percentUsed = (dailyUsageProgress * 100f).toInt().coerceIn(0, 100)
    val isLocked = dailyLimit <= 0L

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Hạn mức giao dịch",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (isLocked) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ) {
                    Text(
                        text = if (isLocked) "Tạm khóa" else "Hôm nay: $percentUsed%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLocked) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Hạn mức trong ngày",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${CurrencyFormatter.formatVnd(dailyLimit)}/ngày",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RoundedNumericFontFamily,
                                fontFeatureSettings = "tnum",
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { dailyUsageProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (percentUsed >= 90) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InfoMetricTile(
                            label = "Đã dùng hôm nay",
                            value = CurrencyFormatter.formatVnd(usedDailyAmount),
                            isNumeric = true,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f),
                        )
                        InfoMetricTile(
                            label = "Hạn mức còn lại",
                            value = CurrencyFormatter.formatVnd(remainingDailyAmount),
                            isNumeric = true,
                            highlight = !isLocked,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoMetricTile(
                    label = "Mỗi giao dịch",
                    value = if (singleLimit > 0L) CurrencyFormatter.formatVnd(singleLimit) else "Tạm khóa",
                    subtitle = if (minPerTxLimit > 0L) "Tối thiểu ${CurrencyFormatter.formatVnd(minPerTxLimit)}" else null,
                    isNumeric = singleLimit > 0L,
                    modifier = Modifier.weight(1f),
                )
                InfoMetricTile(
                    label = "Rút tiền ATM / ngày",
                    value = when {
                        atmLimit > 0L -> CurrencyFormatter.formatVnd(atmLimit)
                        accountType == AccountType.CHECKING -> "Tạm khóa"
                        else -> "Không áp dụng"
                    },
                    subtitle = if (atmLimit > 0L) "Đã rút: ${CurrencyFormatter.formatVnd(usedAtmToday)}" else null,
                    isNumeric = atmLimit > 0L,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AccountSettingsCard(
    isOttEnabled: Boolean,
    isBiometricEnabled: Boolean,
    onToggleOtt: () -> Unit,
    onToggleBiometric: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Cài đặt & Tiện ích tài khoản",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(10.dp))

            // OTT Notification Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Biến động số dư (OTT)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Nhận thông báo giao dịch tức thời trên app",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = isOttEnabled,
                    onCheckedChange = { onToggleOtt() },
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

            // Biometrics Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Xác thực sinh trắc học",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Đăng nhập & xác nhận bằng vân tay / khuôn mặt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = isBiometricEnabled,
                    onCheckedChange = { onToggleBiometric() },
                )
            }
        }
    }
}

@Composable
private fun CustomerProfileCard(
    uiState: AccountDetailUiState,
) {
    val session = uiState.userSession

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Thông tin khách hàng & Định danh",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(12.dp))
            DetailRow("Họ và tên", session?.fullName ?: "Nguyễn Văn An")
            DetailRow("Số điện thoại / Tên đăng nhập", session?.username ?: "0901234567")
            DetailRow("Vai trò", if (session?.role?.name == "CUSTOMER") "Khách hàng cá nhân" else "Cán bộ quản trị")
            DetailRow("Trạng thái định danh", "Đã xác thực CCCD gắn chip (Sinh trắc học)")
            DetailRow("Tổng đài hỗ trợ 24/7", "1900 1234 (Miễn phí)")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavingCard(
    account: Account,
    profit: Long?,
    formulaNotice: String?,
    canEditInterestRate: Boolean = false,
    rateNotice: String? = null,
    onUpdateInterestRate: (String) -> Unit = {},
) {
    var showEditRateDialog by remember { mutableStateOf(false) }
    var rateInput by remember(account.interestRate) { mutableStateOf(account.interestRate.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Thông tin tiết kiệm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (canEditInterestRate) {
                    OutlinedButton(
                        onClick = {
                            rateInput = account.interestRate.toString()
                            showEditRateDialog = true
                        },
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text("Sửa lãi suất", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoMetricTile(
                        label = "Lãi suất năm",
                        value = "${account.interestRate}% / năm",
                        isNumeric = true,
                        highlight = true,
                        modifier = Modifier.weight(1f),
                    )
                    InfoMetricTile(
                        label = "Trạng thái",
                        value = account.status.ifBlank { "Đang hoạt động" },
                        modifier = Modifier.weight(1f),
                    )
                }

                val term = account.payCycle?.takeIf { it.isNotBlank() }
                if (term != null || profit != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (term != null) {
                            InfoMetricTile(
                                label = "Kỳ hạn",
                                value = term,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (profit != null) {
                            InfoMetricTile(
                                label = "Lợi nhuận tháng",
                                value = CurrencyFormatter.formatVnd(profit),
                                isNumeric = true,
                                highlight = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            rateNotice?.let { notice ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = notice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }

    if (showEditRateDialog) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEditRateDialog = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Điều chỉnh lãi suất tiết kiệm",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                TextField(
                    value = rateInput,
                    onValueChange = { rateInput = it },
                    label = { Text("Lãi suất mới (%/năm, tối đa 15.0%)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = tonalTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    FilledTonalButton(
                        onClick = { showEditRateDialog = false },
                        shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Text("Hủy", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            onUpdateInterestRate(rateInput)
                            showEditRateDialog = false
                        },
                        shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp),
                        modifier = Modifier
                            .weight(1.45f)
                            .height(50.dp),
                    ) {
                        Text("Lưu lãi suất", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MortgageCard(details: MortgageAccountDetails) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Khoản vay thế chấp", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoMetricTile(
                    label = "Số tiền vay",
                    value = CurrencyFormatter.formatVnd(details.loanAmount),
                    isNumeric = true,
                    modifier = Modifier.weight(1f),
                )
                InfoMetricTile(
                    label = "Dư nợ còn lại",
                    value = CurrencyFormatter.formatVnd(details.remainingBalance),
                    isNumeric = true,
                    highlight = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoMetricTile(
                    label = "Thanh toán định kỳ",
                    value = CurrencyFormatter.formatVnd(details.monthlyPayment),
                    isNumeric = true,
                    modifier = Modifier.weight(1f),
                )
                InfoMetricTile(
                    label = "Chu kỳ thanh toán",
                    value = details.payCycle,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun InfoMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isNumeric: Boolean = false,
    highlight: Boolean = false,
    maxLines: Int = 1,
    subtitle: String? = null,
    containerColor: Color? = null,
) {
    val bgColor = containerColor ?: if (highlight) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = if (isNumeric) {
                    MaterialTheme.typography.titleSmall.copy(
                        fontFamily = RoundedNumericFontFamily,
                        fontFeatureSettings = "tnum",
                    )
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                fontWeight = FontWeight.SemiBold,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = maxLines,
                softWrap = maxLines > 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountDetailPreview() {
    MEbankingTheme {
        AccountDetailContent(
            uiState = AccountDetailUiState(
                isLoading = false,
                account = Account(
                    id = 2,
                    userId = 1,
                    accountNumber = "200123456789",
                    accountType = AccountType.SAVING,
                    balance = 100_000_000L,
                    interestRate = 5.8,
                ),
            ),
            onBack = {},
        )
    }
}
