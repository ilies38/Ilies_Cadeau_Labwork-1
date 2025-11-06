package com.tumme.scrudstudents.ui.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.repository.SCRUDRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourseViewModel @Inject constructor(
    private val repo: SCRUDRepository
) : ViewModel() {

    val courses: StateFlow<List<CourseEntity>> = repo.getAllCourses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    fun insertCourse(course: CourseEntity) = viewModelScope.launch {
        if (course.ects <= 0) {
            _events.emit("ECTS must be greater than 0")
            return@launch
        }
        repo.insertCourse(course)
        _events.emit("Course added successfully")
    }

    fun deleteCourse(course: CourseEntity) = viewModelScope.launch {
        repo.deleteCourse(course)
        _events.emit("Course deleted")
    }

    suspend fun findCourse(id: Int) = repo.getCourseById(id)
}