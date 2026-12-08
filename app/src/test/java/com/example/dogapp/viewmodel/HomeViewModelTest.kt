package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

/**
 * HU 2.0 - Pruebas unitarias del [HomeViewModel] migrado a Cloud Firestore
 * (Medina Hernán). JUnit 4 + Mockito, mismo patrón que LoginViewModelTest.
 *
 * Se mockea [CitaRepository] y su `observarTodas()` devuelve un
 * MutableStateFlow: sirve para comprobar que el LiveData entrega las citas,
 * arranca vacío y se refresca solo cuando Firestore emite una lista nueva
 * (crear, editar o borrar), sin emulador ni Firebase real.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val reglaDeHiloPrincipal = InstantTaskExecutorRule()

    private val despachadorDePrueba = UnconfinedTestDispatcher()
    private lateinit var repositorio: CitaRepository
    private lateinit var flujoCitas: MutableStateFlow<List<Cita>>

    @Before
    fun setUp() {
        Dispatchers.setMain(despachadorDePrueba)
        flujoCitas = MutableStateFlow(emptyList())
        repositorio = mock(CitaRepository::class.java)
        whenever(repositorio.observarTodas()).thenReturn(flujoCitas)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `entrega las citas que emite el repositorio en orden de turno`() = runTest {
        flujoCitas.value = listOf(
            cita(id = "doc1", turno = 1, nombre = "Luna", sintoma = "Cojera"),
            cita(id = "doc2", turno = 2, nombre = "Rocky", sintoma = "Vacunacion")
        )
        val viewModel = HomeViewModel(repositorio)

        val sonda = viewModel.citas.sondar()

        assertEquals(listOf("Luna", "Rocky"), sonda.ultimo().map { it.nombreMascota })
        assertEquals(listOf(1, 2), sonda.ultimo().map { it.turno })
        assertEquals(listOf("doc1", "doc2"), sonda.ultimo().map { it.id })
    }

    @Test
    fun `arranca en lista vacia cuando no hay citas`() = runTest {
        val viewModel = HomeViewModel(repositorio)

        val sonda = viewModel.citas.sondar()

        assertEquals(emptyList<Cita>(), sonda.ultimo())
    }

    @Test
    fun `se refresca solo cuando Firestore emite una lista nueva`() = runTest {
        flujoCitas.value = listOf(cita(id = "doc1", turno = 1, nombre = "Luna", sintoma = "Cojera"))
        val viewModel = HomeViewModel(repositorio)
        val sonda = viewModel.citas.sondar()

        assertEquals(1, sonda.ultimo().size)

        // Simula el alta de una cita en Firestore (HU 3.0 o consola de Firebase).
        flujoCitas.value = flujoCitas.value + cita(id = "doc2", turno = 2, nombre = "Rocky", sintoma = "Control")

        assertEquals(2, sonda.ultimo().size)
        assertEquals(listOf("Luna", "Rocky"), sonda.ultimo().map { it.nombreMascota })
    }

    @Test
    fun `refleja la edicion y el borrado de una cita`() = runTest {
        val original = cita(id = "doc1", turno = 1, nombre = "Luna", sintoma = "Cojera")
        flujoCitas.value = listOf(original)
        val viewModel = HomeViewModel(repositorio)
        val sonda = viewModel.citas.sondar()

        // Edición: mismo documento, síntoma distinto.
        flujoCitas.value = listOf(original.copy(sintoma = "Cojera leve"))
        assertEquals("Cojera leve", sonda.ultimo().single().sintoma)

        // Borrado: Firestore emite la lista sin ese documento.
        flujoCitas.value = emptyList()
        assertEquals(emptyList<Cita>(), sonda.ultimo())
    }

    private fun cita(id: String, turno: Int, nombre: String, sintoma: String = "Sintoma") = Cita(
        id = id,
        turno = turno,
        nombreMascota = nombre,
        raza = "Criollo",
        nombrePropietario = "Propietario",
        telefono = "3000000000",
        sintoma = sintoma
    )
}

/**
 * Observa el LiveData sin ciclo de vida y guarda cada valor emitido, para poder
 * afirmar sobre el ultimo estado del listado.
 */
private class SondaDescartable<T>(private val liveData: LiveData<T>) : Observer<T> {

    private val valores = mutableListOf<T>()

    override fun onChanged(value: T) {
        valores += value
    }

    fun ultimo(): T = valores.lastOrNull()
        ?: error("El LiveData no emitio ningun valor")

    fun descartar() = liveData.removeObserver(this)
}

private fun <T> LiveData<T>.sondar(): SondaDescartable<T> =
    SondaDescartable(this).also { observeForever(it) }
