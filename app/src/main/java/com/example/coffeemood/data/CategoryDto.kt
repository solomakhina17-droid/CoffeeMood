package com.example.coffeemood.data

import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(val id: Int, val name: String)