package com.ammar.shopapp.app_routes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ammar.shopapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    // Mock data representing saved favorite items
    // بيانات وهمية للمنتجات المفضلة
    val favoriteImages = remember {
        mutableStateListOf(
            R.drawable.two,
            R.drawable.four,
            R.drawable.five
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {



        HorizontalDivider(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), color = Color(0xFFEEEEEE), thickness = 1.dp)

        // --- Content ---
        if (favoriteImages.isEmpty()) {
            // Empty State (في حالة عدم وجود مفضلة)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color.LightGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("لا توجد منتجات في المفضلة", color = Color.Gray, fontSize = 16.sp)
                }
            }
        } else {
            // List of Favorites
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                itemsIndexed(favoriteImages) { index, imageRes ->
                    val fakeId = (index + 100).toString()

                    Column {
                        FavoriteItemCard(
                            navController = navController,
                            imageRes = imageRes,
                            productId = fakeId,
                            onRemoveClick = {
                                // Logic to remove item from list
                                favoriteImages.removeAt(index)
                            }
                        )

                        // Divider logic same as Home screen
                        if (index < favoriteImages.size - 1) {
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
}

@Composable
fun FavoriteItemCard(
    navController: NavController,
    imageRes: Int,
    productId: String,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp) // Slightly taller to accommodate button comfortably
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
                // Image
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "Product Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp)) // Added clip for cleaner look
                        .background(Color.LightGray)
                )

                // Text Details
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "طاولة خشبية حديثة", // Example Arabic Title
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "أثاث منزلي - خشب بلوط", // Description
                        color = Color.Gray,
                        fontSize = 12.sp,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "150 ج.م",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0D47A1)
                        )


                    }
                }
            }

            // --- Heart Icon (Always Red/Filled in Favorites) ---
            IconButton(
                onClick = onRemoveClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite, // Filled Heart
                    contentDescription = "Remove from favorites",
                    tint = Color.Red // Always Red in this screen
                )
            }
        }
    }
}