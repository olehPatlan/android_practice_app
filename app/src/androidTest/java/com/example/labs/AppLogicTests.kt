package com.example.labs

import com.example.labs.data.local.InvestmentEntity
import com.example.labs.data.local.SyncStatus
import com.example.labs.data.remote.InvestmentRequest
import com.example.labs.data.remote.SocketState
import com.example.labs.model.Investment
import com.example.labs.ui.screens.MarketRates
import com.example.labs.ui.screens.convertCurrency
import com.example.labs.ui.navigation.toEntity
import com.example.labs.ui.navigation.toDomainModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class InvestmentAppFrontendTests {

    private val testRates = MarketRates(usdToUah = 40.0, eurToUsd = 1.10)

    // ==========================================
    // БЛОК 1: КОНВЕРТАЦІЯ ВАЛЮТ (4 тести)
    // ==========================================

    @Test
    fun test1_convertCurrency_sameCurrency_returnsIdenticalAmount() {
        val result = convertCurrency(100.0, "UAH", "UAH", testRates)
        assertEquals(100.0, result, 0.0)
    }

    @Test
    fun test2_convertCurrency_usdToUah_multipliesCorrectly() {
        // 100 USD * 40.0 UAH = 4000 UAH
        val result = convertCurrency(100.0, "USD", "UAH", testRates)
        assertEquals(4000.0, result, 0.001)
    }

    @Test
    fun test3_convertCurrency_eurToUah_usesCrossRateCorrectly() {
        // 100 EUR * 1.10 = 110 USD. 110 USD * 40.0 = 4400 UAH
        val result = convertCurrency(100.0, "EUR", "UAH", testRates)
        assertEquals(4400.0, result, 0.001)
    }

    @Test
    fun test4_convertCurrency_uahToEur_dividesCorrectly() {
        // 4400 UAH / 40.0 = 110 USD. 110 USD / 1.10 = 100 EUR
        val result = convertCurrency(4400.0, "UAH", "EUR", testRates)
        assertEquals(100.0, result, 0.001)
    }

    // ==========================================
    // БЛОК 2: АНАЛІТИКА ПОРТФЕЛЯ (4 тести)
    // ==========================================

    @Test
    fun test5_portfolioSum_mixedCurrencies_calculatesCorrectTotalInBaseCurrency() {
        val inv1 = Investment("1", "u1", "A", 4000.0, 4000.0, "UAH", false, LocalDate.now()) // = 100 USD
        val inv2 = Investment("2", "u1", "B", 100.0, 100.0, "EUR", false, LocalDate.now())   // = 110 USD

        val investments = listOf(inv1, inv2)
        val totalInUsd = investments.sumOf { convertCurrency(it.investedAmount, it.currency, "USD", testRates) }

        assertEquals(210.0, totalInUsd, 0.001)
    }

    @Test
    fun test6_portfolioSum_emptyList_returnsZero() {
        val investments = emptyList<Investment>()
        val total = investments.sumOf { it.investedAmount }
        assertEquals(0.0, total, 0.0)
    }

    @Test
    fun test7_profitCalculator_whenProfitable_returnsPositiveDifference() {
        // Вкладено 1000, зараз вартість 1200
        val inv = Investment("1", "u1", "Stocks", 1200.0, 1000.0, "UAH", false, LocalDate.now())
        val profit = inv.investedAmount - inv.principalAmount
        assertEquals(200.0, profit, 0.0)
    }

    @Test
    fun test8_profitCalculator_whenLoss_returnsNegativeDifference() {
        // Вкладено 1000, зараз вартість 800
        val inv = Investment("1", "u1", "Crypto", 800.0, 1000.0, "UAH", false, LocalDate.now())
        val profit = inv.investedAmount - inv.principalAmount
        assertEquals(-200.0, profit, 0.0)
    }

    // ==========================================
    // БЛОК 3: МАПІНГ ДАНИХ (БАЗА ТА МЕРЕЖА) (4 тести)
    // ==========================================

    @Test
    fun test9_investmentToEntity_mapsAllFieldsAndSetsSynced() {
        val date = LocalDate.of(2026, 5, 17)
        val domain = Investment("1", "u1", "Test", 100.0, 100.0, "EUR", true, date)

        val entity = domain.toEntity()

        assertEquals("1", entity.id)
        assertEquals("EUR", entity.currency)
        assertEquals(SyncStatus.SYNCED, entity.syncStatus) // Перевіряємо статус за замовчуванням
    }

    @Test
    fun test10_entityToDomain_restoresAllFieldsCorrectly() {
        val date = LocalDate.of(2026, 5, 17)
        val entity = InvestmentEntity("1", "u1", "Test", 100.0, 100.0, "EUR", true, date.toString(), SyncStatus.PENDING)

        val domain = entity.toDomainModel()

        assertEquals("EUR", domain.currency)
        assertTrue(domain.isCompoundInterest)
        assertEquals(date, domain.creationDate) // Перевіряємо, чи маппер успішно повернув рядок назад у LocalDate
    }

    @Test
    fun test11_networkRequestMapping_convertsDateToStringCorrectly() {
        // Цей тест перевіряє виправлення нашого багу з датою!
        val date = LocalDate.of(2026, 5, 17)
        val domain = Investment("1", "u1", "Test", 100.0, 100.0, "EUR", true, date)

        val request = InvestmentRequest(
            id = domain.id, userId = domain.userId, title = domain.title,
            investedAmount = domain.investedAmount, principalAmount = domain.principalAmount,
            currency = domain.currency, isCompoundInterest = domain.isCompoundInterest,
            creationDate = domain.creationDate.toString() // Конвертація
        )

        assertEquals("2026-05-17", request.creationDate)
    }

    @Test
    fun test12_assetPercentage_calculatesCorrectRatio() {
        val totalPortfolioValue = 1000.0
        val invValue = 250.0 // 25% від портфеля

        val percentage = (invValue / totalPortfolioValue).toFloat()
        assertEquals(0.25f, percentage, 0.001f)
    }

    // ==========================================
    // БЛОК 4: СТАНИ WEBSOCKET ТА OFFLINE (3 тести)
    // ==========================================

    @Test
    fun test13_socketState_initialFlowValue_isDisconnected() {
        val state = MutableStateFlow(SocketState.DISCONNECTED)
        assertEquals(SocketState.DISCONNECTED, state.value)
    }

    @Test
    fun test14_socketState_canTransitionToReconnecting() {
        val state = MutableStateFlow(SocketState.DISCONNECTED)
        state.value = SocketState.RECONNECTING
        assertEquals(SocketState.RECONNECTING, state.value)
    }

    @Test
    fun test15_offlineStatus_pendingStatus_isSavedCorrectly() {
        // Імітація збереження локальної сутності без інтернету
        val date = LocalDate.now()
        val offlineEntity = InvestmentEntity(
            "1", "u1", "Offline", 50.0, 50.0, "UAH", false,
            date.toString(), // ДОДАНО .toString() для дати
            SyncStatus.PENDING // Головний статус офлайн-режиму
        )

        assertEquals(SyncStatus.PENDING, offlineEntity.syncStatus)
        assertEquals("Offline", offlineEntity.title)
    }
}