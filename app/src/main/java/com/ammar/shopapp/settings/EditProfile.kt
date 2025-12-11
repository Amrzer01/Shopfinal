package com.ammar.shopapp.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ammar.shopapp.R
import com.google.firebase.Firebase
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth

// Defining colors based on your Login Screen
val BrandColor = Color(0xFF0D47A1)
private val Black = Color.Black
private val White = Color.White
private val LightGray = Color.Gray

@Composable
fun EditProfile(
    modifier: Modifier = Modifier,
    navController: NavController
) {
    val context = LocalContext.current
    val currentUser = Firebase.auth.currentUser
    val userEmail = currentUser?.email ?: ""
    val initialName = currentUser?.displayName ?: ""

    var userName by remember { mutableStateOf(initialName) }
    var isLoading by remember { mutableStateOf(false) }

    // Helper to get initials
    fun getInitials(name: String): String {
        val parts = name.trim().split(" ")
        return when {
            parts.size >= 2 -> "${parts[0].firstOrNull()?.uppercaseChar() ?: ""}${parts[1].firstOrNull()?.uppercaseChar() ?: ""}"
            parts.size == 1 && parts[0].length >= 2 -> "${parts[0][0].uppercaseChar()}${parts[0][1].uppercaseChar()}"
            parts.size == 1 && parts[0].length == 1 -> "${parts[0][0].uppercaseChar()}"
            else -> "U"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar Area (Back button + Title)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = { navController.popBackStack() }
            ) {
                // Assuming you have an arrow_back or similar.
                // Since layout direction might be RTL for Arabic, ensure the icon is correct.
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.arrow_back),
                    contentDescription = "رجوع",
                    tint = BrandColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "تعديل الملف الشخصي",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColor
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Profile Avatar (Styled like the Logo in Login, but circular)
        Box(
            modifier = modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(BrandColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = getInitials(userName.ifEmpty { "U" }),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Name Input Field
        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text("الاسم") },
            leadingIcon = {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.person),
                    contentDescription = null
                )
            },
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Black,
                unfocusedTextColor = Black,
                cursorColor = BrandColor,
                focusedBorderColor = BrandColor,
                unfocusedBorderColor = LightGray,
                focusedLeadingIconColor = BrandColor,
                unfocusedLeadingIconColor = LightGray,
                focusedLabelColor = BrandColor,
                unfocusedLabelColor = LightGray
            ),
            singleLine = true,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email (Read-only)
        OutlinedTextField(
            value = userEmail,
            onValueChange = { },
            label = { Text("البريد الإلكتروني") },
            leadingIcon = {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.baseline_email_24),
                    contentDescription = null
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Gray,
                disabledBorderColor = LightGray.copy(alpha = 0.5f),
                disabledLeadingIconColor = Color.Gray,
                disabledLabelColor = Color.Gray
            ),
            singleLine = true,
            enabled = false
        )

        Spacer(modifier = Modifier.weight(1f))

        // Save Button
        Button(
            onClick = {
                if (userName.isBlank()) {
                    Toast.makeText(context, "لا يمكن أن يكون الاسم فارغاً", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                isLoading = true
                val user = Firebase.auth.currentUser
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(userName.trim())
                    .build()

                user?.updateProfile(profileUpdates)
                    ?.addOnCompleteListener { task ->
                        isLoading = false
                        if (task.isSuccessful) {
                            Toast.makeText(context, "تم تحديث الملف الشخصي بنجاح", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        } else {
                            Toast.makeText(
                                context,
                                "فشل التحديث: ${task.exception?.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandColor
            ),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = White,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = "حفظ التغييرات",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cancel Button
        TextButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(
                text = "إلغاء",
                fontSize = 16.sp,
                color = LightGray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditProfilePreview() {
    EditProfile(navController = rememberNavController())
}