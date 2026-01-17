package com.example.myapplication

import java.io.Serializable

data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val details: String,
    val imageResId: Int
) : Serializable

