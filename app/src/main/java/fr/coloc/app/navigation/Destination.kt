package fr.coloc.app.navigation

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
    const val NEARBY = "nearby"
    const val NOTIFICATIONS = "notifications"
    const val EXPENSES = "expenses"
    const val CHAT = "chat"
}

enum class HomeTab(val route: String, val label: String) {
    HOME(Destination.HOME, "Accueil"),
    FRIGO(Destination.FRIGO, "Frigo"),
    COURSES(Destination.COURSE, "Courses"),
    TASKS(Destination.TASKS, "Tâches")
}
