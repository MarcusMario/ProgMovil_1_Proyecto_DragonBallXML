package com.example.dragonballxml.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.dragonballxml.R
import com.example.dragonballxml.adapters.CharacterAdapter
import com.example.dragonballxml.databinding.ActivitySearchBinding
import com.example.dragonballxml.viewmodel.SearchViewModel
import com.google.firebase.auth.FirebaseAuth

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var adapter: CharacterAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Dragon Ball Z"

        setupRecyclerView()
        observeViewModel()

        binding.btnSearch.setOnClickListener {
            val query = binding.etSearch.text.toString().trim()
            if (query.isEmpty()) {
                Toast.makeText(this, "Escribe un nombre para buscar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.searchCharacter(query)
        }
    }

    private fun setupRecyclerView() {
        adapter = CharacterAdapter { character ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("CHARACTER_ID", character.id)
                putExtra("CHARACTER_NAME", character.name)
            }
            startActivity(intent)
        }
        binding.recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.characters.observe(this) { characters ->
            adapter.submitList(characters)
            binding.tvEmpty.visibility = if (characters.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_search, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                FirebaseAuth.getInstance().signOut()
                startActivity(Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
