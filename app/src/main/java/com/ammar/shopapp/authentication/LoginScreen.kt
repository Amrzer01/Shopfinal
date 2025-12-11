package com.ammar.shopapp.authentication

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ammar.shopapp.AppViewModel
import com.ammar.shopapp.AuthState
import com.ammar.shopapp.Authentication
import com.ammar.shopapp.R
import com.ammar.shopapp.Routes

val BrandColor = Color(0xFF0D47A1)
private val Black = Color.Black
private val White = Color.White
val LightGray = Color.Gray

@Composable
fun LoginScreen(
    navController: NavController,
    appViewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val authState = appViewModel.authState.observeAsState()

    LaunchedEffect(authState.value) {
        when (authState.value) {
            is AuthState.Authenticated ->
                navController.navigate(Routes.HOME_ROUTE) { popUpTo(0) }

            is AuthState.Error ->
                Toast.makeText(
                    context,
                    (authState.value as AuthState.Error).message,
                    Toast.LENGTH_SHORT
                ).show()

            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // --- التعديل: إضافة زر الرجوع في الأعلى ---
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart // محاذاة لليمين في حالة RTL
        ) {
            IconButton(onClick = { navController.navigate(Routes.HOME_ROUTE) }) {
                Icon(
                    // نستخدم ArrowForward لأنه في العربي (RTL) الرجوع يشير لليمين
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "رجوع للرئيسية",
                    tint = BrandColor
                )
            }
        }
        // ----------------------------------------

        Spacer(Modifier.weight(1f))

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(R.drawable.playstorecon),
                contentDescription = null,
                modifier = Modifier.size(120.dp)
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = "تسجيل الدخول",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColor,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("البريد الإلكتروني") },
                shape = RoundedCornerShape(14.dp),
                leadingIcon = {
                    Image(
                        imageVector = ImageVector.vectorResource(R.drawable.baseline_email_24),
                        contentDescription = null
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    cursorColor = BrandColor,
                    focusedBorderColor = BrandColor,
                    unfocusedBorderColor = LightGray,
                    focusedLeadingIconColor = BrandColor,
                    unfocusedLeadingIconColor = LightGray
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                shape = RoundedCornerShape(14.dp),
                value = password,
                onValueChange = { password = it },
                label = { Text("كلمة المرور") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Image(
                        imageVector = ImageVector.vectorResource(R.drawable.baseline_lock_24),
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Image(
                            imageVector = if (passwordVisible)
                                ImageVector.vectorResource(R.drawable.visibility)
                            else
                                ImageVector.vectorResource(R.drawable.visibility_off),
                            contentDescription = null
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    cursorColor = BrandColor,
                    focusedBorderColor = BrandColor,
                    unfocusedBorderColor = LightGray,
                    focusedLeadingIconColor = BrandColor,
                    unfocusedLeadingIconColor = LightGray
                )
            )

            Spacer(Modifier.height(10.dp))

            TextButton(
                onClick = { appViewModel.resetPassword(email, context) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = "هل نسيت كلمة المرور؟",
                    color = BrandColor,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    appViewModel.login(email, password)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(BrandColor)
            ) {
                Text(
                    text = "تسجيل الدخول",
                    fontSize = 18.sp,
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ليس لديك حساب؟ ", fontSize = 14.sp)
            TextButton(onClick = {
                navController.navigate(Authentication.SignUp_Screen)
            }) {
                Text(
                    text = "إنشاء حساب جديد",
                    color = BrandColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun AppViewModel.resetPassword(
    email: String,
    context: Context
) {
    Toast.makeText(context, "إرسال رابط إعادة تعيين إلى $email", Toast.LENGTH_SHORT).show()
}