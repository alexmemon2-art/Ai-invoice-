package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Product
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    products: List<Product>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddProduct: (String, String, Int, Double) -> Unit,
    onUpdateStock: (Product, Int) -> Unit,
    onDeleteProduct: (Product) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeBackground),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ThemePrimaryAccent,
                contentColor = ThemeBackground,
                modifier = Modifier
                    .testTag("add_product_fab")
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Product Icon")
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
                        text = "Inventory Matrix",
                        style = TextStyle(
                            brush = Brush.linearGradient(
                                colors = listOf(ThemePrimaryAccent, ThemeSecondaryAccent)
                            ),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "STORE STOCKS & SKU SPECIFICATIONS",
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
                    Text("📦", fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar with neon border
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inventory_search_input")
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                placeholder = { Text("Filter by Name or SKU...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon", tint = ThemeSecondaryAccent) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextClassic,
                    unfocusedTextColor = TextClassic,
                    focusedContainerColor = ThemeSurfacePrimary,
                    unfocusedContainerColor = ThemeSurfacePrimary,
                    focusedBorderColor = ThemePrimaryAccent,
                    unfocusedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Stock Count catalog list
            if (products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📡", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No products matched query" else "Your stock catalog is empty",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductItemRow(
                            product = product,
                            onUpdateStock = { onUpdateStock(product, it) },
                            onDelete = { onDeleteProduct(product) }
                        )
                    }
                }
            }
        }
    }

    // New Product overlay input Dialog
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var sku by remember { mutableStateOf("") }
        var stockStr by remember { mutableStateOf("") }
        var priceStr by remember { mutableStateOf("") }
        var hasError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    "Register Stock Item",
                    color = TextClassic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Core SKU Specifications",
                        fontSize = 11.sp,
                        color = ThemeSecondaryAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing
                        )
                    )

                    OutlinedTextField(
                        value = sku,
                        onValueChange = { sku = it },
                        label = { Text("SKU Barcode Label") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic,
                            unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent,
                            unfocusedBorderColor = ThemeBorderGlowing
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stockStr,
                            onValueChange = { stockStr = it },
                            label = { Text("Stock Level") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextClassic,
                                unfocusedTextColor = TextClassic,
                                focusedBorderColor = ThemePrimaryAccent,
                                unfocusedBorderColor = ThemeBorderGlowing
                            )
                        )

                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { priceStr = it },
                            label = { Text("Unit Price") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextClassic,
                                unfocusedTextColor = TextClassic,
                                focusedBorderColor = ThemePrimaryAccent,
                                unfocusedBorderColor = ThemeBorderGlowing
                            )
                        )
                    }

                    if (hasError) {
                        Text(
                            text = "Invalid inputs. Double check stock count & decimal price numeric values.",
                            color = GlowError,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val stockVal = stockStr.toIntOrNull()
                        val priceVal = priceStr.toDoubleOrNull()
                        if (name.isNotBlank() && sku.isNotBlank() && stockVal != null && priceVal != null) {
                            onAddProduct(name, sku, stockVal, priceVal)
                            showAddDialog = false
                        } else {
                            hasError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent)
                ) {
                    Text("Register SKU", color = ThemeBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = ThemeSurfaceSecondary,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun ProductItemRow(
    product: Product,
    onUpdateStock: (Int) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    color = TextClassic,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SKU: ${product.sku}",
                    color = ThemeSecondaryAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rs. %,.2f per unit".format(product.price),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }

            // Quick Interactive Stock Adjustment Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Stock Decrement Ticker
                IconButton(
                    onClick = { if (product.stock > 0) onUpdateStock(product.stock - 1) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(ThemeSurfaceSecondary, RoundedCornerShape(8.dp))
                ) {
                    Text(
                        "-",
                        color = ThemePrimaryAccent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Numeric Stock count showing warning coloring
                Text(
                    text = product.stock.toString(),
                    color = if (product.stock < 10) GlowError else GlowSuccess,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.widthIn(min = 28.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                // Stock Increment Ticker
                IconButton(
                    onClick = { onUpdateStock(product.stock + 1) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(ThemeSurfaceSecondary, RoundedCornerShape(8.dp))
                ) {
                    Text(
                        "+",
                        color = ThemePrimaryAccent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Delete button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Icon",
                        tint = GlowError.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
