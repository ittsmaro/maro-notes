package maro.notes.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatListDate(time: Long, arabic: Boolean = false): String {
    val locale = if (arabic) Locale("ar") else Locale.getDefault()
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = time }
    val sameYear = now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
    val dayDiff = daysBetween(then, now)
    val time24 = SimpleDateFormat("HH:mm", locale).format(Date(time)).let { if (arabic) "\u200E$it" else it }
    return when {
        dayDiff == 0L -> time24
        dayDiff == 1L -> if (arabic) "أمس" else "Yesterday"
        dayDiff in 2..6 -> SimpleDateFormat("EEEE", locale).format(Date(time))
        sameYear -> SimpleDateFormat("d MMM", locale).format(Date(time))
        else -> SimpleDateFormat("d MMM yyyy", locale).format(Date(time))
    }
}

private fun daysBetween(from: Calendar, to: Calendar): Long {
    val a = from.clone() as Calendar
    val b = to.clone() as Calendar
    a.set(Calendar.HOUR_OF_DAY, 0); a.set(Calendar.MINUTE, 0); a.set(Calendar.SECOND, 0); a.set(Calendar.MILLISECOND, 0)
    b.set(Calendar.HOUR_OF_DAY, 0); b.set(Calendar.MINUTE, 0); b.set(Calendar.SECOND, 0); b.set(Calendar.MILLISECOND, 0)
    return (b.timeInMillis - a.timeInMillis) / (24 * 60 * 60 * 1000)
}

/** Short stamp for a list row: the time for today, a date for anything older. */
fun formatRowDate(time: Long, arabic: Boolean = false): String {
    val locale = if (arabic) Locale("ar") else Locale.getDefault()
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = time }
    val days = daysBetween(then, now)
    return when {
        days <= 0L -> SimpleDateFormat("HH:mm", locale).format(Date(time)).let { if (arabic) "\u200E$it" else it }
        then.get(Calendar.YEAR) == now.get(Calendar.YEAR) -> SimpleDateFormat("d MMM", locale).format(Date(time))
        else -> SimpleDateFormat("d MMM yyyy", locale).format(Date(time))
    }
}

fun formatEditorDate(time: Long, arabic: Boolean = false): String {
    val cal = Calendar.getInstance().apply { timeInMillis = time }
    val locale = if (arabic) Locale("ar") else Locale.getDefault()
    val pattern = if (arabic) "d MMMM yyyy 'الساعة' HH:mm" else "d MMMM yyyy 'at' HH:mm"
    val text = SimpleDateFormat(pattern, locale).format(cal.time)
    return if (arabic) "\u200E$text" else text
}
