package com.tumme.scrudstudents.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val idStudent: Int = 0,

    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val level: LevelCourse,
    val dateOfBirth: String,
    val gender: Gender
)