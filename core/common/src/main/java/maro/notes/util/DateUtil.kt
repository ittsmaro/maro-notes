package maro.notes.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatListDate(time: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = time }
    val sameYear = now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
    val dayDiff = daysBetween(then, now)
    val time24 = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(time))
    return when {
        dayDiff == 0L -> time24
        dayDiff == 1L -> "Yesterday"
        dayDiff in 2..6 -> SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(time))
        sameYear -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(time))
        else -> SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(time))
    }
}

private fun daysBetween(from: Calendar, to: Calendar): Long {
    val a = from.clone() as Calendar
    val b = to.clone() as Calendar
    a.set(Calendar.HOUR_OF_DAY, 0); a.set(Calendar.MINUTE, 0); a.set(Calendar.SECOND, 0); a.set(Calendar.MILLISECOND, 0)
    b.set(Calendar.HOUR_OF_DAY, 0); b.set(Calendar.MINUTE, 0); b.set(Calendar.SECOND, 0); b.set(Calendar.MILLISECOND, 0)
    return (b.timeInMillis - a.timeInMillis) / (24 * 60 * 60 * 1000)
}

fun formatEditorDate(time: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = time }
    return SimpleDateFormat("d MMMM yyyy 'at' HH:mm", Locale.getDefault()).format(cal.time)
}
