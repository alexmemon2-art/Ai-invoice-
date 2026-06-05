package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import kotlin.math.absoluteValue
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Customer
import com.example.data.models.Invoice
import com.example.data.models.Product
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerScreen(
    customers: List<Customer>,
    invoices: List<Invoice>,
    products: List<Product> = emptyList(),
    followUpDraft: String = "",
    isDrafting: Boolean = false,
    latePaymentAdviceMap: Map<String, String> = emptyMap(),
    isAnalyzingRisk: String? = null,
    onGenerateFollowUp: (String, Double, Int, String) -> Unit = { _, _, _, _ -> },
    onPredictRisk: (String, Double, Int) -> Unit = { _, _, _ -> },
    onCreateCustomer: (String, String, Double, String) -> Unit,
    onDeleteCustomer: (Customer) -> Unit,
    onPostInvoice: (Int, Double, String, String) -> Unit,
    onCancelInvoice: (Int) -> Unit,
    onWhatsAppShare: (Context, Customer, Invoice) -> Unit,
    onUpdateStock: (Product, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var showPostInvoiceDialog by remember { mutableStateOf(false) }
    var activeSubTab by remember { mutableStateOf(0) } // 0: Invoice Trans Logs, 1: Customers Accounts

    // Selected Invoice for printing Dialog
    var selectedPrintInvoice by remember { mutableStateOf<Invoice?>(null) }
    var showPrintDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeBackground),
        floatingActionButton = {
            if (activeSubTab == 1) {
                FloatingActionButton(
                    onClick = { showAddCustomerDialog = true },
                    containerColor = ThemePrimaryAccent,
                    contentColor = ThemeBackground,
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Customer Icon")
                }
            } else {
                FloatingActionButton(
                    onClick = {
                        if (customers.isNotEmpty()) {
                            showPostInvoiceDialog = true
                        }
                    },
                    containerColor = ThemeSecondaryAccent,
                    contentColor = ThemeBackground,
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Invoice Icon")
                }
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Screen Header
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ledger Console",
                        style = TextStyle(
                            brush = Brush.linearGradient(
                                colors = listOf(ThemePrimaryAccent, ThemeSecondaryAccent)
                            ),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "CUSTOMER DEBITS & TRANSACTION LOGS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemePrimaryAccent.copy(alpha = 0.8f),
                        letterSpacing = 1.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2D1B4E))
                        .border(1.dp, ThemePrimaryAccent.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💳", fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Sub Tab Row
            TabRow(
                selectedTabIndex = activeSubTab,
                containerColor = ThemeSurfacePrimary,
                contentColor = ThemePrimaryAccent,
                indicator = @Composable { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[activeSubTab]),
                        color = ThemePrimaryAccent
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    text = { Text("Transactions Logs", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    text = { Text("Customer Ledgers", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub Tab Content
            Box(modifier = Modifier.weight(1f)) {
                if (activeSubTab == 0) {
                    // TRANSACTIONS TAB
                    if (invoices.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No invoice logs captured. Use floating '+' button to transact.", color = TextSecondary)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(invoices, key = { it.id }) { invoice ->
                                val associatedCustomer = customers.find { it.id == invoice.customerId }
                                
                                InvoiceRow(
                                    invoice = invoice,
                                    onCancel = { onCancelInvoice(invoice.id) },
                                    onWhatsApp = {
                                        if (associatedCustomer != null) {
                                            onWhatsAppShare(context, associatedCustomer, invoice)
                                        }
                                    },
                                    onPrint = {
                                        selectedPrintInvoice = invoice
                                        showPrintDialog = true
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // CUSTOMERS TAB
                    if (customers.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No ledger customers listed yet.", color = TextSecondary)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(customers, key = { it.id }) { customer ->
                                CustomerRow(
                                    customer = customer,
                                    followUpDraft = followUpDraft,
                                    isDrafting = isDrafting,
                                    latePaymentAdviceMap = latePaymentAdviceMap,
                                    isAnalyzingRisk = isAnalyzingRisk,
                                    onGenerateFollowUp = onGenerateFollowUp,
                                    onPredictRisk = onPredictRisk,
                                    onDelete = { onDeleteCustomer(customer) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Customer Dialog
    if (showAddCustomerDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("") }
        var balanceStr by remember { mutableStateOf("") }
        var hasError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddCustomerDialog = false },
            title = { Text("Create Ledger Account", color = TextClassic, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Customer Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        )
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        )
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Physical Address / Location") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        ),
                        placeholder = { Text("Street address or city location") }
                    )

                    OutlinedTextField(
                        value = balanceStr,
                        onValueChange = { balanceStr = it },
                        label = { Text("Initial Balance (Debit)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        placeholder = { Text("Amount they owe (0 for none)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        )
                    )

                    if (hasError) {
                        Text("Fill Name & Phone and set starting balance (numbered value).", color = GlowError, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bal = balanceStr.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            onCreateCustomer(name, phone, bal, address)
                            showAddCustomerDialog = false
                        } else {
                            hasError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent)
                ) {
                    Text("Create Account", color = ThemeBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddCustomerDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = ThemeSurfaceSecondary,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Post Custom Invoice Dialog
    if (showPostInvoiceDialog && customers.isNotEmpty()) {
        var selectedCustomerIndex by remember { mutableStateOf(0) }
        var amountStr by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("CREATE") } // CREATE: Debit ledger billing, PAYMENT: Credit payment received
        var details by remember { mutableStateOf("") }
        var hasError by remember { mutableStateOf(false) }
        var dropdownExpanded by remember { mutableStateOf(false) }

        // Itemized mode states
        var itemizedMode by remember { mutableStateOf(false) }
        var selectedItems by remember { mutableStateOf<List<Pair<Product, Int>>>(emptyList()) }
        var currentProductIndex by remember { mutableStateOf(0) }
        var currentQuantity by remember { mutableStateOf(1) }
        var productDropdownExpanded by remember { mutableStateOf(false) }
        var taxRate by remember { mutableStateOf(0.0) } // 0.0, 0.05, 0.17

        val customerNames = customers.map { it.name }

        AlertDialog(
            onDismissRequest = { showPostInvoiceDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("New Invoice Console", color = TextClassic, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (itemizedMode) ThemeSecondaryAccent.copy(alpha = 0.2f) else ThemePrimaryAccent.copy(alpha = 0.2f)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (itemizedMode) "ITEMIZED" else "QUICK",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (itemizedMode) ThemeSecondaryAccent else ThemePrimaryAccent
                        )
                    }
                }
            },
            text = {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Select Customer Ledger Record", fontSize = 11.sp, color = ThemeSecondaryAccent, fontWeight = FontWeight.Bold)
                    
                    Box {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextClassic),
                            border = BorderStroke(1.dp, ThemeBorderGlowing)
                        ) {
                            Text(customerNames[selectedCustomerIndex], fontSize = 15.sp)
                        }
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            modifier = Modifier.background(ThemeSurfaceSecondary)
                        ) {
                            customerNames.forEachIndexed { index, name ->
                                DropdownMenuItem(
                                    text = { Text(name, color = TextClassic) },
                                    onClick = {
                                        selectedCustomerIndex = index
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Mode switch segment selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeSurfacePrimary)
                            .padding(2.dp)
                    ) {
                        Button(
                            onClick = { itemizedMode = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!itemizedMode) ThemePrimaryAccent.copy(alpha = 0.15f) else Color.Transparent,
                                contentColor = if (!itemizedMode) ThemePrimaryAccent else TextSecondary
                            )
                        ) {
                            Text("Quick Amount", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { itemizedMode = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (itemizedMode) ThemeSecondaryAccent.copy(alpha = 0.15f) else Color.Transparent,
                                contentColor = if (itemizedMode) ThemeSecondaryAccent else TextSecondary
                            )
                        ) {
                            Text("Product Itemized", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Type Toggle Options
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeSurfacePrimary),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = { type = "CREATE" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "CREATE") ThemePrimaryAccent else Color.Transparent,
                                contentColor = if (type == "CREATE") ThemeBackground else TextSecondary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Invoicing (Dues)")
                        }
                        Button(
                            onClick = { type = "PAYMENT" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "PAYMENT") ThemeSecondaryAccent else Color.Transparent,
                                contentColor = if (type == "PAYMENT") ThemeBackground else TextSecondary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Payment Recv")
                        }
                    }

                    if (!itemizedMode) {
                        // Quick billing fields
                        OutlinedTextField(
                            value = amountStr,
                            onValueChange = { amountStr = it },
                            label = { Text("Transaction Amount (Rs.)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                                focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                            )
                        )
                    } else {
                        // Advanced Product Builder Module
                        Text("Add Billed Stock Products", fontSize = 11.sp, color = ThemeSecondaryAccent, fontWeight = FontWeight.Bold)
                        
                        if (products.isEmpty()) {
                            Text(
                                "No inventory catalog found. Go to the Inventory tab and declare items first.",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            val activeProduct = products.getOrNull(currentProductIndex) ?: products[0]
                            
                            Box {
                                OutlinedButton(
                                    onClick = { productDropdownExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextClassic),
                                    border = BorderStroke(1.dp, ThemeBorderGlowing)
                                ) {
                                    Text("${activeProduct.name} - Rs. ${activeProduct.price}", fontSize = 13.sp)
                                }
                                DropdownMenu(
                                    expanded = productDropdownExpanded,
                                    onDismissRequest = { productDropdownExpanded = false },
                                    modifier = Modifier.background(ThemeSurfaceSecondary)
                                ) {
                                    products.forEachIndexed { idx, p ->
                                        DropdownMenuItem(
                                            text = { Text("${p.name} (Qty: ${p.stock})", color = TextClassic) },
                                            onClick = {
                                                currentProductIndex = idx
                                                currentQuantity = 1
                                                productDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("In Stock: ${activeProduct.stock} units", fontSize = 12.sp, color = TextSecondary)
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    IconButton(
                                        onClick = { currentQuantity = (currentQuantity - 1).coerceAtLeast(1) },
                                        modifier = Modifier.size(32.dp).background(ThemeSurfacePrimary, CircleShape)
                                    ) {
                                        Text("-", color = TextClassic, fontWeight = FontWeight.Bold)
                                    }
                                    Text("$currentQuantity", color = TextClassic, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    IconButton(
                                        onClick = { currentQuantity = (currentQuantity + 1).coerceAtMost(activeProduct.stock) },
                                        modifier = Modifier.size(32.dp).background(ThemeSurfacePrimary, CircleShape)
                                    ) {
                                        Text("+", color = TextClassic, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (activeProduct.stock > 0) {
                                        val existingIndex = selectedItems.indexOfFirst { it.first.id == activeProduct.id }
                                        if (existingIndex >= 0) {
                                            val currentItem = selectedItems[existingIndex]
                                            val newQty = (currentItem.second + currentQuantity).coerceAtMost(activeProduct.stock)
                                            selectedItems = selectedItems.toMutableList().apply {
                                                set(existingIndex, Pair(activeProduct, newQty))
                                            }
                                        } else {
                                            selectedItems = selectedItems + Pair(activeProduct, currentQuantity)
                                        }
                                        currentQuantity = 1
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Add Product to Invoice Basket", color = ThemeBackground, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Added Items List Table
                        if (selectedItems.isNotEmpty()) {
                            Text("Billed Products Receipt Basket:", fontSize = 10.sp, color = ThemeTertiaryAccent, fontWeight = FontWeight.Bold)
                            selectedItems.forEach { (item, qty) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemeSurfacePrimary, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(item.name, color = TextClassic, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("${qty}x @ Rs. ${item.price}", color = TextSecondary, fontSize = 10.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Rs. %,.0f".format(item.price * qty), color = ThemePrimaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        IconButton(
                                            onClick = {
                                                selectedItems = selectedItems.filter { it.first.id != item.id }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Text("❌", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }

                            // Dynamic Tax Multi-Segment Configurator
                            Text("Apply Tax Code (GST)", fontSize = 10.sp, color = ThemePrimaryAccent, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0.0 to "Tax-Free 0%", 0.05 to "GST 5%", 0.17 to "GST 17%").forEach { (rate, label) ->
                                    val isSel = taxRate == rate
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) ThemePrimaryAccent.copy(alpha = 0.2f) else ThemeSurfacePrimary)
                                            .border(1.dp, if (isSel) ThemePrimaryAccent else Color.Transparent, RoundedCornerShape(6.dp))
                                            .clickable { taxRate = rate }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(label, fontSize = 10.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Subtotal/Tax Math Display Box
                            val subtotal = selectedItems.sumOf { it.first.price * it.second }
                            val taxVal = subtotal * taxRate
                            val netPayableVal = subtotal + taxVal

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = ThemeSurfaceSecondary),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Items Subtotal:", fontSize = 11.sp, color = TextSecondary)
                                        Text("Rs. %,.0f".format(subtotal), fontSize = 11.sp, color = TextClassic)
                                    }
                                    if (taxRate > 0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Sales Tax (${(taxRate * 100).toInt()}%):", fontSize = 11.sp, color = TextSecondary)
                                            Text("Rs. %,.0f".format(taxVal), fontSize = 11.sp, color = GlowError)
                                        }
                                    }
                                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ThemeBorderGlowing.copy(alpha = 0.2f)))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Net Amount Due:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextClassic)
                                        Text("Rs. %,.0f".format(netPayableVal), fontSize = 14.sp, fontWeight = FontWeight.Black, color = ThemeSecondaryAccent)
                                    }
                                }
                            }
                        }
                    }

                    // --- AI SMART AUDIT (INVOICE VALIDATOR AND DEFECT DETECTOR) ---
                    val auditAlerts = remember(selectedItems, amountStr, itemizedMode, taxRate, type, details) {
                        val list = mutableListOf<Pair<String, String>>()
                        if (itemizedMode) {
                            if (selectedItems.isEmpty()) {
                                list.add("WARN" to "Basket is empty. Digital invoice has no items to bill.")
                            } else {
                                selectedItems.forEach { (item, qty) ->
                                    if (qty > item.stock) {
                                        list.add("ERROR" to "Stock Alert: '${item.name}' ordered quantity ($qty) exceeds stock (${item.stock}).")
                                    }
                                }
                                if (taxRate == 0.0) {
                                    list.add("WARN" to "GST Tax is unselected (0%). Verify typical standard tax compliance.")
                                }
                                val sub = selectedItems.map { it.first.price * it.second }.sum()
                                if (sub > 50000.0) {
                                    list.add("WARN" to "High-value invoice detected. Run the client predictor first.")
                                }
                            }
                        } else {
                            val amt = amountStr.toDoubleOrNull()
                            if (amt == null || amt <= 0.0) {
                                list.add("ERROR" to "Invoicing amount is missing or invalid.")
                            } else {
                                if (amt > 50000.0) {
                                    list.add("WARN" to "High-volume ledger. Advise request advance / review late checks.")
                                }
                            }
                        }
                        if (details.trim().isEmpty()) {
                            list.add("WARN" to "Memo is empty. Filling description clarifies client accounts.")
                        }
                        list
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (auditAlerts.any { it.first == "ERROR" }) GlowError.copy(alpha = 0.5f) else ThemeSecondaryAccent.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                        colors = CardDefaults.cardColors(containerColor = ThemeSurfaceSecondary)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("🛡️", fontSize = 12.sp)
                                    Text("AI INVOICE SMART AUDIT", fontSize = 9.sp, fontWeight = FontWeight.Black, color = ThemeSecondaryAccent)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (auditAlerts.any { it.first == "ERROR" }) GlowError.copy(alpha = 0.15f) else if (auditAlerts.any { it.first == "WARN" }) Color.Yellow.copy(alpha = 0.15f) else ThemeSecondaryAccent.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (auditAlerts.any { it.first == "ERROR" }) "DEFECTS FOUND" else if (auditAlerts.any { it.first == "WARN" }) "AUDIT WARNINGS" else "GENUINE / DEFECT-FREE",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (auditAlerts.any { it.first == "ERROR" }) GlowError else if (auditAlerts.any { it.first == "WARN" }) Color.Yellow else ThemeSecondaryAccent
                                    )
                                }
                            }

                            Divider(color = ThemeBorderGlowing.copy(alpha = 0.15f))

                            if (auditAlerts.isEmpty()) {
                                Text("✓ Outstanding correctness confirmed. Mathematical parameters aligned.", fontSize = 9.sp, color = TextSecondary)
                            } else {
                                auditAlerts.forEach { (level, msg) ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (level == "ERROR") "❌" else "⚠️",
                                            fontSize = 9.sp
                                        )
                                        Text(
                                            text = msg,
                                            fontSize = 9.sp,
                                            color = if (level == "ERROR") GlowError else if (level == "WARN") Color.Yellow else TextClassic,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Brief Description / Memo") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        ),
                        placeholder = { Text("E.g. Cash retail purchase / credit account itemization") }
                    )

                    if (hasError) {
                        Text(
                            text = if (itemizedMode) "Add at least one product item to bill." else "Fill amount properly with valid numeric characters.",
                            color = GlowError,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalAmt: Double? = if (itemizedMode) {
                            val computed = selectedItems.map { it.first.price * it.second }.sum() * (1.0 + taxRate)
                            if (selectedItems.isEmpty()) null else computed
                        } else {
                            amountStr.toDoubleOrNull()
                        }

                        if (finalAmt != null && finalAmt > 0.0) {
                            val targetCustomer = customers[selectedCustomerIndex]
                            
                            // Auto-generate details text with itemized recap
                            val generatedDetails = if (itemizedMode) {
                                val itemBreakdown = selectedItems.joinToString(", ") { "${it.first.name} (x${it.second})" }
                                val rawMemo = if (details.isNotBlank()) " | $details" else ""
                                "Items: $itemBreakdown | Tax ${(taxRate * 100).toInt()}%$rawMemo".take(200)
                            } else {
                                details.ifEmpty { if (type == "CREATE") "Ledger Billing" else "Cash Payment Receipt" }
                            }

                            // Trigger real stock updates if itemized
                            if (itemizedMode) {
                                selectedItems.forEach { (prod, qty) ->
                                    val resultingStock = (prod.stock - qty).coerceAtLeast(0)
                                    onUpdateStock(prod, resultingStock)
                                }
                            }

                            onPostInvoice(targetCustomer.id, finalAmt, type, generatedDetails)
                            showPostInvoiceDialog = false
                        } else {
                            hasError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent)
                ) {
                    Text("Post Ledger Slip", color = ThemeBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPostInvoiceDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = ThemeSurfaceSecondary,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Mock Bluetooth Thermal Printer Dialog
    if (showPrintDialog && selectedPrintInvoice != null) {
        val invoice = selectedPrintInvoice!!
        var printingStep by remember { mutableStateOf(0) } // 0: Idle, 1: Scanning, 2: Pairs, 3: Syncing Connection, 4: Printed Success
        var selectedPrinter by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()

        val mockPrinters = listOf(
            "PT-210_BT_89A (Mini 58mm)",
            "XP-58_Printer_E1 (Xprinter POS)",
            "Thermal_Receipt_POS_58 (Shops Standard)"
        )

        AlertDialog(
            onDismissRequest = { showPrintDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("58mm Thermal Bluetooth Print Console", color = TextClassic, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "HARDWARE SUITE LINK",
                        fontSize = 11.sp,
                        color = ThemeSecondaryAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    if (printingStep == 0) {
                        Text("Select local Bluetooth thermal printer to print Invoice #${invoice.id}:", color = TextSecondary, fontSize = 13.sp)
                        mockPrinters.forEach { printer ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                                onClick = {
                                    selectedPrinter = printer
                                    printingStep = 1
                                    scope.launch {
                                        delay(1500) // Simulate scanning
                                        printingStep = 2
                                        delay(1500) // Simulate pairing
                                        printingStep = 3
                                        delay(2000) // Simulate printing data flow
                                        printingStep = 4
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(printer, color = TextClassic, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("PAIRED", color = GlowSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            when (printingStep) {
                                1 -> {
                                    CircularProgressIndicator(color = ThemeSecondaryAccent)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Scanning shop Bluetooth bands...", color = ThemeSecondaryAccent, fontSize = 13.sp)
                                }
                                2 -> {
                                    CircularProgressIndicator(color = ThemePrimaryAccent)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Pairing with $selectedPrinter...", color = ThemePrimaryAccent, fontSize = 13.sp)
                                }
                                3 -> {
                                    CircularProgressIndicator(color = GlowSuccess)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Transmitting 58mm ESC/POS layout...", color = GlowSuccess, fontSize = 13.sp)
                                }
                                4 -> {
                                    Text("🎉", fontSize = 48.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Receipt Printed Successfully!", color = GlowSuccess, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("Printer emitted 58mm physical receipt slip.", color = TextSecondary, fontSize = 12.sp)

                                    // Display actual receipt visual slip! High fidelity design
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White, RoundedCornerShape(4.dp))
                                            .padding(12.dp)
                                            .border(1.dp, Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(4.dp)),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("STORE INVOICE", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                                        Text("================================", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        Text("Cust Name: ${invoice.customerName}", color = Color.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.Start))
                                        Text("Invoice ID: #${invoice.id}", color = Color.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.Start))
                                        Text("Status: ${invoice.status}", color = Color.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.Start))
                                        Text("Type: ${invoice.type}", color = Color.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.Start))
                                        Text("--------------------------------", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("TOTAL:", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                            Text("Rs. ${invoice.amount}", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        }
                                        Text("================================", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        Text("Shukriya! Thanks for buying.", color = Color.Black, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (printingStep == 4) {
                    Button(
                        onClick = { showPrintDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent)
                    ) {
                        Text("Finish", color = ThemeBackground, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                if (printingStep == 0 || printingStep == 4) {
                    TextButton(
                        onClick = { showPrintDialog = false },
                        colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                    ) {
                        Text("Dismiss")
                    }
                }
            },
            containerColor = ThemeSurfaceSecondary,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun CustomerRow(
    customer: Customer,
    followUpDraft: String,
    isDrafting: Boolean,
    latePaymentAdviceMap: Map<String, String>,
    isAnalyzingRisk: String?,
    onGenerateFollowUp: (String, Double, Int, String) -> Unit,
    onPredictRisk: (String, Double, Int) -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedTone by remember { mutableStateOf("Friendly") }
    var overdueDays by remember { mutableStateOf(5) }
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .border(1.dp, if (expanded) ThemePrimaryAccent.copy(alpha = 0.5f) else ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ThemeSecondaryAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = customer.name.take(1).uppercase(Locale.getDefault()),
                            color = ThemeSecondaryAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = customer.name,
                                color = TextClassic,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ThemeSecondaryAccent.copy(alpha = 0.15f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("AI Active", fontSize = 7.sp, color = ThemeSecondaryAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "📱 ${customer.phone}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        if (customer.address.isNotEmpty()) {
                            Text(
                                text = "📍 ${customer.address}",
                                color = ThemePrimaryAccent.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    val balanceColor = if (customer.currentBalance > 0.0) GlowError else GlowSuccess
                    val rawBalance = customer.currentBalance
                    val balanceSignText = if (rawBalance > 0) "Dues (Owes Us)" else if (rawBalance < 0) "Credit Overpay" else "Clear Balance"

                    Text(
                        text = "Rs. %,.2f".format(rawBalance.absoluteValue),
                        color = balanceColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = balanceSignText,
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                    
                    Text(
                        text = if (expanded) "Click to Collapse ▲" else "Click to Expand ▼",
                        fontSize = 8.sp,
                        color = ThemePrimaryAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            if (expanded) {
                Divider(color = ThemeBorderGlowing.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))
                
                Column(
                    modifier = Modifier
                        .background(ThemeSurfaceSecondary)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // --- SUB-WIDGET 1: AI LATE-PAYMENT INTEGRITY ANALYZER ---
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🛡️", fontSize = 13.sp)
                            Text("AI LATE-PAYMENT RISK FORECASTER", fontSize = 10.sp, fontWeight = FontWeight.Black, color = ThemeSecondaryAccent)
                        }
                        Text(
                            text = "Evaluates previous transaction speeds and active ledger dues to predict promptness integrity.",
                            fontSize = 9.sp,
                            color = TextSecondary
                        )

                        val existingAdvice = latePaymentAdviceMap[customer.name]
                        if (existingAdvice != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ThemeSurfacePrimary, RoundedCornerShape(8.dp))
                                    .border(1.dp, ThemePrimaryAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = existingAdvice,
                                    fontSize = 10.sp,
                                    color = TextClassic
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onPredictRisk(customer.name, customer.currentBalance, 3)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ThemeSecondaryAccent),
                            shape = RoundedCornerShape(6.dp),
                            enabled = isAnalyzingRisk != customer.name
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (isAnalyzingRisk == customer.name) {
                                    CircularProgressIndicator(color = ThemeBackground, modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                    Text("EVALUATING INTEGRITY PATHWAYS...", fontSize = 9.sp)
                                } else {
                                    Text("🔮 RUN NEURAL TRUST & LATE-PAYMENT AUDIT", fontSize = 9.sp, color = ThemeBackground)
                                }
                            }
                        }
                    }

                    Divider(color = ThemeBorderGlowing.copy(alpha = 0.15f))

                    // --- SUB-WIDGET 2: MULTI-TONE FOLLOWUP DRAFT COPYWRITER ---
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("✍️", fontSize = 13.sp)
                            Text("AUTOMATED MULTI-TONE REMINDER COPYWRITER", fontSize = 10.sp, fontWeight = FontWeight.Black, color = ThemePrimaryAccent)
                        }
                        Text(
                            text = "Generate professional reminder copy in custom tones based on how overdue outstanding ledger balances are.",
                            fontSize = 9.sp,
                            color = TextSecondary
                        )

                        // Overdue Days and Tone Option Selectors
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Overdue:", fontSize = 9.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                            listOf(5, 15, 30).forEach { days ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (overdueDays == days) ThemePrimaryAccent.copy(alpha = 0.2f) else ThemeSurfacePrimary)
                                        .border(1.dp, if (overdueDays == days) ThemePrimaryAccent else Color.Transparent, RoundedCornerShape(4.dp))
                                        .clickable { overdueDays = days }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("${days}d", fontSize = 8.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Friendly", "Professional", "Urgent").forEach { tone ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedTone == tone) ThemePrimaryAccent.copy(alpha = 0.15f) else ThemeSurfacePrimary)
                                        .border(1.dp, if (selectedTone == tone) ThemePrimaryAccent else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { selectedTone = tone }
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(tone, fontSize = 9.sp, color = TextClassic, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (followUpDraft.isNotEmpty() && followUpDraft.contains(customer.name)) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemeSurfacePrimary, RoundedCornerShape(8.dp))
                                        .border(1.dp, ThemePrimaryAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = followUpDraft,
                                        fontSize = 10.sp,
                                        color = TextClassic,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(followUpDraft))
                                            android.widget.Toast.makeText(context, "Draft Copied to Clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("📋 COPY DRAFT text", fontSize = 9.sp, color = ThemeBackground, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onGenerateFollowUp(customer.name, customer.currentBalance, overdueDays, selectedTone)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent),
                            shape = RoundedCornerShape(6.dp),
                            enabled = !isDrafting
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (isDrafting) {
                                    CircularProgressIndicator(color = ThemeBackground, modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                    Text("COMPOSING COGNITIVE DRAFT...", fontSize = 9.sp)
                                } else {
                                    Text("🤖 COMPOSE REMINDER DRAFT MESSAGE", fontSize = 9.sp, color = ThemeBackground, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        colors = ButtonDefaults.textButtonColors(contentColor = GlowError)
                    ) {
                        Text("🗑️ DELETE CUSTOMER ACCOUNT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceRow(
    invoice: Invoice,
    onCancel: () -> Unit,
    onWhatsApp: () -> Unit,
    onPrint: () -> Unit
) {
    val isCancelled = invoice.status == "CANCELLED"
    val isReversal = invoice.type.endsWith("_REVERSAL")
    
    // Aesthetic Styling changes on status cancelled
    val outlineBorderColor = if (isCancelled) {
        GlowError.copy(alpha = 0.3f)
    } else if (invoice.type == "CREATE") {
        ThemeBorderGlowing.copy(alpha = 0.5f)
    } else {
        GlowSuccess.copy(alpha = 0.4f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, outlineBorderColor, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Invoice ID / Date and status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "TX-$%04d".format(invoice.id),
                        color = if (isReversal) ThemeTertiaryAccent else ThemeSecondaryAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(invoice.date)),
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                // Status Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (isCancelled) GlowError.copy(alpha = 0.15f)
                            else if (invoice.type == "CREATE") ThemePrimaryAccent.copy(alpha = 0.15f)
                            else GlowSuccess.copy(alpha = 0.15f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = invoice.status,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCancelled) GlowError else if (invoice.type == "CREATE") ThemePrimaryAccent else GlowSuccess
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body: Customer name, invoice details note and amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = invoice.customerName,
                        color = TextClassic,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (isCancelled) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text(
                        text = invoice.details,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val amountSign = if (invoice.type == "CREATE" || invoice.type == "DEBIT_REVERSAL") "+" else "-"
                    val amountColor = if (isCancelled) {
                        TextSecondary
                    } else if (invoice.type == "CREATE") {
                        ThemePrimaryAccent
                    } else {
                        GlowSuccess
                    }

                    Text(
                        text = "$amountSign Rs. %,.0f".format(invoice.amount),
                        color = amountColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        textDecoration = if (isCancelled) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text(
                        text = if (invoice.type == "CREATE") "Dues Billed" else if (invoice.type == "PAYMENT") "Payment Recv" else "Dues Reversal",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            // Divider line before interactive share/reversal actions
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ThemeBorderGlowing.copy(alpha = 0.2f))
            )

            // Direct actions (Print Thermal standard POS | Share deep link Whatsapp | Smart Cancel / Revert Dues)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Open mock 58mm POS thermal Print scan dialogue
                OutlinedButton(
                    onClick = onPrint,
                    modifier = Modifier.height(34.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ThemeSecondaryAccent),
                    border = BorderStroke(1.dp, ThemeSecondaryAccent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("Print 58mm", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // WhatsApp deep link intent
                if (!isCancelled) {
                    OutlinedButton(
                        onClick = onWhatsApp,
                        modifier = Modifier.height(34.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GlowSuccess),
                        border = BorderStroke(1.dp, GlowSuccess.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Text("WhatsApp Ledger", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Smart Cancellation / Reverse Revert Dues button
                if (!isCancelled && !isReversal) {
                    TextButton(
                        onClick = onCancel,
                        colors = ButtonDefaults.textButtonColors(contentColor = GlowError),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Cancel Slip", fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                    }
                }
            }
        }
    }
}
