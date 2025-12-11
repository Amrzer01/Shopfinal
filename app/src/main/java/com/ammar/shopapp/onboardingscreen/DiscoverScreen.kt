package com.ammar.shopapp.onboardingscreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

// Import Routes and OnboardingScreen to use the correct navigation paths
import com.ammar.shopapp.Routes
import com.ammar.shopapp.OnboardingScreen
import com.ammar.shopapp.R
import com.ammar.shopapp.ui.theme.White

// تعريف الألوان المستخدمة محليًا
private val BrandOrange = Color(0xFFFF6B35)
private val BrandBlue = Color(0xFF0D47A1)

@Composable
fun DiscoverScreen(navController: NavController, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.intro),
            contentDescription = "أشخاص سعداء",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 128.dp)
                .aspectRatio(4f / 3f)
        )
        Text(
            // النص التجاري الجديد 1
            text = "اكتشف عالم التسوق بين يديك",
            modifier = Modifier
                .padding(top = 16.dp),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF333333),
            textAlign = TextAlign.Center
        )
        Text(
            // النص التجاري الجديد 2
            text = "تصفح آلاف المنتجات، احصل على عروض حصرية، واستمتع بتجربة شراء سريعة وآمنة تصلك أينما كنت.",
            modifier = Modifier
                .padding(top = 16.dp),
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            maxLines = 3,
            minLines = 3
        )
        Spacer(modifier = Modifier.weight(2f))

        Button(
            onClick = {
                // UPDATE: Navigate directly to Home and clear Onboarding from backstack
                navController.navigate(Routes.HOME_ROUTE) {
                    popUpTo(OnboardingScreen.DISCOVER_SCREEN) { inclusive = true }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandBlue,
                contentColor = White
            )
        ) {
            Text(
                text = "ابدأ التسوق الآن",
                modifier = Modifier.padding(vertical = 8.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DiscoverScreenPreview() {
    DiscoverScreen(rememberNavController())
}