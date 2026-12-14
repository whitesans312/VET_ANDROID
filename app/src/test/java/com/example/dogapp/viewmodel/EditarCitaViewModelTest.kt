package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.dogapp.data.remote.model.RazaMascota
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * HU 5.0 - Pruebas unitarias de EditarCitaViewModel con JUnit y Mockito.
 * El repositorio es un mock: no se necesita Firebase, Retrofit ni emulador.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EditarCitaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var repository: CitaRepository
    private val observadorCita = Observer<Cita?> { }

    private val beagle = RazaMascota(nombre = "Beagle", rutaApi = "beagle")
    private val pug = RazaMascota(nombre = "Pug", rutaApi = "pug")

    private val citaPrueba = Cita(
        id = "doc_123",
        turno = 1,
        nombreMascota = "Penelope",
        raza = "Beagle",
        nombrePropietario = "Sebastian",
        telefono = "3152956836",
        sintoma = "Tiene garrapatas",
        imagenUrl = "https://images.dog.ceo/breeds/beagle/1.jpg"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarCita obtiene la cita por id de Firestore`() = runTest {
        whenever(repository.obtenerCitaPorId("doc_123")).thenReturn(flowOf(citaPrueba))
        val viewModel = crearViewModel()
        viewModel.cita.observeForever(observadorCita)

        viewModel.cargarCita("doc_123")

        assertEquals(citaPrueba, viewModel.cita.value)
        viewModel.cita.removeObserver(observadorCita)
    }

    @Test
    fun `cargarCita con id vacio no consulta Firestore`() = runTest {
        val viewModel = crearViewModel()
        viewModel.cita.observeForever(observadorCita)

        viewModel.cargarCita("")

        assertNull(viewModel.cita.value)
        verify(repository, never()).obtenerCitaPorId(any())
        viewModel.cita.removeObserver(observadorCita)
    }

    @Test
    fun `al iniciar carga las razas de Dog CEO`() = runTest {
        val viewModel = crearViewModel()

        assertEquals(listOf(beagle, pug), viewModel.razas.value)
    }

    @Test
    fun `si fallan las razas expone un error`() = runTest {
        whenever(repository.obtenerRazas()).thenThrow(RuntimeException("sin red"))

        val viewModel = EditarCitaViewModel(repository)

        assertEquals("No fue posible cargar las razas", viewModel.error.value)
    }

    @Test
    fun `guardarCambios sin cambiar la raza no pide imagen y conserva la foto`() = runTest {
        val viewModel = crearViewModel()

        viewModel.guardarCambios(citaPrueba, "Penny", "beagle", "Sebastian", "3152956836")

        verify(repository, never()).obtenerImagenRaza(any())
        verify(repository).actualizarCita(
            citaPrueba.copy(nombreMascota = "Penny", raza = "beagle")
        )
        assertEquals(true, viewModel.guardado.value)
    }

    @Test
    fun `guardarCambios cambiando la raza pide imagen nueva y la guarda`() = runTest {
        val imagenNueva = "https://images.dog.ceo/breeds/pug/9.jpg"
        whenever(repository.obtenerImagenRaza("pug")).thenReturn(imagenNueva)
        val viewModel = crearViewModel()

        viewModel.guardarCambios(citaPrueba, "Penelope", "Pug", "Sebastian", "3152956836")

        verify(repository).obtenerImagenRaza("pug")
        verify(repository).actualizarCita(citaPrueba.copy(raza = "Pug", imagenUrl = imagenNueva))
        assertEquals(true, viewModel.guardado.value)
    }

    @Test
    fun `si falla la imagen conserva la foto anterior y guarda igual`() = runTest {
        whenever(repository.obtenerImagenRaza("pug")).thenThrow(RuntimeException("sin red"))
        val viewModel = crearViewModel()

        viewModel.guardarCambios(citaPrueba, "Penelope", "Pug", "Sebastian", "3152956836")

        verify(repository).actualizarCita(citaPrueba.copy(raza = "Pug"))
        assertEquals(true, viewModel.guardado.value)
    }

    @Test
    fun `si falla Firestore marca guardado como falso y expone un error`() = runTest {
        whenever(repository.actualizarCita(any())).thenThrow(RuntimeException("sin red"))
        val viewModel = crearViewModel()

        viewModel.guardarCambios(citaPrueba, "Penny", "Beagle", "Sebastian", "3152956836")

        assertEquals(false, viewModel.guardado.value)
        assertEquals("Ocurrió un error al actualizar la cita", viewModel.error.value)
    }

    @Test
    fun `limpiarResultado borra el estado de guardado y el error`() = runTest {
        whenever(repository.actualizarCita(any())).thenThrow(RuntimeException("sin red"))
        val viewModel = crearViewModel()
        viewModel.guardarCambios(citaPrueba, "Penny", "Beagle", "Sebastian", "3152956836")

        viewModel.limpiarResultado()

        assertNull(viewModel.guardado.value)
        assertNull(viewModel.error.value)
    }

    private suspend fun crearViewModel(): EditarCitaViewModel {
        whenever(repository.obtenerRazas()).thenReturn(listOf(beagle, pug))
        return EditarCitaViewModel(repository)
    }
}
