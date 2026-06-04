package com.example.dragonballxml.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dragonballxml.models.Character
import com.example.dragonballxml.repository.DragonBallRepository
import com.example.dragonballxml.repository.Result
import kotlinx.coroutines.launch

class DetailViewModel : ViewModel() {

    private val repository = DragonBallRepository()

    private val _character = MutableLiveData<Character?>()
    val character: LiveData<Character?> = _character

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadCharacter(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getCharacterById(id)) {
                is Result.Success -> _character.value = result.data
                is Result.Error -> _error.value = result.message
            }
            _isLoading.value = false
        }
    }
}
