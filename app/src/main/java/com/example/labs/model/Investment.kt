package com.example.labs.model

import java.time.LocalDate

data class Investment(
    val id: String,
    val title: String,
    val userId: String,
    val investedAmount: Double,
    val principalAmount: Double,
    val currency: String,
    val isCompoundInterest: Boolean,
    val creationDate: LocalDate
) {
    /**
     * Докупівля інвестицій.
     * Збільшує як суму вкладених коштів, так і поточний баланс.
     */
    fun addFunds(amountToAdd: Double): Investment {
        require(amountToAdd > 0) { "Сума поповнення має бути більшою за нуль" }
        return this.copy(
            investedAmount = this.investedAmount + amountToAdd,
            principalAmount = this.principalAmount + amountToAdd
        )
    }
}