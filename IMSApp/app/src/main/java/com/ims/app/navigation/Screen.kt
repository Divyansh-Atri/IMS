package com.ims.app.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Dashboard : Screen("dashboard")
    data object Attendance : Screen("attendance")
    data object AttendanceReport : Screen("attendance_report")
    data object Exams : Screen("exams")
    data object Results : Screen("results")
    data object NoticeBoard : Screen("notice_board")
    data object LeaveManagement : Screen("leave_management")
    data object Settings : Screen("settings")
    data object InstituteOps : Screen("institute_ops")
    data object TimeTable : Screen("timetable")
    data object StudentList : Screen("student_list")
    data object AddStudent : Screen("add_student")
}
