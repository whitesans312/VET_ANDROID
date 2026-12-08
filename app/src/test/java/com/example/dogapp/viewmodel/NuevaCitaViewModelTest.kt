package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.data.remote.model.RazaMascota
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class NuevaCitaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: CitaRepository
    private lateinit var viewModel: NuevaCitaViewModel

    private val listaRazasPrueba = listOf(
        RazaMascota(nombre = "Beagle", rutaApi = "beagle"),
        RazaMascota(nombre = "Boxer", rutaApi = "boxer"),
        RazaMascota(nombre = "Poodle", rutaApi = "poodle")
    )

    @Before
    fun setUp() = runTest {
        Dispatchers.setMain(testDispatcher)
        repository = mock(CitaRepository::class.java)

        whenever(repository.obtenerRazas()).thenReturn(listaRazasPrueba)

        viewModel = NuevaCitaViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `filtrarRazas con menos de 2 caracteres devuelve lista vacia`() {
        viewModel.filtrarRazas("B")
        assertEquals(emptyList<String>(), viewModel.razasFiltradas.value)
    }

    @Test
    fun `filtrarRazas con 2 o mas caracteres filtra correctamente`() {
        viewModel.filtrarRazas("Be")
        assertEquals(listOf("Beagle"), viewModel.razasFiltradas.value)
    }

    @Test
    fun `guardarCita exitosamente consulta imagen y llama a crearCita en repository`() = runTest {
        whenever(repository.obtenerImagenRaza("beagle")).thenReturn("https://dog.ceo/api/img.jpg")
        whenever(repository.crearCita(any())).thenReturn("doc_id_123")

        viewModel.guardarCita("Firulais", "Beagle", "Juan", "3001234567", "Tiene pulgas")
        testDispatcher.scheduler.advanceUntilIdle()

        verify(repository).crearCita(any())
        assertTrue(viewModel.guardadoExitoso.value == true)
    }
}
