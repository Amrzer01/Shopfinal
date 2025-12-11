package com.ammar.shopapp

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- STATE CLASSES ---
sealed class AuthState {
    data object Authenticated : AuthState()
    data object UnAuthenticated : AuthState()
    data object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class RecipeState {
    data object Loading : RecipeState()
    data class Success(val recipes: List<Recipe>) : RecipeState()
    data class Error(val message: String) : RecipeState()
}

// --- NEW: Category State ---
sealed class CategoryState {
    data object Loading : CategoryState()
    data class Success(val categories: List<Category>) : CategoryState()
    data class Error(val message: String) : CategoryState()
}

sealed class SingleRecipeState {
    data object Loading : SingleRecipeState()
    data class Success(val recipe: Recipe) : SingleRecipeState()
    data class Error(val message: String) : SingleRecipeState()
}

// --- VIEW MODEL ---
class AppViewModel : ViewModel() {
    private val auth: FirebaseAuth = Firebase.auth
    private val db = Firebase.firestore

    // Auth State
    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    // Products (Recipes) State
    private val _recipeState = MutableLiveData<RecipeState>()
    val recipeState: LiveData<RecipeState> = _recipeState

    // --- NEW: Categories State ---
    private val _categoryState = MutableLiveData<CategoryState>()
    val categoryState: LiveData<CategoryState> = _categoryState

    private val _singleRecipeState = MutableLiveData<SingleRecipeState>()
    val singleRecipeState: LiveData<SingleRecipeState> = _singleRecipeState

    // Favorites State
    private val _favoritesState = MutableLiveData<Set<String>>(emptySet())
    val favoritesState: LiveData<Set<String>> = _favoritesState

    // Cart State
    private val _cartItems = MutableLiveData<List<Recipe>>(emptyList())
    val cartItems: LiveData<List<Recipe>> = _cartItems

    // Cart Total Price
    private val _cartTotal = MutableLiveData<Double>(0.0)
    val cartTotal: LiveData<Double> = _cartTotal

    init {
        checkAuthState()
        fetchRecipes()
        fetchCategories() // <--- Fetch Categories on startup
        if (auth.currentUser != null) {
            fetchFavorites()
            fetchCart()
        }
    }

    // ================= CATEGORY LOGIC (NEW) =================

    fun fetchCategories() {
        _categoryState.value = CategoryState.Loading

        // Fetch only where 'state' is true (Published categories)
        db.collection("categories")
            .whereEqualTo("state", true)
            .get()
            .addOnSuccessListener { result ->
                val categories = result.documents.mapNotNull { doc ->
                    try {
                        doc.toObject<Category>()?.apply {
                            if (firestoreId.isBlank()) firestoreId = doc.id
                        }
                    } catch (e: Exception) {
                        Log.e("AppViewModel", "Error parsing category ${doc.id}", e)
                        null
                    }
                }
                _categoryState.value = CategoryState.Success(categories)
            }
            .addOnFailureListener { exception ->
                _categoryState.value = CategoryState.Error(exception.message ?: "Failed to fetch categories")
            }
    }

    // ================= PRODUCT LOGIC =================

    fun fetchRecipes() {
        Log.d("AppViewModel", "Fetching products...")
        _recipeState.value = RecipeState.Loading

        db.collection("products")
            .get()
            .addOnSuccessListener { result ->
                val products = result.documents.mapNotNull { doc ->
                    try {
                        doc.toObject<Recipe>()?.apply {
                            if (firestoreId.isBlank()) firestoreId = doc.id
                        }
                    } catch (e: Exception) {
                        Log.e("AppViewModel", "Error parsing product ${doc.id}", e)
                        null
                    }
                }
                _recipeState.value = RecipeState.Success(products)
            }
            .addOnFailureListener { exception ->
                _recipeState.value = RecipeState.Error(exception.message ?: "Failed to fetch products")
            }
    }

