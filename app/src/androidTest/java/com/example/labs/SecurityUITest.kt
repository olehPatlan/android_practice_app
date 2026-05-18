package com.example.labs

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.labs.security.BiometricManager
import com.example.labs.security.BiometricState
import com.example.labs.security.BiometricType
import com.example.labs.ui.screens.LoginScreen
import com.example.labs.ui.screens.WithdrawConfirmationSection
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class SecurityUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createMockBiometricManager(
        isEnabled: Boolean,
        isSupported: BiometricType,
        state: BiometricState = BiometricState.Idle
    ): BiometricManager {
        val mockManager = mockk<BiometricManager>(relaxed = true)
        val stateFlow = MutableStateFlow(state)
        every { mockManager.isEnabledByUser() } returns isEnabled
        every { mockManager.checkAvailability() } returns isSupported
        every { mockManager.authState } returns stateFlow
        return mockManager
    }

    // --- ТЕСТИ ДЛЯ ЕКРАНА ЛОГІНУ ---

    // Кнопка біометрії є, якщо функція увімкнена і підтримується
    @Test
    fun loginScreen_shows_biometric_button_when_enabled_and_supported() {
        val mockManager = createMockBiometricManager(true, BiometricType.SUPPORTED)

        composeTestRule.setContent {
            LoginScreen(biometricManager = mockManager, onLoginSuccess = {})
        }

        composeTestRule.onNodeWithContentDescription("Біометрія").assertExists()
    }

    // Кнопка біометрії відсутня, якщо користувач її вимкнув
    @Test
    fun loginScreen_hides_biometric_button_when_disabled_by_user() {
        val mockManager = createMockBiometricManager(false, BiometricType.SUPPORTED)

        composeTestRule.setContent {
            LoginScreen(biometricManager = mockManager, onLoginSuccess = {})
        }

        composeTestRule.onNodeWithContentDescription("Біометрія").assertDoesNotExist()
    }

    // Кнопка біометрії відсутня, якщо телефон не має сканера
    @Test
    fun loginScreen_hides_biometric_button_when_hardware_not_supported() {
        val mockManager = createMockBiometricManager(true, BiometricType.NONE)

        composeTestRule.setContent {
            LoginScreen(biometricManager = mockManager, onLoginSuccess = {})
        }

        composeTestRule.onNodeWithContentDescription("Біометрія").assertDoesNotExist()
    }

    //З'являється текст помилки при BiometricState.Failed
    @Test
    fun loginScreen_shows_error_text_on_biometric_failure() {
        val mockManager = createMockBiometricManager(true, BiometricType.SUPPORTED, BiometricState.Failed)

        composeTestRule.setContent {
            LoginScreen(biometricManager = mockManager, onLoginSuccess = {})
        }

        composeTestRule.onNodeWithText("Не вдалося розпізнати біометрію. Спробуйте ще раз або введіть пароль.").assertExists()
    }

    // --- ТЕСТИ ДЛЯ БЛОКУ ЗНЯТТЯ КОШТІВ ---

    //Кнопка зняття містить текст "Підтвердити та зняти"
    @Test
    fun withdrawSection_renders_confirm_button() {
        val mockManager = createMockBiometricManager(true, BiometricType.SUPPORTED)

        composeTestRule.setContent {
            WithdrawConfirmationSection(mockManager, "1234", {})
        }

        composeTestRule.onNodeWithText("Підтвердити та зняти").assertExists()
    }

    //Якщо біометрію вимкнено, натискання відкриває діалог пароля
    @Test
    fun withdrawSection_opens_password_dialog_if_biometrics_disabled() {
        val mockManager = createMockBiometricManager(false, BiometricType.SUPPORTED)

        composeTestRule.setContent {
            WithdrawConfirmationSection(mockManager, "1234", {})
        }

        composeTestRule.onNodeWithText("Підтвердити та зняти").performClick()
        composeTestRule.onNodeWithText("Перевірка безпеки").assertExists()
        composeTestRule.onNodeWithText("Введіть ваш майстер-пароль для зняття коштів:").assertExists()
    }

    //Введення неправильного пароля показує помилку
    @Test
    fun withdrawSection_shows_error_on_wrong_password() {
        val mockManager = createMockBiometricManager(false, BiometricType.SUPPORTED)

        composeTestRule.setContent {
            WithdrawConfirmationSection(mockManager, "correctPass", {})
        }

        // Відкриваємо діалог
        composeTestRule.onNodeWithText("Підтвердити та зняти").performClick()
        // Вводимо неправильний пароль
        composeTestRule.onNodeWithText("Майстер-пароль").performTextInput("wrongPass")
        // Тиснемо підтвердити в діалозі
        composeTestRule.onNodeWithText("Підтвердити").performClick()

        // Перевіряємо, що з'явився текст помилки
        composeTestRule.onNodeWithText("Невірний пароль").assertExists()
    }

    //Введення правильного пароля закриває діалог і викликає колбек
    @Test
    fun withdrawSection_calls_callback_on_correct_password() {
        val mockManager = createMockBiometricManager(false, BiometricType.SUPPORTED)
        var isConfirmed = false

        composeTestRule.setContent {
            WithdrawConfirmationSection(mockManager, "correctPass") {
                isConfirmed = true
            }
        }

        composeTestRule.onNodeWithText("Підтвердити та зняти").performClick()
        composeTestRule.onNodeWithText("Майстер-пароль").performTextInput("correctPass")
        composeTestRule.onNodeWithText("Підтвердити").performClick()

        // Діалог має зникнути
        composeTestRule.onNodeWithText("Перевірка безпеки").assertDoesNotExist()
        // Колбек має виконатись
        assert(isConfirmed)
    }

    //Кнопка "Скасувати" закриває діалог пароля
    @Test
    fun withdrawSection_cancels_password_dialog() {
        val mockManager = createMockBiometricManager(false, BiometricType.SUPPORTED)

        composeTestRule.setContent {
            WithdrawConfirmationSection(mockManager, "1234", {})
        }

        composeTestRule.onNodeWithText("Підтвердити та зняти").performClick()
        composeTestRule.onNodeWithText("Перевірка безпеки").assertExists()

        composeTestRule.onNodeWithText("Скасувати").performClick()

        // Перевіряємо, що діалогу більше немає
        composeTestRule.onNodeWithText("Перевірка безпеки").assertDoesNotExist()
    }
}