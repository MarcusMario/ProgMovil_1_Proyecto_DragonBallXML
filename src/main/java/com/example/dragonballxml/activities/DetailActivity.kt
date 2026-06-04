package com.example.dragonballxml.activities

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.dragonballxml.databinding.ActivityDetailBinding
import com.example.dragonballxml.viewmodel.DetailViewModel

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val characterId = intent.getIntExtra("CHARACTER_ID", -1)
        val characterName = intent.getStringExtra("CHARACTER_NAME") ?: "Personaje"
        supportActionBar?.title = characterName

        observeViewModel()

        if (characterId != -1) {
            viewModel.loadCharacter(characterId)
        }
    }

    private fun observeViewModel() {
        viewModel.character.observe(this) { character ->
            character?.let {
                binding.tvName.text = it.name
                binding.tvRace.text = "Raza: ${it.race}"
                binding.tvGender.text = "Género: ${it.gender}"
                binding.tvKi.text = "Ki: ${it.ki}"
                binding.tvMaxKi.text = "Ki Máximo: ${it.maxKi}"
                binding.tvAffiliation.text = "Afiliación: ${it.affiliation}"
                binding.tvDescription.text = it.description
                binding.tvPlanet.text = "Planeta: ${it.originPlanet?.name ?: "Desconocido"}"

                Glide.with(this)
                    .load(it.image)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                    .into(binding.ivCharacter)

                binding.contentLayout.visibility = View.VISIBLE
            }
        }

        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
