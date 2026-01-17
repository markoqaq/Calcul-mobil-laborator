package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences

object ProductManager {
    private const val PREFS_NAME = "ProductPreferences"
    private const val DETAILS_PREFIX = "product_details_"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveProductDetails(productId: Int, details: String) {
        prefs.edit().putString("$DETAILS_PREFIX$productId", details).apply()
    }

    fun getProductDetails(productId: Int, defaultDetails: String): String {
        return prefs.getString("$DETAILS_PREFIX$productId", defaultDetails) ?: defaultDetails
    }

    fun getProducts(): List<Product> {
        return listOf(
            Product(
                id = 1,
                name = "Laptop Dell XPS 15",
                price = 6499.99,
                details = getProductDetails(1, "Laptop performant cu procesor Intel Core i7, 16GB RAM, SSD 512GB, ecran 15.6\" Full HD"),
                imageResId = R.drawable.dell
            ),
            Product(
                id = 2,
                name = "Smartphone Samsung Galaxy S23",
                price = 4299.99,
                details = getProductDetails(2, "Telefon flagship cu cameră de 50MP, ecran AMOLED 6.1\", 8GB RAM, 256GB stocare"),
                imageResId = R.drawable.s23
            ),
            Product(
                id = 3,
                name = "Tabletă iPad Air",
                price = 3499.99,
                details = getProductDetails(3, "Tabletă Apple cu ecran Retina 10.9\", chip M1, 64GB, compatibilă cu Apple Pencil"),
                imageResId = R.drawable.ipad_air
            ),
            Product(
                id = 4,
                name = "Căști Sony WH-1000XM5",
                price = 1499.99,
                details = getProductDetails(4, "Căști wireless cu noise cancelling premium, autonomie 30 ore, sunet Hi-Res"),
                imageResId = R.drawable.sony_wh
            ),
            Product(
                id = 5,
                name = "Smartwatch Apple Watch Series 9",
                price = 2199.99,
                details = getProductDetails(5, "Ceas inteligent cu GPS, monitorizare sănătate, ecran Always-On Retina, rezistent la apă"),
                imageResId = R.drawable.apple_watch
            )
        )
    }
}

