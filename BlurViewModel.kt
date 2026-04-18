package com.example.myapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.work.WorkInfo
import com.example.myapplication.data.BlurRepository
import com.example.myapplication.data.WorkManagerBlurRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

class BlurViewModel(private val blurRepository: BlurRepository) : ViewModel() {

    private val _blurLevel = MutableStateFlow(1)
    val blurLevel: StateFlow<Int> = _blurLevel.asStateFlow()

    internal val outputWorkInfo: StateFlow<WorkInfo?> = blurRepository.outputWorkInfo
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    internal val progressWorkInfo: StateFlow<WorkInfo?> = blurRepository.progressWorkInfo
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun updateBlurLevel(level: Int) {
        _blurLevel.value = level
    }

    fun applyBlur() {
        blurRepository.applyBlur(_blurLevel.value)
    }

    fun cancelWork() {
        blurRepository.cancelWork()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val context = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as android.app.Application)
                BlurViewModel(
                    blurRepository = WorkManagerBlurRepository(context)
                )
            }
        }
    }
}
