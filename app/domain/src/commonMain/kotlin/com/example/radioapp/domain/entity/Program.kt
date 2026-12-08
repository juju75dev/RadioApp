package com.example.radioapp.domain.entity

data class Program(
    val title: String,
    val elapsedMillis: Long? = null,
    val endsInMillis: Long? = null,
)
