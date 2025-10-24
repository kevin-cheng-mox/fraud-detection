package com.example.demo.dto

data class Flagged(
    val transactionId: String,
    val userId: String,
    var riskScore: Long = 0,
    val reasons: MutableList<Reason> = mutableListOf()
) {
    fun addScore(score: Long) {
        this.riskScore += score
    }

    fun addReason(reason: Reason) {
        this.reasons.add(reason)
    }
}

enum class Reason(
    val value: String
) {
    HIGH_AMOUNT("highAmount"),
    RAPID_TRANSACTIONS("rapidTransactions")
}
