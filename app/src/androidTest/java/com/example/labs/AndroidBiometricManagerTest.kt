package com.example.labs

import android.content.Context
import android.content.SharedPreferences
import androidx.fragment.app.FragmentActivity
import com.example.labs.security.AndroidBiometricManager
import com.example.labs.security.BiometricState
import com.example.labs.security.BiometricType
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AndroidBiometricManagerTest {

    private lateinit var manager: AndroidBiometricManager
    private lateinit var mockActivity: FragmentActivity
    private lateinit var mockPrefs: SharedPreferences
    private lateinit var mockEditor: SharedPreferences.Editor

    @Before
    fun setup() {
        mockActivity = mockk(relaxed = true)
        mockPrefs = mockk(relaxed = true)
        mockEditor = mockk(relaxed = true)

        every { mockActivity.getSharedPreferences("security_prefs", Context.MODE_PRIVATE) } returns mockPrefs
        every { mockPrefs.edit() } returns mockEditor
        every { mockEditor.putBoolean(any(), any()) } returns mockEditor

        manager = AndroidBiometricManager(mockActivity)
    }

    //Перевірка читання увімкненого статусу
    @Test
    fun isEnabledByUser_returns_true_when_saved_in_prefs() {
        every { mockPrefs.getBoolean("use_biometrics", false) } returns true
        assertEquals(true, manager.isEnabledByUser())
    }

    //Перевірка читання вимкненого статусу
    @Test
    fun isEnabledByUser_returns_false_when_saved_in_prefs() {
        every { mockPrefs.getBoolean("use_biometrics", false) } returns false
        assertEquals(false, manager.isEnabledByUser())
    }

    // Перевірка збереження увімкненого статусу
    @Test
    fun setEnabledByUser_saves_true_to_prefs() {
        manager.setEnabledByUser(true)
        verify { mockEditor.putBoolean("use_biometrics", true) }
        verify { mockEditor.apply() }
    }

    //Перевірка збереження вимкненого статусу
    @Test
    fun setEnabledByUser_saves_false_to_prefs() {
        manager.setEnabledByUser(false)
        verify { mockEditor.putBoolean("use_biometrics", false) }
        verify { mockEditor.apply() }
    }

    //Скидання стану повертає Idle
    @Test
    fun resetState_changes_authState_to_Idle() {
        manager.resetState()
        assertEquals(BiometricState.Idle, manager.authState.value)
    }

    //Запуск аутентифікації без заліза повертає Unavailable
    @Test
    fun authenticate_sets_Unavailable_if_hardware_not_supported() {
        // Імітуємо відсутність сканера (BiometricType.NONE)
        val spyManager = io.mockk.spyk(manager)
        every { spyManager.checkAvailability() } returns BiometricType.NONE

        spyManager.authenticate("Тест")
        assertEquals(BiometricState.Unavailable, spyManager.authState.value)
    }
}