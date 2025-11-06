package com.tumme.scrudstudents.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.data.repository.SubscribeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ════════════════════════════════════════════════════════════════════════════
 * VIEWMODEL : SubscribeViewModel
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère les inscriptions (Subscribe) entre étudiants et cours
 * ════════════════════════════════════════════════════════════════════════════
 */
@HiltViewModel
class SubscribeViewModel @Inject constructor(
    private val subscribeRepository: SubscribeRepository
) : ViewModel() {

    private val _allSubscriptions = MutableStateFlow<List<SubscribeEntity>>(emptyList())
    val allSubscriptions: StateFlow<List<SubscribeEntity>> = _allSubscriptions.asStateFlow()

    init {
        loadAllSubscriptions()
    }

    fun loadAllSubscriptions() = viewModelScope.launch {
        subscribeRepository.getAllSubscribes().collect { subs ->
            _allSubscriptions.value = subs
        }
    }
}
