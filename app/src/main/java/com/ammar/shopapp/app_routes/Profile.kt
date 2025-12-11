package com.ammar.shopapp.app_routes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ammar.shopapp.AppViewModel
import com.ammar.shopapp.AuthState
import com.ammar.shopapp.Authentication
import com.ammar.shopapp.Settings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

// --- COLORS ---
val DarkRed = Color(0xFFB00020)
private val White = Color.White
private val LightGrayBackground = Color(0xFFF5F5F5)

@Composable
fun Profile(
    modifier: Modifier = Modifier,
    navController: NavController,
    appViewModel: AppViewModel? = null
) {
    var notificationsEnabled by remember { mutableStateOf(true) }

    // User Data
    val currentUser = Firebase.auth.currentUser
    val userName = currentUser?.displayName ?: "مستخدم"
    val userEmail = currentUser?.email ?: "User@gmail.com"

    // --- OBSERVING AUTH STATE ---
    val authState = appViewModel?.authState?.observeAsState()

    // --- NAVIGATION LOGIC ---
    LaunchedEffect(authState?.value) {
        // Matches "UnAuthenticated" from your AppViewModel
        if (authState?.value is AuthState.UnAuthenticated) {
            // FIX: Using LOGIN_SCREEN to match your AppNavHost constant
            navController.navigate(Authentication.LOGIN_SCREEN) {
                popUpTo(0) // Clears back stack so user cannot return to profile
            }
        }
    }

    fun getInitials(name: String): String {
        val parts = name.trim().split(" ")
        return when {
            parts.size >= 2 -> "${parts[0].firstOrNull() ?: ""}${parts[1].firstOrNull() ?: ""}"
            parts.size == 1 && parts[0].isNotEmpty() -> "${parts[0].take(2)}"
            else -> "U"
        }.uppercase()
    }

    val initials = getInitials(userName)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
        ) {
            Spacer(Modifier.height(26.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(White)
            ) {
                // 1. HEADER (Image + Name)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(3.dp, White, CircleShape)
                            .background(ShopPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            fontSize = 24.sp,
                            color = White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            text = userName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Text(
                            text = userEmail,
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                // 2. SETTINGS LIST
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            "الإعدادات",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Spacer(Modifier.height(16.dp))

                        // Edit Profile
                        ProfileItem(Icons.Default.Person, "تعديل الملف الشخصي") {
                            navController.navigate(Settings.EDIT_PROFILE_SCREEN)
                        }
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(),
                            color = LightGrayBackground
                        )

                        // Notifications Switch
                        ProfileSwitch(
                            Icons.Default.Notifications,
                            "الإشعارات",
                            notificationsEnabled
                        ) { notificationsEnabled = it }
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(),
                            color = LightGrayBackground
                        )

                        // About App
                        ProfileItem(Icons.Default.Info, "حول التطبيق") {
                            navController.navigate(Settings.ABOUT_US_ROUTE)
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                // 3. LOGOUT BUTTON
                OutlinedButton(
                    onClick = {
                        appViewModel?.signout()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, DarkRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = DarkRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "تسجيل الخروج",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "تسجيل الخروج",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- HELPER COMPOSABLES ---

@Composable
fun ProfileItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, modifier = Modifier.size(24.dp), tint = ShopPrimary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontSize = 16.sp, color = Black, modifier = Modifier.weight(1f))
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            null,
            modifier = Modifier.size(24.dp),
            tint = Color.Gray
        )
    }
}

@Composable
fun ProfileSwitch(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, modifier = Modifier.size(24.dp), tint = ShopPrimary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontSize = 16.sp, color = Black, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = ShopPrimary,
                uncheckedThumbColor = White,
                uncheckedTrackColor = LightGrayBackground
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    val navController = rememberNavController()
    Profile(navController = navController, appViewModel = null)
}