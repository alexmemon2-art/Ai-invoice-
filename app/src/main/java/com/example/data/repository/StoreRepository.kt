package com.example.data.repository

import com.example.data.db.StoreDao
import com.example.data.models.Product
import com.example.data.models.Customer
import com.example.data.models.Invoice
import com.example.data.models.Expense
import com.example.data.models.Estimate
import com.example.data.models.Order
import com.example.data.models.Reminder
import com.example.data.models.UserAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class StoreRepository(private val storeDao: StoreDao) {

    val allProducts: Flow<List<Product>> = storeDao.getAllProducts()
    val allCustomers: Flow<List<Customer>> = storeDao.getAllCustomers()
    val allInvoices: Flow<List<Invoice>> = storeDao.getAllInvoices()
    val allExpenses: Flow<List<Expense>> = storeDao.getAllExpenses()
    val allEstimates: Flow<List<Estimate>> = storeDao.getAllEstimates()
    val allOrders: Flow<List<Order>> = storeDao.getAllOrders()
    val allReminders: Flow<List<Reminder>> = storeDao.getAllReminders()

    // --- User Accounts ---
    suspend fun getUserByUsername(username: String): UserAccount? = withContext(Dispatchers.IO) {
        storeDao.getUserByUsername(username)
    }

    suspend fun getUserByEmail(email: String): UserAccount? = withContext(Dispatchers.IO) {
        storeDao.getUserByEmail(email)
    }

    suspend fun insertUserAccount(account: UserAccount) = withContext(Dispatchers.IO) {
        storeDao.insertUserAccount(account)
    }

    suspend fun updateUserAccount(account: UserAccount) = withContext(Dispatchers.IO) {
        storeDao.updateUserAccount(account)
    }

    // --- Orders ---
    suspend fun insertOrder(order: Order) = withContext(Dispatchers.IO) {
        storeDao.insertOrder(order)
    }

    suspend fun updateOrder(order: Order) = withContext(Dispatchers.IO) {
        storeDao.updateOrder(order)
    }

    suspend fun deleteOrder(order: Order) = withContext(Dispatchers.IO) {
        storeDao.deleteOrder(order)
    }

    // --- Reminders ---
    suspend fun insertReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        storeDao.insertReminder(reminder)
    }

    suspend fun updateReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        storeDao.updateReminder(reminder)
    }

    suspend fun deleteReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        storeDao.deleteReminder(reminder)
    }

    suspend fun insertExpense(expense: Expense) = withContext(Dispatchers.IO) {
        storeDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) = withContext(Dispatchers.IO) {
        storeDao.deleteExpense(expense)
    }

    suspend fun insertEstimate(estimate: Estimate) = withContext(Dispatchers.IO) {
        storeDao.insertEstimate(estimate)
    }

    suspend fun updateEstimate(estimate: Estimate) = withContext(Dispatchers.IO) {
        storeDao.updateEstimate(estimate)
    }

    suspend fun deleteEstimate(estimate: Estimate) = withContext(Dispatchers.IO) {
        storeDao.deleteEstimate(estimate)
    }

    suspend fun getEstimateById(id: Int): Estimate? = withContext(Dispatchers.IO) {
        storeDao.getEstimateById(id)
    }

    fun searchProducts(query: String): Flow<List<Product>> = storeDao.searchProducts(query)

    suspend fun getProductBySku(sku: String): Product? = withContext(Dispatchers.IO) {
        storeDao.getProductBySku(sku)
    }

    suspend fun insertProduct(product: Product) = withContext(Dispatchers.IO) {
        storeDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) = withContext(Dispatchers.IO) {
        storeDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) = withContext(Dispatchers.IO) {
        storeDao.deleteProduct(product)
    }

    suspend fun insertCustomer(customer: Customer) = withContext(Dispatchers.IO) {
        storeDao.insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: Customer) = withContext(Dispatchers.IO) {
        storeDao.updateCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) = withContext(Dispatchers.IO) {
        storeDao.deleteCustomer(customer)
    }

    suspend fun getCustomerById(id: Int): Customer? = withContext(Dispatchers.IO) {
        storeDao.getCustomerById(id)
    }

    suspend fun getCustomerByName(name: String): Customer? = withContext(Dispatchers.IO) {
        storeDao.getCustomerByName(name)
    }

    /**
     * Inserts an invoice and automatically updates the customer's balance.
     * Balance Adjustment Rules:
     * - CREATE (Invoice Generated / Debit): Customer's balance increases.
     * - PAYMENT (Received payment / Credit): Customer's balance decreases.
     */
    suspend fun createInvoice(invoice: Invoice): Long = withContext(Dispatchers.IO) {
        val invoiceId = storeDao.insertInvoice(invoice)
        
        // Update Customer Balance
        val customer = storeDao.getCustomerById(invoice.customerId)
        if (customer != null) {
            val balanceDelta = if (invoice.type == "CREATE") {
                invoice.amount
            } else {
                -invoice.amount
            }
            val updatedCustomer = customer.copy(
                currentBalance = customer.currentBalance + balanceDelta
            )
            storeDao.updateCustomer(updatedCustomer)
        }
        invoiceId
    }

    /**
     * Smart Cancellation:
     * When an invoice is cancelled, its status changes to CANCELLED, Its amount is reversed from the
     * customer's balance (subtracted/added back), and we log a reversal trace.
     */
    suspend fun cancelInvoice(invoiceId: Int): Boolean = withContext(Dispatchers.IO) {
        val invoice = storeDao.getInvoiceById(invoiceId) ?: return@withContext false
        
        if (invoice.status == "CANCELLED") {
            return@withContext false // Already cancelled
        }

        // 1. Mark invoice as cancelled
        val cancelledInvoice = invoice.copy(status = "CANCELLED")
        storeDao.updateInvoice(cancelledInvoice)

        // 2. Reverse customer balance
        val customer = storeDao.getCustomerById(invoice.customerId)
        if (customer != null) {
            // Reversal means we negate the initial effect
            val reversalDelta = if (invoice.type == "CREATE") {
                -invoice.amount // Subtract back
            } else {
                invoice.amount // Add back
            }
            val updatedCustomer = customer.copy(
                currentBalance = customer.currentBalance + reversalDelta
            )
            storeDao.updateCustomer(updatedCustomer)
        }

        // 3. Write a correction log invoice
        storeDao.insertInvoice(Invoice(
            customerId = invoice.customerId,
            customerName = invoice.customerName,
            amount = invoice.amount,
            type = if (invoice.type == "CREATE") "PAYMENT_REVERSAL" else "DEBIT_REVERSAL",
            status = "ACTIVE",
            details = "Automatic reversal of Invoice #${invoice.id} (${invoice.details})"
        ))

        true
    }
}
