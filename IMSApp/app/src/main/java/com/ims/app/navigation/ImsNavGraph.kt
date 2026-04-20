package com.ims.app.navigation

import androidx.compose.runtime.Composable
import com.ims.app.data.model.UserRole
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ims.app.ui.screens.AccessDeniedScreen
import com.ims.app.ui.screens.AttendanceScreen
import com.ims.app.ui.screens.AttendanceReportScreen
import com.ims.app.ui.screens.DashboardScreen
import com.ims.app.ui.screens.ExamsScreen
import com.ims.app.ui.screens.InstituteOpsScreen
import com.ims.app.ui.screens.LeaveManagementScreen
import com.ims.app.ui.screens.NoticeBoardScreen
import com.ims.app.ui.screens.ResultsScreen
import com.ims.app.ui.screens.RoleLoginScreen
import com.ims.app.ui.screens.SettingsScreen
import com.ims.app.ui.screens.TimeTableScreen
import com.ims.app.ui.screens.StudentListScreen
import com.ims.app.ui.screens.AddStudentScreen
import com.ims.app.ui.session.AppSession

@Composable
fun ImsNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            RoleLoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Dashboard.route) {
            val user = AppSession.currentUser
            if (user == null) {
                RoleLoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
                return@composable
            }

            DashboardScreen(
                currentUser = user,
                onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                onOpenExams = { navController.navigate(Screen.Exams.route) },
                onOpenResults = { navController.navigate(Screen.Results.route) },
                onOpenNoticeBoard = { navController.navigate(Screen.NoticeBoard.route) },
                onOpenLeaveManagement = { navController.navigate(Screen.LeaveManagement.route) },
                onOpenInstituteOps = { navController.navigate(Screen.InstituteOps.route) },
                onOpenSettings = { navController.navigate(Screen.Settings.route) },
                onOpenTimeTable = { navController.navigate(Screen.TimeTable.route) },
                onOpenStudentList = { navController.navigate(Screen.StudentList.route) },
                onLogout = {
                    AppSession.currentUser = null
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Attendance.route) {
            val user = AppSession.currentUser
            if (user != null) {
                AttendanceScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() },
                    onOpenReport = { navController.navigate(Screen.AttendanceReport.route) },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenExams = { navController.navigate(Screen.Exams.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Attendance Access Restricted",
                    message = "Please login to view attendance.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.AttendanceReport.route) {
            val user = AppSession.currentUser
            if (user?.role == UserRole.ADMIN || user?.role == UserRole.TEACHER) {
                AttendanceReportScreen(
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenExams = { navController.navigate(Screen.Exams.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Report Access Restricted",
                    message = "Only Admin and Teacher accounts can view attendance reports.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.Exams.route) {
            val user = AppSession.currentUser
            if (user?.role == UserRole.ADMIN || user?.role == UserRole.TEACHER) {
                ExamsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else if (user?.role == UserRole.STUDENT || user?.role == UserRole.PARENT) {
                ResultsScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Exams Access Restricted",
                    message = "Only Admin and Teacher accounts can create exams and publish results.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.Results.route) {
            val user = AppSession.currentUser
            if (user != null) {
                ResultsScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Results Access Restricted",
                    message = "Please login to view results.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.NoticeBoard.route) {
            val user = AppSession.currentUser
            if (user != null) {
                NoticeBoardScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() }
                )
            } else {
                AccessDeniedScreen(
                    title = "Notice Board Access Restricted",
                    message = "Please login to view notices.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.LeaveManagement.route) {
            val user = AppSession.currentUser
            if (user != null) {
                LeaveManagementScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() }
                )
            } else {
                AccessDeniedScreen(
                    title = "Leave Access Restricted",
                    message = "Please login to access leave management.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.InstituteOps.route) {
            val user = AppSession.currentUser
            if (user?.role == UserRole.ADMIN) {
                InstituteOpsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenExams = { navController.navigate(Screen.Exams.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Institute Operations Restricted",
                    message = "Only Admin accounts can access courses, admissions, SMS, categories, and graduation controls.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.TimeTable.route) {
            val user = AppSession.currentUser
            if (user != null) {
                TimeTableScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenExams = { navController.navigate(Screen.Exams.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Access Denied",
                    message = "Please login to access Time Table.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.Settings.route) {
            val user = AppSession.currentUser
            if (user != null) {
                SettingsScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenExams = { navController.navigate(Screen.Exams.route) },
                    onLogout = {
                        AppSession.currentUser = null
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }
                )
            } else {
                AccessDeniedScreen(
                    title = "Settings Access Restricted",
                    message = "Please login to open profile and settings.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.StudentList.route) {
            val user = AppSession.currentUser
            if (user != null) {
                StudentListScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenExams = { navController.navigate(Screen.Exams.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) },
                    onAddStudent = { navController.navigate(Screen.AddStudent.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Access Denied",
                    message = "Please login to access student list.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.AddStudent.route) {
            val user = AppSession.currentUser
            if (user != null) {
                AddStudentScreen(
                    currentUser = user,
                    onBack = { navController.popBackStack() },
                    onOpenHome = {
                        navController.navigate(Screen.Dashboard.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAttendance = { navController.navigate(Screen.Attendance.route) },
                    onOpenExams = { navController.navigate(Screen.Exams.route) },
                    onOpenProfile = { navController.navigate(Screen.Settings.route) }
                )
            } else {
                AccessDeniedScreen(
                    title = "Access Denied",
                    message = "Please login to add students.",
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
