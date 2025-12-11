package com.ammar.shopapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch

// --- IMPORTS ---
import com.ammar.shopapp.app_routes.Home
import com.ammar.shopapp.app_routes.Profile
import com.ammar.shopapp.app_routes.CartScreen
import com.ammar.shopapp.app_routes.OrdersScreen
import com.ammar.shopapp.app_routes.GoalsScreen
import com.ammar.shopapp.app_routes.ProductDetailsScreen
import com.ammar.shopapp.app_routes.ContactUsScreen
import com.ammar.shopapp.app_routes.AboutUsScreen
import com.ammar.shopapp.app_routes.FavoritesScreen
import com.ammar.shopapp.app_routes.OrderDetailsScreen // <--- MAKE SURE THIS IS IMPORTED
import com.ammar.shopapp.authentication.LoginScreen
import com.ammar.shopapp.authentication.SignUpScreen
import com.ammar.shopapp.settings.EditProfile
import com.ammar.shopapp.onboardingscreen.DiscoverScreen
import com.ammar.shopapp.ui.theme.AppBgColor

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    appViewModel: AppViewModel
) {
    val navController = rememberNavController()

    // Logic to determine start screen
    val startDestination = OnboardingScreen.DISCOVER_SCREEN

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier
        ) {
            // 1. Onboarding
            composable(OnboardingScreen.DISCOVER_SCREEN) { DiscoverScreen(navController) }

            // 2. Auth
            composable(Authentication.LOGIN_SCREEN) { LoginScreen(navController, appViewModel, modifier) }
            composable(Authentication.SignUp_Screen) { SignUpScreen(navController, appViewModel) }

            // 3. Main App
            composable(Routes.HOME_ROUTE) { RecipeHomeScreen(modifier, navController, appViewModel) }

            // 4. Settings
            composable(Settings.EDIT_PROFILE_SCREEN) { EditProfile(navController = navController) }
            composable(Settings.CONTACT_US_ROUTE) { ContactUsScreen(navController = navController) }
            composable(Settings.ABOUT_US_ROUTE) { AboutUsScreen(navController = navController) }

            // 5. Product Details
            composable(
                route = "product_details/{productId}",
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: "0"
                ProductDetailsScreen(
                    recipeId = productId,
                    appViewModel = appViewModel,
                    navController = navController
                )
            }

            // 6. Order Details (THIS WAS MISSING causing the crash)
            composable(
                route = "order_details/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: "0"
                OrderDetailsScreen(
                    navController = navController,
                    orderId = orderId
                )
            }
        }
    }
}

// ... The rest of your RecipeHomeScreen code remains the same ...
// ... (Drawer, Scaffold, BottomBar, etc.) ...
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeHomeScreen(
    modifier: Modifier,
    navController: NavController,
    appViewModel: AppViewModel
) {
    // Navigation Indices:
    // 0=Home, 1=Cart, 2=Orders, 3=Profile, 4=Goals, 5=Favorites
    var selectedItem by remember { mutableIntStateOf(0) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val isAuthenticated = appViewModel.authState.value == AuthState.Authenticated

    fun onDrawerItemClicked(index: Int) {
        selectedItem = index
        scope.launch { drawerState.close() }
    }

    fun onDrawerLinkClicked(route: String) {
        scope.launch { drawerState.close() }
        navController.navigate(route)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    // Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(Color(0xFF0D47A1)),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            if (isAuthenticated) {
                                Text("مرحباً بك", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            } else {
                                Text("زائر", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Items
                    NavigationDrawerItem(label = { Text("الرئيسية") }, selected = selectedItem == 0, onClick = { onDrawerItemClicked(0) }, icon = { Icon(Icons.Default.Home, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                    NavigationDrawerItem(label = { Text("السلة") }, selected = selectedItem == 1, onClick = { onDrawerItemClicked(1) }, icon = { Icon(Icons.Default.ShoppingCart, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                    NavigationDrawerItem(label = { Text("طلباتي") }, selected = selectedItem == 2, onClick = { onDrawerItemClicked(2) }, icon = { Icon(Icons.Default.List, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                    NavigationDrawerItem(label = { Text("المفضلة") }, selected = selectedItem == 5, onClick = { onDrawerItemClicked(5) }, icon = { Icon(Icons.Default.Favorite, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                    NavigationDrawerItem(label = { Text("أهدافي") }, selected = selectedItem == 4, onClick = { onDrawerItemClicked(4) }, icon = { Icon(Icons.Default.CheckCircle, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                    NavigationDrawerItem(label = { Text("حسابي") }, selected = selectedItem == 3, onClick = { onDrawerItemClicked(3) }, icon = { Icon(Icons.Default.Person, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    NavigationDrawerItem(label = { Text("تواصل معنا") }, selected = false, onClick = { onDrawerLinkClicked(Settings.CONTACT_US_ROUTE) }, icon = { Icon(Icons.Default.Phone, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                    NavigationDrawerItem(label = { Text("معلومات عنا") }, selected = false, onClick = { onDrawerLinkClicked(Settings.ABOUT_US_ROUTE) }, icon = { Icon(Icons.Default.Info, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                }
            }
        ) {
            Scaffold(
                modifier = Modifier.background(AppBgColor),
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = when (selectedItem) {
                                    1 -> "سلة المشتريات"
                                    2 -> "طلباتي"
                                    3 -> "ملفي الشخصي"
                                    4 -> "أهدافي"
                                    5 -> "المفضلة"
                                    else -> "الرئيسية"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, "Menu")
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                        NavigationBarItem(icon = { Icon(Icons.Default.Home, "Home") }, label = { Text("الرئيسية") }, selected = selectedItem == 0, onClick = { selectedItem = 0 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF0D47A1)))
                        NavigationBarItem(icon = { Icon(Icons.Default.ShoppingCart, "Cart") }, label = { Text("السلة") }, selected = selectedItem == 1, onClick = { selectedItem = 1 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF0D47A1)))
                        NavigationBarItem(icon = { Icon(Icons.Default.List, "Orders") }, label = { Text("طلباتي") }, selected = selectedItem == 2, onClick = { selectedItem = 2 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF0D47A1)))
                        NavigationBarItem(icon = { Icon(Icons.Default.Person, "Profile") }, label = { Text("حسابي") }, selected = selectedItem == 3, onClick = { selectedItem = 3 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF0D47A1)))
                    }
                }
            ) { paddingValues ->
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                    when (selectedItem) {
                        0 -> Home(modifier, appViewModel, navController)
                        1 -> CartScreen(navController = navController)
                        2 -> OrdersScreen(navController = navController)
                        3 -> Profile(modifier, navController, appViewModel)
                        4 -> GoalsScreen(navController = navController)
                        5 -> FavoritesScreen(navController = navController)
                    }
                }
            }
        }
    }
}