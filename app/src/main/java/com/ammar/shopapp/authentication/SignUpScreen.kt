package com.ammar.shopapp.authentication

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.ammar.shopapp.AppViewModel
import com.ammar.shopapp.AuthState
import com.ammar.shopapp.Authentication
import com.google.android.gms.location.LocationServices
import java.util.Locale

@Composable
fun SignUpScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    // --- State Variables ---
    var fullName by remember { mutableStateOf("") }
    var placeName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Image State
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // Location State
    var isFetchingLocation by remember { mutableStateOf(false) }

    // --- NEW: Observe Auth State ---
    val authState by appViewModel.authState.observeAsState()

    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Colors
    val BrandColor = Color(0xFF0D47A1)
    val LightGray = Color.Gray
    val Black = Color.Black
    val White = Color.White

    // --- Navigation Logic ---
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Authenticated -> {
                Toast.makeText(context, "تم إنشاء الحساب بنجاح", Toast.LENGTH_SHORT).show()
                // Navigate to Login
                navController.navigate(Authentication.LOGIN_SCREEN) {
                    // هام: يجب أن يتطابق الاسم هنا مع الاسم الموجود في AppNavHost
                    popUpTo(Authentication.SignUp_Screen) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                val message = (authState as AuthState.Error).message
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
            else -> Unit
        }
    }

    // --- Image Picker Launcher ---
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // --- Location Logic ---
    fun fetchLocation() {
        isFetchingLocation = true
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        try {
                            val geocoder = Geocoder(context, Locale("ar"))
                            @Suppress("DEPRECATION")
                            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)

                            if (!addresses.isNullOrEmpty()) {
                                val addressObj = addresses[0]
                                val fullAddress = "${addressObj.locality ?: ""}, ${addressObj.adminArea ?: ""}, ${addressObj.countryName ?: ""}".trim(',').trim()
                                address = fullAddress.ifBlank { "${location.latitude}, ${location.longitude}" }
                            } else {
                                address = "${location.latitude}, ${location.longitude}"
                            }
                        } catch (e: Exception) {
                            address = "${location.latitude}, ${location.longitude}"
                            Toast.makeText(context, "تم استخدام الإحداثيات", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "يرجى تفعيل GPS", Toast.LENGTH_SHORT).show()
                    }
                    isFetchingLocation = false
                }.addOnFailureListener {
                    isFetchingLocation = false
                    Toast.makeText(context, "فشل تحديد الموقع", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: SecurityException) {
            isFetchingLocation = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) fetchLocation()
        else Toast.makeText(context, "يجب منح الصلاحية لاستخدام الموقع", Toast.LENGTH_SHORT).show()
    }

    // --- UI Layout ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "إنشاء حساب جديد",
            color = BrandColor,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        // --- Image Picker UI ---
        Surface(
            modifier = Modifier
                .size(130.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, LightGray, RoundedCornerShape(16.dp))
                .clickable { galleryLauncher.launch("image/*") },
            color = if (imageUri == null) LightGray.copy(alpha = 0.1f) else White
        ) {
            if (imageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "الصورة الشخصية",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "إضافة صورة",
                        tint = LightGray,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "صورة المكان ",
                        color = LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Fields
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("الاسم الكامل") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandColor, unfocusedBorderColor = LightGray,
                focusedLabelColor = BrandColor, unfocusedLabelColor = Black,
                focusedTextColor = Black, unfocusedTextColor = Black
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = placeName,
            onValueChange = { placeName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اسم المكان") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandColor, unfocusedBorderColor = LightGray,
                focusedLabelColor = BrandColor, unfocusedLabelColor = Black,
                focusedTextColor = Black, unfocusedTextColor = Black
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("رقم الهاتف") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandColor, unfocusedBorderColor = LightGray,
                focusedLabelColor = BrandColor, unfocusedLabelColor = Black,
                focusedTextColor = Black, unfocusedTextColor = Black
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Address Field
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("العنوان (الموقع)") },
            placeholder = { Text("اضغط لتحديد الموقع") },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = {
                    if (!isFetchingLocation) {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                            fetchLocation()
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    }
                }) {
                    if (isFetchingLocation) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandColor, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.LocationOn, "Location", tint = BrandColor)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandColor, unfocusedBorderColor = LightGray,
                focusedLabelColor = BrandColor, unfocusedLabelColor = Black,
                focusedTextColor = Black, unfocusedTextColor = Black
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("البريد الإلكتروني") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandColor, unfocusedBorderColor = LightGray,
                focusedLabelColor = BrandColor, unfocusedLabelColor = Black,
                focusedTextColor = Black, unfocusedTextColor = Black
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("كلمة المرور") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandColor, unfocusedBorderColor = LightGray,
                focusedLabelColor = BrandColor, unfocusedLabelColor = Black,
                focusedTextColor = Black, unfocusedTextColor = Black
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("تأكيد كلمة المرور") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandColor, unfocusedBorderColor = LightGray,
                focusedLabelColor = BrandColor, unfocusedLabelColor = Black,
                focusedTextColor = Black, unfocusedTextColor = Black
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(25.dp))

        // --- SUBMIT BUTTON (FIXED LOGIC) ---
        val isLoading = authState is AuthState.Loading

        Button(
            onClick = {
                // 1. التحقق من تطابق كلمات المرور
                if (password != confirmPassword) {
                    Toast.makeText(context, "كلمات المرور غير متطابقة", Toast.LENGTH_SHORT).show()
                }
                // 2. التحقق من أن الحقول ليست فارغة (تم إضافة التحقق من العنوان)
                else if (fullName.isBlank() || email.isBlank() || password.isBlank() || phone.isBlank() || address.isBlank()) {
                    Toast.makeText(context, "يرجى ملء جميع البيانات المطلوبة بما فيها العنوان", Toast.LENGTH_SHORT).show()
                }
                // 3. تنفيذ التسجيل
                else {
                    val finalAddress = if (placeName.isNotBlank()) "$placeName - $address" else address

                    appViewModel.signup(
                        userName = fullName,
                        email = email,
                        password = password,
                        confirm = confirmPassword,
                        phoneNumber = phone,
                        address = finalAddress
                        // ملاحظة: إذا كانت دالة الـ signup في الـ ViewModel تستقبل الصورة، يجب تمرير imageUri هنا
                    )
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandColor,
                disabledContainerColor = BrandColor.copy(alpha = 0.6f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "تسجيل حساب",
                    color = White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        // -----------------------------------

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(onClick = {
            navController.navigate(Authentication.LOGIN_SCREEN) {
                popUpTo(Authentication.LOGIN_SCREEN) { inclusive = true }
            }
        }) {
            Text("هل لديك حساب بالفعل؟ تسجيل الدخول", color = BrandColor)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}