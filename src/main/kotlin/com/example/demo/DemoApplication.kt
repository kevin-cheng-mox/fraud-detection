package com.example.demo

import com.example.demo.dto.Flagged
import com.example.demo.dto.Reason
import com.example.demo.dto.Result
import com.example.demo.dto.Summary
import com.example.demo.dto.Transaction
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.boot.autoconfigure.SpringBootApplication
import java.time.Duration
import java.time.Instant

@SpringBootApplication
class DemoApplication

fun main(args: Array<String>) {
    val result = detectFraud(
        listOf(
            "txn_001,user_123,150,2024-01-15T10:30:00Z,New York",
            "txn_002,user_123,2500,2024-01-15T10:35:00Z,Beijing", // High amount!
            "txn_003,user_456,75,2024-01-15T11:00:00Z,London",
            "txn_004,user_123,50,2024-01-15T10:32:00Z,New York",  // Rapid transaction!
            "txn_005,user_123,200,2024-01-15T10:33:00Z,New York"  // Rapid transaction!
        )
    )
}

fun detectFraud(transactionString: List<String>): Result {
    val transactions = mapToTransaction(transactionString)
    val flaggedList = mutableListOf<Flagged>()

    transactions.forEach {
        val flagged = Flagged(
            transactionId = it.transactionId,
            userId = it.userId,
        )

        if (it.amount > 1000) {
            flagged.addScore(70)
            flagged.addReason(Reason.HIGH_AMOUNT)
        }
        if (isRapidTransaction(it, transactions)) {
            flagged.addScore(60)
            flagged.addReason(Reason.RAPID_TRANSACTIONS)
        }

        if (flagged.riskScore > 50) flaggedList += flagged
    }

    val summary = Summary(
        totalTransactions = transactions.size,
        flaggedCount = flaggedList.size,
        fraudRate = flaggedList.size.toDouble() / transactions.size.toDouble(),
    )

    val result = Result(
        flagged = flaggedList,
        summary = summary
    )
    println(ObjectMapper().writeValueAsString(result))
    return result
}

private fun isRapidTransaction(
    targetTransaction: Transaction,
    transactions: List<Transaction>
): Boolean {
    val count = transactions.count {
        it.datetime <= targetTransaction.datetime + Duration.ofMinutes(5) ||
                it.datetime >= targetTransaction.datetime - Duration.ofMinutes(5)
    }

    return count >= 3
}

private fun mapToTransaction(transactions: List<String>): List<Transaction> {
    return transactions.map {
        val transaction = it.split(",")
        try {
            Transaction(
                transactionId = transaction[0],
                userId = transaction[1],
                amount = transaction[2].toLong(),
                datetime = Instant.parse(transaction[3]),
                location = transaction[4],
            )
        } catch (e: Exception) {
            println("Invalid data: $e")
            throw RuntimeException("Invalid data")
        }
    }
}
