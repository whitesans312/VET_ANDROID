package com.example.dogapp.view.fragments

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentDetalleCitaBinding
import com.example.dogapp.model.Cita
import com.example.dogapp.viewmodel.DetalleViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetalleCitaFragment : Fragment(R.layout.fragment_detalle_cita) {

    private var _binding: FragmentDetalleCitaBinding? = null
    private val binding get() = _binding!!

    private val citaId: String by lazy {
        requireArguments().getString(ARG_CITA_ID).orEmpty()
    }

    private val viewModel: DetalleViewModel by viewModels()

    private val navegacion: DetalleCitaNavegacion?
        get() = activity as? DetalleCitaNavegacion

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDetalleCitaBinding.bind(view)

        ajustarBarrasDelSistema()
        configurarBotones()
        observarViewModel()

        viewModel.cargarCita(citaId)
    }

    private fun configurarBotones() {
        binding.btnVolver.setOnClickListener { volverAlHome() }
        binding.fabEliminar.setOnClickListener { viewModel.eliminar() }
        binding.fabEditar.setOnClickListener {
            if (navegacion != null) {
                navegacion?.irAEditarCita(citaId)
            } else {
                findNavController().navigate(
                    R.id.action_detalleCitaFragment_to_editarCitaFragment,
                    bundleOf(ARG_CITA_ID to citaId)
                )
            }
        }
    }

    private fun observarViewModel() {
        viewModel.cita.observe(viewLifecycleOwner) { cita ->
            when {
                cita != null -> pintar(cita)
                !viewModel.eliminando -> {
                    Toast.makeText(requireContext(), R.string.detalle_no_encontrada, Toast.LENGTH_SHORT).show()
                    volverAlHome()
                }
            }
        }
        viewModel.citaEliminada.observe(viewLifecycleOwner) { eliminada ->
            if (eliminada) volverAlHome()
        }
    }

    private fun pintar(cita: Cita) {
        binding.tvTituloToolbar.text = cita.nombreMascota
        binding.tvTurno.text = getString(R.string.home_turno, cita.turno)
        binding.tvRaza.text = cita.raza
        binding.tvSintoma.text = cita.sintoma
        binding.tvPropietario.text = cita.nombrePropietario
        binding.tvTelefono.text = cita.telefono

        Glide.with(binding.root)
            .load(cita.imagenUrl)
            .placeholder(R.drawable.ic_dog_head)
            .error(R.drawable.ic_dog_head)
            .centerCrop()
            .into(binding.ivMascota)
    }

    private fun volverAlHome() {
        if (navegacion != null) {
            navegacion?.volverAlHome()
        } else {
            findNavController().popBackStack(R.id.homeFragment, false)
        }
    }

    private fun ajustarBarrasDelSistema() {
        val paddingSuperiorBase = binding.toolbarDetalle.paddingTop
        val margenInferiorBase = (binding.fabEliminar.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootDetalle) { _, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbarDetalle.updatePadding(top = paddingSuperiorBase + barras.top)
            listOf(binding.fabEliminar, binding.fabEditar).forEach { fab ->
                fab.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = margenInferiorBase + barras.bottom
                }
            }
            insets
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val ARG_CITA_ID = "citaId"

        fun newInstance(citaId: String) = DetalleCitaFragment().apply {
            arguments = bundleOf(ARG_CITA_ID to citaId)
        }
    }
}