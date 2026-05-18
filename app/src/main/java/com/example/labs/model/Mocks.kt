package com.example.labs.model

import java.time.LocalDate
import java.time.LocalDateTime

//val mockInvestments = listOf(
//    // Вклали 1200, зараз коштує 1500 (акції виросли)
//    Investment("1", "S&P 500 ETF", 1200.0, 1500.0, "USD", true, LocalDate.of(2023, 5, 12)),
//
//    // Вклали 20000, поточний баланс 20000 (нові облігації)
//    Investment("2", "Військові облігації", 20000.0, 20000.0, "UAH", false, LocalDate.of(2024, 1, 10)),
//
//    // Вклали 45000, зараз 50000 (накапали відсотки за депозитом)
//    Investment("3", "Депозит Mono", 45000.0, 50000.0, "UAH", true, LocalDate.of(2024, 3, 20))
//)
//
//val mockProfile = UserProfile("Олексій", 100000, "USD", true, LocalDate.of(2023, 1, 1))
//
//val mockTransactions = listOf(
//    // Транзакції для "S&P 500 ETF" (investmentId = "1")
//    Transaction("t1", "1", 1000.0, TransactionType.DEPOSIT, LocalDateTime.of(2023, 5, 12, 10, 30)),
//    Transaction("t2", "1", 200.0, TransactionType.DEPOSIT, LocalDateTime.of(2023, 8, 15, 14, 0)),
//    Transaction("t3", "1", 300.0, TransactionType.DIVIDEND, LocalDateTime.of(2026, 1, 10, 9, 0)), // Прибуток
//
//    // Транзакції для "Депозит Mono" (investmentId = "3")
//    Transaction("t4", "3", 45000.0, TransactionType.DEPOSIT, LocalDateTime.of(2024, 3, 20, 11, 15)),
//    Transaction("t5", "3", 5000.0, TransactionType.DIVIDEND, LocalDateTime.of(2026, 3, 20, 12, 0))
//)