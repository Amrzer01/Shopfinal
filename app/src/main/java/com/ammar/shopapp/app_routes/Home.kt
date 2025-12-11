package com.ammar.shopapp.app_routes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ammar.shopapp.AppViewModel
import com.ammar.shopapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    modifier: Modifier = Modifier,
    appViewModel: AppViewModel? = null,
    navController: NavController
) {
    val categories = listOf("الكل", "أدوات", "كهرباء", "ديكور", "أثاث")
    var selectedCategory by remember { mutableIntStateOf(0) }

    val productImages = listOf(
        R.drawable.one,
        R.drawable.two,
        R.drawable.three,
        R.drawable.four,
        R.drawable.five
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // --- Search Bar ---
        TextField(
            value = "",
            onValueChange = {},
            placeholder = { Text("بحث عن منتج...", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Banner (Ad Image) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ads),
                contentDescription = "Ad Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Categories ---
        ScrollableTabRow(
            selectedTabIndex = selectedCategory,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            contentColor = Color(0xFF0D47A1),
            indicator = {},
            divider = {}
        ) {
            categories.forEachIndexed { index, title ->
                Surface(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clickable(onClick = { selectedCategory = index }),
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedCategory == index) Color(0xFF0D47A1) else Color.White,
                    shadowElevation = 0.dp
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = if (selectedCategory == index) Color.White else Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Products List Header ---
        Text("المنتجات الأكثر مبيعاً", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDivider(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), color = Color(0xFFEEEEEE), thickness = 1.dp)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(0.dp) // إزالة التباعد الافتراضي
        ) {
            itemsIndexed(productImages) { index, imageRes ->
                val fakeId = (index + 1).toString()

                Column {
                    ProductItemCard(navController, imageRes, fakeId)

                    // --- الخط الفاصل بين البطاقات ---
                    if (index < productImages.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
                            color = Color(0xFFEEEEEE),
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItemCard(navController: NavController, imageRes: Int, productId: String) {
    var isFavorite by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable {
                navController.navigate("product_details/$productId")
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "Product Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color.LightGray)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp)
                ) {
                    Text("اسم المنتج", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("وصف المنتج...", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("150 ج.م", fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
                }
            }

            // --- Heart Icon (Top End) ---
            IconButton(
                onClick = { isFavorite = !isFavorite },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color.Red else Color.Gray
                )
            }
        }
    }
}