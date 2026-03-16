package com.example.musicplayer.ui.album

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.musicplayer.R
import com.example.musicplayer.adapter.MusicAdapter
import com.example.musicplayer.data.model.Album
import com.example.musicplayer.databinding.FragmentAlbumBinding

class AlbumFragment : Fragment() {

    private lateinit var musicAdapter: MusicAdapter
    private var _binding: FragmentAlbumBinding? = null

    private val binding get() = _binding!!



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlbumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Tente recuperar o álbum dos argumentos
        val album = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("album", Album::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("album")
        }
       // LOG de Debug (Veja se o álbum chega aqui quando você volta)
        android.util.Log.d("ALBUM_DEBUG", "Álbum recuperado: ${album?.name}")

        album?.let { item ->
            // 2. Preencher o cabeçalho com os dados do álbum clicado
            binding.tvAlbumName.text = item.name
            binding.tvAlbumArtist.text = item.artist

            Glide.with(this)
                .load(item.coverUri)
                .placeholder(R.drawable.ic_music) // Importante ter um placeholder
                .into(binding.ivAlbumDetailCover)

            // 3. Configurar o Adapter para as faixas
            // Dentro do seu AlbumFragment
            val albumRecebido = arguments?.getParcelable<Album>("album")

            musicAdapter = MusicAdapter { musicSelecionada ->
                // Pegamos a lista de músicas que pertence a esse álbum
                val musicasDoAlbum = albumRecebido?.musics ?: emptyList()

                val bundle = bundleOf(
                    "music" to musicSelecionada,
                    "playlist" to ArrayList(musicasDoAlbum) // Passamos apenas as músicas do álbum
                )

                findNavController().navigate(R.id.action_albumFragment_to_playFragment, bundle)
            }

            // 4. Configurar a RecyclerView
            binding.rcMusic.apply {
                layoutManager = LinearLayoutManager(requireContext())
                adapter = musicAdapter
                // Evita que a lista trema ao carregar
                setHasFixedSize(true)
            }

            // 5. Filtragem automática: envia apenas as músicas deste álbum
            musicAdapter.submitList(item.musics)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}