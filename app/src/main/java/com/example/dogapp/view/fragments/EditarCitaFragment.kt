package com.example.dogapp.view.fragments

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.dogapp.R
import com.example.dogapp.data.remote.model.RazaMascota
import com.example.dogapp.databinding.FragmentEditarCitaBinding
import com.example.dogapp.model.Cita
import com.example.dogapp.viewmodel.EditarCitaViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 5.0 - Ventana Editar Cita.
 *
 * - Flecha rosada: vuelve a HU 4.0 (Detalle), igual que el boton atras del telefono.
 * - Campos precargados desde Firestore; el boton solo se activa con los 4 campos validos.
 * - Al guardar, el ViewModel actualiza Firestore (y la imagen solo si cambio la raza)
 *   y se navega a HU 2.0 (Home).
 */
@AndroidEntryPoint
class EditarCitaFragment : Fragment(R.layout.fragment_editar_cita) {

    private var _binding: FragmentEditarCitaBinding? = null
    private val binding get() = _binding!!

    private val citaId: String by lazy {
        requireArguments().getString(ARG_CITA_ID).orEmpty()
    }

    private val viewModel: EditarCitaViewModel by viewModels()

    private var citaOriginal: Cita? = null
    private var razasDisponibles: List<RazaMascota> = emptyList()
    private var datosPrecargados = false

    private val navegacion: DetalleCitaNavegacion?
        get() = activity as? DetalleCitaNavegacion

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEditarCitaBinding.bind(view)

        configurarInterfaz()
        configurarEventos()
        observarViewModel()

