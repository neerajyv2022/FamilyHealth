package com.familyhealth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.repository.BootstrapResult
import com.familyhealth.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class BootstrapViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val _result = MutableStateFlow<BootstrapResult?>(null)
    val result = _result.asStateFlow()

    init { retry() }

    fun retry() {
        viewModelScope.launch {
            _result.value = null
            _result.value = sessionRepository.bootstrap()
        }
    }
}
