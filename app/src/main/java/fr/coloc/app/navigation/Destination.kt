package fr.coloc.app.navigation

import androidx.annotation.StringRes
import fr.coloc.app.R

object Destination {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val FRIGO = "frigo"
    const val COURSE = "course"
    const val PROFILE = "profile"
    const val COLOC_PROFILE = "coloc_profile"
    const val TASKS = "tasks"
    const val NEXT_TASK = "next_task"
    const val NOTIFICATIONS = "notifications"
    const val EXPENSES = "expenses"
    const val CHAT = "chat"
    const val MAP = "map"
}

enum class HomeTab(val route: String, @StringRes val label: Int) {
    HOME(Destination.HOME, R.string.tab_home),
    FRIGO(Destination.FRIGO, R.string.tab_fridge),
    COURSES(Destination.COURSE, R.string.tab_shopping),
    TASKS(Destination.TASKS, R.string.tab_tasks)
}
