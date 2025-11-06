package com.tumme.scrudstudents.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

import com.tumme.scrudstudents.ui.auth.LoginScreen
import com.tumme.scrudstudents.ui.auth.RegisterScreen
import com.tumme.scrudstudents.ui.student.StudentHomeScreen
import com.tumme.scrudstudents.ui.student.StudentCourseListScreen
import com.tumme.scrudstudents.ui.student.StudentSubscribeScreen
import com.tumme.scrudstudents.ui.student.StudentGradesScreen
import com.tumme.scrudstudents.ui.student.StudentListScreen
import com.tumme.scrudstudents.ui.student.StudentFormScreen
import com.tumme.scrudstudents.ui.student.StudentDetailScreen
import com.tumme.scrudstudents.ui.teacher.TeacherHomeScreen
import com.tumme.scrudstudents.ui.teacher.TeacherCourseListScreen
import com.tumme.scrudstudents.ui.teacher.TeacherStudentListScreen
import com.tumme.scrudstudents.ui.teacher.TeacherGradeEntryScreen
import com.tumme.scrudstudents.ui.course.CourseListScreen
import com.tumme.scrudstudents.ui.course.CourseFormScreen
import com.tumme.scrudstudents.ui.subscribe.SubscribeListScreen
import com.tumme.scrudstudents.ui.subscribe.SubscribeFormScreen

object Routes {
    // ========== AUTH ROUTES ==========
    const val LOGIN = "login"
    const val REGISTER = "register"

    // ========== STUDENT ROUTES ==========
    const val STUDENT_HOME = "student_home"
    const val STUDENT_COURSES = "student_courses"
    const val STUDENT_SUBSCRIPTIONS = "student_subscriptions"
    const val STUDENT_GRADES = "student_grades"
    const val STUDENT_LIST = "student_list"
    const val STUDENT_FORM = "student_form"
    const val STUDENT_DETAIL = "student_detail/{studentId}"

    // ========== TEACHER ROUTES ==========
    const val TEACHER_HOME = "teacher_home"
    const val TEACHER_COURSES = "teacher_courses"
    const val TEACHER_STUDENTS = "teacher_students"
    const val TEACHER_GRADE_ENTRY = "teacher_grade_entry/{studentId}/{courseId}"

    // ========== COURSE ROUTES ==========
    const val COURSE_LIST = "course_list"
    const val COURSE_FORM = "course_form"

    // ========== SUBSCRIBE ROUTES ==========
    const val SUBSCRIBE_LIST = "subscribe_list"
    const val SUBSCRIBE_FORM = "subscribe_form"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = Routes.LOGIN) {

        // ========== AUTH ROUTES ==========
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onNavigateToStudentHome = {
                    navController.navigate(Routes.STUDENT_HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToTeacherHome = {
                    navController.navigate(Routes.TEACHER_HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // ========== STUDENT HOME ==========
        composable(Routes.STUDENT_HOME) {
            StudentHomeScreen(
                onNavigateToCourses = { navController.navigate(Routes.STUDENT_COURSES) },
                onNavigateToSubscriptions = { navController.navigate(Routes.STUDENT_SUBSCRIPTIONS) },
                onNavigateToGrades = { navController.navigate(Routes.STUDENT_GRADES) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ========== STUDENT COURSES ==========
        composable(Routes.STUDENT_COURSES) {
            StudentCourseListScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== STUDENT SUBSCRIPTIONS ==========
        composable(Routes.STUDENT_SUBSCRIPTIONS) {
            StudentSubscribeScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== STUDENT GRADES ==========
        composable(Routes.STUDENT_GRADES) {
            StudentGradesScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== TEACHER HOME ==========
        composable(Routes.TEACHER_HOME) {
            TeacherHomeScreen(
                onNavigateToCourses = { navController.navigate(Routes.TEACHER_COURSES) },
                onNavigateToStudents = { navController.navigate(Routes.TEACHER_STUDENTS) },
                onNavigateToGrades = { navController.navigate(Routes.TEACHER_STUDENTS) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ========== TEACHER COURSES ==========
        composable(Routes.TEACHER_COURSES) {
            TeacherCourseListScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== TEACHER STUDENTS ==========
        composable(Routes.TEACHER_STUDENTS) {
            TeacherStudentListScreen(
                onBack = { navController.popBackStack() },
                onNavigateToGradeEntry = { studentId, courseId ->
                    navController.navigate("teacher_grade_entry/$studentId/$courseId")
                }
            )
        }

        // ========== TEACHER GRADE ENTRY ==========
        composable(
            route = Routes.TEACHER_GRADE_ENTRY,
            arguments = listOf(
                navArgument("studentId") { type = NavType.IntType },
                navArgument("courseId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getInt("studentId") ?: 0
            val courseId = backStackEntry.arguments?.getInt("courseId") ?: 0
            TeacherGradeEntryScreen(
                studentId = studentId,
                courseId = courseId,
                onBack = { navController.popBackStack() }
            )
        }

        // ========== STUDENT ROUTES (ANCIEN SYSTÈME) ==========
        composable(Routes.STUDENT_LIST) {
            StudentListScreen(
                onNavigateToForm = { navController.navigate(Routes.STUDENT_FORM) },
                onNavigateToDetail = { id -> navController.navigate("student_detail/$id") },
                onNavigateToCourseList = { navController.navigate(Routes.COURSE_LIST) }
            )
        }
        composable(Routes.STUDENT_FORM) {
            StudentFormScreen(onSaved = { navController.popBackStack() })
        }
        composable(
            "student_detail/{studentId}",
            arguments = listOf(navArgument("studentId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("studentId") ?: 0
            StudentDetailScreen(studentId = id, onBack = { navController.popBackStack() })
        }

        // ========== COURSE ROUTES ==========
        composable(Routes.COURSE_LIST) {
            CourseListScreen(
                onNavigateToForm = { navController.navigate(Routes.COURSE_FORM) },
                onNavigateToSubscribeList = { navController.navigate(Routes.SUBSCRIBE_LIST) }
            )
        }
        composable(Routes.COURSE_FORM) {
            CourseFormScreen(onSaved = { navController.popBackStack() })
        }

        // ========== SUBSCRIBE ROUTES ==========
        composable(Routes.SUBSCRIBE_LIST) {
            SubscribeListScreen(
                onNavigateToForm = { navController.navigate(Routes.SUBSCRIBE_FORM) }
            )
        }
        composable(Routes.SUBSCRIBE_FORM) {
            SubscribeFormScreen(onSaved = { navController.popBackStack() })
        }
    }
}