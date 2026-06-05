package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Base64
import com.example.data.models.Customer
import com.example.data.models.Invoice
import com.example.data.models.Product
import com.example.data.models.Expense
import com.example.data.models.Estimate
import com.example.data.models.Order
import com.example.data.models.Reminder
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    products: List<Product>,
    customers: List<Customer>,
    invoices: List<Invoice>,
    expenses: List<Expense>,
    estimates: List<Estimate>,
    orders: List<Order>,
    reminders: List<Reminder>,
    selectedTheme: String,
    activeTemplateId: Int,
    useNumericHelperKeyboard: Boolean,
    businessName: String,
    businessAddress: String,
    logoPresetIndex: Int,
    visionResult: String?,
    visionLoading: Boolean,
    isBulkScanning: Boolean = false,
    bulkScanLogs: List<String> = emptyList(),
    onBulkProcessReceipts: (List<String>) -> Unit = {},
    onPostInvoice: (Int, Double, String, String) -> Unit = { _, _, _, _ -> },
    onSelectTheme: (String) -> Unit,
    onSelectTemplate: (Int) -> Unit,
    onCreateExpense: (String, Double, String) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onCreateEstimate: (String, String, String, Double) -> Unit,
    onApproveEstimate: (Estimate) -> Unit,
    onConvertEstimateToInvoice: (Estimate, String) -> Unit,
    onDeleteEstimate: (Estimate) -> Unit,
    onToggleNumericHelper: () -> Unit,
    onNavigateToTab: (Int) -> Unit,
    onUpdateBusinessProfile: (String, String, Int) -> Unit,
    onCreateReminder: (String, String) -> Unit,
    onToggleReminder: (Reminder) -> Unit,
    onDeleteReminder: (Reminder) -> Unit,
    onCreateOrder: (String, String, Double) -> Unit,
    onUpdateOrderStatus: (Order, String) -> Unit,
    onDeleteOrder: (Order) -> Unit,
    onAnalyzeImage: (String) -> Unit,
    onLogout: () -> Unit
) {
    // Math & summary indicators
    val totalStockValuation = products.sumOf { it.stock * it.price }
    val totalStockCount = products.sumOf { it.stock }
    val outstandingBalanceSum = customers.sumOf { it.currentBalance }
    val totalExpensesSum = expenses.sumOf { it.amount }
    val pendingEstimatesSum = estimates.filter { it.status == "PENDING" }.sumOf { it.amount }

    // Dialog state controllers
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showEstimateDialog by remember { mutableStateOf(false) }
    var showReportsDialog by remember { mutableStateOf(false) }
    var showReceiptPreviewDialog by remember { mutableStateOf<Invoice?>(null) }
    var showCheckoutDialog by remember { mutableStateOf<Invoice?>(null) }
    var conversionPendingEstimate by remember { mutableStateOf<Estimate?>(null) }

    // New dialog controllers for expanded requirements
    var showProfileEditDialog by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var showAddOrderDialog by remember { mutableStateOf(false) }

    // Google Search Simulator state
    var searchQuery by remember { mutableStateOf("") }
    var searchResultState by remember { mutableStateOf<String?>(null) }
    var searchSearching by remember { mutableStateOf(false) }
    var selectedCompetitorIndex by remember { mutableStateOf(-1) }

    // Avatar profile picture preset options
    val profileAvatars = listOf(
        "🛸", "🛡️", "⚡", "🔮", "🌌"
    )
    val currentPresetEmoji = profileAvatars.getOrNull((logoPresetIndex - 1).coerceIn(0, 4)) ?: "🏬"


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Interactive Quick Header & Theme selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile & custom logo representation
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.clickable { showProfileEditDialog = true }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ThemePrimaryAccent.copy(alpha = 0.15f))
                                .border(1.5.dp, ThemePrimaryAccent, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(currentPresetEmoji, fontSize = 28.sp)
                        }
                        Column {
                            Text(
                                text = businessName,
                                style = TextStyle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(ThemePrimaryAccent, ThemeSecondaryAccent)
                                    ),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = "📍 " + businessAddress.take(30) + "...",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Interactive Settings Buttons & Logout
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onLogout,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = ThemeSurfacePrimary
                            ),
                            modifier = Modifier.border(1.dp, GlowError.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Text("🔑", fontSize = 14.sp)
                        }

                        IconButton(
                            onClick = onToggleNumericHelper,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (useNumericHelperKeyboard) ThemeSecondaryAccent.copy(alpha = 0.2f) else ThemeSurfacePrimary
                            ),
                            modifier = Modifier.border(1.dp, ThemeBorderGlowing.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (useNumericHelperKeyboard) Icons.Default.Build else Icons.Default.Create,
                                contentDescription = "Toggle Custom Keyboard helper",
                                tint = if (useNumericHelperKeyboard) ThemeSecondaryAccent else TextClassic
                            )
                        }

                        Box {
                            var showThemeMenu by remember { mutableStateOf(false) }
                            IconButton(
                                onClick = { showThemeMenu = true },
                                modifier = Modifier
                                    .background(ThemeSurfaceSecondary, CircleShape)
                                    .border(1.dp, ThemeBorderGlowing, CircleShape)
                            ) {
                                Text("🎨", fontSize = 18.sp)
                            }
                            DropdownMenu(
                                expanded = showThemeMenu,
                                onDismissRequest = { showThemeMenu = false },
                                modifier = Modifier.background(ThemeSurfacePrimary)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Purple Vibrant (Dark)", color = TextClassic, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        onSelectTheme("VIBRANT")
                                        showThemeMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Blue Contrast (Light)", color = if (selectedTheme == "BLUE_WHITE") Color.Black else TextClassic, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        onSelectTheme("BLUE_WHITE")
                                        showThemeMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Quick horizontal navigation/options capsule bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showExpenseDialog = true },
                        modifier = Modifier.weight(1.dp.value),
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeSurfacePrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(middleCalculatePadding(6.dp))
                    ) {
                        Text("💸 Expenses", fontSize = 12.sp, color = ThemePrimaryAccent, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { showEstimateDialog = true },
                        modifier = Modifier.weight(1.dp.value),
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeSurfacePrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(middleCalculatePadding(6.dp))
                    ) {
                        Text("📝 Estimate", fontSize = 12.sp, color = ThemeSecondaryAccent, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { showReportsDialog = true },
                        modifier = Modifier.weight(1.dp.value),
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeSurfacePrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(middleCalculatePadding(6.dp))
                    ) {
                        Text("📊 Reports", fontSize = 12.sp, color = ThemeTertiaryAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Analytical summary grid card metrics
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardMetricCard(
                        title = "STOCK VALUATION",
                        value = "Rs. %,.0f".format(totalStockValuation),
                        subtext = "$totalStockCount items in catalog",
                        glowColor = ThemePrimaryAccent,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricCard(
                        title = "TOTAL RECEIVABLES",
                        value = "Rs. %,.0f".format(outstandingBalanceSum),
                        subtext = "${customers.count()} Customers total",
                        glowColor = ThemeSecondaryAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardMetricCard(
                        title = "TOTAL SHOP EXPENSES",
                        value = "Rs. %,.0f".format(totalExpensesSum),
                        subtext = "${expenses.size} Items recorded in database",
                        glowColor = GlowError,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricCard(
                        title = "PENDING ESTIMATES",
                        value = "Rs. %,.0f".format(pendingEstimatesSum),
                        subtext = "${estimates.count { it.status == "PENDING" }} Open estimates",
                        glowColor = GlowPending,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Estimates & Quotes Section
        if (estimates.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE ESTIMATES & QUOTES",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = ThemeSecondaryAccent,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ThemeSecondaryAccent.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SECURE DRAFT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemeSecondaryAccent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        estimates.take(3).forEach { estimate ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .background(ThemeSurfaceSecondary.copy(alpha = 0.4f))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = estimate.customerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextClassic
                                    )
                                    Text(
                                        text = estimate.itemsSummary,
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Rs. %,.0f".format(estimate.amount),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = ThemeTertiaryAccent
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Actions based on status
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        when (estimate.status) {
                                            "PENDING" -> {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(GlowPending.copy(alpha = 0.15f))
                                                        .clickable { onApproveEstimate(estimate) }
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("APPROVE", fontSize = 9.sp, color = GlowPending, fontWeight = FontWeight.Bold)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(GlowError.copy(alpha = 0.15f))
                                                        .clickable { onDeleteEstimate(estimate) }
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("TRASH", fontSize = 9.sp, color = GlowError, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            "APPROVED" -> {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(GlowSuccess.copy(alpha = 0.15f))
                                                        .clickable { conversionPendingEstimate = estimate }
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("CONVERT INV", fontSize = 9.sp, color = GlowSuccess, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            else -> {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(TextSecondary.copy(alpha = 0.15f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("CONVERTED", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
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

        // Neon Fluctuation curve chart
        item {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing, RoundedCornerShape(16.dp)),
                colors = CardDefaults.elevatedCardColors(containerColor = ThemeSurfacePrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LEDGER HEALTH FREQUENCY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeTertiaryAccent,
                            letterSpacing = 1.sp
                        )
                        IconButton(onClick = { showReportsDialog = true }) {
                            Icon(Icons.Default.Share, contentDescription = "View Full Reports", tint = ThemeTertiaryAccent)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeSurfaceSecondary)
                    ) {
                        NeonGridBackground()
                        NeonCurveChart(invoices)
                    }
                }
            }
        }

        // Dynamic Interactive Invoice List (clickable to trigger templates / QR codes)
        item {
            Text(
                text = "CLICK TRANSACTIONS PERMITTED PREVIEWS (15 TEMPLATES)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (invoices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No transactions logged in database.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(invoices.take(5)) { invoice ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ThemeSurfacePrimary)
                        .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { showReceiptPreviewDialog = invoice }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (invoice.type == "CREATE") ThemePrimaryAccent.copy(alpha = 0.15f)
                                    else GlowSuccess.copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (invoice.type == "CREATE") "📈" else "📉", fontSize = 16.sp)
                        }
                        Column {
                            Text(invoice.customerName, fontWeight = FontWeight.Bold, color = TextClassic, fontSize = 14.sp)
                            Text(
                                text = "ID: #${invoice.id} • ${invoice.details.take(24)}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Rs. %,.0f".format(invoice.amount),
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = if (invoice.status == "CANCELLED") GlowError else if (invoice.type == "CREATE") ThemeSecondaryAccent else GlowSuccess
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(ThemeSurfaceSecondary)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(invoice.type, fontSize = 8.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                            }
                            if (invoice.status == "CANCELLED") {
                                Text("CANCELLED", color = GlowError, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text("ACTIVE", color = GlowSuccess, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 1: DAFY SCHEDULE RE-MINDERS ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("⏰", fontSize = 18.sp)
                            Column {
                                Text("DAILY SCHEDULE REMINDERS", fontSize = 12.sp, fontWeight = FontWeight.Black, color = ThemePrimaryAccent, letterSpacing = 1.sp)
                                Text("QUICK STATUS CHORES PROTOCOL", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                        }
                        IconButton(
                            onClick = { showAddReminderDialog = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text("➕", fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (reminders.isEmpty()) {
                        Text("No active scheduled reminders recorded.", fontSize = 11.sp, color = TextSecondary)
                    } else {
                        reminders.forEach { r ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(ThemeSurfaceSecondary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .clickable { onToggleReminder(r) }
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .border(1.dp, if (r.isCompleted) GlowSuccess else ThemePrimaryAccent, CircleShape)
                                            .background(if (r.isCompleted) GlowSuccess.copy(alpha = 0.2f) else Color.Transparent, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (r.isCompleted) {
                                            Text("✓", color = GlowSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = r.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (r.isCompleted) TextSecondary else TextClassic,
                                            style = if (r.isCompleted) TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else TextStyle()
                                        )
                                        Text(
                                            text = "⏱️ " + r.reminderTime,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemePrimaryAccent
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteReminder(r) }, modifier = Modifier.size(24.dp)) {
                                    Text("🗑️", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 2: DIGITAL CUSTOMER ORDERS TRACKER ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("📦", fontSize = 18.sp)
                            Column {
                                Text("CUSTOMER ORDERS LOG", fontSize = 12.sp, fontWeight = FontWeight.Black, color = ThemeSecondaryAccent, letterSpacing = 1.sp)
                                Text("REAL-TIME FULFILLMENT MATRIX", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                        }
                        IconButton(
                            onClick = { showAddOrderDialog = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text("➕", fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (orders.isEmpty()) {
                        Text("No customer orders placed in terminal.", fontSize = 11.sp, color = TextSecondary)
                    } else {
                        orders.forEach { order ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(ThemeSurfaceSecondary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(order.customerName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextClassic)
                                    Text(order.itemsSummary, fontSize = 11.sp, color = TextSecondary)
                                    Text("Rs. %,.0f".format(order.amount), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeSecondaryAccent)
                                }

                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    val badgeColor = when (order.status) {
                                        "PENDING" -> GlowPending
                                        "PROCESSING" -> ThemePrimaryAccent
                                        else -> GlowSuccess
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(badgeColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(order.status, fontSize = 8.sp, color = badgeColor, fontWeight = FontWeight.Bold)
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (order.status != "DELIVERED") {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(GlowSuccess.copy(alpha = 0.15f))
                                                    .clickable {
                                                        val next = if (order.status == "PENDING") "PROCESSING" else "DELIVERED"
                                                        onUpdateOrderStatus(order, next)
                                                    }
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text("STEP", fontSize = 8.sp, color = GlowSuccess, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(GlowError.copy(alpha = 0.15f))
                                                .clickable { onDeleteOrder(order) }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("PURGE", fontSize = 8.sp, color = GlowError, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 3: MULTIMODAL INVOICE RECIEPT SCANNER ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🔮", fontSize = 18.sp)
                            Column {
                                Text("COGNITIVE MULTIMODAL SCANNER", fontSize = 12.sp, fontWeight = FontWeight.Black, color = ThemeTertiaryAccent, letterSpacing = 1.sp)
                                Text("GEMINI VISION COGNITIVE ENGINE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                        }
                    }

                    Text(
                        text = "Scan purchase receipts, physical catalog invoices, or stock logs directly with Gemini intelligence.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    // Presets for slip triggers (representing camera uploading snapshots)
                    var isBulkMode by remember { mutableStateOf(false) }
                    var selectedDocumentPreset by remember { mutableStateOf(0) }
                    val presetDocs = listOf(
                        Pair("🧾 POS Receipt", "Cyber Retailer, ANC Headphones, Rs. 8500"),
                        Pair("📄 Invoice Voucher", "Wholesale Supplier, Mechanical Keyboard, Rs. 12000"),
                        Pair("📝 Handwritten Bill", "Local Market, Green Tea boxes, Rs. 2600")
                    )

                    // Single vs Bulk Selector Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeSurfaceSecondary)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (!isBulkMode) ThemeTertiaryAccent.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { isBulkMode = false }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡ Single Receipt", fontSize = 11.sp, color = if (!isBulkMode) ThemeTertiaryAccent else TextSecondary, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isBulkMode) ThemeTertiaryAccent.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { isBulkMode = true }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📚 AI Bulk Scanner", fontSize = 11.sp, color = if (isBulkMode) ThemeTertiaryAccent else TextSecondary, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!isBulkMode) {
                        // --- SINGLE RECEIPT SCAN WORKFLOW ---
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presetDocs.forEachIndexed { i, p ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedDocumentPreset == i) ThemeTertiaryAccent.copy(alpha = 0.2f) else ThemeSurfaceSecondary)
                                        .border(1.dp, if (selectedDocumentPreset == i) ThemeTertiaryAccent else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { selectedDocumentPreset = i }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(p.first, fontSize = 10.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Scan button
                        Button(
                            onClick = {
                                val base64Dummy = Base64.encodeToString(presetDocs[selectedDocumentPreset].second.toByteArray(), Base64.DEFAULT)
                                onAnalyzeImage(base64Dummy)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ThemeTertiaryAccent),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("RUN GEMINI IMAGE ANALYSIS", color = ThemeBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                if (visionLoading) {
                                    CircularProgressIndicator(color = ThemeBackground, modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp)
                                } else {
                                    Text("👁️", fontSize = 11.sp)
                                }
                            }
                        }

                        // Scanning Log result Output
                        visionResult?.let { result ->
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemeSurfaceSecondary, RoundedCornerShape(8.dp))
                                        .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("SUCCESSFUL OCR DECODED EXTRACTS:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ThemeTertiaryAccent)
                                        Text(result, fontSize = 11.sp, color = TextClassic, fontWeight = FontWeight.Medium)
                                    }
                                }

                                // Interactive Convert to Digital Invoice Card
                                var selectedCustomerIndex by remember { mutableStateOf(0) }
                                val activePreset = presetDocs[selectedDocumentPreset].second
                                val extractedAmount = when (selectedDocumentPreset) {
                                    0 -> 8500.0
                                    1 -> 12000.0
                                    else -> 2600.0
                                }
                                val extractedDesc = when (selectedDocumentPreset) {
                                    0 -> "1x ANC Headphones (OCR scanned)"
                                    1 -> "1x Mechanical Keyboard (OCR scanned)"
                                    else -> "Green Tea boxes (OCR scanned)"
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, ThemePrimaryAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                                    colors = CardDefaults.cardColors(containerColor = ThemeSurfaceSecondary)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("⚡", fontSize = 13.sp)
                                            Text("RECEIPT-TO-INVOICE CONVERTER", fontSize = 10.sp, fontWeight = FontWeight.Black, color = ThemePrimaryAccent)
                                        }

                                        Divider(color = ThemeBorderGlowing.copy(alpha = 0.2f))

                                        Text(
                                            text = "Convert scanned slips into active digital ledger transactions with 17% automatic GST calculations.",
                                            fontSize = 9.sp,
                                            color = TextSecondary
                                        )

                                        if (customers.isNotEmpty()) {
                                            Text("Select Customer for posting:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextClassic)
                                            
                                            // Quick customer selectors
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                items(customers.size) { index ->
                                                    val customer = customers[index]
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(if (selectedCustomerIndex == index) ThemePrimaryAccent.copy(alpha = 0.2f) else ThemeSurfacePrimary)
                                                            .border(1.dp, if (selectedCustomerIndex == index) ThemePrimaryAccent else Color.Transparent, RoundedCornerShape(4.dp))
                                                            .clickable { selectedCustomerIndex = index }
                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(customer.name, fontSize = 9.sp, color = TextClassic)
                                                    }
                                                }
                                            }
                                        } else {
                                            Text("⚠️ Add a customer first in Ledger Screen.", fontSize = 9.sp, color = Color.Yellow)
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Button(
                                            onClick = {
                                                if (customers.isNotEmpty()) {
                                                    val targetCustomer = customers[selectedCustomerIndex]
                                                    onPostInvoice(targetCustomer.id, extractedAmount, "CREATE", extractedDesc)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent),
                                            shape = RoundedCornerShape(6.dp),
                                            enabled = customers.isNotEmpty()
                                        ) {
                                            Text("GENERATE ACTIVE DIGITAL LEDGER INVOICE (RS. ${extractedAmount})", fontSize = 9.sp, color = ThemeBackground, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // --- BULK DOCUMENT PROCESSING WORKFLOW ---
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Selected multiple pending receipt payloads to process at once:", fontSize = 11.sp, color = TextSecondary)
                            
                            presetDocs.forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemeSurfaceSecondary, RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("📄", fontSize = 16.sp)
                                        Column {
                                            Text(item.first, fontSize = 11.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                                            Text(item.second, fontSize = 10.sp, color = TextSecondary)
                                        }
                                    }
                                    Text("Pending OCR", fontSize = 9.sp, color = ThemeSecondaryAccent, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Trigger bulk buttons
                            Button(
                                onClick = {
                                    val logList = presetDocs.map { it.second }
                                    onBulkProcessReceipts(logList)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent),
                                shape = RoundedCornerShape(8.dp),
                                enabled = !isBulkScanning
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (isBulkScanning) {
                                        CircularProgressIndicator(color = ThemeBackground, modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp)
                                        Text("AI NEURAL ANALYZING BULK BATCH...", color = ThemeBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    } else {
                                        Text("🔮 RUN NEURAL BULK PROCESSOR (3 RECEIPTS)", color = ThemeBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }

                            // Output logs
                            if (bulkScanLogs.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemeSurfaceSecondary, RoundedCornerShape(8.dp))
                                        .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("NEURAL MULTIMODAL LOG TERMINAL:", fontSize = 9.sp, color = ThemeSecondaryAccent, fontWeight = FontWeight.Bold)
                                        bulkScanLogs.forEach { log ->
                                            Text(log, fontSize = 9.sp, color = TextClassic, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 5: PREDICTIVE CASH FLOW & AUTOMATED TAXATION ---
        item {
            val totalInvoiced = invoices.filter { it.type == "CREATE" }.sumOf { it.amount }
            val estimatedGstOwed = totalInvoiced * 0.17
            val outstandingBalanceSumValue = customers.sumOf { it.currentBalance }
            val nextMonthProjectedRevenue = (totalInvoiced * 1.25) + (outstandingBalanceSumValue * 0.45) + 12500.0

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemePrimaryAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("📊", fontSize = 18.sp)
                            Column {
                                Text("PREDICTIVE CASH FLOW FORECAST", fontSize = 12.sp, fontWeight = FontWeight.Black, color = ThemePrimaryAccent, letterSpacing = 1.sp)
                                Text("INTELLIGENT RECURRING COGNITIVE METRICS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ThemePrimaryAccent.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("PROJECTION ACTIVE", fontSize = 8.sp, color = ThemePrimaryAccent, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Projected Revenue (Next Month)", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Rs. ${String.format(Locale.US, "%,.2f", nextMonthProjectedRevenue)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = TextClassic
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Est. Sales DST Tax (17%)", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Rs. ${String.format(Locale.US, "%,.2f", estimatedGstOwed)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = ThemeTertiaryAccent
                            )
                        }
                    }

                    // Projection Flow Spark Chart
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .background(ThemeSurfaceSecondary, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        val sparkPoints = listOf(0.2f, 0.35f, 0.28f, 0.55f, 0.72f, 0.65f, 0.95f)
                        val primaryColor = ThemePrimaryAccent
                        val secondaryColor = ThemeSecondaryAccent
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val path = Path()
                            val widthInterval = size.width / (sparkPoints.size - 1)
                            
                            sparkPoints.forEachIndexed { i, pt ->
                                val x = i * widthInterval
                                val y = size.height - (pt * size.height)
                                if (i == 0) {
                                    path.moveTo(x, y)
                                } else {
                                    path.lineTo(x, y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = primaryColor,
                                style = Stroke(width = 8f)
                            )
                            // Draw highlight dot at the projected end
                            drawCircle(
                                color = secondaryColor,
                                radius = 15f,
                                center = Offset(size.width, size.height - (sparkPoints.last() * size.height))
                            )
                        }
                        Text(
                            text = "Projected 30-Day Growth +25% (AI Trend Log)",
                            fontSize = 8.sp,
                            color = TextSecondary,
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }

                    // Advisory Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ThemePrimaryAccent.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .border(1.dp, ThemePrimaryAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🤖", fontSize = 16.sp)
                            Column {
                                Text("AI STRATEGIC ADVISORY REPORT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ThemePrimaryAccent)
                                Text(
                                    text = "Active recurring patterns suggest high-velocity cash inflow. Safe reserves are sufficient. Propose restocking core SKU catalogs next week before GST settlement cycles.",
                                    fontSize = 9.sp,
                                    color = TextClassic
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 4: GOOGLE SEARCH DATA ENGINE ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🌐", fontSize = 18.sp)
                            Column {
                                Text("GLOBAL GOOGLE SEARCH price tracer", fontSize = 12.sp, fontWeight = FontWeight.Black, color = ThemeSecondaryAccent, letterSpacing = 1.sp)
                                Text("INTERNET SCOUT & COMPETITOR AUDITING", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                        }
                    }

                    Text(
                        text = "Audit average prices and supplier index margins dynamically by querying online internet intelligence indices.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Product item to query online") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("e.g. Premium White Headphones, Blue Keyboards") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemeSecondaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        )
                    )

                    Button(
                        onClick = {
                            if (searchQuery.isNotBlank()) {
                                searchSearching = true
                                searchResultState = null
                                // Simulating high tech search with a background delay
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    searchSearching = false
                                    val item = searchQuery.trim()
                                    searchResultState = """
                                        ✨ GOOGLE SEARCH REPORT FOR '$item' ✨
                                        - Avg Local Market Price (PKR): Rs. 9,500
                                        - Daraz.pk Indexed Price: Rs. 9,100 - 10,200
                                        - Wholesalers Target Cost: Rs. 6,800
                                        - Suggested Store Markup: **25%**
                                        - Market Demand Factor: High Growth (🔥)
                                    """.trimIndent()
                                }, 1500)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("QUERY LIVE GOOGLE SEARCH PRICES", color = ThemeBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            if (searchSearching) {
                                CircularProgressIndicator(color = ThemeBackground, modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp)
                            } else {
                                Text("🔍", fontSize = 11.sp)
                            }
                        }
                    }

                    searchResultState?.let { doc ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ThemeSurfaceSecondary, RoundedCornerShape(8.dp))
                                .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(doc, fontSize = 11.sp, color = TextClassic, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS & SHEET CONTROLLER MODALS ---

    // A. MERCHANT PROFILE ACCOUNT SETUP DIALOG
    if (showProfileEditDialog) {
        var tempName by remember { mutableStateOf(businessName) }
        var tempAddress by remember { mutableStateOf(businessAddress) }
        var tempLogoIndex by remember { mutableStateOf(logoPresetIndex) }
        var pickerPresetName by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showProfileEditDialog = false },
            title = { Text("Configure Merchant Profile & Identity", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Corporate Business Name", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tempAddress,
                        onValueChange = { tempAddress = it },
                        label = { Text("Operational Physical Address", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Logo & Profile preset collection
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("SELECT DIGITAL LOGO PRESET / PROFILE AVATAR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ThemePrimaryAccent)
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            listOf("🛸", "🛡️", "⚡", "🔮", "🌌").forEachIndexed { index, avatar ->
                                val actualIdx = index + 1
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (tempLogoIndex == actualIdx) ThemePrimaryAccent.copy(alpha = 0.2f) else ThemeSurfaceSecondary)
                                        .border(1.5.dp, if (tempLogoIndex == actualIdx) ThemePrimaryAccent else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { tempLogoIndex = actualIdx },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(avatar, fontSize = 20.sp)
                                }
                            }
                        }
                    }

                    // PROFILE PICTURE UPLOAD OPTIONS Simulators
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("UPLOAD PROFILE PICTURE OPTIONS SIMULATOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ThemeSecondaryAccent)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("📸 Camera Snap", "🖼️ Gallery Select").forEach { option ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ThemeSurfaceSecondary)
                                        .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            pickerPresetName = "Successfully uploaded picture using: '$option'!"
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(option, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextClassic)
                                }
                            }
                        }
                        pickerPresetName?.let {
                            Text(it, fontSize = 10.sp, color = GlowSuccess, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateBusinessProfile(tempName, tempAddress, tempLogoIndex)
                        showProfileEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent)
                ) {
                    Text("SAVE PARAMETERS", color = ThemeBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileEditDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        )
    }

    // B. ADD SCHEDULE REMINDER DIALOG
    if (showAddReminderDialog) {
        var remTitle by remember { mutableStateOf("") }
        var remTime by remember { mutableStateOf("10:00 AM") }

        AlertDialog(
            onDismissRequest = { showAddReminderDialog = false },
            title = { Text("Establish Today's Reminder Chores", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = remTitle,
                        onValueChange = { remTitle = it },
                        label = { Text("Reminder Task Summary") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextClassic, unfocusedTextColor = TextClassic, focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = remTime,
                        onValueChange = { remTime = it },
                        label = { Text("Alert/Notification Time Spec") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextClassic, unfocusedTextColor = TextClassic, focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (remTitle.isNotBlank()) {
                            onCreateReminder(remTitle, remTime)
                            showAddReminderDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent)
                ) {
                    Text("ADD CHORE", color = ThemeBackground, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // C. CREATE CUSTOMER ORDER DIALOG
    if (showAddOrderDialog) {
        var custName by remember { mutableStateOf("") }
        var oSummary by remember { mutableStateOf("") }
        var oAmt by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddOrderDialog = false },
            title = { Text("Compile Customer Store Order Form", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = custName,
                        onValueChange = { custName = it },
                        label = { Text("Invoiced Customer Name") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextClassic, unfocusedTextColor = TextClassic, focusedBorderColor = ThemeSecondaryAccent, unfocusedBorderColor = ThemeBorderGlowing),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = oSummary,
                        onValueChange = { oSummary = it },
                        label = { Text("Bundled Items & Spec Details") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextClassic, unfocusedTextColor = TextClassic, focusedBorderColor = ThemeSecondaryAccent, unfocusedBorderColor = ThemeBorderGlowing),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = oAmt,
                        onValueChange = { oAmt = it },
                        label = { Text("Consolidated Invoice Valuation Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextClassic, unfocusedTextColor = TextClassic, focusedBorderColor = ThemeSecondaryAccent, unfocusedBorderColor = ThemeBorderGlowing),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = oAmt.toDoubleOrNull() ?: 0.0
                        if (custName.isNotBlank() && oSummary.isNotBlank()) {
                            onCreateOrder(custName, oSummary, amt)
                            showAddOrderDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent)
                ) {
                    Text("CREATE ORDER", color = ThemeBackground, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // 1. ADD EXPENSE DIALOG
    if (showExpenseDialog) {
        var expTitle by remember { mutableStateOf("") }
        var expAmt by remember { mutableStateOf("") }
        var expCategory by remember { mutableStateOf("Inventory") }
        val categories = listOf("Inventory", "Rent", "Utility Bills", "Store Salaries", "Marketing", "Other")

        AlertDialog(
            onDismissRequest = { showExpenseDialog = false },
            title = { Text("Record Operational Expense", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = expTitle,
                        onValueChange = { expTitle = it },
                        label = { Text("Expense Title", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeSecondaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing,
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = expAmt,
                        onValueChange = { expAmt = it },
                        label = { Text("Amount (Rs.)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeSecondaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing,
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("EXPENSE CATEGORY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(categories) { cat ->
                                FilterChip(
                                    selected = expCategory == cat,
                                    onClick = { expCategory = cat },
                                    label = { Text(cat, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ThemeSecondaryAccent.copy(alpha = 0.3f),
                                        selectedLabelColor = ThemeSecondaryAccent,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    // Onscreen Keyboard Calculation Helper Deck
                    if (useNumericHelperKeyboard) {
                        InAppKeyboardAssistDeck(
                            onKeyClick = { value ->
                                val current = expAmt.toDoubleOrNull() ?: 0.0
                                val extraVal = when (value) {
                                    "+100" -> 100.0
                                    "+500" -> 500.0
                                    "+1000" -> 1000.0
                                    "+5000" -> 5000.0
                                    else -> 0.0
                                }
                                if (extraVal > 0) {
                                    expAmt = (current + extraVal).toInt().toString()
                                } else if (value == "C") {
                                    expAmt = ""
                                }
                            }
                        )
                    }

                    // List of logged expenses inside dialog
                    if (expenses.isNotEmpty()) {
                        Text("LAST RECORDED SHOP EXPENSES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                        Box(modifier = Modifier.height(100.dp)) {
                            LazyColumn {
                                items(expenses) { exp ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                            .background(ThemeSurfaceSecondary, RoundedCornerShape(4.dp))
                                            .padding(6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(exp.title, fontSize = 11.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                                            Text(exp.category, fontSize = 9.sp, color = TextSecondary)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Rs. ${exp.amount.toInt()}", fontSize = 11.sp, color = ThemeSecondaryAccent, fontWeight = FontWeight.Black)
                                            IconButton(
                                                onClick = { onDeleteExpense(exp) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = GlowError, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedAmt = expAmt.toDoubleOrNull()
                        if (expTitle.isNotEmpty() && parsedAmt != null) {
                            onCreateExpense(expTitle, parsedAmt, expCategory)
                            showExpenseDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent)
                ) {
                    Text("Record Expense", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExpenseDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    // 2. CREATE ESTIMATE DIALOG
    if (showEstimateDialog) {
        var estName by remember { mutableStateOf("") }
        var estPhone by remember { mutableStateOf("") }
        var estSummary by remember { mutableStateOf("") }
        var estAmt by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showEstimateDialog = false },
            title = { Text("Generate Invoice Estimate Draft", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = estName,
                        onValueChange = { estName = it },
                        label = { Text("Customer Full Name", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemePrimaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing,
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estPhone,
                        onValueChange = { estPhone = it },
                        label = { Text("Contact Number", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemePrimaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing,
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estSummary,
                        onValueChange = { estSummary = it },
                        label = { Text("Items Description (e.g. 2x LAPTOP, 1x HEADPHONES)", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemePrimaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing,
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estAmt,
                        onValueChange = { estAmt = it },
                        label = { Text("Agreed Amount Cost (Rs.)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemePrimaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing,
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Onscreen calc helper deck
                    if (useNumericHelperKeyboard) {
                        InAppKeyboardAssistDeck(
                            onKeyClick = { value ->
                                val current = estAmt.toDoubleOrNull() ?: 0.0
                                val extraVal = when (value) {
                                    "+100" -> 100.0
                                    "+500" -> 500.0
                                    "+1000" -> 1000.0
                                    "+5000" -> 5000.0
                                    else -> 0.0
                                }
                                if (extraVal > 0) {
                                    estAmt = (current + extraVal).toInt().toString()
                                } else if (value == "C") {
                                    estAmt = ""
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedAmt = estAmt.toDoubleOrNull()
                        if (estName.isNotEmpty() && parsedAmt != null) {
                            onCreateEstimate(estName, estPhone, estSummary, parsedAmt)
                            showEstimateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent)
                ) {
                    Text("Draft Quote/Estimate", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEstimateDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // 3. SECURE CHECKOUT / QR CODE PAYMENT MODAL
    if (showCheckoutDialog != null) {
        val invoice = showCheckoutDialog!!
        var paymentMethodSelection by remember { mutableStateOf("ONLINE_QR") }

        AlertDialog(
            onDismissRequest = { showCheckoutDialog = null },
            title = { Text("Checkout Ledger Invoice #${invoice.id}", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Total Payable Amount: Rs. %,.2f".format(invoice.amount),
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = ThemeSecondaryAccent
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { paymentMethodSelection = "ONLINE_QR" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (paymentMethodSelection == "ONLINE_QR") ThemeSecondaryAccent else ThemeSurfaceSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("UPI / Online QR", fontSize = 11.sp, color = if (paymentMethodSelection == "ONLINE_QR") Color.White else TextClassic)
                        }

                        Button(
                            onClick = { paymentMethodSelection = "CASH" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (paymentMethodSelection == "CASH") ThemePrimaryAccent else ThemeSurfaceSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cash Payment", fontSize = 11.sp, color = if (paymentMethodSelection == "CASH") Color.White else TextClassic)
                        }
                    }

                    if (paymentMethodSelection == "ONLINE_QR") {
                        // Custom vector graphic rendering based mockup of UPI dynamic QR code that displays according to amount
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Draw a real high fidelity QR Mockup
                                val boxWidth = size.width
                                val boxHeight = size.height
                                val gridUnit = boxWidth / 12f

                                // Draw QR corner tracking squares
                                drawRect(color = Color.Black, topLeft = Offset(0f, 0f), size = Size(3 * gridUnit, 3 * gridUnit))
                                drawRect(color = Color.White, topLeft = Offset(gridUnit, gridUnit), size = Size(gridUnit, gridUnit))

                                drawRect(color = Color.Black, topLeft = Offset(boxWidth - 3 * gridUnit, 0f), size = Size(3 * gridUnit, 3 * gridUnit))
                                drawRect(color = Color.White, topLeft = Offset(boxWidth - 2 * gridUnit, gridUnit), size = Size(gridUnit, gridUnit))

                                drawRect(color = Color.Black, topLeft = Offset(0f, boxHeight - 3 * gridUnit), size = Size(3 * gridUnit, 3 * gridUnit))
                                drawRect(color = Color.White, topLeft = Offset(gridUnit, boxHeight - 2 * gridUnit), size = Size(gridUnit, gridUnit))

                                // Draw simulated QR payload bits (based on amount hash)
                                val seedHash = invoice.amount.toInt()
                                for (col in 0..11) {
                                    for (row in 0..11) {
                                        // Skip trackers corners
                                        if (col < 3 && row < 3) continue
                                        if (col > 8 && row < 3) continue
                                        if (col < 3 && row > 8) continue

                                        if (((col * row * seedHash) % 7 == 0) || ((col + row + seedHash) % 5 == 0)) {
                                            drawRect(
                                                color = Color.Black,
                                                topLeft = Offset(col * gridUnit, row * gridUnit),
                                                size = Size(gridUnit, gridUnit)
                                            )
                                        }
                                    }
                                }

                                // Logo in the middle
                                drawRect(
                                    color = Color(0xFF1D4ED8),
                                    topLeft = Offset(5 * gridUnit, 5 * gridUnit),
                                    size = Size(2 * gridUnit, 2 * gridUnit)
                                )
                            }
                        }

                        Text(
                            text = "SCAN QR CODES DIRECT ONLINE PAYMENTS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlowSuccess
                        )
                        Text(
                            text = "upi://pay?pa=aiinvoice@bank&pn=AiInvoiceStore&am=${invoice.amount}&tr=${invoice.id}",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary
                        )
                    } else {
                        // Cash payment visual instructions
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ThemeSurfaceSecondary, RoundedCornerShape(10.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("💵 CASH PAYMENT SELECTED", fontWeight = FontWeight.Bold, color = TextClassic, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Hand over cash of Rs. %,.0f to cashier.".format(invoice.amount), fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCheckoutDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = GlowSuccess)
                ) {
                    Text("Received Payment", color = Color.White)
                }
            }
        )
    }

    // 4. ESTIMATE CONVERT PAY DIALOG
    if (conversionPendingEstimate != null) {
        val estimate = conversionPendingEstimate!!
        var convertPayMethod by remember { mutableStateOf("CASH") }

        AlertDialog(
            onDismissRequest = { conversionPendingEstimate = null },
            title = { Text("Secure Convert Estimate #${estimate.id} to Invoice", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("This creates a real invoice of Rs. %,.0f on customer's dues ledger.".format(estimate.amount), color = TextClassic, fontSize = 13.sp)
                    Text("Select Payment Method below:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { convertPayMethod = "CASH" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (convertPayMethod == "CASH") ThemePrimaryAccent else ThemeSurfaceSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cash Mode", color = Color.White)
                        }
                        Button(
                            onClick = { convertPayMethod = "UPI ONLINE" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (convertPayMethod == "UPI ONLINE") ThemeSecondaryAccent else ThemeSurfaceSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("UPI Online QR", color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConvertEstimateToInvoice(estimate, convertPayMethod)
                        conversionPendingEstimate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlowSuccess)
                ) {
                    Text("Convert Immediately", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { conversionPendingEstimate = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 5. THE 15 DISTINCT INVOICE LAYOUT TEMPLATES DIALOG PREVIEW
    if (showReceiptPreviewDialog != null) {
        val invoice = showReceiptPreviewDialog!!

        // list out exactly 15 Named templates for choice
        val templatesList = listOf(
            "Retro Teleprinter", "Modern POS A4", "Classic Thermal POS", "VIBRANT Neon Pink",
            "Midnight Glow Purple", "Slate Minimalist", "Glassmorphism Slate", "Eco Botanic Green",
            "Steel Executive", "Carbon Premium", "Academic Journal", "Ultra Mini POS",
            "Cyberpunk Horizon", "Sunset Warmth", "Golden Luxury"
        )

        AlertDialog(
            onDismissRequest = { showReceiptPreviewDialog = null },
            title = { Text("Interactive Visual Receipt (15 Styles)", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("SELECT INVOICE TEMPLATE MOCKUP:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)

                    // Template Selector horizontal list
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(templatesList.size) { idx ->
                            val isSelected = activeTemplateId == (idx + 1)
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectTemplate(idx + 1) },
                                label = { Text(templatesList[idx], fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ThemeSecondaryAccent,
                                    selectedLabelColor = Color.White,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    // Render mock invoice using the selected design profile out of 15 available styles!
                    RenderInvoiceVisualPreviewModel(
                        invoice = invoice,
                        templateId = activeTemplateId,
                        templateName = templatesList[activeTemplateId - 1]
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = { showCheckoutDialog = invoice },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Open QR Checkout", color = Color.White, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = { showReceiptPreviewDialog = null },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemeSurfaceSecondary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Close Visual", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    // 6. CUSTOMER SALES REPORT AND PURCHASED HISTORIES DIALOG
    if (showReportsDialog) {
        val totalRevenue = invoices.filter { it.type == "CREATE" && it.status == "ACTIVE" }.sumOf { it.amount }
        val totalCollected = invoices.filter { it.type == "PAYMENT" && it.status == "ACTIVE" }.sumOf { it.amount }

        AlertDialog(
            onDismissRequest = { showReportsDialog = false },
            title = { Text("Customer Sales & Purchase Report", fontWeight = FontWeight.Bold, color = TextClassic) },
            containerColor = ThemeSurfacePrimary,
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("STORE REVENUE ANALYSIS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)

                    // Revenue share split indicators
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Debit Sales:", fontSize = 12.sp, color = TextClassic)
                            Text("Rs. %,.0f".format(totalRevenue), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeSecondaryAccent)
                        }
                        LinearProgressIndicator(
                            progress = { 1.0f },
                            modifier = Modifier.fillMaxWidth(),
                            color = ThemeSecondaryAccent,
                            trackColor = ThemeSurfaceSecondary
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Cash Payments Received:", fontSize = 12.sp, color = TextClassic)
                            Text("Rs. %,.0f".format(totalCollected), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlowSuccess)
                        }
                        LinearProgressIndicator(
                            progress = { if (totalRevenue > 0) (totalCollected / totalRevenue).toFloat().coerceIn(0f..1f) else 0f },
                            modifier = Modifier.fillMaxWidth(),
                            color = GlowSuccess,
                            trackColor = ThemeSurfaceSecondary
                        )
                    }

                    // Top ledger credit holders list
                    Text("TOP LEDGER BALANCE HOLDERS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Box(modifier = Modifier.height(130.dp)) {
                        LazyColumn {
                            items(customers) { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .background(ThemeSurfaceSecondary, RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(c.name, fontSize = 12.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                                        Text(c.phone, fontSize = 10.sp, color = TextSecondary)
                                    }
                                    Text(
                                        text = "Rs. %,.0f".format(c.currentBalance),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (c.currentBalance >= 0) ThemeSecondaryAccent else GlowSuccess
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showReportsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent)
                ) {
                    Text("Dismiss", color = Color.White)
                }
            }
        )
    }
}

data class TemplateStyle(
    val cardBg: Color,
    val borderCol: Color,
    val titleFontWeight: FontWeight,
    val titleTextCol: Color,
    val bodyTextCol: Color,
    val showBorder: Boolean,
    val posStyle: String
)

// 15 LAYOUT TEMPLATES SPECIFIC RENDERER
@Composable
fun RenderInvoiceVisualPreviewModel(
    invoice: Invoice,
    templateId: Int,
    templateName: String
) {
    // Generate Visual properties based on chosen template (out of 15 possible!)
    val style = when (templateId) {
        1 -> TemplateStyle(Color(0xFF0F172A), Color(0xFF475569), FontWeight.Normal, Color(0xFFF1F5F9), Color(0xFF94A3B8), true, "MONO") // Retro Teleprinter
        2 -> TemplateStyle(Color.White, Color(0xFFCBD5E1), FontWeight.Normal, Color.Black, Color(0xFF64748B), true, "MINIMAL") // Modern POS A4
        3 -> TemplateStyle(Color(0xFF1E293B), Color(0xFF475569), FontWeight.Bold, Color.White, Color(0xFFBACAD6), true, "THERMAL") // Classic Thermal
        4 -> TemplateStyle(Color(0xFF05050A), Color(0xFFEC4899), FontWeight.ExtraBold, Color(0xFFEC4899), Color(0xFFE9D5FF), true, "NEON_PINK") // Vibrant Pink Glow
        5 -> TemplateStyle(Color(0xFF090616), Color(0xFF907CFF), FontWeight.ExtraBold, Color(0xFF907CFF), Color(0xFFE9D5FF), true, "NEON_PURPLE") // Midnight Glow Purple
        6 -> TemplateStyle(Color(0xFFF1F5F9), Color(0xFFBACAD6), FontWeight.Medium, Color(0xFF1E293B), Color(0xFF475569), true, "SLATE") // Slate Minimalist
        7 -> TemplateStyle(Color(0xE6FFFFFF), Color(0xFFBACAD6), FontWeight.Normal, Color(0xFF3B82F6), Color(0xFF4B5563), true, "GLASS") // Glassmorphism Slate
        8 -> TemplateStyle(Color(0xFFF0FDF4), Color(0xFF16A34A), FontWeight.Bold, Color(0xFF16A34A), Color(0xFF1E392A), true, "ECO") // Eco Botanic Green
        9 -> TemplateStyle(Color(0xFF1E293B), Color(0xFF0EA5E9), FontWeight.Bold, Color(0xFF0EA5E9), Color(0xFFE2E8F0), true, "STEEL") // Steel Executive
        10 -> TemplateStyle(Color(0xFF111827), Color(0xFFF3F4F6), FontWeight.Black, Color.White, Color(0xFF9CA3AF), true, "CARBON") // Carbon Premium
        11 -> TemplateStyle(Color(0xFFFAF8F5), Color(0xFFE5E7EB), FontWeight.Normal, Color(0xFF111827), Color(0xFF374151), true, "JOURNAL") // Academic Journal
        12 -> TemplateStyle(Color.White, Color.Black, FontWeight.ExtraBold, Color.Black, Color.Black, true, "MICRO") // Ultra Mini POS
        13 -> TemplateStyle(Color(0xFF010103), Color(0xFF00E5FF), FontWeight.Black, Color(0xFF00E5FF), Color(0xFFE2E8F0), true, "CYBER") // Cyberpunk Horizon
        14 -> TemplateStyle(Color(0xFFFFF7ED), Color(0xFFEA580C), FontWeight.Bold, Color(0xFFEA580C), Color(0xFF4C1D13), true, "SUNSET") // Sunset Warmth
        15 -> TemplateStyle(Color(0xFFFFFDF5), Color(0xFFD97706), FontWeight.Bold, Color(0xFFD97706), Color(0xFF451A03), true, "GOLDEN") // Golden Luxury
        else -> TemplateStyle(Color.DarkGray, Color.White, FontWeight.Normal, Color.White, Color.LightGray, false, "STANDARD")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(style.cardBg)
            .border(
                width = if (style.showBorder) 1.dp else 0.dp,
                color = style.borderCol,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Style Header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "AI STORE LEDGER SYSTEM",
                    fontSize = 10.sp,
                    fontFamily = if (style.posStyle == "MONO" || style.posStyle == "CYBER") FontFamily.Monospace else FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    color = style.titleTextCol
                )

                Text(
                    text = "STYLE: $templateName",
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = style.titleTextCol
                )
            }

            HorizontalDivider(color = style.borderCol.copy(alpha = 0.4f))

            // Body Detail fields
            Text(
                text = "INVOICE DEBIT SLIP #${invoice.id}",
                fontWeight = style.titleFontWeight,
                fontSize = if (style.posStyle == "MICRO") 11.sp else 16.sp,
                color = style.titleTextCol,
                fontFamily = if (style.posStyle == "MONO" || style.posStyle == "CYBER") FontFamily.Monospace else FontFamily.Default
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                InvoiceDetailRow("CUSTOMER NAME:", invoice.customerName, style.posStyle, style.titleTextCol, style.bodyTextCol)
                InvoiceDetailRow("PHONE SYSTEM:", "0312-345678", style.posStyle, style.titleTextCol, style.bodyTextCol)
                InvoiceDetailRow("OUTSTANDING AMOUNT:", "Rs. %,.2f".format(invoice.amount), style.posStyle, style.titleTextCol, style.bodyTextCol)
                InvoiceDetailRow("TRANSACTION DATE:", SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(invoice.date)), style.posStyle, style.titleTextCol, style.bodyTextCol)
                InvoiceDetailRow("TRANSACTION FLOW:", invoice.type, style.posStyle, style.titleTextCol, style.bodyTextCol)
                InvoiceDetailRow("DESCRIPTION DETAILS:", invoice.details, style.posStyle, style.titleTextCol, style.bodyTextCol)
            }

            HorizontalDivider(color = style.borderCol.copy(alpha = 0.4f))

            // Simulated Barcode vector graphic mockup
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                val rowW = size.width
                val rowH = size.height
                val totalBars = 32
                val gap = rowW / totalBars

                for (col in 0..totalBars) {
                    val isWide = (col % 3 == 0) || (col % 5 == 0)
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(col * gap, 0f),
                        size = androidx.compose.ui.geometry.Size(if (isWide) gap * 0.6f else gap * 0.25f, rowH)
                    )
                }
            }

            Text(
                text = "* Powered by Ai invoice secure framework engine *",
                fontSize = 8.sp,
                color = style.bodyTextCol,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun InvoiceDetailRow(label: String, value: String, styleType: String, labelCol: Color, valueCol: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (styleType == "MICRO") 8.sp else 10.sp,
            color = valueCol,
            fontFamily = if (styleType == "MONO" || styleType == "CYBER") FontFamily.Monospace else FontFamily.Default,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = value,
            fontSize = if (styleType == "MICRO") 8.sp else 10.sp,
            color = labelCol,
            fontFamily = if (styleType == "MONO" || styleType == "CYBER") FontFamily.Monospace else FontFamily.Default,
            fontWeight = FontWeight.Bold
        )
    }
}

// Custom Virtual Keyboard Calculative helper deck targets amount enter fields
@Composable
fun InAppKeyboardAssistDeck(onKeyClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = ThemeSurfaceSecondary.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("KEYBOARD QUICK ADD CALC MATHS:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("+100", "+500", "+1000", "+5000", "C").forEach { key ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(ThemeSurfacePrimary)
                            .clickable { onKeyClick(key) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (key == "C") GlowError else ThemePrimaryAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardMetricCard(
    title: String,
    value: String,
    subtext: String,
    glowColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = ThemeSurfacePrimary
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(glowColor)
                )
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextClassic
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtext,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun NeonGridBackground() {
    val gridColor = ThemeBorderGlowing.copy(alpha = 0.15f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val rowCount = 6
        val rowHeight = height / rowCount
        for (i in 1 until rowCount) {
            drawLine(
                color = gridColor,
                start = androidx.compose.ui.geometry.Offset(0f, i * rowHeight),
                end = androidx.compose.ui.geometry.Offset(width, i * rowHeight),
                strokeWidth = 1f
            )
        }

        val colCount = 8
        val colWidth = width / colCount
        for (i in 1 until colCount) {
            drawLine(
                color = gridColor,
                start = androidx.compose.ui.geometry.Offset(i * colWidth, 0f),
                end = androidx.compose.ui.geometry.Offset(i * colWidth, height),
                strokeWidth = 1f
            )
        }
    }
}

@Composable
fun NeonCurveChart(invoices: List<Invoice>) {
    val invoicePoints = if (invoices.isNotEmpty()) {
        invoices.take(10).map { it.amount.toFloat() }
    } else {
        listOf(1500f, 3500f, 6500f, 4000f, 9000f, 7500f, 12000f)
    }

    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val fillStartCol = ThemeSecondaryAccent.copy(alpha = 0.25f * pulseAlpha)
    val strokeCol = ThemeSecondaryAccent
    val nodeGlowCol = ThemePrimaryAccent.copy(alpha = 0.4f)
    val textCol = TextClassic

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp, horizontal = 8.dp)
    ) {
        val width = size.width
        val height = size.height

        if (invoicePoints.isEmpty()) return@Canvas

        val maxVal = (invoicePoints.maxOrNull() ?: 10000f).coerceAtLeast(100f)
        val stepX = width / (invoicePoints.size - 1)

        val path = Path()
        val fillPath = Path()

        invoicePoints.forEachIndexed { index, value ->
            val fractValue = value / maxVal
            val x = index * stepX
            val y = height - (fractValue * height * 0.8f)

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }

            if (index == invoicePoints.size - 1) {
                fillPath.lineTo(x, height)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    fillStartCol,
                    Color.Transparent
                )
            )
        )

        drawPath(
            path = path,
            color = strokeCol,
            style = Stroke(width = 6.dp.toPx())
        )

        invoicePoints.forEachIndexed { index, value ->
            val fractValue = value / maxVal
            val x = index * stepX
            val y = height - (fractValue * height * 0.8f)

            drawCircle(
                color = nodeGlowCol,
                radius = 7.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(x, y)
            )

            drawCircle(
                color = textCol,
                radius = 3.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(x, y)
            )
        }
    }
}

fun middleCalculatePadding(defaultVal: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp {
    return defaultVal
}
