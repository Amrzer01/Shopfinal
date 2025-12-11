package com.ammar.shopapp

data class Category(
    var firestoreId: String = "",
    val name: String = "",
    val img: String = "",  // Matches the 'img' field from your Web Dashboard
    val slug: String = "",
    val state: Boolean = true // To filter active categories
)