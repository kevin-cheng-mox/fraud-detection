package com.example.demo.dto

import java.time.Instant

data class Transaction(
    val transactionId: String,
    val userId: String,
    val amount: Long,
    val datetime: Instant,
    val location: String
)
