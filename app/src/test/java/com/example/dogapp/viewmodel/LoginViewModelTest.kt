package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mock(AuthRepository::class.java)
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onInputChanged con campos vacios deshabilita la entrada`() {
        viewModel.onInputChanged("", "")
        assertFalse(viewModel.isInputValid.value ?: true)
    }

    @Test
    fun `onInputChanged con email invalido deshabilita la entrada`() {
        viewModel.onInputChanged("invalidemail", "123456")
        assertFalse(viewModel.isInputValid.value ?: true)
        assertFalse(viewModel.isEmailPatternValid.value ?: true)
    }

    @Test
    fun `onInputChanged con campos completos y email valido habilita la entrada`() {
        viewModel.onInputChanged("test@dogapp.com", "123456")
        assertTrue(viewModel.isInputValid.value ?: false)
        assertTrue(viewModel.isEmailPatternValid.value ?: false)
    }

    @Test
    fun `login con campos vacios emite Toast de error`() = runTest {
        viewModel.login("", "")
        testDispatcher.scheduler.advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is LoginUiEvent.ShowToast)
        assertEquals("Login incorrecto", (event as LoginUiEvent.ShowToast).message)
    }

    @Test
    fun `login exitoso emite NavigateToHome`() = runTest {
        val email = "user@dogapp.com"
        val pass = "123456"

        whenever(authRepository.login(email, pass)).thenReturn(Result.success(mock()))

        viewModel.login(email, pass)
        testDispatcher.scheduler.advanceUntilIdle()

        val event = viewModel.events.first()
        assertEquals(LoginUiEvent.NavigateToHome, event)
    }

    @Test
    fun `login fallido emite Toast de error`() = runTest {
        val email = "user@dogapp.com"
        val pass = "wrongpass"

        whenever(authRepository.login(email, pass)).thenReturn(Result.failure(Exception("Auth error")))

        viewModel.login(email, pass)
        testDispatcher.scheduler.advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is LoginUiEvent.ShowToast)
        assertEquals("Login incorrecto", (event as LoginUiEvent.ShowToast).message)
    }

    @Test
    fun `registro exitoso emite NavigateToHome`() = runTest {
        val email = "newuser@dogapp.com"
        val pass = "123456"

        whenever(authRepository.register(email, pass)).thenReturn(Result.success(mock()))

        viewModel.register(email, pass)
        testDispatcher.scheduler.advanceUntilIdle()

        val event = viewModel.events.first()
        assertEquals(LoginUiEvent.NavigateToHome, event)
    }

    @Test
    fun `registro fallido emite Toast de error`() = runTest {
        val email = "newuser@dogapp.com"
        val pass = "123456"

        whenever(authRepository.register(email, pass)).thenReturn(Result.failure(Exception("Registration failed")))

        viewModel.register(email, pass)
        testDispatcher.scheduler.advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is LoginUiEvent.ShowToast)
        assertEquals("Error en el registro", (event as LoginUiEvent.ShowToast).message)
    }
}