        viewModel.cargarCita(citaId)
    }

    private fun configurarInterfaz() {
        binding.tvTituloEditar.text = getString(R.string.editar_titulo)
        binding.actvRaza.threshold = 2
        actualizarEstadoBoton(false)
    }

    private fun configurarEventos() {
        binding.btnVolverEditar.setOnClickListener { volverAlDetalle() }
        binding.btnEditarCita.setOnClickListener { guardarCambios() }

        binding.etNombreMascota.doAfterTextChanged { texto ->
            binding.tilNombreMascota.error =
                if (texto.isNullOrBlank()) getString(R.string.editar_error_nombre) else null
            validarFormulario()
        }

        binding.etPropietario.doAfterTextChanged { texto ->
            binding.tilPropietario.error =
                if (texto.isNullOrBlank()) getString(R.string.editar_error_propietario) else null
            validarFormulario()
        }

        binding.etTelefono.doAfterTextChanged { texto ->
            binding.tilTelefono.error =
                if (texto.isNullOrBlank()) getString(R.string.editar_error_telefono) else null
            validarFormulario()
        }

        binding.actvRaza.doAfterTextChanged { texto ->
            binding.tilRaza.error =
                if (texto.isNullOrBlank()) getString(R.string.editar_error_raza) else null
            validarFormulario()
        }

        binding.actvRaza.setOnFocusChangeListener { _, tieneFoco ->
            val texto = binding.actvRaza.text?.toString()?.trim().orEmpty()
            if (!tieneFoco && texto.isNotBlank() && !razaValida(texto)) {
                binding.tilRaza.error = getString(R.string.editar_error_raza)
            }
        }
    }

    private fun observarViewModel() {
        viewModel.cita.observe(viewLifecycleOwner) { cita ->
            if (cita == null) return@observe

            citaOriginal = cita
            if (!datosPrecargados) {
                precargarDatos(cita)
                datosPrecargados = true
            }
        }

        viewModel.razas.observe(viewLifecycleOwner) { razas ->
            razasDisponibles = razas.orEmpty()
            val adaptador = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                razasDisponibles.map { it.nombre }
            )
            binding.actvRaza.setAdapter(adaptador)
            validarFormulario()
        }

        viewModel.guardado.observe(viewLifecycleOwner) { resultado ->
            if (resultado == true) {
                Toast.makeText(requireContext(), R.string.editar_exito, Toast.LENGTH_SHORT).show()
                volverAlHome()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
                viewModel.limpiarResultado()
                validarFormulario()
            }
        }
    }

    private fun precargarDatos(cita: Cita) {
        binding.etNombreMascota.setText(cita.nombreMascota)
        binding.actvRaza.setText(cita.raza, false)
        binding.etPropietario.setText(cita.nombrePropietario)
        binding.etTelefono.setText(cita.telefono)

        if (cita.imagenUrl.isNotBlank()) {
            Glide.with(this)
                .load(cita.imagenUrl)
                .placeholder(R.drawable.ic_dog_head)
                .error(R.drawable.ic_dog_head)
                .centerCrop()
                .into(binding.ivRazaEditar)
        }

        validarFormulario()
    }

    /** Habilitado: fondo rosado y texto blanco bold. Deshabilitado: fondo claro y texto normal. */
    private fun actualizarEstadoBoton(habilitado: Boolean) {
        binding.btnEditarCita.isEnabled = habilitado
        val colorFondo = if (habilitado) R.color.editar_rosa else R.color.editar_rosa_deshabilitado
        val colorTexto = if (habilitado) R.color.white else R.color.editar_rosa
        binding.btnEditarCita.backgroundTintList =
            ContextCompat.getColorStateList(requireContext(), colorFondo)
        binding.btnEditarCita.setTextColor(ContextCompat.getColor(requireContext(), colorTexto))
        binding.btnEditarCita.setTypeface(
            null,
            if (habilitado) Typeface.BOLD else Typeface.NORMAL
        )
    }

    /** La raza es valida si no cambio o si es una de las razas de Dog CEO. */
    private fun razaValida(texto: String): Boolean {
        val razaActual = citaOriginal?.raza.orEmpty()
        return texto.equals(razaActual, ignoreCase = true) ||
            razasDisponibles.any { it.nombre.equals(texto, ignoreCase = true) }
    }

    private fun validarFormulario() {
        val nombre = binding.etNombreMascota.text?.toString()?.trim().orEmpty()
        val raza = binding.actvRaza.text?.toString()?.trim().orEmpty()
        val propietario = binding.etPropietario.text?.toString()?.trim().orEmpty()
        val telefono = binding.etTelefono.text?.toString()?.trim().orEmpty()

        val camposValidos =
            nombre.isNotBlank() && nombre.length <= 15 &&
                raza.isNotBlank() && razaValida(raza) &&
                propietario.isNotBlank() && propietario.length <= 30 &&
                telefono.isNotBlank() && telefono.length <= 10 && telefono.all { it.isDigit() }

        actualizarEstadoBoton(camposValidos && citaOriginal != null)
    }

    private fun guardarCambios() {
        val cita = citaOriginal ?: return

        val razaEscrita = binding.actvRaza.text?.toString()?.trim().orEmpty()
        val razaNombre = razasDisponibles
            .firstOrNull { it.nombre.equals(razaEscrita, ignoreCase = true) }
            ?.nombre
            ?: razaEscrita

        binding.btnEditarCita.isEnabled = false

        viewModel.guardarCambios(
            original = cita,
            nombreMascota = binding.etNombreMascota.text?.toString()?.trim().orEmpty(),
            raza = razaNombre,
            nombrePropietario = binding.etPropietario.text?.toString()?.trim().orEmpty(),
            telefono = binding.etTelefono.text?.toString()?.trim().orEmpty()
        )
    }

    /** Igual que el boton atras del sistema: regresa a HU 4.0 (Detalle). */
    private fun volverAlDetalle() {
        requireActivity().onBackPressedDispatcher.onBackPressed()
    }

    private fun volverAlHome() {
        navegacion?.volverAlHome() ?: parentFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val ARG_CITA_ID = "citaId"

        fun newInstance(citaId: String) =
            EditarCitaFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CITA_ID, citaId)
                }
            }
    }
}
