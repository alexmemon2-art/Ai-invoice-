package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.models.Product
import com.example.data.models.Customer
import com.example.data.models.Invoice
import com.example.data.models.Expense
import com.example.data.models.Estimate
import com.example.data.models.Order
import com.example.data.models.Reminder
import com.example.data.models.UserAccount
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Product::class, Customer::class, Invoice::class, Expense::class, Estimate::class, Order::class, Reminder::class, UserAccount::class], version = 3, exportSchema = false)
abstract class StoreDatabase : RoomDatabase() {

    abstract fun storeDao(): StoreDao

    companion object {
        @Volatile
        private var INSTANCE: StoreDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): StoreDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StoreDatabase::class.java,
                    "store_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(StoreDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class StoreDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.storeDao())
                }
            }
        }

        suspend fun populateDatabase(dao: StoreDao) {
            // Seed base products
            dao.insertProduct(Product(name = "Premium Gold Watch", sku = "SKU-GW-001", stock = 12, price = 15000.0))
            dao.insertProduct(Product(name = "Leather Messenger Bag", sku = "SKU-LB-002", stock = 20, price = 4500.0))
            dao.insertProduct(Product(name = "Wireless ANC Headphones", sku = "SKU-WH-003", stock = 5, price = 8500.0))
            dao.insertProduct(Product(name = "Organic Green Tea Box", sku = "SKU-GT-004", stock = 50, price = 650.0))
            dao.insertProduct(Product(name = "Mechanical Keyboard Blue", sku = "SKU-MK-005", stock = 8, price = 12000.0))
            dao.insertProduct(Product(name = "Matte Black Coffee Mug", sku = "SKU-CM-006", stock = 30, price = 1200.0))

            // Seed Customers with starting balances
            val aliId = dao.insertCustomer(Customer(name = "Ali Khan", phone = "03001234567", currentBalance = 3500.0))
            val bilalId = dao.insertCustomer(Customer(name = "Bilal Ahmed", phone = "03129876543", currentBalance = -1500.0)) 
            val hamzaId = dao.insertCustomer(Customer(name = "Hamza Yousuf", phone = "03214567890", currentBalance = 8000.0))
            val fatimaId = dao.insertCustomer(Customer(name = "Fatima Shah", phone = "03332221100", currentBalance = 0.0))

            // Seed initial invoices (transactions) matching their ledger balances
            dao.insertInvoice(Invoice(
                customerId = aliId.toInt(),
                customerName = "Ali Khan",
                amount = 3500.0,
                type = "CREATE",
                status = "ACTIVE",
                details = "Invoice generated for Wireless ANC Headphones"
            ))

            dao.insertInvoice(Invoice(
                customerId = hamzaId.toInt(),
                customerName = "Hamza Yousuf",
                amount = 10000.0,
                type = "CREATE",
                status = "ACTIVE",
                details = "Invoice for Leather Bag & Gold Watch"
            ))
            dao.insertInvoice(Invoice(
                customerId = hamzaId.toInt(),
                customerName = "Hamza Yousuf",
                amount = 2000.0,
                type = "PAYMENT",
                status = "ACTIVE",
                details = "Partial Cash Payment received"
            ))

            dao.insertInvoice(Invoice(
                customerId = bilalId.toInt(),
                customerName = "Bilal Ahmed",
                amount = 1500.0,
                type = "PAYMENT",
                status = "ACTIVE",
                details = "Advance deposit payment"
            ))

            // Seed Initial Orders
            dao.insertOrder(Order(
                customerName = "Ali Khan",
                itemsSummary = "2x Premium Gold Watch",
                amount = 30000.0,
                status = "PROCESSING"
            ))
            dao.insertOrder(Order(
                customerName = "Fatima Shah",
                itemsSummary = "1x Mechanical Keyboard Blue",
                amount = 12000.0,
                status = "PENDING"
            ))
            dao.insertOrder(Order(
                customerName = "Bilal Ahmed",
                itemsSummary = "1x Leather Messenger Bag",
                amount = 4500.0,
                status = "DELIVERED"
            ))

            // Seed Daily Reminders (Daily Schedule)
            dao.insertReminder(Reminder(
                title = "Recalculate monthly tax statements",
                reminderTime = "09:30 AM",
                isCompleted = false
            ))
            dao.insertReminder(Reminder(
                title = "Deliver wholesale box of blue keyboards to main airport store",
                reminderTime = "02:00 PM",
                isCompleted = true
            ))
            dao.insertReminder(Reminder(
                title = "Follow up with Ali Khan on outstanding Rs. 3,500 dues",
                reminderTime = "05:15 PM",
                isCompleted = false
            ))

            // Seed a default admin account
            dao.insertUserAccount(UserAccount(
                username = "admin",
                email = "admin@ledger.io",
                passwordSecret = "admin123",
                businessName = "AI Quantum Invoice corp.",
                businessAddress = "Level-99 Hyperion Towers, Sector Neo-7",
                logoPresetIndex = 1
            ))
        }
    }
}
