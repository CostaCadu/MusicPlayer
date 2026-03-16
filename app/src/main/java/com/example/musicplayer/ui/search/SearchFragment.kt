package com.example.musicplayer.ui.search

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.widget.addTextChangedListener
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayer.R
import com.example.musicplayer.adapter.MusicAdapter
import com.example.musicplayer.databinding.FragmentSearchBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding: FragmentSearchBinding get() = _binding!!


    private val viewModel: SearchViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardSearch.setCardBackgroundColor(android.graphics.Color.parseColor("#2C2C2C"))
        binding.etSearch.setTextColor(android.graphics.Color.WHITE)
        binding.etSearch.setHintTextColor(android.graphics.Color.LTGRAY)

        val musicAdapter = MusicAdapter { music ->
            // Pegamos a lista que está aparecendo na busca agora
            val listaAtual = viewModel.filteredMusics.value ?: emptyList()

            val bundle = bundleOf(
                "music" to music,
                "playlist" to ArrayList(listaAtual) // Agora o player sabe quem é o próximo!
            )
            findNavController().navigate(R.id.action_searchFragment_to_playFragment, bundle)
        }

        binding.rcSearch.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = musicAdapter
        }

        // Escuta a digitação no EditText
        binding.etSearch.addTextChangedListener { text ->
            viewModel.filterMusics(text.toString())
        }

        // Observa o ViewModel
        viewModel.filteredMusics.observe(viewLifecycleOwner) { lista ->
            musicAdapter.submitList(lista)
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}