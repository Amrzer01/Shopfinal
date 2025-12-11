package com.ammar.shopapp

// This file holds ALL your navigation paths so every screen can see them.

object OnboardingScreen {
    const val DISCOVER_SCREEN = "discover"
}

object Authentication {
    const val SignUp_Screen = "sign up"
    const val LOGIN_SCREEN = "login"
}

object Settings {
    const val EDIT_PROFILE_SCREEN = "edit_profile"
    const val HELP_SUPPORT_ROUTE = "help_support"
    const val PRIVACY_SECURITY_ROUTE = "privacy_security"
    const val CONTACT_US_ROUTE = "contact_us"
    const val ABOUT_US_ROUTE = "about_us"
}

object Routes {
    const val HOME_ROUTE = "Home"
}

object RecipeNavigation {
    const val RECIPE_ROUTE = "recipe"
    const val RECIPE_ID_KEY = "recipeId"
    const val RECIPE_ROUTE_WITH_ARGS = "$RECIPE_ROUTE/{$RECIPE_ID_KEY}"
    fun recipeRoute(recipeId: String): String {
        return "$RECIPE_ROUTE/$recipeId"
    }
}