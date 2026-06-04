package com.example.dragonballxml.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dragonballxml.models.Character
import com.example.dragonballxml.repository.DragonBallRepository
import com.example.dragonballxml.repository.Result
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val repository = DragonBallRepository()

    private val _characters = MutableLiveData<List<Character>>()
    val characters: LiveData<List<Character>> = _characters

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun searchCharacter(name: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _characters.value = emptyList()
            _error.value = null

            when (val result = repository.searchCharacter(name)) {
                is Result.Success -> _characters.value = result.data
                is Result.Error -> _error.value = result.message
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
