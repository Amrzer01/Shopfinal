package com.ammar.shopapp.app_routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.material3.CheckboxDefaults.colors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.ammar.shopapp.ui.theme.AppBgColor
import com.ammar.shopapp.ui.theme.Black

val ShopPrimary = Color(0xFF0D47A1)
val ShopTextSecondary = Color.Gray

data class CartItem(
    val id: String,
    val name: String,
    val price: Double,
    val imageUrl: String,
    var quantity: Int,
    val size: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController
) {
    var cartItems by remember {
        mutableStateOf(
            listOf(
                CartItem("1", "حذاء نايكي آير ماكس", 129.99, "https://via.placeholder.com/150/0D47A1/FFFFFF?text=Nike", 1, "42"),
                CartItem("2", "أديداس ألترا بوست", 180.00, "https://via.placeholder.com/150/0D47A1/FFFFFF?text=Adidas", 2, "44"),
                CartItem("3", "قميص بوما الرياضي", 45.00, "https://via.placeholder.com/150/0D47A1/FFFFFF?text=Puma", 1, "متوسط")
            )
        )
    }

    val totalAmount = cartItems.sumOf { it.price * it.quantity }

    Scaffold(
        containerColor = Color.White,

        bottomBar = {
            if (cartItems.isNotEmpty()) {
                CartSummarySection(total = totalAmount)
            }
        }
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("سلتك فارغة", color = ShopTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(cartItems) { item ->
                    CartItemCard(
                        item = item,
                        onAdd = {
                            cartItems = cartItems.map {
                                if (it.id == item.id) it.copy(quantity = it.quantity + 1) else it
                            }
                        },
                        onRemove = {
                            if (item.quantity > 1) {
                                cartItems = cartItems.map {
                                    if (it.id == item.id) it.copy(quantity = it.quantity - 1) else it
                                }
                            } else {
                                cartItems = cartItems.filter { it.id != item.id }
                            }
                        },
                        onDelete = {
                            cartItems = cartItems.filter { it.id != item.id }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    item: CartItem,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onDelete: () -> Unit
) {
    Column {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).background(Color.LightGray)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Outlined.Delete, "حذف", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                        }
                    }

                    Text(text = "المقاس: ${item.size}", fontSize = 12.sp, color = ShopTextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "${String.format("%.2f", item.price)} د.م", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ShopPrimary)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                        ) {
                            IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(text = "${item.quantity}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 4.dp))
                            IconButton(onClick = onAdd, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.Add, "إضافة", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 16.dp).fillMaxWidth(), color = Color(0xFFEEEEEE), thickness = 1.dp)
    }
}

@Composable
fun CartSummarySection(total: Double) {
    Surface(
        color = Color.White,
        shadowElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth(), color = Color(0xFFEEEEEE))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("الإجمالي", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("${String.format("%.2f", total + 5.0)} د.م", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ShopPrimary)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ShopPrimary)
            ) {
                Text("إتمام عملية الشراء", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    CartScreen(navController = rememberNavController())
}