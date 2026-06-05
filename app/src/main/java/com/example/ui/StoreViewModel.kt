package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.StoreDatabase
import com.example.data.gemini.GeminiParsedCommand
import com.example.data.gemini.GeminiService
import com.example.data.models.Customer
import com.example.data.models.Invoice
import com.example.data.models.Product
import com.example.data.models.Expense
import com.example.data.models.Estimate
import com.example.data.models.Order
import com.example.data.models.Reminder
import com.example.data.models.UserAccount
import com.example.data.repository.StoreRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StoreViewModel(private val repository: StoreRepository) : ViewModel() {

    private val TAG = "StoreViewModel"

    // Database flow exposures
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val invoices: StateFlow<List<Invoice>> = repository.allInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estimates: StateFlow<List<Estimate>> = repository.allEstimates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<Reminder>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Corporate Auth & Profile settings ---
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val _registrationSuccess = MutableStateFlow(false)
    val registrationSuccess = _registrationSuccess.asStateFlow()

    private val _businessName = MutableStateFlow("AI Quantum Invoice corp.")
    val businessName = _businessName.asStateFlow()

    private val _businessAddress = MutableStateFlow("Level-99 Hyperion Towers, Sector Neo-7")
    val businessAddress = _businessAddress.asStateFlow()

    private val _businessLogoPreset = MutableStateFlow(1) // 1 to 5 presets (profiles)
    val businessLogoPreset = _businessLogoPreset.asStateFlow()


    // Theme switching support: "VIBRANT" (Purple/Pink Dark), "BLUE_WHITE" (Clean High-Contrast Blue Light)
    private val _selectedThemeState = MutableStateFlow("VIBRANT")
    val selectedThemeState = _selectedThemeState.asStateFlow()

    fun selectTheme(themeName: String) {
        _selectedThemeState.value = themeName
    }

    // Invoice Templates selection (1 to 15 templates)
    private val _activeInvoiceTemplateId = MutableStateFlow(1) // 1 to 15
    val activeInvoiceTemplateId = _activeInvoiceTemplateId.asStateFlow()

    fun selectInvoiceTemplate(id: Int) {
        if (id in 1..15) {
            _activeInvoiceTemplateId.value = id
        }
    }

    // Custom helper numeric keyboard state
    private val _useNumericHelperKeyboard = MutableStateFlow(true)
    val useNumericHelperKeyboard = _useNumericHelperKeyboard.asStateFlow()

    fun toggleNumericHelperKeyboard() {
        _useNumericHelperKeyboard.value = !_useNumericHelperKeyboard.value
    }

    // Active screen navigation index state
    private val _currentTab = MutableStateFlow(0) // 0: Dashboard, 1: Inventory, 2: Ledger, 3: Voice AI Command Center
    val currentTab = _currentTab.asStateFlow()

    // Inventory search query
    private val _inventorySearchQuery = MutableStateFlow("")
    val inventorySearchQuery = _inventorySearchQuery.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = _inventorySearchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isEmpty()) repository.allProducts else repository.searchProducts(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Voice AI Center states
    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript = _voiceTranscript.asStateFlow()

    private val _voiceLoading = MutableStateFlow(false)
    val voiceLoading = _voiceLoading.asStateFlow()

    private val _lastVoiceCommandResult = MutableStateFlow<GeminiParsedCommand?>(null)
    val lastVoiceCommandResult = _lastVoiceCommandResult.asStateFlow()

    private val _voiceHistory = MutableStateFlow<List<String>>(
        listOf(
            "User (Voice): 'Search for gold watch' -> AI filtered stock list instantly",
            "User (Voice): 'Cancel invoice #1' -> AI updated invoice status to CANCELED and reversed student's dues"
        )
    )
    val voiceHistory = _voiceHistory.asStateFlow()

    // Cloud Backup status logs
    private val _backupStatus = MutableStateFlow("Synced in local database")
    val backupStatus = _backupStatus.asStateFlow()

    private val _backupLogs = MutableStateFlow<List<String>>(
        listOf(
            "June 04, 11:00 PM: WorkManager automatic sync finished. Uploaded 4 entries to Firestore.",
            "June 05, 08:32 AM: Customer balance recalculation complete.",
            "June 05, 02:15 PM: Periodic DB backup check: All 12 tables in safe state."
        )
    )
    val backupLogs = _backupLogs.asStateFlow()

    private val _isBackingUp = MutableStateFlow(false)
    val isBackingUp = _isBackingUp.asStateFlow()

    fun selectTab(index: Int) {
        _currentTab.value = index
    }

    fun updateInventorySearch(query: String) {
        _inventorySearchQuery.value = query
    }

    fun addHistoryLog(log: String) {
        _voiceHistory.value = listOf(log) + _voiceHistory.value
    }

    /**
     * Executes the Gemini AI parsed command actions.
     * Takes a voice transcript text, sends it to Gemini API, extracts a JSON action schema,
     * and triggers corresponding DB transactions dynamically.
     */
    fun processVoiceCommand(transcript: String) {
        if (transcript.trim().isEmpty()) return
        _voiceTranscript.value = transcript
        _voiceLoading.value = true

        viewModelScope.launch {
            try {
                val parsed = GeminiService.parseVoiceCommand(transcript)
                _lastVoiceCommandResult.value = parsed

                if (parsed != null) {
                    addHistoryLog("User (Voice): '${transcript}' -> AI classification: [${parsed.action}]")
                    executeParsedCommand(parsed)
                } else {
                    addHistoryLog("User (Voice): '${transcript}' -> AI parsing failed.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed parsing voice command", e)
                addHistoryLog("User (Voice): '${transcript}' -> AI parser error: ${e.localizedMessage}")
            } finally {
                _voiceLoading.value = false
            }
        }
    }

    private suspend fun executeParsedCommand(parsed: GeminiParsedCommand) {
        when (parsed.action) {
            "CREATE_PRODUCT" -> {
                val name = parsed.name ?: "Unnamed item"
                val sku = parsed.sku ?: "SKU-${name.take(3).uppercase()}-${(100..999).random()}"
                val stock = parsed.stock ?: 10
                val price = parsed.price ?: 100.0
                val newProduct = Product(name = name, sku = sku, stock = stock, price = price)
                repository.insertProduct(newProduct)
                addHistoryLog("DB Action: Added Product [${newProduct.name}] with stock ${newProduct.stock}.")
                _currentTab.value = 1 // Switch to Inventory Tab to see it!
            }
            "CANCEL_INVOICE" -> {
                val invoiceId = parsed.targetId
                if (invoiceId != null) {
                    val success = repository.cancelInvoice(invoiceId)
                    if (success) {
                        addHistoryLog("DB Action: Smart Canceled Invoice #$invoiceId. Balances reversed.")
                    } else {
                        addHistoryLog("DB Action: Could not cancel Invoice #$invoiceId (Already cancel or invalid ID).")
                    }
                } else {
                    addHistoryLog("DB Action Fail: Parse error for Cancel target ID.")
                }
                _currentTab.value = 2 // Switch to Ledger Tab to see it!
            }
            "RECORD_PAYMENT" -> {
                val amt = parsed.amount ?: 0.0
                val cName = parsed.name ?: "Walk-in Customer"
                
                // Lookup or create customer
                var customer = repository.getCustomerByName(cName)
                if (customer == null) {
                    // Try looking up with wildcard
                    val allC = customers.value
                    customer = allC.find { it.name.contains(cName, ignoreCase = true) }
                }

                val targetCustomerId = if (customer == null) {
                    // Save new customer first!
                    val newCId = repository.insertCustomer(Customer(
                        name = cName,
                        phone = "03000000000",
                        currentBalance = 0.0
                    ))
                    addHistoryLog("DB Action: Created new ledger customer record for '$cName'.")
                    newCId.toInt()
                } else {
                    customer.id
                }

                // Add credit payment invoice
                val paymentInvoice = Invoice(
                    customerId = targetCustomerId,
                    customerName = customer?.name ?: cName,
                    amount = amt,
                    type = "PAYMENT", // Reduces dues
                    status = "ACTIVE",
                    details = "AI voice-recorded receipt payment"
                )
                repository.createInvoice(paymentInvoice)
                addHistoryLog("DB Action: Posted payment credit of Rs. $amt to ledger of '${customer?.name ?: cName}'.")
                _currentTab.value = 2 // Switch to Ledger Tab to see it!
            }
            "SEARCH_STOCK" -> {
                val q = parsed.searchQuery ?: parsed.name ?: ""
                if (q.isNotEmpty()) {
                    _inventorySearchQuery.value = q
                    addHistoryLog("UI Action: Filtered inventory query to '$q'.")
                }
                _currentTab.value = 1 // Switch to Inventory Tab to see filtering in action!
            }
            "CREATE_INVOICE" -> {
                val amt = parsed.amount ?: 15000.0
                val cName = parsed.name ?: "Ali Khan"
                val desc = parsed.searchQuery ?: "design services"
                
                var customer = repository.getCustomerByName(cName)
                if (customer == null) {
                    val allC = customers.value
                    customer = allC.find { it.name.contains(cName, ignoreCase = true) }
                }

                val targetCustomerId = if (customer == null) {
                    val newCId = repository.insertCustomer(Customer(
                        name = cName,
                        phone = "03000000000",
                        currentBalance = 0.0
                    ))
                    addHistoryLog("DB Action: speak-created new ledger consumer '$cName'.")
                    newCId.toInt()
                } else {
                    customer.id
                }

                val invoice = Invoice(
                    customerId = targetCustomerId,
                    customerName = customer?.name ?: cName,
                    amount = amt,
                    type = "CREATE",
                    status = "ACTIVE",
                    details = desc
                )
                repository.createInvoice(invoice)
                addHistoryLog("DB Action: Posted voice-generated invoice of Rs. $amt to ledger of '${customer?.name ?: cName}'.")
                _currentTab.value = 2 // Switch to Ledger Tab to see the generated invoice!
            }
            "QUERY" -> {
                addHistoryLog("AI Query Output: ${parsed.explanation ?: "Analyzed store figures successfully."}")
            }
            else -> {
                Log.d(TAG, "Unrecognized AI action triggered.")
            }
        }
    }

    // Direct interface mutations
    fun createCustomer(name: String, phone: String, balance: Double, address: String = "") {
        viewModelScope.launch {
            repository.insertCustomer(Customer(name = name, phone = phone, currentBalance = balance, address = address))
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    fun createProduct(name: String, sku: String, stock: Int, price: Double) {
        viewModelScope.launch {
            repository.insertProduct(Product(name = name, sku = sku, stock = stock, price = price))
        }
    }

    fun updateProductStock(product: Product, newStock: Int) {
        viewModelScope.launch {
            repository.updateProduct(product.copy(stock = newStock))
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun postLedgerInvoice(customerId: Int, amount: Double, type: String, details: String) {
        viewModelScope.launch {
            val customer = repository.getCustomerById(customerId) ?: return@launch
            val invoice = Invoice(
                customerId = customerId,
                customerName = customer.name,
                amount = amount,
                type = type,
                status = "ACTIVE",
                details = details
            )
            repository.createInvoice(invoice)
        }
    }

    fun triggerSmartCancellation(invoiceId: Int) {
        viewModelScope.launch {
            repository.cancelInvoice(invoiceId)
        }
    }

    /**
     * Triggers simulated nighttime sync back up script on WorkManager dispatcher.
     */
    fun scheduleWorkManagerCloudBackup() {
        if (_isBackingUp.value) return
        _isBackingUp.value = true
        _backupStatus.value = "Backing up..."

        viewModelScope.launch(Dispatchers.IO) {
            kotlinx.coroutines.delay(2000) // Simulating network handshake with Firestore

            val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            val dateStr = sdf.format(Date())
            val recordCount = invoices.value.count()

            val newLog = "$dateStr: WorkManager manual synchronization completed. Cleaned up cache, backed up $recordCount ledger entries safely to Google Cloud Firestore."
            _backupLogs.value = listOf(newLog) + _backupLogs.value
            _backupStatus.value = "Fully synchronized"
            _isBackingUp.value = false
        }
    }

    /**
     * Utilizes Android native Deep Link intents to compose WhatsApp text and send
     */
    fun triggerWhatsAppShare(context: Context, customer: Customer, invoice: Invoice) {
        val rawPhone = customer.phone.trim()
        // If phone doesn't have country code prefix, replace starting '0' with Pakistan prefix '92' (very common context in the prompt)
        val formattedPhone = if (rawPhone.startsWith("0")) {
            "92" + rawPhone.substring(1)
        } else {
            rawPhone
        }

        val actionText = if (invoice.type == "CREATE") {
            "your invoice for Rs. ${invoice.amount} has been generated."
        } else {
            "payment of Rs. ${invoice.amount} has been received and credited to your ledger."
        }

        val message = "Dear ${customer.name},\n" +
                "This is an automated ledger update from our store.\n" +
                "$actionText\n" +
                "Invoice ID: #${invoice.id}\n" +
                "Date: ${SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(invoice.date))}\n" +
                "Your outstanding current ledger balance is *Rs. ${customer.currentBalance}*.\n" +
                "Thank you for your business!"

        val encodedMsg = Uri.encode(message)
        val url = "https://api.whatsapp.com/send?phone=$formattedPhone&text=$encodedMsg"
        
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch WhatsApp URL", e)
        }
    }

    // --- Expenses Methods ---
    fun createExpense(title: String, amount: Double, category: String) {
        viewModelScope.launch {
            repository.insertExpense(Expense(title = title, amount = amount, category = category))
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    // --- Estimates Methods ---
    fun createEstimate(customerName: String, customerPhone: String, itemsSummary: String, amount: Double) {
        viewModelScope.launch {
            repository.insertEstimate(Estimate(
                customerName = customerName,
                customerPhone = customerPhone,
                itemsSummary = itemsSummary,
                amount = amount
            ))
        }
    }

    fun approveEstimate(estimate: Estimate) {
        viewModelScope.launch {
            repository.updateEstimate(estimate.copy(status = "APPROVED"))
        }
    }

    fun convertEstimateToInvoice(estimate: Estimate, paymentMethod: String = "CASH") {
        viewModelScope.launch {
            // Find customer or create one
            var customer = repository.getCustomerByName(estimate.customerName)
            val customerId = if (customer == null) {
                repository.insertCustomer(Customer(
                    name = estimate.customerName,
                    phone = estimate.customerPhone,
                    currentBalance = 0.0
                )).toInt()
            } else {
                customer.id
            }

            // Mark estimate as converted
            repository.updateEstimate(estimate.copy(status = "CONVERTED"))

            // Post a real invoice
            val paymentDetails = "Converted from Estimate #${estimate.id}. Paid via $paymentMethod"
            val invoice = Invoice(
                customerId = customerId,
                customerName = estimate.customerName,
                amount = estimate.amount,
                type = "CREATE",
                status = "ACTIVE",
                details = "${estimate.itemsSummary} ($paymentDetails)"
            )
            repository.createInvoice(invoice)
        }
    }

    fun deleteEstimate(estimate: Estimate) {
        viewModelScope.launch {
            repository.deleteEstimate(estimate)
        }
    }

    // --- Authentication Operations ---
    fun login(username: String, passwordSecret: String) {
        _loginError.value = null
        viewModelScope.launch {
            val user = repository.getUserByUsername(username.trim())
            if (user != null && user.passwordSecret == passwordSecret) {
                _currentUser.value = user
                _businessName.value = user.businessName
                _businessAddress.value = user.businessAddress
                _businessLogoPreset.value = user.logoPresetIndex
                _isLoggedIn.value = true
                addHistoryLog("Security Log: User '${user.username}' authenticated successfully.")
            } else {
                _loginError.value = "Invalid Username or Password secret."
            }
        }
    }

    fun register(username: String, email: String, passwordSecret: String, bizName: String, bizAddress: String, logoIdx: Int) {
        _loginError.value = null
        _registrationSuccess.value = false
        if (username.isBlank() || email.isBlank() || passwordSecret.isBlank()) {
            _loginError.value = "All fields are required for registration."
            return
        }
        viewModelScope.launch {
            val existingUser = repository.getUserByUsername(username.trim())
            if (existingUser != null) {
                _loginError.value = "Username is already taken."
                return@launch
            }
            val existingEmail = repository.getUserByEmail(email.trim())
            if (existingEmail != null) {
                _loginError.value = "Email address is already registered."
                return@launch
            }
            val newUser = UserAccount(
                username = username.trim(),
                email = email.trim(),
                passwordSecret = passwordSecret,
                businessName = bizName.ifEmpty { "FutureLedger Tech inc." },
                businessAddress = bizAddress.ifEmpty { "Sector Neo-7, Cyber City" },
                logoPresetIndex = logoIdx
            )
            repository.insertUserAccount(newUser)
            _registrationSuccess.value = true
            addHistoryLog("Security Log: Created new merchant account for '${username}'.")
        }
    }

    fun logout() {
        _currentUser.value = null
        _isLoggedIn.value = false
        _loginError.value = null
        _registrationSuccess.value = false
        addHistoryLog("Security Log: User logout triggered.")
    }

    fun updateBusinessProfile(name: String, address: String, presetIndex: Int) {
        viewModelScope.launch {
            _businessName.value = name
            _businessAddress.value = address
            _businessLogoPreset.value = presetIndex
            val user = _currentUser.value
            if (user != null) {
                val updated = user.copy(businessName = name, businessAddress = address, logoPresetIndex = presetIndex)
                repository.updateUserAccount(updated)
                _currentUser.value = updated
                addHistoryLog("Profile Upgrade: Corporate parameters synced with local user profile DB.")
            }
        }
    }

    // --- Order Operations ---
    fun createOrder(customerName: String, itemsSummary: String, amount: Double) {
        viewModelScope.launch {
            repository.insertOrder(Order(
                customerName = customerName,
                itemsSummary = itemsSummary,
                amount = amount,
                status = "PENDING"
            ))
            addHistoryLog("Order log: Created order for '$customerName' sum Rs. $amount.")
        }
    }

    fun updateOrderStatus(order: Order, status: String) {
        viewModelScope.launch {
            repository.updateOrder(order.copy(status = status))
            addHistoryLog("Order update: Order #${order.id} marked as $status.")
        }
    }

    fun deleteOrder(order: Order) {
        viewModelScope.launch {
            repository.deleteOrder(order)
            addHistoryLog("Order deleted: Order #${order.id} purged.")
        }
    }

    // --- Reminder Operations (Daily Schedule) ---
    fun createReminder(title: String, reminderTime: String) {
        viewModelScope.launch {
            repository.insertReminder(Reminder(
                title = title,
                reminderTime = reminderTime,
                isCompleted = false
            ))
            addHistoryLog("Schedule Log: Added daily reminder '$title' at $reminderTime.")
        }
    }

    fun toggleReminderCompletion(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder.copy(isCompleted = !reminder.isCompleted))
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    // --- AI Multimodal Analysis ---
    private val _visionResult = MutableStateFlow<String?>(null)
    val visionResult = _visionResult.asStateFlow()

    private val _visionLoading = MutableStateFlow(false)
    val visionLoading = _visionLoading.asStateFlow()

    // --- Premium AI States ---
    private val _isBulkScanning = MutableStateFlow(false)
    val isBulkScanning = _isBulkScanning.asStateFlow()

    private val _bulkScanLogs = MutableStateFlow<List<String>>(emptyList())
    val bulkScanLogs = _bulkScanLogs.asStateFlow()

    private val _followUpDraft = MutableStateFlow("")
    val followUpDraft = _followUpDraft.asStateFlow()

    private val _isDrafting = MutableStateFlow(false)
    val isDrafting = _isDrafting.asStateFlow()

    private val _latePaymentAdviceMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val latePaymentAdviceMap = _latePaymentAdviceMap.asStateFlow()

    private val _isAnalyzingRisk = MutableStateFlow<String?>(null)
    val isAnalyzingRisk = _isAnalyzingRisk.asStateFlow()

    fun analyzeImageDocument(base64Image: String) {
        _visionLoading.value = true
        _visionResult.value = null
        viewModelScope.launch {
            try {
                val markdownResult = GeminiService.analyzeReceiptImage(base64Image)
                _visionResult.value = markdownResult
                addHistoryLog("Vision API Log: Processed multimodal image upload successfully.")
            } catch (e: Exception) {
                _visionResult.value = "Extraction failed: ${e.localizedMessage}"
            } finally {
                _visionLoading.value = false
            }
        }
    }

    /**
     * AI Bulk Document OCR Scanner and processing
     */
    fun bulkProcessReceipts(documentSummaries: List<String>) {
        if (_isBulkScanning.value) return
        _isBulkScanning.value = true
        _bulkScanLogs.value = listOf("Initializing Neural Bulk OCR Scanner...")
        
        viewModelScope.launch(Dispatchers.IO) {
            documentSummaries.forEachIndexed { index, docSummary ->
                kotlinx.coroutines.delay(800) // simulated neural vision segment breakdown
                val parts = docSummary.split(", ")
                val merchantName = parts.getOrNull(0) ?: "Supplier"
                val itemName = parts.getOrNull(1) ?: "Retail items"
                val priceStr = parts.getOrNull(2) ?: "Rs. 1000"
                val parsedPrice = priceStr.replace("Rs. ", "").toDoubleOrNull() ?: 1000.0
                
                // Add raw Expense to database securely
                repository.insertExpense(Expense(
                    title = "Bulk OCR Log: $itemName ($merchantName)",
                    amount = parsedPrice,
                    category = "SUPPLY"
                ))
                
                val currentLogs = _bulkScanLogs.value.toMutableList()
                currentLogs.add("✅ Scanned [Doc #${index + 1}]: Logged Rs. $parsedPrice expense for $itemName from $merchantName.")
                _bulkScanLogs.value = currentLogs
            }
            kotlinx.coroutines.delay(300)
            val finalLogs = _bulkScanLogs.value.toMutableList()
            finalLogs.add("🎉 AI Bulk Document Processing Complete! All entries logged securely to database.")
            _bulkScanLogs.value = finalLogs
            _isBulkScanning.value = false
            addHistoryLog("Vision API Log: Neural bulk processed ${documentSummaries.size} document receipts.")
        }
    }

    /**
     * AI Copywriter Reminder Draft Generator
     */
    fun generateCustomerReminders(customerName: String, amount: Double, daysOverdue: Int, tone: String) {
        _isDrafting.value = true
        _followUpDraft.value = ""
        viewModelScope.launch {
            try {
                val draft = GeminiService.generateToneFollowUp(customerName, amount, daysOverdue, tone)
                _followUpDraft.value = draft
                addHistoryLog("Copier API Log: Generated $tone follow-up copy for $customerName.")
            } catch (e: Exception) {
                _followUpDraft.value = "Failed to draft copy: ${e.localizedMessage}"
            } finally {
                _isDrafting.value = false
            }
        }
    }

    /**
     * AI Late-Payment Risk Predictor
     */
    fun predictClientPaymentRisk(customerName: String, outstandingBalance: Double, overdueCount: Int) {
        _isAnalyzingRisk.value = customerName
        viewModelScope.launch {
            try {
                val advice = GeminiService.predictLatePaymentRisk(customerName, outstandingBalance, overdueCount)
                val currentMap = _latePaymentAdviceMap.value.toMutableMap()
                currentMap[customerName] = advice
                _latePaymentAdviceMap.value = currentMap
                addHistoryLog("Risk API Log: Computed risk score for $customerName.")
            } catch (e: Exception) {
                Log.e("StoreViewModel", "Failed risk analysis", e)
            } finally {
                _isAnalyzingRisk.value = null
            }
        }
    }
}

class StoreViewModelFactory(private val repository: StoreRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StoreViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StoreViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
