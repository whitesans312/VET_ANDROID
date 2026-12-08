package com.example.dogapp

import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import com.example.dogapp.model.Cita
import com.example.dogapp.view.fragments.DetalleCitaNavegacion
import com.example.dogapp.view.fragments.EditarCitaFragment
import com.example.dogapp.view.fragments.HomeFragment
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 2.0 - Actividad de depuración (build debug) para previsualizar el Home
 * sin pasar por el flujo de login. Siembra citas de ejemplo en Cloud
 * Firestore (colección `citas`) solo cuando la colección está vacía, para
 * tener evidencia del Home con datos y del Home vacío (QA).
 */
@AndroidEntryPoint
class HomePreviewActivity : AppCompatActivity(), DetalleCitaNavegacion {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val contenedor = FrameLayout(this).apply {
            id = ID_CONTENEDOR
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        setContentView(contenedor)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(ID_CONTENEDOR, HomeFragment())
                .commit()
            sembrarCitasDeEjemplo()
        }
    }

    override fun volverAlHome() {
        supportFragmentManager.popBackStack()
    }

    override fun irAEditarCita(citaId: String) {
        val fragmentoEditar = EditarCitaFragment().apply {
            arguments = bundleOf("citaId" to citaId)
        }
        supportFragmentManager.beginTransaction()
            .replace(ID_CONTENEDOR, fragmentoEditar)
            .addToBackStack(null)
            .commit()
    }

    private fun sembrarCitasDeEjemplo() {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection("citas")
            .limit(1)
            .get()
            .addOnSuccessListener { documentos ->
                if (!documentos.isEmpty) return@addOnSuccessListener
                CITAS_DE_EJEMPLO.forEach { cita ->
                    firestore.collection("citas")
                        .document()
                        .set(cita)
                }
            }
            .addOnFailureListener {
                // Sin red o sin permisos: el preview simplemente muestra el
                // estado vacío del Home (también sirve como evidencia).
            }
    }

    private companion object {
        const val ID_CONTENEDOR = 0x0F0F01

        val CITAS_DE_EJEMPLO = listOf(
            Cita(
                turno = 1,
                nombreMascota = "Luna",
                raza = "Labrador",
                nombrePropietario = "Ana Gomez",
                telefono = "3001234567",
                sintoma = "Cojera de la pata trasera derecha"
            ),
            Cita(
                turno = 2,
                nombreMascota = "Rocky",
                raza = "Criollo",
                nombrePropietario = "Carlos Ruiz",
                telefono = "3109876543",
                sintoma = "Vacunacion anual y desparasitacion"
            ),
            Cita(
                turno = 3,
                nombreMascota = "Michi",
                raza = "Siames",
                nombrePropietario = "Laura Diaz",
                telefono = "3205551234",
                sintoma = "Control postoperatorio"
            )
        )
    }
}
