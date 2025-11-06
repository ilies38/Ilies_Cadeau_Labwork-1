package com.tumme.scrudstudents.ui.subscribe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.repository.SCRUDRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscribeViewModel @Inject constructor(
    private val repo: SCRUDRepository
) : ViewModel() {

    val subscribes: StateFlow<List<SubscribeEntity>> = repo.getAllSubscribes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val students: StateFlow<List<StudentEntity>> = repo.getAllStudents()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val courses: StateFlow<List<CourseEntity>> = repo.getAllCourses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    fun insertSubscribe(subscribe: SubscribeEntity) = viewModelScope.launch {
        val grade = subscribe.grade ?: 0.0
        if (grade < 0 || grade > 20) {
            _events.emit("Grade must be between 0 and 20")
            return@launch
        }
        repo.insertSubscribe(subscribe)
        _events.emit("Subscription added successfully")
    }

    fun deleteSubscribe(subscribe: SubscribeEntity) = viewModelScope.launch {
        repo.deleteSubscribe(subscribe)
        _events.emit("Subscription deleted")
    }
}