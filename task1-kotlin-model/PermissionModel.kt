// Task 1. Kotlin model: denial states.
// Paste this file into https://play.kotlinlang.org and press Run.
// Models Android 11+: after two denials the system dialog no longer appears.

class PermissionModel {
    private var denials = 0

    var granted = false
        private set

    // true only in the "denied exactly once" state
    val rationale: Boolean
        get() = !granted && denials == 1

    // the system dialog is shown until the user denies twice
    val dialogShows: Boolean
        get() = !granted && denials < 2

    fun request(userAllows: Boolean): String {
        if (granted) return "already granted, no dialog"
        if (!dialogShows) return "no dialog, denied immediately"
        if (userAllows) granted = true else denials++
        return "dialog shown, " + if (userAllows) "ALLOW" else "DENY"
    }

    override fun toString() =
        "granted=$granted rationale=$rationale dialogShows=$dialogShows"
}

fun main() {
    val camera = PermissionModel()
    println("start   : $camera")

    // deny, deny, request, allow
    val answers = listOf(false, false, false, true)
    answers.forEachIndexed { i, allow ->
        val result = camera.request(userAllows = allow)
        println("step ${i + 1}  : $result -> $camera")
    }
}
