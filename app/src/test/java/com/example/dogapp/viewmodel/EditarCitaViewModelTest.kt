package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class EditarCitaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: CitaRepository
    private lateinit var viewModel: EditarCitaViewModel

    private val citaPrueba = Cita(
        id = "doc_123",
        turno = 1,
        nombreMascota = "Penelope",
        raza = "Beagle",
        nombrePropietario = "Sebastian",
        telefono = "3152956836",
        sintoma = "Tiene garrapatas"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(CitaRepository::class.java)
        viewModel = EditarCitaViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarCita obtiene la cita por id de Firestore`() = runTest {
        whenever(repository.obtenerCitaPorId("doc_123")).thenReturn(flowOf(citaPrueba))

        viewModel.cita.observeForever {}
        viewModel.cargarCita("doc_123")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(citaPrueba, viewModel.cita.value)
    }

    @Test
    fun `actualizarCita invoca repository y marca guardado como verdadero`() = runTest {
        viewModel.actualizarCita(citaPrueba)
        testDispatcher.scheduler.advanceUntilIdle()

        verify(repository).actualizarCita(citaPrueba)
        assertTrue(viewModel.guardado.value == true)
    }
}
