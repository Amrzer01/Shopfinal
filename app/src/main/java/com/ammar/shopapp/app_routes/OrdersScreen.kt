package com.ammar.shopapp.app_routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

// --- Color Definitions (Added to ensure code compiles) ---
val Black = Color.Black

enum class OrderStatus {
    PROCESSING, SHIPPED, DELIVERED, CANCELLED
}

data class Order(
    val id: String,
    val date: String,
    val itemsCount: Int,
    val totalPrice: Double,
    val status: OrderStatus
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    navController: NavController
) {
    val orders = listOf(
        Order("ORD-2521", "اليوم، 10:30 ص", 2, 145.50, OrderStatus.PROCESSING),
        Order("ORD-2520", "أمس", 1, 45.00, OrderStatus.SHIPPED),
        Order("ORD-2499", "1 ديسمبر 2025", 3, 210.00, OrderStatus.DELIVERED),
        Order("ORD-2480", "28 نوفمبر 2025", 1, 120.00, OrderStatus.DELIVERED),
        Order("ORD-2300", "15 أكتوبر 2025", 4, 350.00, OrderStatus.CANCELLED)
    )

    val currentOrders = orders.filter { it.status == OrderStatus.PROCESSING }
    val shippedOrders = orders.filter { it.status == OrderStatus.SHIPPED }
    val lastOrders = orders.filter { it.status == OrderStatus.DELIVERED || it.status == OrderStatus.CANCELLED }

    Scaffold(
        containerColor = Color.White,
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 1. Current Orders Section
            if (currentOrders.isNotEmpty()) {
                item { SectionHeader("الطلبات الحالية") }
                items(currentOrders) { order ->
                    // --- LINKING HAPPENS HERE ---
                    OrderCard(order = order) {
                        navController.navigate("order_details/${order.id}")
                    }
                }
            }

            // 2. Shipped Orders Section
            if (shippedOrders.isNotEmpty()) {
                item { SectionHeader("في الطريق") }
                items(shippedOrders) { order ->
                    OrderCard(order = order) {
                        navController.navigate("order_details/${order.id}")
                    }
                }
            }

            // 3. Last Orders (History) Section
            if (lastOrders.isNotEmpty()) {
                item { SectionHeader("الطلبات السابقة") }
                items(lastOrders) { order ->
                    OrderCard(order = order) {
                        navController.navigate("order_details/${order.id}")
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Black,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun OrderCard(
    order: Order,
    onDetailsClick: () -> Unit // Passed the click event here
) {
    Column {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onDetailsClick() } // Make whole card clickable
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Header: ID and Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "رقم الطلب: ${order.id}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "${String.format("%.2f", order.totalPrice)} ج.م",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ShopPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle: Items and Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${order.itemsCount} منتجات",
                        color = ShopTextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = order.date,
                        color = ShopTextSecondary,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer: Status and Action Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusChip(status = order.status)

                    OutlinedButton(
                        onClick = onDetailsClick, // Link button to the passed function
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("التفاصيل", fontSize = 12.sp, color = Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Black
                        )
                    }
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 0.dp, vertical = 8.dp),
            color = Color(0xFFEEEEEE),
            thickness = 1.dp
        )
    }
}

@Composable
fun StatusChip(status: OrderStatus) {
    val (bgColor, textColor, text) = when (status) {
        OrderStatus.PROCESSING -> Triple(Color(0xFFFFF4E5), Color(0xFFFF9800), "قيد المعالجة")
        OrderStatus.SHIPPED -> Triple(Color(0xFFE3F2FD), Color(0xFF2196F3), "تم الشحن")
        OrderStatus.DELIVERED -> Triple(Color(0xFFE8F5E9), Color(0xFF4CAF50), "تم التوصيل")
        OrderStatus.CANCELLED -> Triple(Color(0xFFFFEBEE), Color(0xFFF44336), "ملغاة")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 0.dp
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrdersScreenPreview() {
    val navController = rememberNavController()
    OrdersScreen(navController = navController)
}