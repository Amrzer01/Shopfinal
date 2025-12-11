package com.ammar.shopapp.app_routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ammar.shopapp.ui.theme.AppBgColor
import com.ammar.shopapp.ui.theme.White

// We define this privately here so it works within this file
// without conflicting with your other files.

@Composable
fun GoalsScreen(
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        {

        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Clipboard Illustration
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    // Background Circle
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .background(Color(0xFFE3F2FD), CircleShape)
                    )

                    // Icon
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Icon",
                        modifier = Modifier.size(80.dp),
                        tint = Color(0xFFFFB74D) // Orange tint
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Arabic Text 1
                Text(
                    text = "لا يوجد أهداف حالياً.",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50), // Green
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Arabic Text 2
                Text(
                    text = "لقد حققت كل الأهداف!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50), // Green
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ================= PREVIEW SECTION =================
@Preview(showBackground = true)
@Composable
fun GoalsScreenPreview() {
    // We create a dummy NavController for the preview
    val navController = rememberNavController()
    GoalsScreen(navController = navController)
}