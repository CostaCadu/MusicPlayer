package com.example.musicplayer.ui.home


import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayer.R
import com.example.musicplayer.adapter.MusicAdapter
import com.example.musicplayer.databinding.FragmentHomeBinding
import com.example.musicplayer.adapter.AlbumAdapter
import com.example.musicplayer.data.model.Music
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    // REMOVIDO: Não injetamos o repositório no fragmento.
    // O Fragment fala com o ViewModel, o ViewModel fala com o Repositório.

    private lateinit var musicAdapter: MusicAdapter
    private lateinit var albumAdapter: AlbumAdapter

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) viewModel.fetchMusic()
        else Toast.makeText(requireContext(), "Permissão negada", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        observerViewModel()
        checkPermissionAndLoad()
    }

    private fun setupRecyclerViews() {
        albumAdapter = AlbumAdapter { albumSelecionado ->
            val bundle = bundleOf("album" to albumSelecionado)
            findNavController().navigate(R.id.action_homeFragment_to_albumFragment, bundle)
        }
        binding.rvAlbum.adapter = albumAdapter

        musicAdapter = MusicAdapter { musicSelecionada ->
            val listaDasMusicas = viewModel.musicList.value ?: emptyList()
            val bundle = Bundle().apply {
                putParcelable("music", musicSelecionada)
                putParcelableArrayList("playlist", ArrayList(listaDasMusicas))
            }

            findNavController().navigate(R.id.action_homeFragment_to_playFragment, bundle)
        }

        binding.rvMusic.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMusic.adapter = musicAdapter
    }

    private fun observerViewModel() {
        viewModel.albumList.observe(viewLifecycleOwner) { listaDeAlbuns ->
            albumAdapter.submitList(listaDeAlbuns)
        }

        viewModel.musicList.observe(viewLifecycleOwner) { listadeMusicas ->
            musicAdapter.submitList(listadeMusicas)
        }
    }

    private fun checkPermissionAndLoad() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.Manifest.permission.READ_MEDIA_AUDIO
        } else {
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                permission
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            viewModel.fetchMusic()
        } else {
            requestPermissionLauncher.launch(permission)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}