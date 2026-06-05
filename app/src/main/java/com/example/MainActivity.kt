package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.db.StoreDatabase
import com.example.data.repository.StoreRepository
import com.example.ui.StoreViewModel
import com.example.ui.StoreViewModelFactory
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.VoiceSearchScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup SQLite Room Database & Repository with coroutine scope bindings
        val database = StoreDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = StoreRepository(database.storeDao())
        
        // Instantiate the primary controller ViewModel via Custom Factory
        val viewModel = ViewModelProvider(
            this,
            StoreViewModelFactory(repository)
        )[StoreViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            val selectedTheme by viewModel.selectedThemeState.collectAsStateWithLifecycle()
            val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
            val loginError by viewModel.loginError.collectAsStateWithLifecycle()
            val registrationSuccess by viewModel.registrationSuccess.collectAsStateWithLifecycle()

            MyApplicationTheme(selectedTheme = selectedTheme) {
                if (!isLoggedIn) {
                    LoginScreen(
                        loginError = loginError,
                        registrationSuccess = registrationSuccess,
                        onLogin = { u, p -> viewModel.login(u, p) },
                        onRegister = { u, e, p, bn, ba, lg -> viewModel.register(u, e, p, bn, ba, lg) },
                        onClearError = { /* optional cleanup if any state is needed */ }
                    )
                } else {
                    MainAppScaffold(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainAppScaffold(viewModel: StoreViewModel) {
    // Collect state indicators dynamically from Room Flow streams
    val activeTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val productsState by viewModel.products.collectAsStateWithLifecycle()
    val filteredProductsState by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val customersState by viewModel.customers.collectAsStateWithLifecycle()
    val invoicesState by viewModel.invoices.collectAsStateWithLifecycle()
    val expensesState by viewModel.expenses.collectAsStateWithLifecycle()
    val estimatesState by viewModel.estimates.collectAsStateWithLifecycle()
    val selectedThemeState by viewModel.selectedThemeState.collectAsStateWithLifecycle()
    val activeTemplateId by viewModel.activeInvoiceTemplateId.collectAsStateWithLifecycle()
    val useNumericHelperKeyboard by viewModel.useNumericHelperKeyboard.collectAsStateWithLifecycle()

    val ordersState by viewModel.orders.collectAsStateWithLifecycle()
    val remindersState by viewModel.reminders.collectAsStateWithLifecycle()
    val businessName by viewModel.businessName.collectAsStateWithLifecycle()
    val businessAddress by viewModel.businessAddress.collectAsStateWithLifecycle()
    val logoPresetIndex by viewModel.businessLogoPreset.collectAsStateWithLifecycle()
    val visionResult by viewModel.visionResult.collectAsStateWithLifecycle()
    val visionLoading by viewModel.visionLoading.collectAsStateWithLifecycle()

    val isBulkScanning by viewModel.isBulkScanning.collectAsStateWithLifecycle()
    val bulkScanLogs by viewModel.bulkScanLogs.collectAsStateWithLifecycle()
    val followUpDraft by viewModel.followUpDraft.collectAsStateWithLifecycle()
    val isDrafting by viewModel.isDrafting.collectAsStateWithLifecycle()
    val latePaymentAdviceMap by viewModel.latePaymentAdviceMap.collectAsStateWithLifecycle()
    val isAnalyzingRisk by viewModel.isAnalyzingRisk.collectAsStateWithLifecycle()

    val inventorySearchQuery by viewModel.inventorySearchQuery.collectAsStateWithLifecycle()
    val voiceTranscript by viewModel.voiceTranscript.collectAsStateWithLifecycle()
    val voiceLoading by viewModel.voiceLoading.collectAsStateWithLifecycle()
    val lastParsedCommand by viewModel.lastVoiceCommandResult.collectAsStateWithLifecycle()
    val voiceHistory by viewModel.voiceHistory.collectAsStateWithLifecycle()

    // Cloud Backup Indicators
    val backupStatus by viewModel.backupStatus.collectAsStateWithLifecycle()
    val backupLogs by viewModel.backupLogs.collectAsStateWithLifecycle()
    val isBackingUp by viewModel.isBackingUp.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = ThemeSurfacePrimary,
                contentColor = ThemePrimaryAccent,
                modifier = Modifier
                    .border(
                        BorderStroke(1.dp, ThemeBorderGlowing.copy(alpha = 0.4f)),
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard Tab Icon") },
                    label = { Text("Dashboard") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ThemeSecondaryAccent,
                        unselectedIconColor = TextSecondary,
                        selectedTextColor = ThemeSecondaryAccent,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = ThemePrimaryAccent.copy(alpha = 0.15f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(Icons.Default.List, contentDescription = "Inventory Tab Icon") },
                    label = { Text("Inventory") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ThemeSecondaryAccent,
                        unselectedIconColor = TextSecondary,
                        selectedTextColor = ThemeSecondaryAccent,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = ThemePrimaryAccent.copy(alpha = 0.15f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Ledger Tab Icon") },
                    label = { Text("Ledger") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ThemeSecondaryAccent,
                        unselectedIconColor = TextSecondary,
                        selectedTextColor = ThemeSecondaryAccent,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = ThemePrimaryAccent.copy(alpha = 0.15f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    icon = { Text("🎤", fontSize = 20.sp) },
                    label = { Text("Voice AI") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ThemeSecondaryAccent,
                        unselectedIconColor = TextSecondary,
                        selectedTextColor = ThemeSecondaryAccent,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = ThemePrimaryAccent.copy(alpha = 0.15f)
                    )
                )
            }
        },
        containerColor = ThemeBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> DashboardScreen(
                    products = productsState,
                    customers = customersState,
                    invoices = invoicesState,
                    expenses = expensesState,
                    estimates = estimatesState,
                    orders = ordersState,
                    reminders = remindersState,
                    selectedTheme = selectedThemeState,
                    activeTemplateId = activeTemplateId,
                    useNumericHelperKeyboard = useNumericHelperKeyboard,
                    businessName = businessName,
                    businessAddress = businessAddress,
                    logoPresetIndex = logoPresetIndex,
                    visionResult = visionResult,
                    visionLoading = visionLoading,
                    isBulkScanning = isBulkScanning,
                    bulkScanLogs = bulkScanLogs,
                    onBulkProcessReceipts = { viewModel.bulkProcessReceipts(it) },
                    onPostInvoice = { customerId, amount, type, details -> viewModel.postLedgerInvoice(customerId, amount, type, details) },
                    onSelectTheme = { viewModel.selectTheme(it) },
                    onSelectTemplate = { viewModel.selectInvoiceTemplate(it) },
                    onCreateExpense = { title, amt, cat -> viewModel.createExpense(title, amt, cat) },
                    onDeleteExpense = { viewModel.deleteExpense(it) },
                    onCreateEstimate = { name, phone, items, amt -> viewModel.createEstimate(name, phone, items, amt) },
                    onApproveEstimate = { viewModel.approveEstimate(it) },
                    onConvertEstimateToInvoice = { est, method -> viewModel.convertEstimateToInvoice(est, method) },
                    onDeleteEstimate = { viewModel.deleteEstimate(it) },
                    onToggleNumericHelper = { viewModel.toggleNumericHelperKeyboard() },
                    onNavigateToTab = { viewModel.selectTab(it) },
                    onUpdateBusinessProfile = { name, address, idx -> viewModel.updateBusinessProfile(name, address, idx) },
                    onCreateReminder = { title, time -> viewModel.createReminder(title, time) },
                    onToggleReminder = { viewModel.toggleReminderCompletion(it) },
                    onDeleteReminder = { viewModel.deleteReminder(it) },
                    onCreateOrder = { name, summary, amt -> viewModel.createOrder(name, summary, amt) },
                    onUpdateOrderStatus = { order, status -> viewModel.updateOrderStatus(order, status) },
                    onDeleteOrder = { viewModel.deleteOrder(it) },
                    onAnalyzeImage = { viewModel.analyzeImageDocument(it) },
                    onLogout = { viewModel.logout() }
                )
                1 -> InventoryScreen(
                    products = filteredProductsState,
                    searchQuery = inventorySearchQuery,
                    onSearchQueryChange = { viewModel.updateInventorySearch(it) },
                    onAddProduct = { name, sku, stock, price -> 
                        viewModel.createProduct(name, sku, stock, price) 
                    },
                    onUpdateStock = { product, newStock -> 
                        viewModel.updateProductStock(product, newStock) 
                    },
                    onDeleteProduct = { product -> 
                        viewModel.deleteProduct(product) 
                    }
                )
                2 -> LedgerScreen(
                    customers = customersState,
                    invoices = invoicesState,
                    products = productsState,
                    followUpDraft = followUpDraft,
                    isDrafting = isDrafting,
                    latePaymentAdviceMap = latePaymentAdviceMap,
                    isAnalyzingRisk = isAnalyzingRisk,
                    onGenerateFollowUp = { name, amt, days, tone -> viewModel.generateCustomerReminders(name, amt, days, tone) },
                    onPredictRisk = { name, oBal, ovCount -> viewModel.predictClientPaymentRisk(name, oBal, ovCount) },
                    onCreateCustomer = { name, phone, balance, address -> 
                        viewModel.createCustomer(name, phone, balance, address) 
                    },
                    onDeleteCustomer = { customer -> 
                        viewModel.deleteCustomer(customer) 
                    },
                    onPostInvoice = { customerId, amount, type, details -> 
                        viewModel.postLedgerInvoice(customerId, amount, type, details) 
                    },
                    onCancelInvoice = { invoiceId -> 
                        viewModel.triggerSmartCancellation(invoiceId) 
                    },
                    onWhatsAppShare = { context, customer, invoice -> 
                        viewModel.triggerWhatsAppShare(context, customer, invoice) 
                    },
                    onUpdateStock = { product, newStock ->
                        viewModel.updateProductStock(product, newStock)
                    }
                )
                3 -> VoiceSearchScreen(
                    voiceTranscript = voiceTranscript,
                    voiceLoading = voiceLoading,
                    lastParsedCommand = lastParsedCommand,
                    voiceHistory = voiceHistory,
                    backupStatus = backupStatus,
                    backupLogs = backupLogs,
                    isBackingUp = isBackingUp,
                    onVoiceInput = { transcript -> 
                        viewModel.processVoiceCommand(transcript) 
                    },
                    onManualSync = { 
                        viewModel.scheduleWorkManagerCloudBackup() 
                    }
                )
            }
        }
    }
}
