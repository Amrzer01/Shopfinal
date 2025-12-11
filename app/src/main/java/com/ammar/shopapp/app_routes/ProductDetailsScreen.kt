package com.ammar.shopapp.app_routes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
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
import coil.compose.AsyncImage
import com.ammar.shopapp.AppViewModel
import com.ammar.shopapp.R
import com.ammar.shopapp.Recipe
import com.ammar.shopapp.SingleRecipeState
import com.ammar.shopapp.ui.theme.Black

// Colors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    recipeId: String,
    appViewModel: AppViewModel,
    navController: NavController
) {
    LaunchedEffect(recipeId) {
        appViewModel.fetchRecipeById(recipeId)
    }

    val state by appViewModel.singleRecipeState.observeAsState()
    var quantity by remember { mutableIntStateOf(1) }
    val isFavorite = appViewModel.isFavorite(recipeId)

    // --- DUMMY DATA LOGIC IN ARABIC ---
    val displayProduct = if (state is SingleRecipeState.Success) {
        (state as SingleRecipeState.Success).recipe
    } else {
        // Fallback dummy data if API hasn't loaded or fails
        when (recipeId) {
            "1" -> Recipe(
                recipeId,
                "كاميرا كانون احترافية",
                "",
                "كاميرا رقمية بدقة 24 ميجابكسل مع عدسة زوم وتصوير فيديو 4K. مثالية للمصورين المحترفين والهواة.",
                "15000" // Price
            )
            "2" -> Recipe(
                recipeId,
                "سماعات رأس بلوتوث",
                "",
                "سماعات لاسلكية توفر صوتًا نقيًا وعزلًا ممتازًا للضوضاء، مع بطارية تدوم حتى 30 ساعة.",
                "3500"
            )
            "3" -> Recipe(
                recipeId,
                "مجموعة العناية بالبشرة",
                "",
                "مجموعة متكاملة للعناية بالبشرة تحتوي على غسول ومرطب وسيروم مغذي لإشراقة طبيعية.",
                "950"
            )
            "4" -> Recipe(
                recipeId,
                "حذاء رياضي للجري",
                "",
                "حذاء رياضي خفيف الوزن ومريح للغاية، مصمم لامتصاص الصدمات أثناء الجري والتمارين.",
                "2200"
            )
            "5" -> Recipe(
                recipeId,
                "ساعة ذكية برو",
                "",
                "ساعة ذكية تتبع نشاطك البدني، وتقيس نبضات القلب، وتستقبل الإشعارات بتصميم عصري وجذاب.",
                "4500"
            )
            else -> Recipe(
                recipeId,
                "منتج غير متوفر",
                "",
                "جاري تحميل بيانات المنتج...",
                "0"
            )
        }
    }

    val localImageRes = when (recipeId) {
        "1" -> R.drawable.one
        "2" -> R.drawable.two
        "3" -> R.drawable.three
        "4" -> R.drawable.four
        "5" -> R.drawable.five
        else -> null
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("تفاصيل المنتج", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (isFavorite) appViewModel.removeFavorite(displayProduct.firestoreId)
                            else appViewModel.addFavorite(displayProduct)
                        }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "المفضلة",
                            tint = if (isFavorite) Color.Red else Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            BottomCartBar(
                productName = displayProduct.recipe_name,
                unitPrice = displayProduct.calories, // Using calories field as Price
                quantity = quantity,
                onAddToCart = {
                    appViewModel.addToCart(displayProduct)
                    navController.popBackStack()
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(Color.White)
        ) {
            // Product Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                val clipModifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))

                if (localImageRes != null) {
                    Image(
                        painter = painterResource(id = localImageRes),
                        contentDescription = displayProduct.recipe_name,
                        contentScale = ContentScale.Fit,
                        modifier = clipModifier
                    )
                } else {
                    AsyncImage(
                        model = displayProduct.img_src.ifBlank { "https://via.placeholder.com/300" },
                        contentDescription = displayProduct.recipe_name,
                        contentScale = ContentScale.Fit,
                        modifier = clipModifier
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                // Name
                Text(
                    text = displayProduct.recipe_name,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    lineHeight = 34.sp,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Price (Prominent)
                Text(
                    text = "${displayProduct.calories} ج.م",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ShopPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Status
                Text(
                    text = "متوفر في المخزن",
                    color = Color(0xFF388E3C),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Quantity Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "الكمية", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFF5F5F5), RoundedCornerShape(24.dp))
                            .padding(4.dp)
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier.size(40.dp).background(Color.White, CircleShape)
                        ) {
                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = "$quantity",
                            modifier = Modifier.padding(horizontal = 24.dp),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = { quantity++ },
                            modifier = Modifier.size(40.dp).background(ShopPrimary, CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "زيادة", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Description
                Text(text = "الوصف", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = displayProduct.description.ifBlank { "لا يوجد وصف متاح حاليًا لهذا المنتج." },
                    color = ShopTextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

@Composable
fun BottomCartBar(
    productName: String,
    unitPrice: String,
    quantity: Int,
    onAddToCart: () -> Unit
) {
    val priceValue = unitPrice.toDoubleOrNull() ?: 0.0
    val total = priceValue * quantity

    Surface(
        color = Color.White,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Product Name in Bottom Bar (Small)
                Text(
                    text = productName,
                    fontSize = 13.sp,
                    color = ShopTextSecondary,
                    maxLines = 1,
                    fontWeight = FontWeight.Normal
                )
                // Total Price
                Text(
                    text = "${String.format("%.0f", total)} ج.م",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
            }

            Button(
                onClick = onAddToCart,
                colors = ButtonDefaults.buttonColors(containerColor = ShopPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(54.dp)
                    .width(180.dp)
            ) {
                Text(
                    "أضف إلى السلة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}