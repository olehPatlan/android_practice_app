package com.example.labs.model

import java.time.LocalDateTime

/**
 * Перелік типів транзакцій.
 */
enum class TransactionType {
    DEPOSIT,    // Поповнення (вкладення коштів)
    WITHDRAWAL, // Зняття коштів
    DIVIDEND    // Нарахування відсотків або дивідендів
}

/**
 * Представляє єдину операцію зі зміни балансу інвестиції.
 */
data class Transaction(
    val id: String,                 // Рядок: унікальний ідентифікатор транзакції
    val investmentId: String,       // Рядок: зв'язок з конкретною інвестицією (Foreign Key)
    val amount: Double,             // Число: сума операції
    val type: TransactionType,      // Enum: тип операції
    val date: LocalDateTime         // Дата/Час: коли відбулася операція
)