    fun fetchRecipeById(recipeId: String) {
        _singleRecipeState.value = SingleRecipeState.Loading
        db.collection("products")
            .document(recipeId)
            .get()
            .addOnSuccessListener { document ->
                val product = document.toObject<Recipe>()
                if (product != null) {
                    _singleRecipeState.value = SingleRecipeState.Success(product)
                } else {
                    _singleRecipeState.value = SingleRecipeState.Error("Product not found")
                }
            }
            .addOnFailureListener {
                _singleRecipeState.value = SingleRecipeState.Error("Network error")
            }
    }

    // ================= CART LOGIC =================

    fun addToCart(product: Recipe) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("cart")
            .document(product.firestoreId)
            .set(product)
            .addOnSuccessListener {
                Log.d("AppViewModel", "Added to cart: ${product.recipe_name}")
                fetchCart()
            }
    }

    fun removeFromCart(productId: String) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("cart")
            .document(productId)
            .delete()
            .addOnSuccessListener {
                Log.d("AppViewModel", "Removed from cart: $productId")
                fetchCart()
            }
    }

    fun fetchCart() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("cart")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.w("AppViewModel", "Listen failed.", e)
                    return@addSnapshotListener
                }
                val items = snapshot?.toObjects(Recipe::class.java) ?: emptyList()
                _cartItems.value = items

                // Calculate Total
                _cartTotal.value = items.sumOf {
                    it.calories.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 0.0
                }
            }
    }

    // ================= FAVORITES LOGIC =================

    fun addFavorite(recipe: Recipe) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("favorites")
            .document(recipe.firestoreId)
            .set(recipe)
            .addOnSuccessListener { fetchFavorites() }
    }

    fun removeFavorite(recipeId: String) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("favorites")
            .document(recipeId)
            .delete()
            .addOnSuccessListener { fetchFavorites() }
    }

    fun fetchFavorites() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("favorites")
            .addSnapshotListener { snapshot, _ ->
                val favorites = snapshot?.toObjects(Recipe::class.java) ?: emptyList()
                _favoritesState.value = favorites.map { it.firestoreId }.toSet()
            }
    }

    fun isFavorite(recipeId: String): Boolean {
        return _favoritesState.value?.contains(recipeId) == true
    }

    // ================= AUTH LOGIC =================

    fun checkAuthState() {
        _authState.value = if (auth.currentUser != null) AuthState.Authenticated else AuthState.UnAuthenticated
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Fields cannot be empty")
            return
        }

        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authState.value = AuthState.Authenticated
                    fetchFavorites()
                    fetchCart()
                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Login failed")
                }
            }
    }

    fun signup(
        userName: String,
        email: String,
        password: String,
        confirm: String,
        phoneNumber: String,
        address: String // <-- تم إضافة العنوان هنا
    ) {
        if (email.isBlank() || password.isBlank() || userName.isBlank()) {
            _authState.value = AuthState.Error("All fields are required")
            return
        }
        if (password != confirm) {
            _authState.value = AuthState.Error("Passwords do not match")
            return
        }

        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener

                    val profileUpdates = UserProfileChangeRequest.Builder().setDisplayName(userName).build()
                    auth.currentUser?.updateProfile(profileUpdates)

                    val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                    // إعداد البيانات للحفظ في Firestore
                    val userData = hashMapOf(
                        "id" to userId,
                        "name" to userName,
                        "email" to email,
                        "phone" to phoneNumber,
                        "address" to address, // <-- تم إضافة العنوان للحفظ في قاعدة البيانات
                        "role" to "client",
                        "state" to true,
                        "date" to currentDate
                    )

                    db.collection("users").document(userId)
                        .set(userData)
                        .addOnSuccessListener {
                            _authState.value = AuthState.Authenticated
                            fetchFavorites()
                            fetchCart()
                        }
                        .addOnFailureListener { e ->
                            _authState.value = AuthState.Error("Failed to save user data: ${e.message}")
                        }

                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Signup failed")
                }
            }
    }

    fun signout() {
        auth.signOut()
        _authState.value = AuthState.UnAuthenticated
        _cartItems.value = emptyList()
        _favoritesState.value = emptySet()
    }
}