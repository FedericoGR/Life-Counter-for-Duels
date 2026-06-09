package com.example.duellpcounter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.duellpcounter.data.MatchRepository

class MatchViewModelFactory(
    private val repository: MatchRepository,
    private val timeProvider: TimeProvider = SystemTimeProvider,
    private val idProvider: IdProvider = IncrementingIdProvider()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MatchViewModel::class.java)) {
            return MatchViewModel(
                repository = repository,
                timeProvider = timeProvider,
                idProvider = idProvider
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
