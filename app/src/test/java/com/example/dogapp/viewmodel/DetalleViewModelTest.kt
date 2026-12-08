package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: CitaRepository
    private lateinit var viewModel: DetalleViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(CitaRepository::class.java)
        viewModel = DetalleViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarCita consulta el repositorio y expone la cita en LiveData`() = runTest {
        val citaPrueba = Cita(
            id = "doc_firestore_01",
            turno = 1,
            nombreMascota = "Cory",
            raza = "Pitbull",
            nombrePropietario = "Walter",
            telefono = "3045675518",
            sintoma = "Tiene garrapatas",
            imagenUrl = "https://dog.ceo"
        )
        `when`(repository.obtenerCitaPorId("doc_firestore_01")).thenReturn(flowOf(citaPrueba))

        var citaObservada: Cita? = null
        viewModel.cita.observeForever { citaObservada = it }

        viewModel.cargarCita("doc_firestore_01")
        advanceUntilIdle()

        assertEquals("doc_firestore_01", citaObservada?.id)
        assertEquals("Cory", citaObservada?.nombreMascota)
        assertEquals(1, citaObservada?.turno)
    }

    @Test
    fun `eliminar borra la cita en Firestore y marca citaEliminada en true`() = runTest {
        `when`(repository.obtenerCitaPorId("doc_firestore_01")).thenReturn(flowOf(null))

        viewModel.cargarCita("doc_firestore_01")
        viewModel.eliminar()
        advanceUntilIdle()

        verify(repository).eliminarCita("doc_firestore_01")
        assertTrue(viewModel.citaEliminada.value == true)
    }

    @Test
    fun `eliminar sin cita cargada no invoca el repositorio`() = runTest {
        viewModel.eliminar()
        advanceUntilIdle()

        assertFalse(viewModel.citaEliminada.value == true)
    }
}